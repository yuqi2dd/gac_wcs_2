package com.worldline.wcs.web.casemanager.attachment.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.legacycss.Attachment;
import com.worldline.wcs.base.jpa.legacycss.AttachmentRepository;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentType;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentTypeRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.web.casemanager.attachment.dto.AttachOptionsResponse;
import com.worldline.wcs.web.casemanager.attachment.dto.AttachTypeOptionDto;
import com.worldline.wcs.web.casemanager.attachment.dto.AttachmentRowDto;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.support.HttpContentDispositions;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 任务处理详情「附件」(ATTACH) / 「附件查看」(ATTACHVIEW)。
 * 负责类型装载、上传落盘、列表、下载与删除；下载兼容新旧 FILE_LOCATION 两种存法。
 */
@Service
public class AttachmentService {

    /** 人行征信类附件，仅允许 PDF。 */
    private static final String ATMT_TYPE_PBOC = "0021";
    private static final long MAX_FILE_BYTES = 15L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".zip", ".pdf", ".jpg", ".png", ".rar", ".docx", ".doc", ".jpeg",
            ".msg", ".mp3", ".gif", ".xls", ".xlsx", ".tif", ".heic", ".wav", ".wps");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final AttachmentRepository attachmentRepository;
    private final AttachmentTypeRepository attachmentTypeRepository;
    private final Path attachmentBasePath;

    public AttachmentService(
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            AttachmentRepository attachmentRepository,
            AttachmentTypeRepository attachmentTypeRepository,
            @Value("${wcs.attachments.base-path}") String attachmentBasePath) {
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.attachmentRepository = attachmentRepository;
        this.attachmentTypeRepository = attachmentTypeRepository;
        this.attachmentBasePath = Path.of(attachmentBasePath).toAbsolutePath().normalize();
    }

    /**
     * 装载附件弹窗：有效附件类型 + 当前案件附件列表。
     */
    @Transactional(readOnly = true)
    public AttachOptionsResponse attachOptions(String taskId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = loadCaseSum(task.getCaseId());
        Map<String, String> typeNames = loadAttachmentTypeNameMap();
        List<AttachTypeOptionDto> types = attachmentTypeRepository
                .findAll(Sort.by("typId"))
                .stream()
                .filter(type -> !"N".equalsIgnoreCase(type.getIsvalid()))
                .map(type -> new AttachTypeOptionDto(type.getTypId(), type.getTypName()))
                .toList();
        List<AttachmentRowDto> attachments = attachmentRepository
                .findByCaseIdOrderByUploadTimeDesc(task.getCaseId())
                .stream()
                .map(row -> toRow(row, typeNames))
                .toList();
        return new AttachOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                caseSum.getContractNo(),
                types,
                attachments);
    }

    /**
     * 上传附件：校验类型/大小/扩展名后落盘并写入 CM_ATTACHMENT。
     */
    @Transactional
    public AttachmentRowDto upload(
            String taskId, String atmtType, String realName, MultipartFile file) {
        var ctx = currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = loadCaseSum(task.getCaseId());
        String normalizedType = requireText(atmtType, "附件类型不能为空");
        if (file == null || file.isEmpty()) {
            throw new WcsException("ATTACHMENT_FILE_REQUIRED", "上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new WcsException("ATTACHMENT_FILE_TOO_LARGE", "文件大小不能超过 15 M");
        }

        String originalName = StringUtils.hasText(realName) ? realName.trim() : file.getOriginalFilename();
        String safeName = StringUtils.hasText(originalName) ? originalName.trim() : file.getOriginalFilename();
        if (!StringUtils.hasText(safeName)) {
            throw new WcsException("ATTACHMENT_FILE_REQUIRED", "上传文件不能为空");
        }
        String extension = extensionOf(safeName).toLowerCase(Locale.ROOT);
        // 0021（人行）仅允许 PDF
        if (ATMT_TYPE_PBOC.equals(normalizedType) && !".pdf".equals(extension)) {
            throw new WcsException("ATTACHMENT_PBOC_PDF_ONLY", "PBOC类型只能上传PDF文件");
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new WcsException("ATTACHMENT_FILE_TYPE_NOT_ALLOW", "不允许上传该类型文件");
        }
        // 同案同名文件视为重复上传
        boolean duplicated = attachmentRepository
                .findByCaseIdOrderByUploadTimeDesc(task.getCaseId())
                .stream()
                .anyMatch(row -> safeName.equalsIgnoreCase(
                        StringUtils.hasText(row.getRealName()) ? row.getRealName() : row.getFileName()));
        if (duplicated) {
            throw new WcsException("ATTACHMENT_DUPLICATE_FILE", "文件重复");
        }

        String storedName = WcsIds.newUuidHex() + extension;
        Path targetDir = attachmentBasePath.resolve(task.getCaseId());
        Path targetFile = targetDir.resolve(storedName);
        try {
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new WcsException("ATTACHMENT_UPLOAD_FAILED", "附件上传失败", ex);
        }

        Attachment attachment = new Attachment();
        attachment.setAtmtId(WcsIds.newUuidHex());
        attachment.setCaseId(task.getCaseId());
        attachment.setContractNo(caseSum.getContractNo());
        attachment.setAtmtType(normalizedType);
        attachment.setRealName(safeName);
        attachment.setFileName(storedName);
        // 新系统：FILE_LOCATION 存完整文件路径（与收车页签一致）
        attachment.setFileLocation(targetFile.toString());
        attachment.setUploadUserId(ctx.userId());
        attachment.setUploadPosition(ctx.positionId());
        attachment.setUploadTime(new Date());
        attachmentRepository.save(attachment);
        return toRow(attachment, loadAttachmentTypeNameMap());
    }

    /**
     * 下载附件。兼容：
     * - 新数据：FILE_LOCATION 为完整文件路径；
     * - 旧数据：FILE_LOCATION 为目录，真实文件名为 FILE_NAME。
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> download(String taskId, String atmtId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        Attachment attachment = requireOwnedAttachment(task.getCaseId(), atmtId);
        Path path = resolveAttachmentFile(attachment);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new WcsException("ATTACHMENT_FILE_NOT_FOUND", "附件文件不存在");
        }
        try {
            Resource resource = new UrlResource(path.toUri());
            String downloadName = StringUtils.hasText(attachment.getRealName())
                    ? attachment.getRealName()
                    : attachment.getFileName();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(downloadName))
                    .body(resource);
        } catch (MalformedURLException ex) {
            throw new WcsException("ATTACHMENT_DOWNLOAD_FAILED", "附件下载失败", ex);
        }
    }

    /**
     * 删除附件元数据及磁盘文件；仅允许删除当前任务所属案件的附件。
     */
    @Transactional
    public void delete(String taskId, String atmtId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        Attachment attachment = requireOwnedAttachment(task.getCaseId(), atmtId);
        Path path = resolveAttachmentFile(attachment);
        attachmentRepository.delete(attachment);
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new WcsException("ATTACHMENT_DELETE_FAILED", "附件删除失败", ex);
        }
    }

    /**
     * 解析磁盘路径：优先把 FILE_LOCATION 当完整文件；若不存在且 FILE_NAME 有值，再按目录+文件名拼接。
     */
    private Path resolveAttachmentFile(Attachment attachment) {
        String location = attachment.getFileLocation();
        if (!StringUtils.hasText(location)) {
            throw new WcsException("ATTACHMENT_FILE_NOT_FOUND", "附件文件不存在");
        }
        Path asFile = Path.of(location.trim());
        if (Files.isRegularFile(asFile)) {
            return asFile.normalize();
        }
        if (StringUtils.hasText(attachment.getFileName())) {
            Path legacy = asFile.resolve(attachment.getFileName().trim()).normalize();
            if (Files.isRegularFile(legacy)) {
                return legacy;
            }
        }
        return asFile.normalize();
    }

    private Attachment requireOwnedAttachment(String caseId, String atmtId) {
        Attachment attachment = attachmentRepository
                .findById(requireText(atmtId, "附件编号不能为空"))
                .orElseThrow(() -> new WcsException("ATTACHMENT_NOT_FOUND", "附件不存在"));
        if (!caseId.equals(attachment.getCaseId())) {
            throw new WcsException("ATTACHMENT_CASE_MISMATCH", "附件不属于当前案件");
        }
        return attachment;
    }

    private AttachmentRowDto toRow(Attachment attachment, Map<String, String> typeNames) {
        return new AttachmentRowDto(
                attachment.getAtmtId(),
                attachment.getAtmtType(),
                typeNames.getOrDefault(attachment.getAtmtType(), attachment.getAtmtType()),
                StringUtils.hasText(attachment.getRealName())
                        ? attachment.getRealName()
                        : attachment.getFileName(),
                attachment.getUploadUserId(),
                attachment.getUploadPosition(),
                formatDateTime(attachment.getUploadTime()));
    }

    private Map<String, String> loadAttachmentTypeNameMap() {
        Map<String, String> result = new LinkedHashMap<>();
        for (AttachmentType type : attachmentTypeRepository.findAll()) {
            result.put(type.getTypId(), type.getTypName());
        }
        return result;
    }

    private CaseSumNew loadCaseSum(String caseId) {
        return caseSumNewRepository
                .findById(requireText(caseId, "caseId 不能为空"))
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
    }

    private RuTask requireTask(String taskId) {
        return ruTaskRepository
                .findById(requireText(taskId, "taskId 不能为空"))
                .orElseThrow(() -> new WcsException("TASK_NOT_FOUND", "任务不存在"));
    }

    private String extensionOf(String fileName) {
        int index = fileName.lastIndexOf('.');
        return index >= 0 ? fileName.substring(index) : "";
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return DATE_TIME_FORMATTER.format(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("ATTACHMENT_VALIDATION", message);
        }
        return value.trim();
    }
}
