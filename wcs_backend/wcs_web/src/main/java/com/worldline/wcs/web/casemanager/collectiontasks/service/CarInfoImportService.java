package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.jpa.carinfo.CarInfo;
import com.worldline.wcs.base.jpa.carinfo.CarInfoImportLog;
import com.worldline.wcs.base.jpa.carinfo.CarInfoImportLogRepository;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMain;
import com.worldline.wcs.base.jpa.carinfo.CarInfoMainRepository;
import com.worldline.wcs.base.jpa.carinfo.CarInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CarInfoImportResultDto;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringTokenizer;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 任务处理「导入车辆信息」服务。
 * 复刻旧 {@code CarInfoImportHandler#importCollection} 的 tasklist 入口：解析 Excel、按任务列表校验权限、写车辆信息与导入日志。
 */
@Service
public class CarInfoImportService {

    private static final String TEMPLATE_FILE_NAME = "CarInfoImportTemplate.xls";
    /** 与旧系统 classpath 一致：WCS/config/resource/importTemplate/CarInfoImportTemplate.xls */
    private static final String TEMPLATE_CLASSPATH = "resource/importTemplate/" + TEMPLATE_FILE_NAME;
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    private final CollectionTaskService collectionTaskService;
    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final CarInfoRepository carInfoRepository;
    private final CarInfoImportLogRepository carInfoImportLogRepository;
    private final CarInfoMainRepository carInfoMainRepository;
    private final CaseSumNewRepository caseSumNewRepository;

    public CarInfoImportService(
            CollectionTaskService collectionTaskService,
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            CarInfoRepository carInfoRepository,
            CarInfoImportLogRepository carInfoImportLogRepository,
            CarInfoMainRepository carInfoMainRepository,
            CaseSumNewRepository caseSumNewRepository) {
        this.collectionTaskService = collectionTaskService;
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.carInfoRepository = carInfoRepository;
        this.carInfoImportLogRepository = carInfoImportLogRepository;
        this.carInfoMainRepository = carInfoMainRepository;
        this.caseSumNewRepository = caseSumNewRepository;
    }

    /**
     * 下载旧系统车辆信息导入模板（{@code CarInfoImportTemplate.xls}）。
     */
    public ResponseEntity<byte[]> downloadTemplate() {
        ClassPathResource resource = new ClassPathResource(TEMPLATE_CLASSPATH);
        if (!resource.exists()) {
            throw new WcsException("CAR_INFO_TEMPLATE_FAILED", "车辆信息导入模板不存在");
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
            throw new WcsException("CAR_INFO_TEMPLATE_FAILED", "车辆信息导入模板读取失败");
        }
    }

    /**
     * 导入车辆信息（queryType 固定为 tasklist）。
     *
     * @param file 上传的 xls/xlsx
     * @param taskCategoryId 当前任务队列
     * @param type USER / GROUP（旧 assignMethod）
     * @return 成功或失败明细消息列表
     */
    @Transactional
    public CarInfoImportResultDto importCarInfo(MultipartFile file, String taskCategoryId, String type) {
        if (file == null || file.isEmpty()) {
            throw new WcsException("CAR_INFO_FILE_REQUIRED", "请选择要导入的文件");
        }
        String originalFilename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        if (!lowerName.endsWith(".xls") && !lowerName.endsWith(".xlsx")) {
            throw new WcsException("CAR_INFO_FILE_FORMAT", "文件格式错误，仅支持 .xls / .xlsx");
        }
        if (!StringUtils.hasText(taskCategoryId) || !StringUtils.hasText(type)) {
            throw new WcsException("CAR_INFO_QUEUE_REQUIRED", "请先选择任务队列后再导入");
        }

        ParseResult parseResult = parseFile(file, lowerName.endsWith(".xlsx"));
        List<String> messages = new ArrayList<>();
        if (!parseResult.success()) {
            messages.add("导入失败,以下为详细说明：");
            messages.addAll(parseResult.errors());
            return new CarInfoImportResultDto(false, messages);
        }

        String currentUserId = currentRequestContextService.currentUserId();
        String resolvedType = type.trim().toUpperCase(Locale.ROOT);
        String resolvedCategoryId = taskCategoryId.trim();
        String fileNameForLog = truncate(originalFilename.isEmpty() ? TEMPLATE_FILE_NAME : originalFilename, 60);

        List<Map<String, String>> rows = parseResult.rows();
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            String contractNo = WcsStrings.blankToNull(row.get("contractNo"));
            if (contractNo == null) {
                messages.add("合同号: 为空，无法导入！");
                continue;
            }
            try {
                if (!collectionTaskService.ownsContractInTaskList(resolvedCategoryId, resolvedType, contractNo)) {
                    messages.add("合同号:" + contractNo + "不在您名下的任务，您无权导入！");
                    continue;
                }

                String vehicleNo = stripExcelNumericSuffix(row.get("carLicNo"));
                String vinNbr = stripExcelNumericSuffix(row.get("vinNo"));
                String engineNo = stripExcelNumericSuffix(row.get("engineNo"));
                String caseId = findCaseIdByContractNo(contractNo);
                if (!StringUtils.hasText(caseId)) {
                    messages.add("合同号:" + contractNo + "出现错误，错误内容:案件不存在");
                    continue;
                }

                Date now = new Date();
                CarInfo carInfo = new CarInfo();
                carInfo.setId(WcsIds.newUuidHex());
                carInfo.setCaseId(caseId);
                carInfo.setContractNo(contractNo);
                carInfo.setVehicleNo(vehicleNo == null ? "" : truncate(vehicleNo, 12));
                carInfo.setVinNbr(vinNbr == null ? "" : truncate(vinNbr, 20));
                carInfo.setEngineNo(engineNo == null ? "" : truncate(engineNo, 60));
                carInfo.setCreateTime(now);
                carInfoRepository.save(carInfo);

                CarInfoImportLog importLog = new CarInfoImportLog();
                importLog.setId(WcsIds.newUuidHex());
                importLog.setContractNo(contractNo);
                importLog.setVehicleNo(carInfo.getVehicleNo());
                importLog.setVinNbr(carInfo.getVinNbr());
                importLog.setEngineNo(carInfo.getEngineNo());
                importLog.setImpFilename(fileNameForLog);
                importLog.setImpUser(currentUserId);
                importLog.setCreateTime(now);
                carInfoImportLogRepository.save(importLog);

                // 旧逻辑仅在文件最后一行成功处理时更新主表；此处在「最后一行且本行已入库」时同步。
                if (i == rows.size() - 1) {
                    syncCarInfoMain(carInfo, now);
                }
                syncCaseSum(carInfo);
            } catch (Exception ex) {
                messages.add("合同号:" + contractNo + "出现错误，错误内容:" + ex);
            }
        }

        if (!messages.isEmpty()) {
            messages.add(0, "导入失败,以下为详细说明：");
            return new CarInfoImportResultDto(false, messages);
        }
        return new CarInfoImportResultDto(true, List.of("导入成功！"));
    }

    private void syncCarInfoMain(CarInfo carInfo, Date now) {
        CarInfoMain carInfoMain = carInfoMainRepository.findFirstByCaseId(carInfo.getCaseId()).orElseGet(CarInfoMain::new);
        if (!StringUtils.hasText(carInfoMain.getId())) {
            carInfoMain.setId(WcsIds.newUuidHex());
            carInfoMain.setCaseId(carInfo.getCaseId());
            carInfoMain.setContractNo(carInfo.getContractNo());
            carInfoMain.setCreateTime(now);
        }
        carInfoMain.setVehicleNo(carInfo.getVehicleNo());
        carInfoMain.setVinNbr(carInfo.getVinNbr());
        carInfoMain.setEngineNo(carInfo.getEngineNo());
        carInfoMain.setAssetModelDsc(carInfo.getAssetModelDsc());
        carInfoMainRepository.save(carInfoMain);
    }

    private void syncCaseSum(CarInfo carInfo) {
        CaseSumNew caseSum = caseSumNewRepository.findById(carInfo.getCaseId()).orElse(null);
        if (caseSum == null) {
            return;
        }
        caseSum.setVinNbr(carInfo.getVinNbr());
        caseSum.setVehicleRegNbr(carInfo.getVehicleNo());
        caseSum.setEngineNo(carInfo.getEngineNo());
        caseSumNewRepository.save(caseSum);
    }

    private String findCaseIdByContractNo(String contractNo) {
        try {
            return jdbcTemplate.queryForObject(
                    """
                    select CASE_ID
                      from CM_CASE_SUM
                     where CONTRACT_NO = :contractNo
                       and rownum = 1
                    """,
                    new MapSqlParameterSource().addValue("contractNo", contractNo),
                    String.class);
        } catch (EmptyResultDataAccessException ex) {
            try {
                return jdbcTemplate.queryForObject(
                        """
                        select cc.CASE_ID
                          from CM_CASE_SUM cc
                          join CONTRACT c on c.CONTRACT_ID = cc.CONTRACT_ID
                         where c.EXTERNAL_CONTRACT_NBR = :contractNo
                           and rownum = 1
                        """,
                        new MapSqlParameterSource().addValue("contractNo", contractNo),
                        String.class);
            } catch (EmptyResultDataAccessException ignored) {
                return null;
            }
        }
    }

    private ParseResult parseFile(MultipartFile file, boolean xlsx) {
        List<String> errors = new ArrayList<>();
        List<Map<String, String>> rows = new ArrayList<>();
        boolean success = false;
        try (InputStream inputStream = file.getInputStream();
                Workbook workbook = xlsx ? new XSSFWorkbook(inputStream) : new HSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isBlankCell(row.getCell(0))) {
                    continue;
                }
                try {
                    Map<String, String> data = new HashMap<>();
                    data.put("contractNo", readCell(row.getCell(0), 20));
                    data.put("carLicNo", readCell(row.getCell(1), 60));
                    data.put("vinNo", readCell(row.getCell(2), 60));
                    data.put("engineNo", readCell(row.getCell(3), 60));
                    rows.add(data);
                    success = true;
                } catch (Exception ex) {
                    errors.add("行:" + (i + 1) + " 出错原因：" + ex.getMessage());
                    success = false;
                }
            }
        } catch (IOException ex) {
            errors.add("文件解析失败：" + ex.getMessage());
            return new ParseResult(false, rows, errors);
        }
        // 与旧逻辑一致：任一行解析异常则整文件不入库，只返回错误列表。
        if (!errors.isEmpty()) {
            return new ParseResult(false, rows, errors);
        }
        return new ParseResult(success || rows.isEmpty(), rows, errors);
    }

    private boolean isBlankCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        }
        String value = DATA_FORMATTER.formatCellValue(cell);
        return !StringUtils.hasText(value);
    }

    private String readCell(Cell cell, int maxLength) {
        if (cell == null) {
            return null;
        }
        String value;
        if (cell.getCellType() == CellType.NUMERIC) {
            // 保留旧 POI 数值转字符串习惯，后续车牌等字段再按 '.' 截断。
            double numeric = cell.getNumericCellValue();
            if (numeric == Math.rint(numeric) && Math.abs(numeric) < 1e15) {
                value = BigDecimal.valueOf(numeric).toPlainString();
                if (value.endsWith(".0")) {
                    value = value.substring(0, value.length() - 2);
                }
            } else {
                value = String.valueOf(numeric);
            }
        } else {
            value = DATA_FORMATTER.formatCellValue(cell);
        }
        if (!StringUtils.hasText(value)) {
            return null;
        }
        value = value.trim();
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }

    /**
     * 旧系统用 StringTokenizer 按 '.' 截取，规避 Excel 数字单元格带小数点。
     */
    private String stripExcelNumericSuffix(String raw) {
        if (!StringUtils.hasText(raw)) {
            return "";
        }
        StringTokenizer tokenizer = new StringTokenizer(raw, ".");
        return tokenizer.hasMoreTokens() ? tokenizer.nextToken() : "";
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private record ParseResult(boolean success, List<Map<String, String>> rows, List<String> errors) {
    }
}
