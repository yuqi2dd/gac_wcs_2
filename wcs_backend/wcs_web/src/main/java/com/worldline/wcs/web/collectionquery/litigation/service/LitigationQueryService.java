package com.worldline.wcs.web.collectionquery.litigation.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryOption;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRequest;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRow;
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
 * 诉讼案件查询服务：承接旧 LitigationCase 动态条件、最新法院记录过滤、分页与导出。
 */
@Service
public class LitigationQueryService {

    private static final int EXPORT_LIMIT = 10_000;

    private static final Map<String, String> ORDER_FIELD_MAP = Map.of(
            "overdueDD", "cc.OVERDUE_DD",
            "totalOdAmt", "cc.TOTAL_OD_AMT",
            "cityNme", "cc.CITY_NME");

    private static final List<String> EXPORT_HEADERS = List.of(
            "借款人", "逾期天数", "逾期金额", "区域", "城市", "合同号",
            "核销标识", "收车状态", "法院类型", "法院名称", "诉讼阶段");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;

    public LitigationQueryService(NamedParameterJdbcTemplate jdbcTemplate, EnumLoader enumLoader) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
    }

    /**
     * 按白名单条件分页查询诉讼案件。
     *
     * @param request 查询条件；空请求按默认排序返回第一页
     * @return 分页列表
     */
    @Transactional(readOnly = true)
    public LitigationQueryResponse query(LitigationQueryRequest request) {
        LitigationQueryRequest payload = request == null ? new LitigationQueryRequest() : request;
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : payload.getSize();
        QueryParts parts = buildQueryParts(payload);
        long total = queryCount(parts.baseSql(), parts.params());
        List<LitigationQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size);
        return new LitigationQueryResponse(rows, total, page, size);
    }

    /**
     * 返回查询页下拉项；动态枚举走 EnumLoader，缺失时返回空列表以免 options 整体失败。
     *
     * @return 选项组
     */
    @Transactional(readOnly = true)
    public LitigationQueryOptionsResponse options() {
        Map<String, List<LitigationQueryOption>> options = new LinkedHashMap<>();
        options.put("cityRegionList", loadEnumOptions("cityRegionList"));
        options.put("propertyTypeCde", loadEnumOptions("propertyTypeCde"));
        options.put("YesOrNo", loadEnumOptions("YesOrNo"));
        options.put("LitigaStatus", loadEnumOptions("LitigaStatus"));
        options.put("orderFields", ORDER_FIELD_MAP.keySet().stream()
                .map(value -> new LitigationQueryOption(value, value))
                .toList());
        return new LitigationQueryOptionsResponse(options);
    }

    /**
     * 按当前查询条件导出 CSV，导出行数上限与催收案件查询一致。
     *
     * @param request 与列表查询相同的筛选条件
     * @return UTF-8 CSV 字节
     */
    @Transactional(readOnly = true)
    public byte[] export(LitigationQueryRequest request) {
        LitigationQueryRequest payload = request == null ? new LitigationQueryRequest() : request;
        QueryParts parts = buildQueryParts(payload);
        List<LitigationQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), 1, EXPORT_LIMIT);
        StringBuilder csv = new StringBuilder();
        appendCsvLine(csv, EXPORT_HEADERS);
        for (LitigationQueryRow row : rows) {
            appendCsvLine(csv, List.of(
                    value(row.businessPartnerName()),
                    value(row.overdueDD()),
                    value(row.totalOdAmt()),
                    value(row.regionName()),
                    value(row.cityNme()),
                    value(row.contractNo()),
                    value(row.writeOffFlag()),
                    value(row.repossStatus()),
                    value(row.courtType()),
                    value(row.courtName()),
                    value(row.lawStep())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private QueryParts buildQueryParts(LitigationQueryRequest request) {
        // 主查询对齐旧 LitigationQueryWebAction 的 select/from，并用 distinct 消化任务/律师多行。
        StringBuilder sql = new StringBuilder("""
                select distinct cc.CASE_ID as caseId,
                       to_char(cc.CONTRACT_ID) as contractId,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                       rg.REGION_NAME as regionName,
                       cc.CITY_NME as cityNme,
                       cc.CONTRACT_NO as contractNo,
                       cc.WRITE_OFF_FLAG as writeOffFlag,
                       cc.REPOSS_STATUS as repossStatus,
                       court.COURT_TYPE as courtType,
                       court.COURT_NAME as courtName,
                       ld.LAW_STEP as lawStep
                  from PM_LITIGA_DETAIL ld
                  left join PM_LITIGA_COURT court on court.CASE_ID = ld.CASE_ID
                  left join CM_CASE_SUM cc on cc.CASE_ID = ld.CASE_ID
                  left join CT_REGION rg on rg.REGION_CODE = cc.REGION_CDE
                  left join PM_LITIGA_CASE lc on lc.CASE_ID = ld.CASE_ID
                  left join TH_RU_TASK task on task.CASE_ID = court.CASE_ID
                  left join BD_AGENT_INFOMATION ag on ag.POSITION_ID = task.POSITION_ID
                  left join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                  left join CONTRACT ct on ct.CONTRACT_ID = cc.CONTRACT_ID
                 where (court.ENTER_TIME = (
                           select max(plc.ENTER_TIME)
                             from PM_LITIGA_COURT plc
                            where plc.CASE_ID = cc.CASE_ID
                       ) or court.ENTER_TIME is null)
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();

        addText(sql, params, "court.COURT_NAME", "courtName", request.getCourtName(), request.getCourtNameOperator());
        addDateEquals(sql, params, "ld.CASE_ACCEPTED_TIME", "caseAcceptedTime", request.getCaseAcceptedTime());
        addDateEquals(sql, params, "ld.COURT_OPENTIME_FST", "courtOpentimeFst", request.getCourtOpentimeFst());
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName",
                request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo", request.getContractNo(), "=");
        addEqual(sql, params, "cc.REGION_CDE", "regionCde", request.getRegionCde());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());
        addText(sql, params, "cc.CITY_NME", "cityNme", request.getCityNme(), request.getCityNmeOperator());
        addText(sql, params, "ld.LAWSUIT_SN", "lawsuitSn", request.getLawsuitSn(), request.getLawsuitSnOperator());
        addText(sql, params, "ld.CASE_NBR_FST", "caseNbrFst", request.getCaseNbrFst(), request.getCaseNbrFstOperator());
        addText(sql, params, "ct.PROPOSAL_NBR", "proposalNbr", request.getProposalNbr(), request.getProposalNbrOperator());
        addText(sql, params, "bp.BUSINESS_PARTNER_NBR", "businessPartnerNbr",
                request.getBusinessPartnerNbr(), request.getBusinessPartnerNbrOperator());
        addText(sql, params, "ag.AGENT_NAME", "agentName", request.getAgentName(), request.getAgentNameOperator());
        addText(sql, params, "ld.OPERATOR_LAWYER_NAME", "operatorLawyerName",
                request.getOperatorLawyerName(), request.getOperatorLawyerNameOperator());
        addPropertyTypeExists(sql, params, request.getPropertyTypeCde());
        addEqual(sql, params, "cc.SIGN_JURISDICTION_FLAG", "signJurisdictionFlag", request.getSignJurisdictionFlag());
        addResidueTotalAmt(sql, params, request.getResidueTotalAmt());
        addEqual(sql, params, "lc.STATUS", "litigaStatus", request.getLitigaStatus());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    /**
     * 旧排序只允许逾期天数、逾期金额、城市；非法字段回落到逾期天数升序。
     */
    private String buildOrderBy(LitigationQueryRequest request) {
        String orderBy = blankToNull(request.getOrderBy());
        String field = orderBy == null ? "cc.OVERDUE_DD" : ORDER_FIELD_MAP.getOrDefault(orderBy, "cc.OVERDUE_DD");
        String sort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + field + " " + sort + ", cc.CASE_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<LitigationQueryRow> queryPage(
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

    private LitigationQueryRow toRow(Map<String, Object> row) {
        return new LitigationQueryRow(
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTID")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("REGIONNAME")),
                asString(row.get("CITYNME")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("WRITEOFFFLAG")),
                asString(row.get("REPOSSSTATUS")),
                asString(row.get("COURTTYPE")),
                asString(row.get("COURTNAME")),
                asString(row.get("LAWSTEP")));
    }

    /**
     * 房产类型按客户 BP 关联 ADDRESS_PROPERTY，用 exists 避免额外 join 放大行数。
     */
    private void addPropertyTypeExists(StringBuilder sql, MapSqlParameterSource params, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append("""
                 and exists (
                     select 1
                       from ADDRESS_PROPERTY ap
                      where ap.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                        and ap.PROPERTY_TYPE_CDE = :propertyTypeCde
                 )
                """);
        params.addValue("propertyTypeCde", normalized);
    }

    /**
     * 剩余金额条件同时排除已核销案件，对齐旧 getSqlRepalce 把 WRITE_OFF_FLAG 拼进同一谓词的行为。
     */
    private void addResidueTotalAmt(StringBuilder sql, MapSqlParameterSource params, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d+(\\.\\d{1,2})?")) {
            throw new WcsException("LITIGATION_QUERY_DECIMAL_INVALID", "residueTotalAmt 必须为数字，最多两位小数");
        }
        sql.append(" and cc.WRITE_OFF_FLAG <> 'Y' and cc.RESIDUAL_TOTAL_AMT = :residueTotalAmt ");
        params.addValue("residueTotalAmt", new BigDecimal(normalized));
    }

    /**
     * 日期等值用半开区间，避免对列套 trunc/to_char 导致无法走索引。
     */
    private void addDateEquals(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        if (!normalized.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new WcsException("LITIGATION_QUERY_DATE_INVALID", paramName + " 必须为 yyyy-MM-dd");
        }
        sql.append(" and ").append(column).append(" >= to_date(:").append(paramName).append(", 'yyyy-mm-dd') ");
        sql.append(" and ").append(column).append(" < to_date(:").append(paramName).append(", 'yyyy-mm-dd') + 1 ");
        params.addValue(paramName, normalized);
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

    private List<LitigationQueryOption> loadEnumOptions(String enumName) {
        try {
            return enumLoader.loadByName(enumName).getData().stream()
                    .filter(item -> StringUtils.hasText(item.id()))
                    .map(item -> new LitigationQueryOption(item.id().trim(), defaultText(item.value(), item.id())))
                    .toList();
        } catch (RuntimeException ex) {
            // 枚举缺失时返回空列表，避免 options 接口整体失败。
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
