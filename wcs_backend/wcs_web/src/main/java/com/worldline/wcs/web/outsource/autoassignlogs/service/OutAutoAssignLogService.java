package com.worldline.wcs.web.outsource.autoassignlogs.service;

import com.worldline.wcs.base.jpa.outautoassign.ExportDownloadLog;
import com.worldline.wcs.base.jpa.outautoassign.ExportDownloadLogRepository;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignLog;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignLogRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.base.security.UserPrincipal;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContext;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogDefaultsDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogFilterDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogRowDto;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 外包自动派案记录查询与导出服务。
 * 负责默认派案日期回落、分页查询、Excel 导出及导出操作日志落库。
 */
@Service
public class OutAutoAssignLogService {

    private static final Logger log = LoggerFactory.getLogger(OutAutoAssignLogService.class);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String EXPORT_FUNCTION_NAME = "自动派案记录导出";
    private static final String EXPORT_FUNCTION_CODE = "AUTO_ASSIGN_LOG_EXPORT";

    /** 导出版外包类型展示（与旧 Export 映射一致；列表页另有展示文案）。 */
    private static final Map<String, String> PLAC_TYPE_EXPORT_LABELS = Map.of(
            "O", "外包收逾期款",
            "A", "外包收全款",
            "C", "外包收车");

    private static final Map<String, String> SUCCESS_LABELS = Map.of(
            "1", "成功",
            "0", "失败");

    private final OutAutoAssignLogRepository logRepository;
    private final ExportDownloadLogRepository exportDownloadLogRepository;
    private final SystemBusinessDateService businessDateService;

    public OutAutoAssignLogService(
            OutAutoAssignLogRepository logRepository,
            ExportDownloadLogRepository exportDownloadLogRepository,
            SystemBusinessDateService businessDateService) {
        this.logRepository = logRepository;
        this.exportDownloadLogRepository = exportDownloadLogRepository;
        this.businessDateService = businessDateService;
    }

    /**
     * 返回页面初始化默认派案日期区间。
     * 结束日为业务日期，开始日为业务日期往前一个月。
     */
    @Transactional(readOnly = true)
    public OutAutoAssignLogDefaultsDto defaults() {
        ResolvedDates dates = resolveDates(null, null);
        return new OutAutoAssignLogDefaultsDto(dates.startText(), dates.endText());
    }

    /**
     * 分页查询派案记录。
     *
     * @param request 分页参数与过滤条件；日期为空时回落默认区间
     * @return 分页列表；开始日期大于结束日期时抛业务异常
     */
    @Transactional(readOnly = true)
    public PageInfo<OutAutoAssignLogRowDto> query(SearchCommonVO<OutAutoAssignLogFilterDto> request) {
        int pageIndex = Math.max(1, request == null ? 1 : request.getPageIndex());
        int pageSize = request == null || request.getPageSize() < 1 ? 10 : request.getPageSize();
        OutAutoAssignLogFilterDto filters = request == null ? null : request.getFilters();
        ResolvedFilter resolved = resolveFilter(filters);

        Page<OutAutoAssignLog> page = logRepository.findAll(
                buildSpec(resolved),
                PageRequest.of(
                        pageIndex - 1,
                        pageSize,
                        Sort.by(Sort.Order.desc("assignDate"), Sort.Order.desc("id"))));

        List<OutAutoAssignLogRowDto> list = page.getContent().stream().map(this::toRow).toList();
        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), list);
    }

    /**
     * 按当前条件导出派案记录 Excel（含命中层级、命中描述）。
     * 导出成功后尽力写入导出操作日志，日志失败不影响下载。
     *
     * @param filters 与查询相同的过滤条件
     * @return .xls 字节内容
     */
    @Transactional
    public byte[] export(OutAutoAssignLogFilterDto filters) {
        ResolvedFilter resolved = resolveFilter(filters);
        List<OutAutoAssignLog> rows = logRepository.findAll(
                buildSpec(resolved),
                Sort.by(Sort.Order.desc("assignDate"), Sort.Order.desc("id")));

        // 导出审计失败不影响主流程下载
        try {
            writeExportDownloadLog();
        } catch (Exception ex) {
            log.warn("记录导出操作日志失败", ex);
        }

        return buildExcel(rows);
    }

    /**
     * 规范化查询条件：补齐默认日期，并校验起止顺序。
     */
    private ResolvedFilter resolveFilter(OutAutoAssignLogFilterDto filters) {
        String assignDateStart = filters == null ? null : filters.assignDateStart();
        String assignDateEnd = filters == null ? null : filters.assignDateEnd();
        String isSuccess = trimToNull(filters == null ? null : filters.isSuccess());
        String positionId = trimToNull(filters == null ? null : filters.positionId());

        ResolvedDates dates = resolveDates(assignDateStart, assignDateEnd);
        if (dates.start().isAfter(dates.end())) {
            throw new WcsException("OUT_AUTO_ASSIGN_LOG_DATE_RANGE_INVALID", "派案开始日期不能大于结束日期");
        }
        if (isSuccess != null && !SUCCESS_LABELS.containsKey(isSuccess)) {
            throw new WcsException("OUT_AUTO_ASSIGN_LOG_SUCCESS_INVALID", "是否成功取值无效");
        }
        return new ResolvedFilter(dates, isSuccess, positionId);
    }

    /**
     * 将空日期回落为业务日期默认区间。
     */
    private ResolvedDates resolveDates(String assignDateStart, String assignDateEnd) {
        LocalDate businessDate = businessDateService.businessDate();
        LocalDate end = parseDateOrDefault(assignDateEnd, businessDate);
        LocalDate start = parseDateOrDefault(assignDateStart, businessDate.minusMonths(1));
        return new ResolvedDates(start, end, DATE_FMT.format(start), DATE_FMT.format(end));
    }

    private LocalDate parseDateOrDefault(String value, LocalDate defaultValue) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(trimmed, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new WcsException("OUT_AUTO_ASSIGN_LOG_DATE_INVALID", "派案日期格式必须为 yyyy-MM-dd");
        }
    }

    /**
     * 组装派案日期闭开区间、是否成功、岗位等动态条件。
     * 结束日使用次日 0 点开区间，避免时间部分被截断。
     */
    private Specification<OutAutoAssignLog> buildSpec(ResolvedFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            ZoneId zoneId = businessDateService.zoneId();
            Date startInclusive = toDate(filter.dates().start().atStartOfDay(), zoneId);
            Date endExclusive = toDate(filter.dates().end().plusDays(1).atStartOfDay(), zoneId);
            predicates.add(cb.greaterThanOrEqualTo(root.get("assignDate"), startInclusive));
            predicates.add(cb.lessThan(root.get("assignDate"), endExclusive));
            if (filter.isSuccess() != null) {
                predicates.add(cb.equal(root.get("isSuccess"), filter.isSuccess()));
            }
            if (filter.positionId() != null) {
                predicates.add(cb.equal(root.get("positionId"), filter.positionId()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private OutAutoAssignLogRowDto toRow(OutAutoAssignLog entity) {
        return new OutAutoAssignLogRowDto(
                entity.getId(),
                formatDateTime(entity.getAssignDate()),
                entity.getContractNo(),
                entity.getOverdueDD(),
                entity.getProposalNbr(),
                entity.getStateNme(),
                entity.getPlacType(),
                entity.getPlacAmount(),
                entity.getPositionId(),
                entity.getAgentName(),
                entity.getHand(),
                entity.getHitLevel(),
                entity.getRemark(),
                entity.getIsSuccess(),
                entity.getFailReason(),
                formatDate(entity.getDueDate()),
                entity.getAssignPerson());
    }

    /**
     * 生成与旧系统一致的派案记录工作表。
     */
    private byte[] buildExcel(List<OutAutoAssignLog> rows) {
        String[] headers = {
            "委案日期", "合同号", "逾期天数", "BR号", "省份",
            "外包类型", "外包金额", "岗位ID", "OCA公司名称", "手别", "命中层级", "命中描述",
            "是否成功", "失败原因", "退案日期", "派案人"
        };
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            HSSFSheet sheet = workbook.createSheet("派案记录");
            HSSFRow headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            int rowIndex = 1;
            for (OutAutoAssignLog entity : rows) {
                HSSFRow excelRow = sheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(nullToEmpty(formatDateTime(entity.getAssignDate())));
                excelRow.createCell(1).setCellValue(nullToEmpty(entity.getContractNo()));
                excelRow.createCell(2).setCellValue(entity.getOverdueDD() == null ? "" : String.valueOf(entity.getOverdueDD()));
                excelRow.createCell(3).setCellValue(nullToEmpty(entity.getProposalNbr()));
                excelRow.createCell(4).setCellValue(nullToEmpty(entity.getStateNme()));
                excelRow.createCell(5).setCellValue(mapLabel(PLAC_TYPE_EXPORT_LABELS, entity.getPlacType()));
                excelRow.createCell(6).setCellValue(formatAmount(entity.getPlacAmount()));
                excelRow.createCell(7).setCellValue(nullToEmpty(entity.getPositionId()));
                excelRow.createCell(8).setCellValue(nullToEmpty(entity.getAgentName()));
                excelRow.createCell(9).setCellValue(nullToEmpty(entity.getHand()));
                excelRow.createCell(10).setCellValue(entity.getHitLevel() == null ? "" : String.valueOf(entity.getHitLevel()));
                excelRow.createCell(11).setCellValue(nullToEmpty(entity.getRemark()));
                excelRow.createCell(12).setCellValue(mapLabel(SUCCESS_LABELS, entity.getIsSuccess()));
                excelRow.createCell(13).setCellValue(nullToEmpty(entity.getFailReason()));
                excelRow.createCell(14).setCellValue(nullToEmpty(formatDate(entity.getDueDate())));
                excelRow.createCell(15).setCellValue(nullToEmpty(entity.getAssignPerson()));
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new WcsException("OUT_AUTO_ASSIGN_LOG_EXPORT_FAILED", "导出派案记录失败", ex);
        }
    }

    /**
     * 写入导出/下载审计日志；缺少用户信息时用 SYSTEM 兜底。
     */
    private void writeExportDownloadLog() {
        Optional<UserPrincipal> principal = UserContext.currentUser();
        String operatorId = principal.map(UserPrincipal::userId).filter(StringUtils::hasText).orElse("SYSTEM");
        String operatorName = principal.map(UserPrincipal::username).filter(StringUtils::hasText).orElse(operatorId);
        String positionId = CurrentRequestContext.positionId().orElse("UNKNOWN");

        Date now = Date.from(businessDateService.currentInstant());
        ExportDownloadLog exportLog = new ExportDownloadLog();
        exportLog.setId(exportDownloadLogRepository.nextId());
        exportLog.setFunctionName(EXPORT_FUNCTION_NAME);
        exportLog.setFunctionCode(EXPORT_FUNCTION_CODE);
        exportLog.setOperatorId(operatorId);
        exportLog.setOperatorName(operatorName);
        exportLog.setPositionId(positionId);
        exportLog.setOperationTime(now);
        exportLog.setCreateTime(now);

        HttpServletRequest request = currentHttpRequest();
        if (request != null) {
            exportLog.setIpAddress(resolveClientIp(request));
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null && userAgent.length() > 500) {
                userAgent = userAgent.substring(0, 500);
            }
            exportLog.setUserAgent(userAgent);
        }
        exportDownloadLogRepository.save(exportLog);
    }

    private HttpServletRequest currentHttpRequest() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return null;
        }
        return attrs.getRequest();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String[] headerNames = {
            "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"
        };
        for (String header : headerNames) {
            String value = request.getHeader(header);
            if (StringUtils.hasText(value) && !"unknown".equalsIgnoreCase(value)) {
                return value.contains(",") ? value.split(",")[0].trim() : value.trim();
            }
        }
        return request.getRemoteAddr();
    }

    private Date toDate(LocalDateTime dateTime, ZoneId zoneId) {
        return Date.from(dateTime.atZone(zoneId).toInstant());
    }

    private String formatDateTime(Date value) {
        if (value == null) {
            return null;
        }
        LocalDateTime dateTime = LocalDateTime.ofInstant(value.toInstant(), businessDateService.zoneId());
        return DATE_TIME_FMT.format(dateTime);
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        LocalDate date = value.toInstant().atZone(businessDateService.zoneId()).toLocalDate();
        return DATE_FMT.format(date);
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        DecimalFormat format = new DecimalFormat("#,##0.00");
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(amount);
    }

    private String mapLabel(Map<String, String> labels, String code) {
        if (!StringUtils.hasText(code)) {
            return "";
        }
        return labels.getOrDefault(code, code);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private record ResolvedDates(LocalDate start, LocalDate end, String startText, String endText) {
    }

    private record ResolvedFilter(ResolvedDates dates, String isSuccess, String positionId) {
    }
}
