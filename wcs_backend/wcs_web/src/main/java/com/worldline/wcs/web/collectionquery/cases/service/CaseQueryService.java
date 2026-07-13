package com.worldline.wcs.web.collectionquery.cases.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryOption;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRow;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreResponse;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 催收案件查询页面的后端服务，集中承接旧 QueryDefinition 的动态条件、分页和批量操作。
 */
@Service
public class CaseQueryService {

    private static final int EXPORT_LIMIT = 10_000;

    private static final Map<String, String> ORDER_FIELD_MAP = Map.ofEntries(
            Map.entry("contractNo", "cc.CONTRACT_NO"),
            Map.entry("businessPartnerName", "cc.BUSINESS_PARTNER_NME"),
            Map.entry("overdueDD", "cc.OVERDUE_DD"),
            Map.entry("totalOdAmt", "cc.TOTAL_OD_AMT"),
            Map.entry("cityNme", "cc.CITY_NME"));

    private static final List<String> EXPORT_HEADERS = List.of(
            "借款人", "合同号", "JL标识", "逾期天数", "逾期金额", "城市", "最近催收代码",
            "承诺兑现", "合同状态", "展期状态", "外包标识", "ABS标识", "核销标识", "归档恢复状态");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CaseQueryService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 按页面提交的白名单条件查询催收案件分页。
     */
    @Transactional(readOnly = true)
    public CaseQueryResponse query(CaseQueryRequest request) {
        CaseQueryRequest payload = request == null ? new CaseQueryRequest() : request;
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : payload.getSize();
        QueryParts parts = buildQueryParts(payload);
        long total = queryCount(parts.baseSql(), parts.params());
        List<CaseQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size);
        return new CaseQueryResponse(rows, total, page, size);
    }

    /**
     * 返回页面下拉项。固定枚举先落为稳定选项，动态枚举后续按菜单迁移日志逐步扩展。
     */
    @Transactional(readOnly = true)
    public CaseQueryOptionsResponse options() {
        Map<String, List<CaseQueryOption>> options = new LinkedHashMap<>();
        options.put("yesOrNo", List.of(new CaseQueryOption("Y", "是"), new CaseQueryOption("N", "否")));
        options.put("tfStatusList", List.of(new CaseQueryOption("Y", "是"), new CaseQueryOption("N", "否")));
        options.put("ptpResult", List.of(
                new CaseQueryOption("KEEP", "承诺兑现"),
                new CaseQueryOption("BREAK", "承诺未兑现")));
        options.put("collType", List.of(
                new CaseQueryOption("M", "手工"),
                new CaseQueryOption("A", "自动")));
        options.put("orderFields", ORDER_FIELD_MAP.keySet().stream()
                .map(value -> new CaseQueryOption(value, value))
                .toList());
        return new CaseQueryOptionsResponse(options);
    }

    /**
     * 使用当前查询条件导出 CSV，导出行数按旧系统上限控制。
     */
    @Transactional(readOnly = true)
    public byte[] export(CaseQueryRequest request) {
        CaseQueryRequest payload = request == null ? new CaseQueryRequest() : request;
        QueryParts parts = buildQueryParts(payload);
        List<CaseQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), 1, EXPORT_LIMIT);
        StringBuilder csv = new StringBuilder();
        appendCsvLine(csv, EXPORT_HEADERS);
        for (CaseQueryRow row : rows) {
            appendCsvLine(csv, List.of(
                    value(row.businessPartnerName()),
                    value(row.contractNo()),
                    value(row.jlFlag()),
                    value(row.overdueDD()),
                    value(row.totalOdAmt()),
                    value(row.cityNme()),
                    value(row.lastCollectionCode()),
                    value(row.ptpResult()),
                    value(row.requestStatusDsc()),
                    value(row.balloonRestructureStatus()),
                    value(row.outsourceFlag()),
                    value(row.absFlag()),
                    value(row.writeOffFlag()),
                    value(row.lastArchiveRestoreFlag())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 记录归档案件恢复请求，供归档恢复批处理或后续恢复能力消费。
     */
    @Transactional
    public CaseRestoreResponse restore(CaseRestoreRequest request) {
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String contractNo = blankToNull(request.contractNo());
        String contractId = blankToNull(request.contractId());
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("caseId", caseId);
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select CONTRACT_NO as contractNo,
                           CONTRACT_ID as contractId,
                           LAST_ARCHIVE_RESTORE_FLAG as lastArchiveRestoreFlag
                      from SM_ARCHIVE_CASE_STATUS
                     where CASE_ID = :caseId
                    """, params);
            if (!"ARCHIVE".equalsIgnoreCase(asString(row.get("LASTARCHIVERESTOREFLAG")))) {
                throw new WcsException("CASE_QUERY_RESTORE_NOT_ARCHIVED", "案件不是归档状态，不能发起恢复");
            }
            contractNo = firstNonBlank(contractNo, asString(row.get("CONTRACTNO")));
            contractId = firstNonBlank(contractId, asString(row.get("CONTRACTID")));
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("CASE_QUERY_RESTORE_NOT_FOUND", "未找到案件归档状态");
        }

        MapSqlParameterSource updateParams = new MapSqlParameterSource()
                .addValue("caseId", caseId)
                .addValue("contractNo", contractNo)
                .addValue("contractId", contractId)
                .addValue("now", Timestamp.valueOf(LocalDateTime.now()));
        jdbcTemplate.update("""
                update SM_ARCHIVE_CASE_STATUS
                   set LAST_ARCHIVE_RESTORE_FLAG = 'RESTORE',
                       RESTORE_STATUS = 'PENDING',
                       RESTORE_TYPE = 'MANUAL',
                       ARCHIVE_RESTORE_DATE = :now,
                       UPDATE_TIME = :now,
                       REMARK = 'Requested from case query'
                 where CASE_ID = :caseId
                """, updateParams);
        jdbcTemplate.update("""
                insert into SM_ARCHIVE_RESTORE_CASE_TEMP (CASE_ID, CONTRACT_NO, CONTRACT_ID, CREATE_TIME)
                select :caseId, :contractNo, :contractId, :now
                  from dual
                 where not exists (
                       select 1 from SM_ARCHIVE_RESTORE_CASE_TEMP where CASE_ID = :caseId
                 )
                """, updateParams);
        return new CaseRestoreResponse(caseId, "PENDING");
    }

    private QueryParts buildQueryParts(CaseQueryRequest request) {
        StringBuilder sql = new StringBuilder("""
                select cc.CASE_ID as caseId,
                       to_char(cc.CONTRACT_ID) as contractId,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       cc.CONTRACT_NO as contractNo,
                       cc.JL_FLAG as jlFlag,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                       cc.CITY_NME as cityNme,
                       cc.LAST_COLLECTION_CODE as lastCollectionCode,
                       cc.PTP_RESULT as ptpResult,
                       cc.REQUEST_STATUS_DSC as requestStatusDsc,
                       cc.BALLOON_RESTRUCTURE_STATUS as balloonRestructureStatus,
                       case when cc.LAST_HAND is not null and out_case.STATUS = 'A' then 'Y' else 'N' end as outsourceFlag,
                       cc.ABS_FLAG as absFlag,
                       cc.WRITE_OFF_FLAG as writeOffFlag,
                       archive_status.LAST_ARCHIVE_RESTORE_FLAG as lastArchiveRestoreFlag
                  from CM_CASE_SUM cc
                  left join PM_OUTSOURCE_CASE out_case on out_case.CASE_ID = cc.CASE_ID
                  left join SM_ARCHIVE_CASE_STATUS archive_status on archive_status.CASE_ID = cc.CASE_ID
                 where nvl(cc.SME_FLAG, 'N') = 'N'
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();

        addText(sql, params, "cc.CONTRACT_NO", "contractNo", request.getContractNo(), request.getContractNoOperator());
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName", request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addExistsText(sql, params, "BP_PHONE phone", "phone.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID", "phone.PHONE_NBR", "phoneNbr", request.getPhoneNbr(), request.getPhoneNbrOperator());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr", request.getVehicleRegNbr(), request.getVehicleRegNbrOperator());
        addExistsText(sql, params, "BP_MAIN bp", "bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID", "bp.BUSINESS_PARTNER_NBR", "businessPartnerNbr", request.getBusinessPartnerNbr(), request.getBusinessPartnerNbrOperator());
        addText(sql, params, "cc.DEALER_NME", "dealerNme", request.getDealerNme(), request.getDealerNmeOperator());
        addEqual(sql, params, "cc.ABS_FLAG", "absFlag", request.getAbsFlag());
        addEqual(sql, params, "cc.REQUEST_STATUS_CDE", "requestStatusCde", request.getRequestStatusCde());
        addEqual(sql, params, "cc.ET_STATUS", "etStatus", request.getEtStatus());
        addEqual(sql, params, "cc.RESTRUCTURE_STATUS", "restructureStatus", request.getRestructureStatus());
        addEqual(sql, params, "cc.PTP_RESULT", "ptpResult", request.getPtpResult());
        addNumber(sql, params, "cc.RENTAL_UN_PAID", "unPaidRentals", request.getUnPaidRentals(), "=");
        addNumber(sql, params, "cc.RENTAL_TERMS", "rentalTerms", request.getRentalTerms(), "=");
        addNumber(sql, params, "cc.PAYMENT_DD", "paymentDD", request.getPaymentDD(), request.getPaymentDDOperator());
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD", request.getOverdueDD(), request.getOverdueDDOperator());
        // 旧 JSP 的 overdueDD1 实际也作用在 OVERDUE_DD，保留字段名只是为了兼容页面和日志。
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD1", request.getOverdueDD1(), request.getOverdueDD1Operator());
        addEqual(sql, params, "cc.REGION_CDE", "regionCde", request.getRegionCde());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());
        addEqual(sql, params, "cc.SIGN_JURISDICTION_FLAG", "signJurisdictionFlag", request.getSignJurisdictionFlag());
        addDecimal(sql, params, "cc.RESIDE_DUE_PRINCIPAL_AMT", "residuePrincipalAmt", request.getResiduePrincipalAmt(), request.getResiduePrincipalAmtOperator());
        addExistsText(sql, params, "BP_ADDRESS addr", "addr.ADDRESS_TYPE_CDE = '00001' and addr.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID", "addr.BUILDING_NME", "buildingNme", request.getBuildingNme(), request.getBuildingNmeOperator());
        addExistsText(sql, params, "TH_RU_TASK task", "task.CASE_ID = cc.CASE_ID and task.CLOSED_TIME is null", "task.USER_ID", "userId", request.getUserId(), "=");
        addEqual(sql, params, "cc.REASON_CODE", "reasonCode", request.getReasonCode());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    private String buildOrderBy(CaseQueryRequest request) {
        String orderBy = blankToNull(request.getOrderBy());
        // Java 的不可变 Map 不接受 null key；前端初次查询通常不带排序字段，需要先兜底再查白名单。
        String field = orderBy == null ? "cc.CONTRACT_NO" : ORDER_FIELD_MAP.getOrDefault(orderBy, "cc.CONTRACT_NO");
        String sort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + field + " " + sort + ", cc.CASE_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<CaseQueryRow> queryPage(String baseSql, String orderBy, MapSqlParameterSource params, int page, int size) {
        int startRow = (page - 1) * size;
        int endRow = startRow + size;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + orderBy + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams).stream()
                .map(this::toRow)
                .toList();
    }

    private CaseQueryRow toRow(Map<String, Object> row) {
        return new CaseQueryRow(
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTID")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("JLFLAG")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("CITYNME")),
                asString(row.get("LASTCOLLECTIONCODE")),
                asString(row.get("PTPRESULT")),
                asString(row.get("REQUESTSTATUSDSC")),
                asString(row.get("BALLOONRESTRUCTURESTATUS")),
                asString(row.get("OUTSOURCEFLAG")),
                asString(row.get("ABSFLAG")),
                asString(row.get("WRITEOFFFLAG")),
                asString(row.get("LASTARCHIVERESTOREFLAG")));
    }

    private void addText(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        String normalizedOperator = normalizeTextOperator(operator);
        if ("in".equals(normalizedOperator)) {
            List<String> values = splitValues(normalized);
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(") ");
            params.addValue(paramName, values);
        } else if ("like".equals(normalizedOperator)) {
            sql.append(" and ").append(column).append(" like :").append(paramName).append(" ");
            params.addValue(paramName, "%" + normalized + "%");
        } else {
            sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
            params.addValue(paramName, normalized);
        }
    }

    private void addExistsText(StringBuilder sql, MapSqlParameterSource params, String table, String joinCondition, String column, String paramName, String value, String operator) {
        String before = sql.toString();
        StringBuilder condition = new StringBuilder();
        addText(condition, params, column, paramName, value, operator);
        if (condition.isEmpty()) {
            return;
        }
        // exists 子查询避免电话、地址等一对多资料导致结果行重复。
        sql.setLength(before.length());
        sql.append(" and exists (select 1 from ").append(table).append(" where ")
                .append(joinCondition)
                .append(condition.toString().replaceFirst("^ and ", " and "))
                .append(") ");
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addNumber(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d+")) {
            throw new WcsException("CASE_QUERY_INTEGER_INVALID", paramName + " 必须为整数");
        }
        sql.append(" and ").append(column).append(" ").append(normalizeNumberOperator(operator)).append(" :").append(paramName).append(" ");
        params.addValue(paramName, new BigDecimal(normalized));
    }

    private void addDecimal(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d+(\\.\\d{1,2})?")) {
            throw new WcsException("CASE_QUERY_DECIMAL_INVALID", paramName + " 必须为数字，最多两位小数");
        }
        sql.append(" and ").append(column).append(" ").append(normalizeNumberOperator(operator)).append(" :").append(paramName).append(" ");
        params.addValue(paramName, new BigDecimal(normalized));
    }

    private String normalizeTextOperator(String operator) {
        String normalized = blankToNull(operator);
        if (normalized == null) {
            return "=";
        }
        normalized = normalized.toLowerCase(Locale.ROOT);
        return List.of("=", "like", "in").contains(normalized) ? normalized : "=";
    }

    private String normalizeNumberOperator(String operator) {
        String normalized = blankToNull(operator);
        if (normalized == null) {
            return "=";
        }
        return List.of("=", "<=", ">=").contains(normalized) ? normalized : "=";
    }

    private List<String> splitValues(String value) {
        return List.of(value.split(",")).stream()
                .map(this::blankToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private void appendCsvLine(StringBuilder csv, List<String> values) {
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                csv.append(',');
            }
            csv.append(escapeCsv(values.get(i)));
        }
        csv.append("\r\n");
    }

    private String escapeCsv(String value) {
        String text = value(value);
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("CASE_QUERY_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            String normalized = blankToNull(value);
            if (normalized != null) {
                return normalized;
            }
        }
        return null;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }
}
