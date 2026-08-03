package com.worldline.wcs.web.outsource.commissioninvoice;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommission;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.support.HttpContentDispositions;
import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外包佣金发票管理业务服务。
 * 负责列表查询、新增上传、附件下载与删除（仅创建人可删）。
 */
@Service
public class CommissionInvoiceService {

    private static final String ATTACH_TYPE = "agent";
    private static final long MAX_FILE_BYTES = 3500L * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".zip", ".pdf", ".jpg", ".png", ".rar", ".docx", ".doc", ".jpeg",
            ".msg", ".mp3", ".gif", ".xls", ".xlsx", ".tif", ".heic", ".wav", ".wps");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AgentCommissionRepository agentCommissionRepository;
    private final AgentInfoRepository agentInfoRepository;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;
    private final Path attachmentBasePath;

    public CommissionInvoiceService(
            AgentCommissionRepository agentCommissionRepository,
            AgentInfoRepository agentInfoRepository,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService,
            @Value("${wcs.attachments.base-path}") String attachmentBasePath) {
        this.agentCommissionRepository = agentCommissionRepository;
        this.agentInfoRepository = agentInfoRepository;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
        this.attachmentBasePath = Path.of(attachmentBasePath).toAbsolutePath().normalize();
    }

    /**
     * 分页查询佣金发票列表。
     *
     * @param companyId 外包公司 ID 精确条件
     * @param companyName 外包公司名称模糊条件（按名称反查公司 ID）
     * @param settlementMonth 结算月份（YYYY-MM）
     * @param page 页码，从 1 开始
     * @param size 每页条数
     */
    @Transactional(readOnly = true)
    public CommissionInvoiceQueryResponse query(
            String companyId, String companyName, String settlementMonth, Integer page, Integer size) {
        String currentUserId = currentRequestContextService.currentUserId();
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        List<String> companyIdsByName = resolveCompanyIdsByName(companyName);
        Specification<AgentCommission> specification =
                buildSpec(companyId, companyIdsByName, companyName, settlementMonth);
        Page<AgentCommission> result = agentCommissionRepository.findAll(
                specification,
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Order.desc("createDt"), Sort.Order.desc("seq"))));

        Map<String, String> companyNameMap = loadCompanyNameMap(
                result.getContent().stream().map(AgentCommission::getCompanyId).collect(Collectors.toSet()));
        List<CommissionInvoiceDto> items = result.getContent().stream()
                .map(item -> toDto(item, companyNameMap.get(normalizeKey(item.getCompanyId())), currentUserId))
                .toList();
        return new CommissionInvoiceQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    /**
     * 新增页下拉：外包公司列表（EnumLoader agentList）。
     */
    @Transactional(readOnly = true)
    public CommissionInvoicePreAddResponse preAdd() {
        currentRequestContextService.currentUserId();
        List<CommissionInvoiceOption> agents = enumLoader.loadByName("agentList").getData().stream()
                .filter(item -> StringUtils.hasText(item.id()))
                .map(item -> new CommissionInvoiceOption(
                        item.id().trim(),
                        defaultText(blankToNull(item.value()), item.id().trim())))
                .toList();
        return new CommissionInvoicePreAddResponse(agents);
    }

    /**
     * 新增佣金发票并上传附件。
     * 落盘目录：{base}/agent/{yyyy}/{M}/{d}；文件名：{companyId}_0001.ext（冲突则递增）。
     */
    @Transactional
    public void add(String companyId, Double settlementAmt, String settlementMonth, MultipartFile file) {
        String currentUserId = currentRequestContextService.currentUserId();
        String normalizedCompanyId = requireText(companyId, "外包公司不能为空");
        String normalizedMonth = requireText(settlementMonth, "结算服务费月份不能为空");
        if (settlementAmt == null) {
            throw new WcsException("COMMISSION_INVOICE_INVALID_AMT", "结算服务费金额不能为空");
        }
        if (settlementAmt < 0) {
            throw new WcsException("COMMISSION_INVOICE_INVALID_AMT", "结算服务费金额必须大于等于 0");
        }
        if (file == null || file.isEmpty()) {
            throw new WcsException("COMMISSION_INVOICE_FILE_REQUIRED", "上传文件不能为空");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new WcsException("COMMISSION_INVOICE_FILE_TOO_LARGE", "文件大小不能超过 3.5 M");
        }

        String originalName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalName)) {
            throw new WcsException("COMMISSION_INVOICE_FILE_REQUIRED", "上传文件不能为空");
        }
        String extension = extensionOf(originalName).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new WcsException("COMMISSION_INVOICE_FILE_TYPE_NOT_ALLOW", "不允许上传该类型文件");
        }

        Path targetDir = resolveUploadDir();
        Path targetFile = resolveUniqueFile(targetDir, normalizedCompanyId, extension);
        try {
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new WcsException("COMMISSION_INVOICE_UPLOAD_FAILED", "附件上传失败", ex);
        }

        AgentCommission entity = new AgentCommission();
        entity.setSeq(WcsIds.newUuidHex());
        entity.setCompanyId(normalizedCompanyId);
        entity.setSettlementAmt(settlementAmt);
        entity.setSettlementMonth(normalizedMonth);
        entity.setCreateDt(new Date());
        entity.setCreateUser(currentUserId);
        // 目录与文件名分开存储，下载时再拼完整路径
        entity.setAtmtLocation(targetDir.toString());
        entity.setAtmtName(targetFile.getFileName().toString());
        agentCommissionRepository.save(entity);
    }

    /**
     * 下载发票附件。
     *
     * @param seq 佣金发票主键
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> download(String seq) {
        currentRequestContextService.currentUserId();
        AgentCommission entity = requireEntity(seq);
        Path path = resolveStoredFile(entity);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new WcsException("COMMISSION_INVOICE_FILE_NOT_FOUND", "附件文件不存在");
        }
        try {
            Resource resource = new UrlResource(path.toUri());
            String downloadName = StringUtils.hasText(entity.getAtmtName())
                    ? entity.getAtmtName()
                    : path.getFileName().toString();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(downloadName))
                    .body(resource);
        } catch (MalformedURLException ex) {
            throw new WcsException("COMMISSION_INVOICE_DOWNLOAD_FAILED", "附件下载失败", ex);
        }
    }

    /**
     * 删除佣金发票及其附件；仅创建人可删。
     *
     * @param seq 佣金发票主键
     */
    @Transactional
    public void delete(String seq) {
        String currentUserId = currentRequestContextService.currentUserId();
        AgentCommission entity = requireEntity(seq);
        // 仅创建人可删除，后端同步校验避免绕过前端隐藏
        if (!currentUserId.equals(blankToNull(entity.getCreateUser()))) {
            throw new WcsException("COMMISSION_INVOICE_DELETE_FORBIDDEN", "仅创建人可删除该发票附件");
        }
        Path path = resolveStoredFile(entity);
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new WcsException("COMMISSION_INVOICE_DELETE_FAILED", "附件删除失败", ex);
        }
        agentCommissionRepository.delete(entity);
    }

    /**
     * 公司 ID 精确优先；否则公司名条件先解析为 ID 列表。
     * 传入 companyName 但无匹配 ID 时返回空结果。
     */
    private Specification<AgentCommission> buildSpec(
            String companyId,
            List<String> companyIdsByName,
            String companyName,
            String settlementMonth) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            String normalizedCompanyId = blankToNull(companyId);
            if (normalizedCompanyId != null) {
                predicates.add(cb.equal(root.get("companyId"), normalizedCompanyId));
            } else if (blankToNull(companyName) != null) {
                if (companyIdsByName.isEmpty()) {
                    predicates.add(cb.disjunction());
                } else {
                    predicates.add(root.get("companyId").in(companyIdsByName));
                }
            }
            String normalizedMonth = blankToNull(settlementMonth);
            if (normalizedMonth != null) {
                predicates.add(cb.equal(root.get("settlementMonth"), normalizedMonth));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private List<String> resolveCompanyIdsByName(String companyName) {
        String normalizedName = blankToNull(companyName);
        if (normalizedName == null) {
            return List.of();
        }
        return agentInfoRepository.findAgentIdsByNameLike(normalizedName).stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }

    private Map<String, String> loadCompanyNameMap(Set<String> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return Map.of();
        }
        Set<String> normalizedIds = companyIds.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toSet());
        if (normalizedIds.isEmpty()) {
            return Map.of();
        }
        return agentInfoRepository.findAllById(normalizedIds).stream()
                .filter(item -> StringUtils.hasText(item.getAgentId()))
                .collect(Collectors.toMap(
                        item -> item.getAgentId().trim(),
                        item -> defaultText(blankToNull(item.getAgentName()), item.getAgentId().trim()),
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    private CommissionInvoiceDto toDto(AgentCommission entity, String companyName, String currentUserId) {
        boolean canDelete = currentUserId.equals(blankToNull(entity.getCreateUser()));
        return new CommissionInvoiceDto(
                entity.getSeq(),
                blankToNull(entity.getCompanyId()),
                defaultText(companyName, blankToNull(entity.getCompanyId())),
                entity.getSettlementAmt(),
                blankToNull(entity.getSettlementMonth()),
                formatDate(entity.getCreateDt()),
                blankToNull(entity.getCreateUser()),
                blankToNull(entity.getAtmtName()),
                canDelete);
    }

    private AgentCommission requireEntity(String seq) {
        String normalized = requireText(seq, "佣金发票 ID 不能为空");
        return agentCommissionRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("COMMISSION_INVOICE_NOT_FOUND", "佣金发票不存在：" + normalized));
    }

    private Path resolveUploadDir() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        // 落盘目录约定：agent/年/月/日
        return attachmentBasePath
                .resolve(ATTACH_TYPE)
                .resolve(String.valueOf(today.getYear()))
                .resolve(String.valueOf(today.getMonthValue()))
                .resolve(String.valueOf(today.getDayOfMonth()))
                .normalize();
    }

    /**
     * 生成不冲突文件名：{companyId}_0001.ext，已存在则递增序号。
     */
    private Path resolveUniqueFile(Path dir, String companyId, String extension) {
        for (int count = 1; count < 9999; count++) {
            String suffix = String.format(Locale.ROOT, "%04d", count);
            Path candidate = dir.resolve(companyId + "_" + suffix + extension);
            if (!Files.exists(candidate)) {
                return candidate;
            }
        }
        throw new WcsException("COMMISSION_INVOICE_UPLOAD_FAILED", "无法生成唯一附件文件名");
    }

    private Path resolveStoredFile(AgentCommission entity) {
        String location = requireText(entity.getAtmtLocation(), "附件路径不存在");
        String name = requireText(entity.getAtmtName(), "附件文件名不存在");
        return Path.of(location, name).normalize();
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_TIME_FORMATTER.format(value.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    private String extensionOf(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return fileName.substring(index);
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("COMMISSION_INVOICE_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private String normalizeKey(String value) {
        return blankToNull(value);
    }
}
