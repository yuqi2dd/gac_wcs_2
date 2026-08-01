package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.jpa.legacycss.FormatTemplate;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplateRepository;
import com.worldline.wcs.base.jpa.letter.CaseSumLetter;
import com.worldline.wcs.base.jpa.letter.CaseSumLetterRepository;
import com.worldline.wcs.base.jpa.letter.CmLetterContent;
import com.worldline.wcs.base.jpa.letter.CmLetterContentRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.casemanager.collectiontasks.config.LetterPathProperties;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionLetterOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionLetterOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionLetterReceiverDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionLetterRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionLetterSendResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.support.WordPlaceholderReplacer;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.support.HttpContentDispositions;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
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
 * 任务处理详情「信函」(LETTER)：模板/地址装载、生成 docx 落盘并提供下载。
 * 对齐旧 CCLetter.PreSendLetter / SendLetter / exportLetterDoc。
 */
@Service
public class CollectionLetterService {

    private static final String TEMPLATE_TYPE_LETTER = "1002";
    private static final String ADDRESS_TYPE = "00001";
    private static final String ROLE_BORROWER = "00003";
    private static final String ROLE_COBORROWER = "00004";
    private static final String ROLE_GUARANTOR = "00005";
    private static final String SPECIAL_TEMPLATE_30D = "30D_0003";

    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumLetterRepository caseSumLetterRepository;
    private final FormatTemplateRepository formatTemplateRepository;
    private final CmLetterContentRepository cmLetterContentRepository;
    private final SystemBusinessDateService businessDateService;
    private final LetterPathProperties letterPathProperties;
    private final WordPlaceholderReplacer wordPlaceholderReplacer;

    public CollectionLetterService(
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            RuTaskRepository ruTaskRepository,
            CaseSumLetterRepository caseSumLetterRepository,
            FormatTemplateRepository formatTemplateRepository,
            CmLetterContentRepository cmLetterContentRepository,
            SystemBusinessDateService businessDateService,
            LetterPathProperties letterPathProperties,
            WordPlaceholderReplacer wordPlaceholderReplacer) {
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumLetterRepository = caseSumLetterRepository;
        this.formatTemplateRepository = formatTemplateRepository;
        this.cmLetterContentRepository = cmLetterContentRepository;
        this.businessDateService = businessDateService;
        this.letterPathProperties = letterPathProperties;
        this.wordPlaceholderReplacer = wordPlaceholderReplacer;
    }

    /**
     * 装载信函弹窗：信函模板列表与合同通讯地址。
     */
    @Transactional(readOnly = true)
    public CollectionLetterOptionsResponse letterOptions(String taskId) {
        currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        CaseSumLetter caseSumLetter = caseSumLetterRepository
                .findById(task.getCaseId())
                .orElseThrow(() -> new WcsException("CASE_SUM_LETTER_NOT_FOUND", "案件信函汇总不存在"));

        List<CollectionLetterOptionDto> templates = loadTemplates();
        if (templates.isEmpty()) {
            return new CollectionLetterOptionsResponse(
                    task.getTaskId(),
                    task.getCaseId(),
                    caseSumLetter.getContractno(),
                    true,
                    false,
                    List.of(),
                    null,
                    List.of(),
                    null);
        }

        List<CollectionLetterReceiverDto> receivers = loadReceivers(caseSumLetter.getContractId());
        if (receivers.isEmpty()) {
            return new CollectionLetterOptionsResponse(
                    task.getTaskId(),
                    task.getCaseId(),
                    caseSumLetter.getContractno(),
                    false,
                    true,
                    templates,
                    templates.get(0).value(),
                    List.of(),
                    null);
        }

        return new CollectionLetterOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                caseSumLetter.getContractno(),
                false,
                false,
                templates,
                templates.get(0).value(),
                receivers,
                receivers.get(0).receiverKey());
    }

    /**
     * 人工发送信函：写 CM_LETTER_CONTENT，生成 docx 到 LETTER_PATH 目录结构。
     */
    @Transactional
    public CollectionLetterSendResponse sendLetter(String taskId, CollectionLetterRequest request) {
        var ctx = currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        if (request == null) {
            throw new WcsException("LETTER_REQUEST_REQUIRED", "信函请求不能为空");
        }
        String templateId = requireText(request.getTemplateId(), "请选择信函模板");
        String receiverKey = requireText(request.getReceiverKey(), "请选择通讯地址");
        String[] parts = receiverKey.split(",", -1);
        if (parts.length < 9) {
            throw new WcsException("LETTER_RECEIVER_INVALID", "收件人地址参数无效");
        }

        Map<String, Object> paras = new HashMap<>();
        paras.put("bpRoleCde", parts[0]);
        paras.put("bpRoleDsc", parts[1]);
        paras.put("bpId", parts[2]);
        paras.put("bpName", parts[3]);
        // index 4 = country；旧 actSendLetter 从 5 起取省市区地址邮编
        paras.put("province", parts[5]);
        paras.put("city", parts[6]);
        paras.put("address", parts[7]);
        paras.put("postalcode", parts[8]);

        CaseSumLetter cl = caseSumLetterRepository
                .findById(task.getCaseId())
                .orElseThrow(() -> new WcsException("CASE_SUM_LETTER_NOT_FOUND", "案件信函汇总不存在"));

        // 当月租金写入分期额（对齐旧 REPAYMENT_PLAN 查询）
        String rentalAmt = loadCurrentMonthRental(cl.getContractId());
        if (StringUtils.hasText(rentalAmt)) {
            cl.setInstallmentamt(rentalAmt);
        }

        cl.setAddress(stringValue(paras.get("address")));
        cl.setPostalcode(stringValue(paras.get("postalcode")));
        if (SPECIAL_TEMPLATE_30D.equals(templateId)) {
            cl.setBorrower(stringValue(paras.get("bpName")));
            String gender = loadGenderSts(stringValue(paras.get("bpId")));
            if (StringUtils.hasText(gender)) {
                cl.setGender(gender);
            }
        }

        try {
            return exportLetterDoc(templateId, cl, paras, ctx.userId());
        } catch (IOException ex) {
            throw new WcsException("LETTER_EXPORT_FAILED", "信函文档生成失败: " + ex.getMessage(), ex);
        }
    }

    /**
     * 安全下载已生成的信函文件（仅允许 output-path 下相对路径）。
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadLetter(String taskId, String relativePath) {
        currentRequestContextService.current();
        requireTask(taskId);
        Path file = resolveSafeOutputFile(relativePath);
        if (!Files.isRegularFile(file)) {
            throw new WcsException("LETTER_FILE_NOT_FOUND", "信函文件不存在");
        }
        Resource resource = new FileSystemResource(file);
        String fileName = file.getFileName().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(fileName))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private CollectionLetterSendResponse exportLetterDoc(
            String templateId, CaseSumLetter cl, Map<String, Object> paras, String userId)
            throws IOException {
        FormatTemplate template = formatTemplateRepository
                .findById(templateId)
                .orElseThrow(() -> new WcsException("LETTER_TEMPLATE_NOT_FOUND", "信函模板不存在"));
        String templateFileName = template.getTemplatePath();
        if (!StringUtils.hasText(templateFileName)) {
            throw new WcsException("LETTER_TEMPLATE_PATH_MISSING", "模板文件路径未配置:" + templateId);
        }

        LocalDate businessDate = businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE);
        LocalDateTime businessDateTime =
                businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        Date current = Date.from(businessDateTime.atZone(ZoneId.systemDefault()).toInstant());

        String dayFolder = businessDate.format(DateTimeFormatter.BASIC_ISO_DATE);
        String templateName = sanitizePathSegment(nullToEmpty(template.getTemplateName()));
        Path outDir = outputRoot().resolve(dayFolder).resolve(templateName);
        Files.createDirectories(outDir);

        String ts = new SimpleDateFormat("yyyyMMddHHmmss").format(current);
        long random = new Random().nextLong();
        String fileName = nullToEmpty(cl.getContractno())
                + "_"
                + templateId
                + ts
                + "_"
                + sanitizePathSegment(nullToEmpty(template.getTemplateName()))
                + "_"
                + random
                + ".docx";
        Path destFile = outDir.resolve(fileName);

        Map<String, Object> param = buildWordParams(cl, businessDate);
        saveLetterContent(cl, paras, userId, current);

        try (InputStream templateStream = openTemplateStream(templateFileName.trim())) {
            wordPlaceholderReplacer.replace(templateStream, param, destFile);
        }

        String relativePath = dayFolder + "/" + templateName + "/" + fileName;
        return new CollectionLetterSendResponse(fileName, relativePath.replace('\\', '/'));
    }

    private Map<String, Object> buildWordParams(CaseSumLetter cl, LocalDate businessDate) {
        Map<String, Object> param = new HashMap<>();
        SimpleDateFormat slash = new SimpleDateFormat("yyyy/MM/dd");
        if (cl.getDueday() != null) {
            param.put("DueDay", slash.format(cl.getDueday()));
        } else {
            param.put("DueDay", "");
        }
        param.put("postalcode", nullToEmpty(cl.getPostalcode()));
        param.put("address", nullToEmpty(cl.getAddress()));
        param.put("borrower", nullToEmpty(cl.getBorrower()));
        if ("M".equals(cl.getGender())) {
            param.put("gender", "先生");
        } else {
            param.put("gender", "女士");
        }
        param.put("overduePeriod", cl.getOverduePeriod() == null ? "" : cl.getOverduePeriod());
        param.put("ContractNumber", nullToEmpty(cl.getContractno()));
        param.put("InstallmentAmt", nullToEmpty(cl.getInstallmentamt()));
        param.put("date", businessDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd")));
        param.put("OverdueAmt", cl.getOverdueamt() == null ? "" : cl.getOverdueamt());
        double financed = cl.getFinancedamt() == null ? 0D : cl.getFinancedamt();
        param.put("FinancedAmount", financed / 10000.0);
        param.put("Co.borrower", nullToEmpty(cl.getCoborrower()));
        param.put("guarantor", nullToEmpty(cl.getGuatantor()));
        return param;
    }

    private void saveLetterContent(
            CaseSumLetter cl, Map<String, Object> paras, String userId, Date current) {
        CmLetterContent clc = new CmLetterContent();
        clc.setSeq(UUID.randomUUID().toString().replace("-", ""));
        if (StringUtils.hasText(cl.getPostalcode())) {
            clc.setPostalCode(cl.getPostalcode());
        }
        clc.setAddress(cl.getAddress());
        clc.setBorrowerName(cl.getBorrower());
        clc.setBorrowerTitle(cl.getGender());
        clc.setCaseId(cl.getCaseId());
        clc.setContractNo(cl.getContractno());
        clc.setCreateDate(current);
        clc.setOdDueDate(cl.getDueday());
        clc.setUserId(userId);
        if (paras != null) {
            clc.setReceiverName(stringValue(paras.get("bpName")));
            clc.setProvince(stringValue(paras.get("province")));
            clc.setCity(stringValue(paras.get("city")));
        } else {
            clc.setReceiverName(cl.getBorrower());
        }
        cmLetterContentRepository.save(clc);
    }

    private List<CollectionLetterOptionDto> loadTemplates() {
        return formatTemplateRepository.findByTemplateTypeOrderByTemplateCodeAsc(TEMPLATE_TYPE_LETTER).stream()
                .map(t -> new CollectionLetterOptionDto(t.getTemplateCode(), t.getTemplateName()))
                .toList();
    }

    private List<CollectionLetterReceiverDto> loadReceivers(Long contractId) {
        if (contractId == null) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select brc.ROLE_CDE as ROLECODE,
                       brc.ROLE_DSC as ROLEDSC,
                       cbp.BUSINESS_PARTNER_ID as BPID,
                       bpm.BUSINESS_PARTNER_NME as BPNAME,
                       (select COUNTRY_NME from COUNTRY_CODE where COUNTRY_CDE = bpp.COUNTRY_CDE) as countryName,
                       (select STATE_NME from STATE_CODE where STATE_CDE = bpp.STATE_CDE) as provinceName,
                       (select CITY_NME from CITY_CODE where CITY_CDE = bpp.CITY_CDE) as cityName,
                       bpp.BUILDING_NME as BUILDINGNAME,
                       bpp.POSTAL_CDE as POSTALCDE,
                       bpp.ADDRESS_TYPE_CDE as addressType
                  from CONTRACT_BP cbp
                  left join BP_ROLE_CODE brc on cbp.ROLE_CDE = brc.ROLE_CDE
                  left join BP_MAIN bpm on cbp.BUSINESS_PARTNER_ID = bpm.BUSINESS_PARTNER_ID
                  left join BP_ADDRESS bpp on cbp.BUSINESS_PARTNER_ID = bpp.BUSINESS_PARTNER_ID
                 where cbp.CONTRACT_ID = :contractId
                   and bpp.ADDRESS_TYPE_CDE = :addressType
                   and brc.ROLE_CDE in (:roleBorrower, :roleCoborrower, :roleGuarantor)
                 order by brc.ROLE_DSC
                """,
                new MapSqlParameterSource()
                        .addValue("contractId", contractId)
                        .addValue("addressType", ADDRESS_TYPE)
                        .addValue("roleBorrower", ROLE_BORROWER)
                        .addValue("roleCoborrower", ROLE_COBORROWER)
                        .addValue("roleGuarantor", ROLE_GUARANTOR));

        List<CollectionLetterReceiverDto> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String roleCode = stringValue(row.get("ROLECODE"));
            String roleDsc = stringValue(row.get("ROLEDSC"));
            String bpId = stringValue(row.get("BPID"));
            String bpName = stringValue(row.get("BPNAME"));
            String country = stringValue(row.get("countryName"));
            String province = stringValue(row.get("provinceName"));
            String city = stringValue(row.get("cityName"));
            String building = stringValue(row.get("BUILDINGNAME"));
            String postal = stringValue(row.get("POSTALCDE"));
            String addressType = stringValue(row.get("addressType"));
            String key = String.join(
                    ",",
                    roleCode,
                    roleDsc,
                    bpId,
                    bpName,
                    country,
                    province,
                    city,
                    building,
                    postal,
                    addressType);
            String label = roleDsc
                    + " / "
                    + bpName
                    + " / "
                    + province
                    + " "
                    + city
                    + " "
                    + building
                    + " 邮编:"
                    + postal;
            result.add(new CollectionLetterReceiverDto(
                    key, roleCode, roleDsc, bpId, bpName, province, city, building, postal, label));
        }
        return result;
    }

    private String loadCurrentMonthRental(Long contractId) {
        if (contractId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select RENTAL_AMT
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and to_char(DUE_DTE, 'yyyy-mm') = to_char(sysdate, 'yyyy-mm')
                """,
                new MapSqlParameterSource("contractId", contractId));
        if (rows.isEmpty() || rows.get(0).get("RENTAL_AMT") == null) {
            return null;
        }
        return String.valueOf(rows.get(0).get("RENTAL_AMT"));
    }

    private String loadGenderSts(String bpId) {
        if (!StringUtils.hasText(bpId)) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                """
                select GENDER_STS
                  from BP_INDIVIDUAL
                 where BUSINESS_PARTNER_ID = :bpId
                """,
                new MapSqlParameterSource("bpId", bpId.trim()));
        if (rows.isEmpty() || rows.get(0).get("GENDER_STS") == null) {
            return null;
        }
        return String.valueOf(rows.get(0).get("GENDER_STS"));
    }

    /**
     * 打开信函 Word 模板流。
     * 对齐旧 DocTemplateEntry（Web）：WorkbenchConfig.getResourcePath("/docTemplate/")，
     * 新系统对应 classpath:/docTemplate/{TEMPLATE_PATH}。
     * 调用方负责关闭返回的流。
     */
    private InputStream openTemplateStream(String templateFileName) {
        if (templateFileName.contains("..")
                || templateFileName.contains("/")
                || templateFileName.contains("\\")) {
            throw new WcsException("LETTER_TEMPLATE_PATH_INVALID", "非法模板文件名");
        }
        String classpathLocation = "docTemplate/" + templateFileName;
        InputStream classpathStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(classpathLocation);
        if (classpathStream != null) {
            return classpathStream;
        }
        throw new WcsException(
                "LETTER_TEMPLATE_FILE_MISSING",
                "模板文件不存在: classpath:/" + classpathLocation);
    }

    private Path resolveSafeOutputFile(String relativePath) {
        String path = requireText(relativePath, "文件路径不能为空").replace('\\', '/');
        if (path.contains("..")) {
            throw new WcsException("LETTER_PATH_INVALID", "非法文件路径");
        }
        Path root = outputRoot();
        Path file = root.resolve(path).normalize();
        if (!file.startsWith(root)) {
            throw new WcsException("LETTER_PATH_INVALID", "非法文件路径");
        }
        return file;
    }

    private Path outputRoot() {
        return Paths.get(letterPathProperties.getOutputPath()).toAbsolutePath().normalize();
    }

    private RuTask requireTask(String taskId) {
        String id = requireText(taskId, "taskId 不能为空");
        return ruTaskRepository
                .findById(id)
                .orElseThrow(() -> new WcsException("TASK_NOT_FOUND", "任务不存在"));
    }

    private String sanitizePathSegment(String value) {
        return value.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("LETTER_VALIDATION", message);
        }
        return value.trim();
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
