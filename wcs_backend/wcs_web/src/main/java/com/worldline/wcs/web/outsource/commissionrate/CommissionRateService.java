package com.worldline.wcs.web.outsource.commissionrate;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.CommissionRate;
import com.worldline.wcs.base.jpa.agentcommission.CommissionRateRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.web.support.HttpContentDispositions;
import jakarta.persistence.criteria.Predicate;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 佣金计算基数设定业务服务。
 * <p>
 * 负责列表筛选、单条 CRUD，以及 Excel 全量导出/导入（导入前归档到历史表并清空现表）。
 */
@Service
public class CommissionRateService {

    private static final String EXPORT_FILE_NAME = "CommissionRate.xls";
    private static final String SHEET_NAME = "服务费计算基数";
    private static final int MAX_IMPORT_ERRORS = 10;
    private static final DateTimeFormatter BIZ_ID_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private static final String[] HEADER_LABELS = {
            "外包公司名称",
            "外包公司代码",
            "外包类型",
            "外包类型编码",
            "委托当天的逾期天数(大于)",
            "委托当天的逾期天数(小于)",
            "收回款项/控制车辆的天数(大于)",
            "收回款项/控制车辆的天数(小于)",
            "外包费率"
    };

    private final CommissionRateRepository commissionRateRepository;
    private final EnumLoader enumLoader;
    private final SystemBusinessDateService businessDateService;
    private final JdbcTemplate jdbcTemplate;
    private final DataFormatter dataFormatter = new DataFormatter();

    public CommissionRateService(
            CommissionRateRepository commissionRateRepository,
            EnumLoader enumLoader,
            SystemBusinessDateService businessDateService,
            JdbcTemplate jdbcTemplate) {
        this.commissionRateRepository = commissionRateRepository;
        this.enumLoader = enumLoader;
        this.businessDateService = businessDateService;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 按外包公司、外包类型分页查询佣金基数配置。
     *
     * @param agentId 外包公司代码，可空
     * @param placType 外包类型编码（A/C/O），可空
     * @param page 页码，从 1 开始
     * @param size 每页条数
     */
    @Transactional(readOnly = true)
    public CommissionRateQueryResponse query(String agentId, String placType, Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Map<String, String> agentMap = enumLoader.loadByName("agentList").getDataMap();
        Map<String, String> placTypeMap = placTypeMap();

        Specification<CommissionRate> spec = buildSpec(agentId, placType);
        Page<CommissionRate> result = commissionRateRepository.findAll(
                spec,
                PageRequest.of(
                        pageNo - 1,
                        pageSize,
                        Sort.by(
                                Sort.Order.asc("placType"),
                                Sort.Order.asc("overdueMin"),
                                Sort.Order.asc("repossMin"))));

        List<CommissionRateDto> items = result.getContent().stream()
                .map(item -> toDto(item, agentMap, placTypeMap))
                .toList();
        return new CommissionRateQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    /**
     * 按主键查询单条配置，供编辑回填。
     */
    @Transactional(readOnly = true)
    public CommissionRateViewResponse view(String id) {
        CommissionRate rate = requireById(id);
        return new CommissionRateViewResponse(toDto(rate, enumLoader.loadByName("agentList").getDataMap(), placTypeMap()));
    }

    /**
     * 返回新增/编辑所需下拉：全部外包公司与外包类型。
     */
    @Transactional(readOnly = true)
    public CommissionRatePreAddResponse preAdd() {
        List<CommissionRateOption> agents = enumLoader.loadByName("agentList").getData().stream()
                .map(item -> new CommissionRateOption(item.id(), item.value()))
                .toList();
        List<CommissionRateOption> placTypes = enumLoader.loadByName("outTypeList").getData().stream()
                .map(item -> new CommissionRateOption(item.id(), item.value()))
                .toList();
        return new CommissionRatePreAddResponse(agents, placTypes);
    }

    /**
     * 新增一条佣金基数配置。
     */
    @Transactional
    public void add(CommissionRateSaveRequest request) {
        CommissionRate rate = new CommissionRate();
        rate.setId(WcsIds.newUuidHex());
        fillEntity(rate, request, true);
        commissionRateRepository.save(rate);
    }

    /**
     * 更新已有佣金基数配置。
     */
    @Transactional
    public void update(CommissionRateSaveRequest request) {
        if (request == null || !StringUtils.hasText(request.id())) {
            throw new WcsException("COMMISSION_RATE_INVALID_REQUEST", "更新时主键不能为空");
        }
        CommissionRate rate = requireById(request.id());
        fillEntity(rate, request, false);
        commissionRateRepository.save(rate);
    }

    /**
     * 按主键删除配置。
     */
    @Transactional
    public void delete(CommissionRateDeleteRequest request) {
        if (request == null || !StringUtils.hasText(request.id())) {
            throw new WcsException("COMMISSION_RATE_INVALID_REQUEST", "删除时主键不能为空");
        }
        String id = request.id().trim();
        if (!commissionRateRepository.existsById(id)) {
            throw new WcsException("COMMISSION_RATE_NOT_FOUND", "佣金计算基数配置不存在：" + id);
        }
        commissionRateRepository.deleteById(id);
    }

    /**
     * 导出当前全部配置为 Excel（兼作导入模板；无数据时仍输出表头）。
     */
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> downloadTemplate() {
        Map<String, String> agentMap = enumLoader.loadByName("agentList").getDataMap();
        Map<String, String> placTypeMap = placTypeMap();
        List<CommissionRate> all = commissionRateRepository.findAll(
                Sort.by(
                        Sort.Order.asc("placType"),
                        Sort.Order.asc("overdueMin"),
                        Sort.Order.asc("repossMin")));

        try (HSSFWorkbook workbook = new HSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(SHEET_NAME);
            writeHeader(sheet);
            int rowIndex = 1;
            for (CommissionRate rate : all) {
                if (!StringUtils.hasText(rate.getAgentId()) || !StringUtils.hasText(rate.getPlacType())) {
                    continue;
                }
                Row row = sheet.createRow(rowIndex++);
                writeDataRow(row, rate, agentMap, placTypeMap);
            }
            workbook.write(output);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, HttpContentDispositions.attachment(EXPORT_FILE_NAME))
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(output.toByteArray());
        } catch (IOException ex) {
            throw new WcsException("COMMISSION_RATE_EXPORT_FAILED", "导出佣金计算基数失败");
        }
    }

    /**
     * 解析上传 Excel 并全量替换现表数据。
     * <p>
     * 成功路径：先将现表归档到 {@code PM_COMMISSION_RATE_HIS}，再清空现表并批量写入导入行。
     * 任一校验失败则不改库，并返回最多 10 条错误消息。
     */
    @Transactional
    public CommissionRateImportResult importTemp(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new WcsException("COMMISSION_RATE_FILE_REQUIRED", "请选择要导入的文件");
        }
        String originalFilename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        if (!lowerName.endsWith(".xls") && !lowerName.endsWith(".xlsx")) {
            throw new WcsException("COMMISSION_RATE_FILE_FORMAT", "文件格式不符合，请重新下载模板文件！");
        }

        List<String> errors = new ArrayList<>();
        List<CommissionRate> parsed = parseFile(file, errors);
        if (!errors.isEmpty()) {
            return new CommissionRateImportResult(false, errors);
        }
        if (parsed.isEmpty()) {
            return new CommissionRateImportResult(false, List.of("data not exists , please try again!"));
        }

        batchReplace(parsed);
        return new CommissionRateImportResult(true, List.of("操作成功！"));
    }

    private Specification<CommissionRate> buildSpec(String agentId, String placType) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(agentId)) {
                predicates.add(cb.equal(root.get("agentId"), agentId.trim()));
            }
            if (StringUtils.hasText(placType)) {
                predicates.add(cb.equal(root.get("placType"), placType.trim()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private void fillEntity(CommissionRate rate, CommissionRateSaveRequest request, boolean creating) {
        if (request == null) {
            throw new WcsException("COMMISSION_RATE_INVALID_REQUEST", "请求不能为空");
        }
        String agentId = requireText(request.agentId(), "外包公司不能为空");
        String placType = requireText(request.placType(), "外包类型不能为空");
        if (!placTypeMap().containsKey(placType)) {
            throw new WcsException("COMMISSION_RATE_INVALID_PLAC_TYPE", "外包类型无效：" + placType);
        }
        int overdueMin = requireDay(request.overdueMin(), "委托当天的逾期天数最小值");
        int overdueMax = requireDay(request.overdueMax(), "委托当天的逾期天数最大值");
        int repossMin = requireDay(request.repossMin(), "收回款项/控制车辆的天数最小值");
        int repossMax = requireDay(request.repossMax(), "收回款项/控制车辆的天数最大值");
        if (!compareDay(overdueMin, overdueMax)) {
            throw new WcsException("COMMISSION_RATE_INVALID_OVERDUE", "逾期天数范围无效：最小值/最大值不能小于 0，且最大值不能小于最小值");
        }
        if (!compareDay(repossMin, repossMax)) {
            throw new WcsException("COMMISSION_RATE_INVALID_REPOSS", "收回天数范围无效：最小值/最大值不能小于 0，且最大值不能小于最小值");
        }
        double commissionRate = requireRate(request.commissionRate());

        rate.setAgentId(agentId);
        rate.setPlacType(placType);
        rate.setOverdueMin(overdueMin);
        rate.setOverdueMax(overdueMax);
        rate.setRepossMin(repossMin);
        rate.setRepossMax(repossMax);
        rate.setCommissionRate(commissionRate);
        Date now = new Date();
        if (creating) {
            rate.setInsertDt(now);
        } else {
            rate.setUpdateDt(now);
        }
    }

    /**
     * 导入成功后的全量替换：归档历史 → 清空现表 → 批量写入。
     * 使用 JDBC 做 insert-select 归档，因历史表无独立业务实体且列集合与主表不完全一致。
     */
    private void batchReplace(List<CommissionRate> rows) {
        LocalDateTime bizDateTime = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        String bizId = BIZ_ID_FORMAT.format(bizDateTime);
        jdbcTemplate.update(
                """
                        insert into PM_COMMISSION_RATE_HIS
                        (ID, PLAC_TYPE, COMMISSION_RATE, OVERDUE_MIN, OVERDUE_MAX, REPOSS_MIN, REPOSS_MAX, INSERT_DT, UPDATE_DT, biz_id)
                        select ID, PLAC_TYPE, COMMISSION_RATE, OVERDUE_MIN, OVERDUE_MAX, REPOSS_MIN, REPOSS_MAX, INSERT_DT, UPDATE_DT, ?
                        from PM_COMMISSION_RATE
                        """,
                bizId);
        commissionRateRepository.deleteAllInBatch();
        commissionRateRepository.saveAll(rows);
    }

    private List<CommissionRate> parseFile(MultipartFile file, List<String> errors) {
        Map<String, String> agentMap = enumLoader.loadByName("agentList").getDataMap();
        Map<String, String> placTypeMap = placTypeMap();
        List<CommissionRate> rows = new ArrayList<>();
        Date insertDt = new Date();

        try (InputStream input = file.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                errors.add("Excel 中无有效工作表");
                return rows;
            }
            int rowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < rowCount; i++) {
                if (errors.size() >= MAX_IMPORT_ERRORS) {
                    break;
                }
                Row row = sheet.getRow(i);
                if (row == null || isBlankRow(row)) {
                    continue;
                }
                try {
                    String agentName = cellString(row.getCell(0));
                    String agentId = cellString(row.getCell(1));
                    // 名称与代码必须与系统外包公司字典一致，防止只改名称未改代码导致错绑
                    if (!StringUtils.hasText(agentId) || !agentName.equals(agentMap.get(agentId))) {
                        errors.add("第" + i + "条记录数据外包公司代码和外包公司名称不一致，请修正后重试！");
                        continue;
                    }

                    String placName = cellString(row.getCell(2));
                    String placType = cellString(row.getCell(3));
                    if (!StringUtils.hasText(placType) || !placName.equals(placTypeMap.get(placType))) {
                        errors.add("第" + i + "条记录数据外包类型和外包类型不一致，请修正后重试！");
                        continue;
                    }

                    double overdueMin = cellNumeric(row.getCell(4));
                    double overdueMax = cellNumeric(row.getCell(5));
                    if (!compareDay((int) overdueMin, (int) overdueMax)) {
                        errors.add("第" + i + "条记录数据逾期天数最小或者最大值小于0或者最大天数小于最小天数，请修正后重试！");
                        continue;
                    }

                    double repossMin = cellNumeric(row.getCell(6));
                    double repossMax = cellNumeric(row.getCell(7));
                    // 收回天数范围独立校验（旧代码误用逾期字段，这里按业务语义纠正）
                    if (!compareDay((int) repossMin, (int) repossMax)) {
                        errors.add("第" + i + "条记录数据收回款项车辆天数最小值或者最大值小于0或者最大天数小于最小天数，请修正后重试！");
                        continue;
                    }

                    double rate = cellNumeric(row.getCell(8));
                    if (rate < 0.0 || rate > 100.0) {
                        errors.add("第" + i + "条记录数据佣金比率小于0或者大于100，请修正后重试！");
                        continue;
                    }

                    CommissionRate entity = new CommissionRate();
                    entity.setId(WcsIds.newUuidHex());
                    entity.setAgentId(agentId);
                    entity.setPlacType(placType);
                    entity.setOverdueMin((int) overdueMin);
                    entity.setOverdueMax((int) overdueMax);
                    entity.setRepossMin((int) repossMin);
                    entity.setRepossMax((int) repossMax);
                    entity.setCommissionRate(rate);
                    entity.setInsertDt(insertDt);
                    rows.add(entity);
                } catch (Exception ex) {
                    errors.add("第" + i + "条记录数据有误：" + ex.getMessage() + "，请修正后重试！");
                }
            }
        } catch (Exception ex) {
            throw new WcsException("COMMISSION_RATE_IMPORT_PARSE_FAILED", "解析导入文件失败：" + ex.getMessage());
        }
        return rows;
    }

    private void writeHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < HEADER_LABELS.length; i++) {
            header.createCell(i).setCellValue(HEADER_LABELS[i]);
        }
    }

    private void writeDataRow(
            Row row, CommissionRate rate, Map<String, String> agentMap, Map<String, String> placTypeMap) {
        row.createCell(0).setCellValue(defaultText(agentMap.get(rate.getAgentId()), rate.getAgentId()));
        row.createCell(1).setCellValue(rate.getAgentId());
        row.createCell(2).setCellValue(defaultText(placTypeMap.get(rate.getPlacType()), rate.getPlacType()));
        row.createCell(3).setCellValue(rate.getPlacType());
        row.createCell(4).setCellValue(stringOrEmpty(rate.getOverdueMin()));
        row.createCell(5).setCellValue(stringOrEmpty(rate.getOverdueMax()));
        row.createCell(6).setCellValue(stringOrEmpty(rate.getRepossMin()));
        row.createCell(7).setCellValue(stringOrEmpty(rate.getRepossMax()));
        row.createCell(8).setCellValue(stringOrEmpty(rate.getCommissionRate()));
    }

    private CommissionRateDto toDto(
            CommissionRate rate, Map<String, String> agentMap, Map<String, String> placTypeMap) {
        String agentId = rate.getAgentId();
        String placType = rate.getPlacType();
        return new CommissionRateDto(
                rate.getId(),
                agentId,
                defaultText(agentMap.get(agentId), agentId),
                placType,
                defaultText(placTypeMap.get(placType), placType),
                rate.getOverdueMin(),
                rate.getOverdueMax(),
                rate.getRepossMin(),
                rate.getRepossMax(),
                rate.getCommissionRate());
    }

    private Map<String, String> placTypeMap() {
        return enumLoader.loadByName("outTypeList").getDataMap();
    }

    private CommissionRate requireById(String id) {
        if (!StringUtils.hasText(id)) {
            throw new WcsException("COMMISSION_RATE_INVALID_REQUEST", "主键不能为空");
        }
        return commissionRateRepository
                .findById(id.trim())
                .orElseThrow(() -> new WcsException("COMMISSION_RATE_NOT_FOUND", "佣金计算基数配置不存在：" + id.trim()));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("COMMISSION_RATE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private int requireDay(Integer value, String fieldName) {
        if (value == null) {
            throw new WcsException("COMMISSION_RATE_INVALID_DAY", fieldName + "必须为数字");
        }
        return value;
    }

    private double requireRate(Double value) {
        if (value == null) {
            throw new WcsException("COMMISSION_RATE_INVALID_RATE", "外包费率必须为数字");
        }
        if (value < 0) {
            throw new WcsException("COMMISSION_RATE_INVALID_RATE", "外包费率必须大于等于 0");
        }
        return value;
    }

    private boolean compareDay(int min, int max) {
        return min >= 0 && max >= 0 && max >= min;
    }

    private boolean isBlankRow(Row row) {
        for (int i = 0; i <= 8; i++) {
            if (StringUtils.hasText(cellString(row.getCell(i)))) {
                return false;
            }
        }
        return true;
    }

    private String cellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        return dataFormatter.formatCellValue(cell).trim();
    }

    private double cellNumeric(Cell cell) {
        if (cell == null) {
            return 0.0;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        String text = cellString(cell);
        if (!StringUtils.hasText(text)) {
            return 0.0;
        }
        return Double.parseDouble(text);
    }

    private String stringOrEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
