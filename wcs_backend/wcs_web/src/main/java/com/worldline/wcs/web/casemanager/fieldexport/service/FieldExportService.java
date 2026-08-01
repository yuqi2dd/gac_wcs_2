package com.worldline.wcs.web.casemanager.fieldexport.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplate;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplateRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.fieldexport.config.FieldExportPathProperties;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionDto;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionsResponse;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportRequest;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportSubmitResponse;
import com.worldline.wcs.web.casemanager.letter.support.WordPlaceholderReplacer;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.support.HttpContentDispositions;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「实地文书导出」(EXPORT)：
 * 对齐旧 FieldExport.DocList / ExportDoc，按模板即时生成单份 docx 并下载。
 */
@Service
public class FieldExportService {

    /** 旧系统 FieldExport 当前仅支持该文书类型。 */
    private static final String TEMPLATE_SUA_0001 = "SUA_0001";
    private static final String ROLE_BORROWER = "00003";
    private static final String ROLE_COBORROWER = "00004";
    private static final String ROLE_GUARANTOR = "00005";

    private static final Map<String, String> LEGACY_TEMPLATE_LABELS = Map.of(
            TEMPLATE_SUA_0001, "补充协议");

    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final FormatTemplateRepository formatTemplateRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final FieldExportPathProperties fieldExportPathProperties;
    private final WordPlaceholderReplacer wordPlaceholderReplacer;

    public FieldExportService(
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            FormatTemplateRepository formatTemplateRepository,
            NamedParameterJdbcTemplate jdbcTemplate,
            FieldExportPathProperties fieldExportPathProperties,
            WordPlaceholderReplacer wordPlaceholderReplacer) {
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.formatTemplateRepository = formatTemplateRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.fieldExportPathProperties = fieldExportPathProperties;
        this.wordPlaceholderReplacer = wordPlaceholderReplacer;
    }

    /**
     * 加载导出弹窗候选项（旧 DocList）：文书类型列表与默认值。
     */
    @Transactional(readOnly = true)
    public FieldExportOptionsResponse fieldExportOptions(String taskId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        List<FieldExportOptionDto> templates = loadAvailableTemplates();
        boolean noTemplate = templates.isEmpty();
        return new FieldExportOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                blankToNull(caseSum.getContractNo()),
                noTemplate,
                templates,
                noTemplate ? null : templates.get(0).value());
    }

    /**
     * 按模板导出实地文书，返回相对路径供后续下载。
     */
    @Transactional(readOnly = true)
    public FieldExportSubmitResponse export(String taskId, FieldExportRequest request) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        String templateId = requireText(
                request == null ? null : request.getTemplateId(), "请选择实地文书模板");
        if (!LEGACY_TEMPLATE_LABELS.containsKey(templateId)) {
            throw new WcsException("FIELD_EXPORT_TEMPLATE_UNSUPPORTED", "暂不支持该实地文书模板");
        }

        FormatTemplate template = formatTemplateRepository
                .findById(templateId)
                .orElseThrow(() -> new WcsException("FIELD_EXPORT_TEMPLATE_NOT_FOUND", "实地文书模板不存在"));
        String templateFileName = requireText(template.getTemplatePath(), "模板文件路径未配置");

        String dayFolder = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String ts = new SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String fileName = buildFileName(caseSum.getContractNo(), templateId, ts);

        Path outDir = outputRoot().resolve(dayFolder).resolve(templateId);
        Path destFile = outDir.resolve(fileName);
        Map<String, Object> placeholders = buildSua0001Placeholders(caseSum);

        try (InputStream templateStream = openTemplateStream(templateFileName)) {
            wordPlaceholderReplacer.replace(templateStream, placeholders, destFile);
        } catch (IOException ex) {
            throw new WcsException("FIELD_EXPORT_GENERATE_FAILED", "实地文书生成失败: " + ex.getMessage(), ex);
        }
        String relativePath = dayFolder + "/" + templateId + "/" + fileName;
        return new FieldExportSubmitResponse(fileName, relativePath.replace('\\', '/'));
    }

    /**
     * 安全下载已生成的实地文书（仅允许 output-path 下相对路径）。
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> download(String taskId, String relativePath) {
        currentRequestContextService.current();
        requireTask(taskId);
        Path file = resolveSafeOutputFile(relativePath);
        if (!Files.isRegularFile(file)) {
            throw new WcsException("FIELD_EXPORT_FILE_NOT_FOUND", "实地文书文件不存在");
        }
        Resource resource = new FileSystemResource(file);
        String fileName = file.getFileName().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(fileName))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private List<FieldExportOptionDto> loadAvailableTemplates() {
        return LEGACY_TEMPLATE_LABELS.entrySet().stream()
                .map(item -> formatTemplateRepository
                        .findById(item.getKey())
                        .map(template -> {
                            String label =
                                    firstNonBlank(template.getTemplateName(), item.getValue(), item.getKey());
                            return new FieldExportOptionDto(item.getKey(), label);
                        })
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    /**
     * 对齐旧 ContentMapGenerator + DocExportHelper(SUA_0001)：
     * Borrower/CoBorrower/Guarantor + 对应手机号 + ProposalNo + RegistrationNo。
     */
    private Map<String, Object> buildSua0001Placeholders(CaseSumNew caseSum) {
        Long contractId = caseSum.getContractId();
        String borrowerName = firstNonBlank(caseSum.getBusinessPartnerName(), loadRoleName(contractId, ROLE_BORROWER));
        String coBorrowerName = loadRoleName(contractId, ROLE_COBORROWER);
        String guarantorName = loadRoleName(contractId, ROLE_GUARANTOR);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("Borrower", nullToEmpty(borrowerName));
        map.put("CoBorrower", nullToEmpty(coBorrowerName));
        map.put("Guarantor", nullToEmpty(guarantorName));
        map.put("BorrowerMPhone", nullToEmpty(loadRoleMobile(contractId, ROLE_BORROWER)));
        map.put("CoBorrowerMPhone", nullToEmpty(loadRoleMobile(contractId, ROLE_COBORROWER)));
        map.put("GuarantorMPhone", nullToEmpty(loadRoleMobile(contractId, ROLE_GUARANTOR)));
        map.put("ProposalNo", nullToEmpty(firstNonBlank(loadProposalNo(contractId))));
        map.put("RegistrationNo", firstNonBlank(caseSum.getVehicleRegNbr(), "__________"));
        return map;
    }

    private String loadProposalNo(Long contractId) {
        if (contractId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select c.PROPOSAL_NBR as proposalNbr
                  from CONTRACT c
                 where c.CONTRACT_ID = :contractId
                """,
                new MapSqlParameterSource().addValue("contractId", contractId));
        if (rows.isEmpty()) {
            return null;
        }
        return asString(rawValue(rows.get(0), "proposalNbr"));
    }

    private String loadRoleName(Long contractId, String roleCode) {
        if (contractId == null || !StringUtils.hasText(roleCode)) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select bpm.BUSINESS_PARTNER_NME as bpName
                  from CONTRACT_BP cbp
                  join BP_MAIN bpm on cbp.BUSINESS_PARTNER_ID = bpm.BUSINESS_PARTNER_ID
                 where cbp.CONTRACT_ID = :contractId
                   and cbp.ROLE_CDE = :roleCode
                """,
                new MapSqlParameterSource()
                        .addValue("contractId", contractId)
                        .addValue("roleCode", roleCode));
        if (rows.isEmpty()) {
            return null;
        }
        return asString(rawValue(rows.get(0), "bpName"));
    }

    private String loadRoleMobile(Long contractId, String roleCode) {
        if (contractId == null || !StringUtils.hasText(roleCode)) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select phone.PHONE_NBR as phoneNbr
                  from BD_CMS_CUSTOMER_PHONE_INFO phone
                 where phone.PHONE_TYPE_CDE = '00003'
                   and phone.BUSINESS_PARTNER_ROLE_CDE = :roleCode
                   and phone.CONTRACT_ID = :contractId
                """,
                new MapSqlParameterSource()
                        .addValue("roleCode", roleCode)
                        .addValue("contractId", contractId));
        if (rows.isEmpty()) {
            return null;
        }
        return asString(rawValue(rows.get(0), "phoneNbr"));
    }

    /**
     * 打开实地文书模板流：classpath:/docTemplate/{TEMPLATE_PATH}。
     */
    private InputStream openTemplateStream(String templateFileName) {
        String normalized = requireText(templateFileName, "模板文件路径未配置");
        if (normalized.contains("..") || normalized.contains("/") || normalized.contains("\\")) {
            throw new WcsException("FIELD_EXPORT_TEMPLATE_PATH_INVALID", "非法模板文件名");
        }
        String classpathLocation = "docTemplate/" + normalized;
        InputStream classpathStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(classpathLocation);
        if (classpathStream != null) {
            return classpathStream;
        }
        throw new WcsException(
                "FIELD_EXPORT_TEMPLATE_FILE_MISSING",
                "模板文件不存在: classpath:/" + classpathLocation);
    }

    private Path resolveSafeOutputFile(String relativePath) {
        String path = requireText(relativePath, "文件路径不能为空").replace('\\', '/');
        if (path.contains("..")) {
            throw new WcsException("FIELD_EXPORT_PATH_INVALID", "非法文件路径");
        }
        Path root = outputRoot();
        Path file = root.resolve(path).normalize();
        if (!file.startsWith(root)) {
            throw new WcsException("FIELD_EXPORT_PATH_INVALID", "非法文件路径");
        }
        return file;
    }

    private Path outputRoot() {
        return Paths.get(fieldExportPathProperties.getOutputPath()).toAbsolutePath().normalize();
    }

    private String buildFileName(String contractNo, String templateId, String timestamp) {
        String safeContractNo = sanitizePathSegment(firstNonBlank(contractNo, "CASE"));
        return safeContractNo + "_" + templateId + "_" + timestamp + ".docx";
    }

    private RuTask requireTask(String taskId) {
        String id = requireText(taskId, "taskId 不能为空");
        return ruTaskRepository
                .findById(id)
                .orElseThrow(() -> new WcsException("TASK_NOT_FOUND", "任务不存在"));
    }

    private CaseSumNew requireCaseSum(String caseId) {
        String id = requireText(caseId, "caseId 不能为空");
        return caseSumNewRepository
                .findById(id)
                .orElseThrow(() -> new WcsException("CASE_SUM_NOT_FOUND", "案件不存在"));
    }

    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null || key == null) {
            return null;
        }
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("FIELD_EXPORT_VALIDATION", message);
        }
        return value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String sanitizePathSegment(String value) {
        return value.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
