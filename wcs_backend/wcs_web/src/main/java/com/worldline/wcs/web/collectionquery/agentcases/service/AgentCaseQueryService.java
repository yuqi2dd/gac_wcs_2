package com.worldline.wcs.web.collectionquery.agentcases.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryOption;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRequest;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRow;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包查询服务：承接旧 AgentCase QueryDefinition 的动态条件、分页与导出。
 */
@Service
public class AgentCaseQueryService {

    private static final int EXPORT_LIMIT = 10_000;

    private static final Map<String, String> ORDER_FIELD_MAP = Map.ofEntries(
            Map.entry("contractNo", "cc.CONTRACT_NO"),
            Map.entry("businessPartnerName", "cc.BUSINESS_PARTNER_NME"),
            Map.entry("overdueDD", "cc.OVERDUE_DD"),
            Map.entry("totalOdAmt", "cc.TOTAL_OD_AMT"),
            Map.entry("agentName", "ag.AGENT_NAME"),
            Map.entry("dueDate", "oc.DUE_DATE"),
            Map.entry("placDate", "oc.PLAC_DATE"));

    private static final List<String> EXPORT_HEADERS = List.of(
            "区域", "城市", "省份", "借款人", "合同号", "逾期天数", "逾期金额", "外包公司",
            "手别", "外包日期", "退案日期", "外包金额", "诉讼标识", "核销标识", "代购人",
            "任务队列", "风险等级", "欺诈标识");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;

    public AgentCaseQueryService(NamedParameterJdbcTemplate jdbcTemplate, EnumLoader enumLoader) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
    }

    /**
     * 按白名单条件分页查询有效外包案件（STATUS=A 且非 SME）。
     */
    @Transactional(readOnly = true)
    public AgentCaseQueryResponse query(AgentCaseQueryRequest request) {
        AgentCaseQueryRequest payload = request == null ? new AgentCaseQueryRequest() : request;
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : payload.getSize();
        QueryParts parts = buildQueryParts(payload);
        long total = queryCount(parts.baseSql(), parts.params());
        List<AgentCaseQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size);
        return new AgentCaseQueryResponse(rows, total, page, size);
    }

    /**
     * 返回查询页下拉项；动态枚举走 EnumLoader，固定项本地兜底。
     */
    @Transactional(readOnly = true)
    public AgentCaseQueryOptionsResponse options() {
        Map<String, List<AgentCaseQueryOption>> options = new LinkedHashMap<>();
        options.put("requestStatusCde", loadEnumOptions("requestStatusCde"));
        options.put("tfStatusList", loadEnumOptions("tfStatusList"));
        options.put("ptpResult", loadEnumOptions("ptpResult"));
        options.put("cityRegionList", loadEnumOptions("cityRegionList"));
        options.put("orderFields", ORDER_FIELD_MAP.keySet().stream()
                .map(value -> new AgentCaseQueryOption(value, value))
                .toList());
        return new AgentCaseQueryOptionsResponse(options);
    }

    /**
     * 按当前查询条件导出 CSV，导出行数上限与催收案件查询一致。
     */
    @Transactional(readOnly = true)
    public byte[] export(AgentCaseQueryRequest request) {
        AgentCaseQueryRequest payload = request == null ? new AgentCaseQueryRequest() : request;
        QueryParts parts = buildQueryParts(payload);
        List<AgentCaseQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), 1, EXPORT_LIMIT);
        StringBuilder csv = new StringBuilder();
        appendCsvLine(csv, EXPORT_HEADERS);
        for (AgentCaseQueryRow row : rows) {
            appendCsvLine(csv, List.of(
                    value(row.regionName()),
                    value(row.cityNme()),
                    value(row.stateNme()),
                    value(row.businessPartnerName()),
                    value(row.contractNo()),
                    value(row.overdueDD()),
                    value(row.totalOdAmt()),
                    value(row.agentName()),
                    value(row.hand()),
                    value(row.placDate()),
                    value(row.dueDate()),
                    value(row.placAmount()),
                    value(row.litigaFlag()),
                    value(row.writeOffFlag()),
                    value(row.strawbuyerName()),
                    value(row.taskCategoryNameCn()),
                    value(row.riskLevel()),
                    value(row.fraudCode())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private QueryParts buildQueryParts(AgentCaseQueryRequest request) {
        // 主查询对齐旧 AgentCase.fromSQL / resultSQL / conditionExpression。
        StringBuilder sql = new StringBuilder("""
                select to_char(oc.TASK_ID) as taskId,
                       cc.CASE_ID as caseId,
                       to_char(cc.CONTRACT_ID) as contractId,
                       rg.REGION_NAME as regionName,
                       cc.CITY_NME as cityNme,
                       cc.STATE_NME as stateNme,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       cc.CONTRACT_NO as contractNo,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                       ag.AGENT_NAME as agentName,
                       to_char(oc.HAND) as hand,
                       to_char(oc.PLAC_DATE, 'yyyy-mm-dd') as placDate,
                       to_char(oc.DUE_DATE, 'yyyy-mm-dd') as dueDate,
                       to_char(oc.PLAC_AMOUNT) as placAmount,
                       cc.LITIGA_FLAG as litigaFlag,
                       cc.WRITE_OFF_FLAG as writeOffFlag,
                       sb.STRAWBUYER_NAME as strawbuyerName,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryNameCn,
                       cc.RISK_LEVEL as riskLevel,
                       cc.FRAUD_CODE as fraudCode
                  from PM_OUTSOURCE_CASE oc
                  left join TH_TASK_CATEGORY tc on tc.TASK_CATEGORY_ID = oc.TASK_CATEGORY_ID
                  left join BD_AGENT_INFOMATION ag on ag.AGENT_ID = oc.AGENT_CODE
                  left join CM_CASE_SUM cc on cc.CASE_ID = oc.CASE_ID
                  left join CONTRACT ct on ct.CONTRACT_ID = cc.CONTRACT_ID
                  left join CT_REGION rg on rg.REGION_CODE = cc.REGION_CDE
                  left join BD_STRAW_BUYER sb on sb.CASE_ID = cc.CASE_ID
                 where oc.STATUS = 'A'
                   and nvl(cc.SME_FLAG, 'N') = 'N'
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();

        addPhoneExists(sql, params, request.getPhoneNbr(), request.getPhoneNbrOperator());
        addCustomerPhoneExists(sql, params, request.getCustomerPhoneNbr(), request.getCustomerPhoneNbrOperator());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr", request.getVehicleRegNbr(), request.getVehicleRegNbrOperator());
        // 旧字段 GacContractBp.bpMain.businessPartnerNme，页面实操按案件汇总借款人姓名过滤。
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName", request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo", request.getContractNo(), request.getContractNoOperator());
        addText(sql, params, "ag.AGENT_NAME", "agentName", request.getAgentName(), request.getAgentNameOperator());
        addDate(sql, params, "oc.DUE_DATE", "dueDate", request.getDueDate(), request.getDueDateOperator());
        addText(sql, params, "tc.TASK_CATEGORY_NAME_CN", "categoryName", request.getCategoryName(), request.getCategoryNameOperator());
        addEqual(sql, params, "cc.REQUEST_STATUS_CDE", "requestStatusCde", request.getRequestStatusCde());
        addEqual(sql, params, "cc.ET_STATUS", "etStatus", request.getEtStatus());
        addEqual(sql, params, "cc.BALLOON_RESTRUCTURE_STATUS", "balloonRestructureStatus", request.getBalloonRestructureStatus());
        addEqual(sql, params, "cc.PTP_RESULT", "ptpResult", request.getPtpResult());
        addNumber(sql, params, "cc.RENTAL_TERMS", "rentalTerms", request.getRentalTerms(), request.getRentalTermsOperator());
        addNumber(sql, params, "cc.RENTAL_UN_PAID", "unPaidRentals", request.getUnPaidRentals(), request.getUnPaidRentalsOperator());
        addEqual(sql, params, "cc.REGION_CDE", "regionCde", request.getRegionCde());
        addNumber(sql, params, "ct.PAYMENT_DD", "paymentDD", request.getPaymentDD(), request.getPaymentDDOperator());
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD", request.getOverdueDD(), request.getOverdueDDOperator());
        // overdueDD1 仍作用在 OVERDUE_DD，保留字段名以兼容旧双条件上下限。
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD1", request.getOverdueDD1(), request.getOverdueDD1Operator());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());
        addDecimal(sql, params, "cc.TOTAL_PAID_AMT", "totalPaidAmt", request.getTotalPaidAmt(), request.getTotalPaidAmtOperator());
        addCmsAddressExists(sql, params, request.getBuildingNme(), request.getBuildingNmeOperator());
        addWcsAddressExists(sql, params, request.getAddressDetail(), request.getAddressDetailOperator());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    private String buildOrderBy(AgentCaseQueryRequest request) {
        String orderBy = blankToNull(request.getOrderBy());
        String field = orderBy == null ? "cc.CONTRACT_NO" : ORDER_FIELD_MAP.getOrDefault(orderBy, "cc.CONTRACT_NO");
        String sort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + field + " " + sort + ", oc.TASK_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<AgentCaseQueryRow> queryPage(
            String baseSql, String orderBy, MapSqlParameterSource params, int page, int size) {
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

    private AgentCaseQueryRow toRow(Map<String, Object> row) {
        return new AgentCaseQueryRow(
                asString(row.get("TASKID")),
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTID")),
                asString(row.get("REGIONNAME")),
                asString(row.get("CITYNME")),
                asString(row.get("STATENME")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("AGENTNAME")),
                asString(row.get("HAND")),
                asString(row.get("PLACDATE")),
                asString(row.get("DUEDATE")),
                asString(row.get("PLACAMOUNT")),
                asString(row.get("LITIGAFLAG")),
                asString(row.get("WRITEOFFFLAG")),
                asString(row.get("STRAWBUYERNAME")),
                asString(row.get("TASKCATEGORYNAMECN")),
                asString(row.get("RISKLEVEL")),
                asString(row.get("FRAUDCODE")));
    }

    /**
     * 电话条件按旧 extraFrom：经 CONTRACT_BP（角色 00003/00004/00005）关联 BP_PHONE。
     */
    private void addPhoneExists(StringBuilder sql, MapSqlParameterSource params, String value, String operator) {
        String before = sql.toString();
        StringBuilder condition = new StringBuilder();
        addText(condition, params, "phone.PHONE_NBR", "phoneNbr", value, operator);
        if (condition.isEmpty()) {
            return;
        }
        sql.setLength(before.length());
        sql.append("""
                 and exists (
                     select 1
                       from CONTRACT_BP cbp
                       join BP_PHONE phone on phone.BUSINESS_PARTNER_ID = cbp.BUSINESS_PARTNER_ID
                      where cbp.CONTRACT_ID = ct.CONTRACT_ID
                        and cbp.ROLE_CDE in ('00003', '00004', '00005')
                """).append(condition).append(") ");
    }

    /**
     * WCS 客户电话条件：经 CONTRACT_BP 关联 BD_WCS_CUSTOMER_PHONE_INFO。
     */
    private void addCustomerPhoneExists(StringBuilder sql, MapSqlParameterSource params, String value, String operator) {
        String before = sql.toString();
        StringBuilder condition = new StringBuilder();
        addText(condition, params, "cphone.PHONE_NBR", "customerPhoneNbr", value, operator);
        if (condition.isEmpty()) {
            return;
        }
        sql.setLength(before.length());
        sql.append("""
                 and exists (
                     select 1
                       from CONTRACT_BP cbp
                       join BD_WCS_CUSTOMER_PHONE_INFO cphone
                         on cphone.CONTRACT_ID = cbp.CONTRACT_ID
                      where cbp.CONTRACT_ID = ct.CONTRACT_ID
                        and cbp.ROLE_CDE in ('00003', '00004', '00005')
                """).append(condition).append(") ");
    }

    /**
     * CMS 地址条件：经 CONTRACT_BP 关联 BP_ADDRESS.BUILDING_NME。
     */
    private void addCmsAddressExists(StringBuilder sql, MapSqlParameterSource params, String value, String operator) {
        String before = sql.toString();
        StringBuilder condition = new StringBuilder();
        addText(condition, params, "addr.BUILDING_NME", "buildingNme", value, operator);
        if (condition.isEmpty()) {
            return;
        }
        sql.setLength(before.length());
        sql.append("""
                 and exists (
                     select 1
                       from CONTRACT_BP cbp
                       join BP_ADDRESS addr on addr.BUSINESS_PARTNER_ID = cbp.BUSINESS_PARTNER_ID
                      where cbp.CONTRACT_ID = ct.CONTRACT_ID
                """).append(condition).append(") ");
    }

    /**
     * WCS 地址条件：ADDRESS_TYPE_CDE='00002' 的客户地址明细。
     */
    private void addWcsAddressExists(StringBuilder sql, MapSqlParameterSource params, String value, String operator) {
        String before = sql.toString();
        StringBuilder condition = new StringBuilder();
        addText(condition, params, "caddr.ADDRESS_DETAIL", "addressDetail", value, operator);
        if (condition.isEmpty()) {
            return;
        }
        sql.setLength(before.length());
        sql.append("""
                 and exists (
                     select 1
                       from CONTRACT_BP cbp
                       join BD_WCS_CUSTOMER_ADDRESS_INFO caddr
                         on caddr.CONTRACT_ID = cbp.CONTRACT_ID
                        and caddr.ADDRESS_TYPE_CDE = '00002'
                      where cbp.CONTRACT_ID = ct.CONTRACT_ID
                """).append(condition).append(") ");
    }

    private void addText(
            StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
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

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addNumber(
            StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d+")) {
            throw new WcsException("AGENT_CASE_QUERY_INTEGER_INVALID", paramName + " 必须为整数");
        }
        sql.append(" and ").append(column).append(" ").append(normalizeNumberOperator(operator))
                .append(" :").append(paramName).append(" ");
        params.addValue(paramName, new BigDecimal(normalized));
    }

    private void addDecimal(
            StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d+(\\.\\d{1,2})?")) {
            throw new WcsException("AGENT_CASE_QUERY_DECIMAL_INVALID", paramName + " 必须为数字，最多两位小数");
        }
        sql.append(" and ").append(column).append(" ").append(normalizeNumberOperator(operator))
                .append(" :").append(paramName).append(" ");
        params.addValue(paramName, new BigDecimal(normalized));
    }

    private void addDate(
            StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value, String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new WcsException("AGENT_CASE_QUERY_DATE_INVALID", paramName + " 必须为 yyyy-MM-dd");
        }
        sql.append(" and trunc(").append(column).append(") ")
                .append(normalizeNumberOperator(operator))
                .append(" to_date(:").append(paramName).append(", 'yyyy-mm-dd') ");
        params.addValue(paramName, normalized);
    }

    private List<AgentCaseQueryOption> loadEnumOptions(String enumName) {
        try {
            return enumLoader.loadByName(enumName).getData().stream()
                    .filter(item -> StringUtils.hasText(item.id()))
                    .map(item -> new AgentCaseQueryOption(item.id().trim(), defaultText(item.value(), item.id())))
                    .toList();
        } catch (RuntimeException ex) {
            // 枚举缺失时返回空列表，避免 options 接口整体失败；迁移日志记录依赖项。
            return List.of();
        }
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

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }
}
