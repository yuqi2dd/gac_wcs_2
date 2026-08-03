package com.worldline.wcs.web.outsource.collectionactionimport.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCode;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.jpa.collectioncode.CustCollection;
import com.worldline.wcs.base.jpa.collectioncode.CustCollectionRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.outsource.collectionactionimport.dto.CollectionActionImportResultDto;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外部催收行动导入服务。
 * 解析 Excel、按行动代码名与合同号校验后写入 {@code BD_CUST_COLLECTION}。
 */
@Service
public class CollectionActionImportService {

    private static final Logger log = LoggerFactory.getLogger(CollectionActionImportService.class);

    private static final String TEMPLATE_FILE_NAME = "outsourcingCollectionReport.xls";
    private static final String TEMPLATE_CLASSPATH = "resource/importTemplate/" + TEMPLATE_FILE_NAME;

    private static final String[] BLOCKED_EXTENSIONS = {
            ".exe", ".bat", ".jsp", ".js", ".html", ".class", ".c", ".cpp", ".htm", ".apk", ".sql"
    };

    private static final String PARSE_ROW_ERROR_PREFIX = "第";
    private static final String PARSE_ROW_ERROR_SUFFIX = "条催收行动记录数据有误，请修正后再次上传导入！";
    private static final String FAIL_PREFIX = "以下合同号行动记录导入失败,请先下载模板后填入相应数据！";
    private static final String SUCCESS_MESSAGE = "导入成功！";
    private static final String EXCEPTION_MESSAGE = "导入异常";

    private final CollectionCodeRepository collectionCodeRepository;
    private final ContractSumRepository contractSumRepository;
    private final CustCollectionRepository custCollectionRepository;
    private final EnumLoader enumLoader;

    public CollectionActionImportService(
            CollectionCodeRepository collectionCodeRepository,
            ContractSumRepository contractSumRepository,
            CustCollectionRepository custCollectionRepository,
            EnumLoader enumLoader) {
        this.collectionCodeRepository = collectionCodeRepository;
        this.contractSumRepository = contractSumRepository;
        this.custCollectionRepository = custCollectionRepository;
        this.enumLoader = enumLoader;
    }

    /**
     * 下载外包催收行动导入模板。
     *
     * @return Excel 附件响应；模板缺失或读取失败时抛业务异常
     */
    public ResponseEntity<byte[]> downloadTemplate() {
        ClassPathResource resource = new ClassPathResource(TEMPLATE_CLASSPATH);
        if (!resource.exists()) {
            throw new WcsException("COLLECTION_ACTION_TEMPLATE_MISSING", "催收行动导入模板不存在");
        }
        try (InputStream input = resource.getInputStream()) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                            .filename(TEMPLATE_FILE_NAME)
                            .build()
                            .toString())
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(input.readAllBytes());
        } catch (IOException ex) {
            throw new WcsException("COLLECTION_ACTION_TEMPLATE_FAILED", "催收行动导入模板读取失败");
        }
    }

    /**
     * 导入外部催收行动 Excel。
     * 解析失败返回行级错误文案；逐行落库失败时汇总失败合同号；全部成功返回「导入成功！」。
     *
     * @param file 上传的 xls/xlsx
     * @return 导入结果
     */
    @Transactional
    public CollectionActionImportResultDto importCollection(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new WcsException("COLLECTION_ACTION_FILE_REQUIRED", "请选择文件");
        }
        String originalFilename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        validateFileName(lowerName);

        try {
            ParseResult parseResult = parseFile(file.getInputStream(), lowerName.endsWith(".xlsx"));
            if (!parseResult.success()) {
                return new CollectionActionImportResultDto(false, parseResult.errorMessage());
            }

            List<Map<String, Object>> rows = parseResult.rows();
            if (rows.isEmpty()) {
                return new CollectionActionImportResultDto(true, SUCCESS_MESSAGE);
            }

            Map<String, String> contactPersonMap = toLabelIdMap(enumLoader.loadByName("DefaultContactPerson"));
            Map<String, String> contactTypeMap = toLabelIdMap(enumLoader.loadByName("DefaultContactType"));
            Map<String, CollectionCode> collectionCodeByName = loadCollectionCodeMap();

            StringBuilder failedContracts = new StringBuilder();
            for (Map<String, Object> row : rows) {
                String contractNo = asText(row.get("contractNo"));
                String codeName = asText(row.get("cCode"));
                // 合同号或行动代码为空时无法定位案件/代码，记入失败清单
                if (!StringUtils.hasText(contractNo) || !StringUtils.hasText(codeName)) {
                    appendFailed(failedContracts, contractNo);
                    continue;
                }

                CollectionCode collectionCode = collectionCodeByName.get(codeName);
                Optional<ContractSum> contractOpt = contractSumRepository.findFirstByContractNo(contractNo);
                if (collectionCode == null || contractOpt.isEmpty()) {
                    appendFailed(failedContracts, contractNo);
                    continue;
                }

                Object actDt = row.get("actDt");
                Object opUser = row.get("opUser");
                // 行动日期或催收员缺失时跳过该行，与旧逻辑一致
                if (actDt == null || opUser == null || !StringUtils.hasText(asText(opUser))) {
                    appendFailed(failedContracts, contractNo);
                    continue;
                }

                try {
                    ContractSum contractSum = contractOpt.get();
                    CustCollection entity = new CustCollection();
                    entity.setCollectionId(nextCollectionId());
                    entity.setCollectionCodeId(collectionCode.getCollectionCodeId());
                    entity.setCollectionCodeName(collectionCode.getCollectionCodeName());
                    entity.setCollectionCodeComment(blankToEmpty(collectionCode.getCollectionCodeComment()));
                    entity.setIsfinished("Y");
                    entity.setCreateDatetime(toTimestamp((Date) actDt));
                    entity.setCommitAmount(row.get("amt") == null
                            ? BigDecimal.ZERO
                            : new BigDecimal(row.get("amt").toString()));
                    // 备注取第 11 列（commnet）；第 3 列行动备注仅解析不落库，保持与旧 Handler 一致
                    entity.setCollectionComment(asText(row.get("commnet")));
                    entity.setCaseId(contractSum.getCaseId());
                    entity.setContractNo(contractSum.getContractNo());
                    entity.setCollectionUser(asText(opUser));
                    entity.setCommitDate((Date) row.get("promiseDt"));
                    entity.setNotifyTime(toTimestamp((Date) row.get("dt")));
                    entity.setPositionId("");
                    entity.setContactPerson(resolveEnumId(contactPersonMap, asText(row.get("connectUser"))));
                    entity.setContactType(resolveEnumId(contactTypeMap, asText(row.get("connectType"))));
                    custCollectionRepository.save(entity);
                } catch (Exception ex) {
                    log.warn("催收行动导入行失败, contractNo={}", contractNo, ex);
                    appendFailed(failedContracts, contractNo);
                }
            }

            if (failedContracts.length() > 0) {
                return new CollectionActionImportResultDto(false, FAIL_PREFIX + failedContracts);
            }
            return new CollectionActionImportResultDto(true, SUCCESS_MESSAGE);
        } catch (WcsException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("催收行动导入异常", ex);
            return new CollectionActionImportResultDto(false, EXCEPTION_MESSAGE);
        }
    }

    /**
     * 校验扩展名：仅允许 xls/xlsx，并拦截可执行/脚本类后缀。
     */
    private void validateFileName(String lowerName) {
        if (!lowerName.endsWith(".xls") && !lowerName.endsWith(".xlsx")) {
            throw new WcsException("COLLECTION_ACTION_FILE_FORMAT", "文件格式不符合，请重新下载模板文件！");
        }
        for (String blocked : BLOCKED_EXTENSIONS) {
            if (lowerName.endsWith(blocked)) {
                throw new WcsException("COLLECTION_ACTION_FILE_NOT_ALLOW", "上传文件类型不允许");
            }
        }
    }

    private Map<String, CollectionCode> loadCollectionCodeMap() {
        Map<String, CollectionCode> map = new HashMap<>();
        for (CollectionCode code : collectionCodeRepository.findAll()) {
            if (code != null && StringUtils.hasText(code.getCollectionCodeName())) {
                map.put(code.getCollectionCodeName(), code);
            }
        }
        return map;
    }

    /**
     * 将枚举 label→id，供 Excel 中文联系人/联系方式反查入库码值。
     */
    private Map<String, String> toLabelIdMap(EnumLoader.EnumData enumData) {
        Map<String, String> map = new LinkedHashMap<>();
        if (enumData == null || enumData.getData() == null) {
            return map;
        }
        for (EnumLoader.EnumEntry entry : enumData.getData()) {
            if (entry != null && StringUtils.hasText(entry.value()) && StringUtils.hasText(entry.id())) {
                map.put(entry.value(), entry.id());
            }
        }
        return map;
    }

    private String resolveEnumId(Map<String, String> labelIdMap, String label) {
        if (!StringUtils.hasText(label)) {
            return null;
        }
        return labelIdMap.get(label);
    }

    private String nextCollectionId() {
        String id = custCollectionRepository.nextId();
        if (!StringUtils.hasText(id)) {
            throw new WcsException("COLLECTION_ID_ERROR", "生成催收记录主键失败");
        }
        return id.trim();
    }

    private ParseResult parseFile(InputStream inputStream, boolean xlsx) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Workbook book = xlsx ? new XSSFWorkbook(inputStream) : new HSSFWorkbook(inputStream)) {
            Sheet sheet = book.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < rowCount; i++) {
                try {
                    Row row = sheet.getRow(i);
                    if (row == null || !hasContractNo(row.getCell(0))) {
                        // 合同号空行视为数据结束
                        break;
                    }
                    Map<String, Object> dataMap = new HashMap<>();
                    dataMap.put("contractNo", getString(row.getCell(0), 20));
                    dataMap.put("cCode", getString(row.getCell(1), 15));
                    dataMap.put("ccomment", getString(row.getCell(2), 60));
                    dataMap.put("amt", getBigDecimal(row.getCell(3)));
                    dataMap.put("promiseDt", getDate(row.getCell(4)));
                    dataMap.put("actDt", getDate(row.getCell(5)));
                    dataMap.put("connectUser", getString(row.getCell(6), 20));
                    dataMap.put("connectType", getString(row.getCell(7), 20));
                    dataMap.put("dt", getDate(row.getCell(8)));
                    dataMap.put("opUser", getString(row.getCell(9), 20));
                    dataMap.put("commnet", getString(row.getCell(10), 800));
                    rows.add(dataMap);
                } catch (Exception ex) {
                    log.error("解析催收行动导入第 {} 行失败: {}", i + 1, ex.getMessage(), ex);
                    return ParseResult.fail(PARSE_ROW_ERROR_PREFIX + i + PARSE_ROW_ERROR_SUFFIX);
                }
            }
        }
        return ParseResult.ok(rows);
    }

    private boolean hasContractNo(Cell cell) {
        String value = getString(cell);
        return StringUtils.hasText(value);
    }

    private String getString(Cell cell) {
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            type = cell.getCachedFormulaResultType();
        }
        if (type == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                return date == null ? "" : new SimpleDateFormat("yyyy-MM-dd").format(date);
            }
            double numeric = cell.getNumericCellValue();
            if (numeric == Math.rint(numeric)) {
                return String.valueOf((long) numeric);
            }
            return String.valueOf(numeric);
        }
        if (type == CellType.STRING) {
            return cell.getStringCellValue() == null ? "" : cell.getStringCellValue().trim();
        }
        if (type == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        return "";
    }

    private String getString(Cell cell, int maxLength) {
        String value = getString(cell);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        if (value.length() > maxLength) {
            return value.substring(0, maxLength);
        }
        return value;
    }

    private Date getDate(Cell cell) {
        if (cell == null) {
            return null;
        }
        String value = getString(cell);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(value.trim());
        } catch (ParseException ignored) {
            try {
                if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                }
                return cell.getDateCellValue();
            } catch (RuntimeException ex) {
                return null;
            }
        }
    }

    private BigDecimal getBigDecimal(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            CellType type = cell.getCellType();
            if (type == CellType.FORMULA) {
                type = cell.getCachedFormulaResultType();
            }
            if (type == CellType.NUMERIC) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
            }
            String value = getString(cell);
            if (!StringUtils.hasText(value)) {
                return null;
            }
            return new BigDecimal(value.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private Timestamp toTimestamp(Date date) {
        return date == null ? null : new Timestamp(date.getTime());
    }

    private void appendFailed(StringBuilder failedContracts, String contractNo) {
        failedContracts.append(StringUtils.hasText(contractNo) ? contractNo : "").append(",");
    }

    private static String asText(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value;
    }

    private record ParseResult(boolean success, String errorMessage, List<Map<String, Object>> rows) {
        static ParseResult ok(List<Map<String, Object>> rows) {
            return new ParseResult(true, null, rows);
        }

        static ParseResult fail(String message) {
            return new ParseResult(false, message, List.of());
        }
    }
}
