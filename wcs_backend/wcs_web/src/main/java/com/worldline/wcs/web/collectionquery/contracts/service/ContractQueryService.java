package com.worldline.wcs.web.collectionquery.contracts.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractDetailResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractDetailSummary;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryOption;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRequest;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRow;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.PaymentAccountRow;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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
 * 合同查询菜单的后端服务，负责列表查询、导出与合同详情聚合。
 */
@Service
public class ContractQueryService {

    private static final int EXPORT_LIMIT = 10_000;

    private static final Map<String, String> ORDER_FIELD_MAP = Map.ofEntries(
            Map.entry("contractId", "contract.CONTRACT_ID"),
            Map.entry("contractNo", "contract.EXTERNAL_CONTRACT_NBR"),
            Map.entry("businessPartnerName", "bp.BUSINESS_PARTNER_NME"),
            Map.entry("requestStatusDesc", "status.REQUEST_STATUS_DSC"),
            Map.entry("financialProductName", "product.FINANCIAL_PRODUCT_NME"));

    private static final List<String> EXPORT_HEADERS = List.of(
            "合同号", "当事人", "合同状态", "金融产品名称", "外包标识", "ABS标识", "核销标识");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SystemBusinessDateService businessDateService;
    private final EnumLoader enumLoader;

    public ContractQueryService(
            NamedParameterJdbcTemplate jdbcTemplate,
            SystemBusinessDateService businessDateService,
            EnumLoader enumLoader) {
        this.jdbcTemplate = jdbcTemplate;
        this.businessDateService = businessDateService;
        this.enumLoader = enumLoader;
    }

    /**
     * 按页面提交的白名单条件分页查询合同列表。
     */
    @Transactional(readOnly = true)
    public ContractQueryResponse query(ContractQueryRequest request) {
        ContractQueryRequest payload = request == null ? new ContractQueryRequest() : request;
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : payload.getSize();
        QueryParts parts = buildQueryParts(payload);
        long total = queryCount(parts.baseSql(), parts.params());
        List<ContractQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size);
        return new ContractQueryResponse(rows, total, page, size);
    }

    /**
     * 返回页面下拉项。
     */
    @Transactional(readOnly = true)
    public ContractQueryOptionsResponse options() {
        Map<String, List<ContractQueryOption>> options = new LinkedHashMap<>();
        options.put("yesOrNo", List.of(
                new ContractQueryOption("Y", "是"),
                new ContractQueryOption("N", "否")));
        options.put("cityCodeList", queryOptions("""
                select CITY_CDE as value, CITY_NME as label
                  from CITY_CODE
                 order by CITY_CDE
                """));
        options.put("idTypeCdeList", queryOptions("""
                select ID_CARD_CDE as value, ID_CARD_DSC as label
                  from ID_CARD_TYPE
                 order by ID_CARD_CDE
                """));
        options.put("requestStatusCde", enumLoader.loadByName("requestStatusCde").getData().stream()
                .map(item -> new ContractQueryOption(item.id(), item.value()))
                .toList());
        return new ContractQueryOptionsResponse(options);
    }

    /**
     * 按当前条件导出合同列表，导出行数沿用旧系统一万条上限。
     */
    @Transactional(readOnly = true)
    public byte[] export(ContractQueryRequest request) {
        QueryParts parts = buildQueryParts(request == null ? new ContractQueryRequest() : request);
        List<ContractQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), 1, EXPORT_LIMIT);
        StringBuilder csv = new StringBuilder();
        appendCsvLine(csv, EXPORT_HEADERS);
        for (ContractQueryRow row : rows) {
            appendCsvLine(csv, List.of(
                    value(row.contractNo()),
                    value(row.businessPartnerName()),
                    value(row.requestStatusDesc()),
                    value(row.financialProductName()),
                    value(row.outsourceFlag()),
                    value(row.absFlag()),
                    value(row.writeOffFlag())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 聚合同一合同的标头信息与还款账号列表。
     */
    @Transactional(readOnly = true)
    public ContractDetailResponse detail(Long contractId) {
        Long normalizedContractId = requireContractId(contractId);
        ContractDetailSummary summary = loadDetailSummary(normalizedContractId);
        List<PaymentAccountRow> paymentAccounts = loadPaymentAccounts(normalizedContractId);
        return new ContractDetailResponse(summary, paymentAccounts);
    }

    private QueryParts buildQueryParts(ContractQueryRequest request) {
        StringBuilder sql = new StringBuilder("""
                select contract.CONTRACT_ID as contractId,
                       contract.EXTERNAL_CONTRACT_NBR as contractNo,
                       bp.BUSINESS_PARTNER_NME as businessPartnerName,
                       status.REQUEST_STATUS_DSC as requestStatusDesc,
                       product.FINANCIAL_PRODUCT_NME as financialProductName,
                       case
                           when case_sum.LAST_HAND is not null and out_case.STATUS = 'A' then 'Y'
                           else 'N'
                       end as outsourceFlag,
                       case
                           when upper(contract.ABS_PROJECT) = 'ABS' then 'Y'
                           else 'N'
                       end as absFlag,
                       contract.ABS_WRITE_OFF as writeOffFlag
                  from CONTRACT contract
                  join CONTRACT_BP borrower
                    on borrower.CONTRACT_ID = contract.CONTRACT_ID
                   and borrower.ROLE_CDE = '00003'
                  join BP_MAIN bp
                    on bp.BUSINESS_PARTNER_ID = borrower.BUSINESS_PARTNER_ID
                  join FINANCIAL_PRODUCT product
                    on product.FINANCIAL_PRODUCT_ID = contract.FINANCIAL_PRODUCT_ID
                  join REQUEST_STATUS_CODE status
                    on status.REQUEST_STATUS_CDE = contract.REQUEST_STATUS_CDE
             left join CM_CASE_SUM case_sum
                    on case_sum.CONTRACT_ID = contract.CONTRACT_ID
             left join PM_OUTSOURCE_CASE out_case
                    on out_case.CASE_ID = case_sum.CASE_ID
                 where not exists (
                       select 1
                         from APPLICATION application
                        where application.APPLICATION_NUMBER = contract.PROPOSAL_NBR
                          and application.APPLICATION_TYPE_CODE = '00002'
                          and application.IS_SME_PROPOSAL = 'T'
                 )
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();

        addText(sql, params, "contract.EXTERNAL_CONTRACT_NBR", "contractNo", request.getContractNo(), request.getContractNoOperator());
        addText(sql, params, "bp.BUSINESS_PARTNER_NME", "businessPartnerName", request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addExistsText(sql, params,
                "BP_PHONE phone",
                "phone.BUSINESS_PARTNER_ID = borrower.BUSINESS_PARTNER_ID",
                "phone.PHONE_NBR",
                "phoneNbr",
                request.getPhoneNbr(),
                request.getPhoneNbrOperator());
        addExistsText(sql, params,
                """
                CONTRACT_ASSET contract_asset
                join VEHICLE_INFORMATION vehicle
                  on vehicle.ASSET_ID = contract_asset.ASSET_ID
                """,
                "contract_asset.CONTRACT_ID = contract.CONTRACT_ID",
                "vehicle.VEHICLE_REGISTRATION_NBR",
                "vehicleRegNbr",
                request.getVehicleRegNbr(),
                request.getVehicleRegNbrOperator());
        addExistsText(sql, params,
                "BP_INDIVIDUAL individual",
                "individual.BUSINESS_PARTNER_ID = borrower.BUSINESS_PARTNER_ID",
                "individual.NID_NBR",
                "businessPartnerNbr",
                request.getBusinessPartnerNbr(),
                request.getBusinessPartnerNbrOperator());
        addText(sql, params, "case_sum.DEALER_NME", "dealerNme", request.getDealerNme(), request.getDealerNmeOperator());
        addAbsFlag(sql, params, request.getAbsFlag());
        addEqual(sql, params, "contract.CITY_CDE", "cityCde", request.getCityCde());
        addText(sql, params, "contract.PROPOSAL_NBR", "proposalNbr", request.getProposalNbr(), request.getProposalNbrOperator());
        addExistsEqual(sql, params,
                """
                BP_INDIVIDUAL individual
                join ID_CARD_TYPE id_card_type
                  on id_card_type.ID_CARD_CDE = individual.ID_TYPE_CDE
                """,
                "individual.BUSINESS_PARTNER_ID = borrower.BUSINESS_PARTNER_ID",
                "id_card_type.ID_CARD_CDE",
                "idCardCde",
                request.getIdCardCde());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    private ContractDetailSummary loadDetailSummary(Long contractId) {
        Map<String, Object> contractRow = findFirst("""
                select CONTRACT_ID as contractId,
                       EXTERNAL_CONTRACT_NBR as contractNo,
                       to_char(CONTRACT_START_DTE, 'YYYY-MM-DD') as contractStartDate,
                       to_char(CONTRACT_END_DTE, 'YYYY-MM-DD') as contractEndDate,
                       to_char(CONTRACT_CREATION_DTE, 'YYYY-MM-DD') as contractCreationDate,
                       to_char(CONTRACT_TRM) as contractTerm,
                       to_char(OVERDUE_DD) as overdueDd
                  from CONTRACT
                 where CONTRACT_ID = :contractId
                """, new MapSqlParameterSource("contractId", contractId));
        if (contractRow == null) {
            throw new WcsException("CONTRACT_QUERY_DETAIL_NOT_FOUND", "合同不存在");
        }

        MapSqlParameterSource params = new MapSqlParameterSource("contractId", contractId);
        Map<String, Object> baseInfo = findFirst("""
                select status.REQUEST_STATUS_DSC as contractStatus,
                       product.FINANCIAL_PRODUCT_NME as financialProductName,
                       to_char(agreement.FINANCED_AMT) as financedAmt,
                       to_char(nvl(agreement.CASH_DEPOSIT_PCT, 0)) as cashDepositPct,
                       to_char(nvl(agreement.ACTUAL_RTE, 0)) as interestRate,
                       (
                           case
                               when contract.PAYMENT_DD is null then to_char(contract.CONTRACT_START_DTE, 'DD')
                               else to_char(contract.PAYMENT_DD)
                           end
                       ) as paymentDD,
                       city.CITY_NME as cityName,
                       state.STATE_NME as stateName
                  from CONTRACT contract
                  left join REQUEST_STATUS_CODE status
                    on status.REQUEST_STATUS_CDE = contract.REQUEST_STATUS_CDE
                  left join FINANCIAL_PRODUCT product
                    on product.FINANCIAL_PRODUCT_ID = contract.FINANCIAL_PRODUCT_ID
                  left join FINANCIAL_AGREEMENT agreement
                    on agreement.CONTRACT_ID = contract.CONTRACT_ID
                  left join CITY_CODE city
                    on city.CITY_CDE = contract.CITY_CDE
                  left join STATE_CODE state
                    on state.STATE_CDE = contract.STATE_CDE
                 where contract.CONTRACT_ID = :contractId
                """, params);

        return new ContractDetailSummary(
                asString(contractRow.get("CONTRACTID")),
                asString(contractRow.get("CONTRACTNO")),
                asString(baseInfo, "CONTRACTSTATUS"),
                asString(baseInfo, "FINANCIALPRODUCTNAME"),
                asString(contractRow.get("CONTRACTSTARTDATE")),
                asString(contractRow.get("CONTRACTENDDATE")),
                asString(contractRow.get("CONTRACTCREATIONDATE")),
                asString(baseInfo, "FINANCEDAMT"),
                asString(contractRow.get("CONTRACTTERM")),
                asString(baseInfo, "CASHDEPOSITPCT"),
                asString(baseInfo, "INTERESTRATE"),
                queryAmountString(buildResidualTotalAmountSql(), params, "AMT"),
                queryAmountString("""
                        select nvl(sum(nvl(rp.PRINCIPAL_SETTLED_AMT, 0)), 0) as amt
                          from REPAYMENT_PLAN rp
                         where rp.CONTRACT_ID = :contractId
                        """, params, "AMT"),
                queryAmountString(buildOverduePrincipalSql(), params, "AMT"),
                queryAmountString("""
                        select nvl(sum(nvl(ras.PRINCIPAL_AMT, 0)), 0) as amt
                          from RENTAL_AMORTIZATION_SCHEDULE ras
                         where ras.CONTRACT_ID = :contractId
                           and ras.RENTAL_ID in (
                               select rp.RENTAL_ID
                                 from REPAYMENT_PLAN rp, PROCESSING_DATE pd
                                where rp.CONTRACT_ID = :contractId
                                  and rp.DUE_DTE > pd.PROCESSING_DTE
                           )
                        """, params, "AMT"),
                queryAmountString("""
                        select nvl(sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.INTEREST_AMT, 0) - nvl(rpn.INTEREST_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ), 0) as amt
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                        """, params, "AMT"),
                queryAmountString("""
                        select nvl(sum(
                                   case
                                       when nvl(od.OVERDUE_AMT, 0) - (nvl(od.SETTLE_AMT, 0) + nvl(od.CHARGE_WAIVE_AMT, 0)
                                               + nvl(od.ADJUSTED_AMT, 0)) > 0
                                            and nvl(od.REFUND_AMT, 0) = 0
                                           then nvl(od.NET_OVERDUE_AMT, 0)
                                       else 0
                                   end
                               ), 0) as amt
                          from RENTAL_OVERDUE od
                         where od.CONTRACT_ID = :contractId
                        """, params, "AMT"),
                asString(baseInfo, "PAYMENTDD"),
                queryAmountString(buildTotalOdAmountSql(), params, "AMT"),
                queryAmountString("""
                        select nvl(RECEIPT_AMT, 0) as amt
                          from (
                              select rp.RECEIPT_AMT,
                                     row_number() over (order by crp.RECEIPT_ID desc) as rn
                                from CONTRACT_RECEIVABLE_PAID crp
                                join RECEIVABLE_PAID rp
                                  on rp.RECEIPT_ID = crp.RECEIPT_ID
                               where crp.CONTRACT_ID = :contractId
                                 and rp.RECEIPT_STS = 'A'
                          )
                         where rn = 1
                        """, params, "AMT"),
                queryString("""
                        select to_char(RECEIPT_DTE, 'YYYY-MM-DD') as lastPayDate
                          from (
                              select rp.RECEIPT_DTE,
                                     row_number() over (order by crp.RECEIPT_ID desc) as rn
                                from CONTRACT_RECEIVABLE_PAID crp
                                join RECEIVABLE_PAID rp
                                  on rp.RECEIPT_ID = crp.RECEIPT_ID
                               where crp.CONTRACT_ID = :contractId
                                 and rp.RECEIPT_STS = 'A'
                          )
                         where rn = 1
                        """, params, "LASTPAYDATE"),
                asString(contractRow.get("OVERDUEDD")),
                String.valueOf(calculateCurrentTermOverdueDays(contractId)),
                asString(baseInfo, "STATENAME"),
                asString(baseInfo, "CITYNAME"));
    }

    private List<PaymentAccountRow> loadPaymentAccounts(Long contractId) {
        return jdbcTemplate.queryForList("""
                select borrower.BUSINESS_PARTNER_NME as repaymentPerson,
                       bank.ACCOUNT_NBR as accountNo,
                       (
                           select branch_owner.BUSINESS_PARTNER_NME
                             from BP_MAIN branch_owner
                            where branch_owner.BUSINESS_PARTNER_ID = bank.BP_PRIMARY_ID
                       ) as bankName,
                       (
                           select branch.BUSINESS_PARTNER_NME
                             from BP_MAIN branch
                            where branch.BUSINESS_PARTNER_ID = bank.BP_SECONDARY_ID
                       ) as branchName
                  from BP_BANK bank
                  join CONTRACT_BP contract_bp
                    on contract_bp.BUSINESS_PARTNER_ID = bank.BUSINESS_PARTNER_ID
                   and contract_bp.ROLE_CDE in ('00003', '00004', '00005')
                  join BP_MAIN borrower
                    on borrower.BUSINESS_PARTNER_ID = contract_bp.BUSINESS_PARTNER_ID
                 where contract_bp.CONTRACT_ID = :contractId
                   and bank.ACCOUNT_NBR is not null
                 order by bank.EXECUTION_DTE
                """, new MapSqlParameterSource("contractId", contractId)).stream()
                .map(row -> new PaymentAccountRow(
                        asString(row.get("REPAYMENTPERSON")),
                        asString(row.get("ACCOUNTNO")),
                        asString(row.get("BANKNAME")),
                        asString(row.get("BRANCHNAME"))))
                .toList();
    }

    private List<ContractQueryOption> queryOptions(String sql) {
        return jdbcTemplate.queryForList(sql, new MapSqlParameterSource()).stream()
                .map(row -> new ContractQueryOption(
                        asString(row.get("VALUE")),
                        asString(row.get("LABEL"))))
                .toList();
    }

    private String buildOrderBy(ContractQueryRequest request) {
        String orderBy = blankToNull(request.getOrderBy());
        String field = orderBy == null ? "contract.CONTRACT_ID" : ORDER_FIELD_MAP.getOrDefault(orderBy, "contract.CONTRACT_ID");
        String sort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        if (Objects.equals("contract.CONTRACT_ID", field)) {
            return " order by contract.CONTRACT_ID " + sort;
        }
        return " order by " + field + " " + sort + ", contract.CONTRACT_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<ContractQueryRow> queryPage(
            String baseSql,
            String orderBy,
            MapSqlParameterSource params,
            int page,
            int size) {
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

    private ContractQueryRow toRow(Map<String, Object> row) {
        return new ContractQueryRow(
                asString(row.get("CONTRACTID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("REQUESTSTATUSDESC")),
                asString(row.get("FINANCIALPRODUCTNAME")),
                asString(row.get("OUTSOURCEFLAG")),
                asString(row.get("ABSFLAG")),
                asString(row.get("WRITEOFFFLAG")));
    }

    private void addText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator) {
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

    private void addExistsText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String tableExpression,
            String joinCondition,
            String column,
            String paramName,
            String value,
            String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        String normalizedOperator = normalizeTextOperator(operator);
        sql.append(" and exists (select 1 from ").append(tableExpression).append(" where ").append(joinCondition);
        if ("in".equals(normalizedOperator)) {
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(") ");
            params.addValue(paramName, splitValues(normalized));
        } else if ("like".equals(normalizedOperator)) {
            sql.append(" and ").append(column).append(" like :").append(paramName).append(" ");
            params.addValue(paramName, "%" + normalized + "%");
        } else {
            sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
            params.addValue(paramName, normalized);
        }
        sql.append(") ");
    }

    private void addExistsEqual(
            StringBuilder sql,
            MapSqlParameterSource params,
            String tableExpression,
            String joinCondition,
            String column,
            String paramName,
            String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and exists (select 1 from ").append(tableExpression)
                .append(" where ").append(joinCondition)
                .append(" and ").append(column).append(" = :").append(paramName).append(") ");
        params.addValue(paramName, normalized);
    }

    private void addEqual(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addAbsFlag(StringBuilder sql, MapSqlParameterSource params, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        // 旧 QueryDefinition 对 ABS 不是简单等值，而是按 ABS 项目标识做二选一过滤。
        if (Objects.equals("Y", normalized)) {
            sql.append(" and upper(contract.ABS_PROJECT) = 'ABS' ");
        } else if (Objects.equals("N", normalized)) {
            sql.append(" and (upper(contract.ABS_PROJECT) <> 'ABS' or contract.ABS_PROJECT is null) ");
        } else {
            throw new WcsException("CONTRACT_QUERY_INVALID_REQUEST", "ABS 标识只能是 Y 或 N");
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
        List<String> values = List.of(value.split("[,;\\r\\n]+")).stream()
                .map(this::blankToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (values.isEmpty()) {
            throw new WcsException("CONTRACT_QUERY_INVALID_REQUEST", "IN 查询值不能为空");
        }
        return values;
    }

    private Map<String, Object> findFirst(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private String queryAmountString(String sql, MapSqlParameterSource params, String columnName) {
        Map<String, Object> row = findFirst(sql, params);
        return row == null ? null : asString(row, columnName);
    }

    private String queryString(String sql, MapSqlParameterSource params, String columnName) {
        Map<String, Object> row = findFirst(sql, params);
        return row == null ? null : asString(row, columnName);
    }

    private String buildResidualTotalAmountSql() {
        return """
                select nvl(nvl(overdue_principal.PRINCIPAL_AMT, 0)
                         + nvl(overdue_interest.INTEREST_AMT, 0)
                         + nvl(overdue_net.NET_OVERDUE_AMT, 0)
                         + nvl(overdue_charge.OD_CHARGE_AMT, 0)
                         + nvl(undue_interest.UNDUE_INTEREST_AMT, 0)
                         + nvl(undue_principal.UNDUE_PRINCIPAL_AMT, 0), 0) as amt
                  from dual
             left join (
                        select sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.PRINCIPAL_AMT, 0) - nvl(rpn.PRINCIPAL_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ) as PRINCIPAL_AMT
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                    ) overdue_principal on 1 = 1
             left join (
                        select sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.INTEREST_AMT, 0) - nvl(rpn.INTEREST_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ) as INTEREST_AMT
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                    ) overdue_interest on 1 = 1
             left join (
                        select sum(
                                   case
                                       when nvl(od.OVERDUE_AMT, 0) - (nvl(od.SETTLE_AMT, 0) + nvl(od.CHARGE_WAIVE_AMT, 0)
                                               + nvl(od.ADJUSTED_AMT, 0)) > 0
                                            and nvl(od.REFUND_AMT, 0) = 0
                                           then nvl(od.NET_OVERDUE_AMT, 0)
                                       else 0
                                   end
                               ) as NET_OVERDUE_AMT
                          from RENTAL_OVERDUE od
                         where od.CONTRACT_ID = :contractId
                    ) overdue_net on 1 = 1
             left join (
                        select nvl(sum(ccr.TOTAL_CHARGE_AMT), 0)
                             - nvl(sum(ccr.SETTLE_AMT), 0)
                             - nvl(sum(ccr.CHARGE_WAIVE_AMT), 0)
                             - nvl(sum(ccr.ADJUSTED_AMT), 0)
                             - nvl(sum(ccr.TAX_SETTLE_AMT), 0) as OD_CHARGE_AMT
                          from CTR_CHARGE_RECEIVABLE ccr
                          left join PROCESSING_DATE pd on 1 = 1
                         where ccr.CONTRACT_ID = :contractId
                           and ccr.DUE_DTE < pd.PROCESSING_DTE
                    ) overdue_charge on 1 = 1
             left join (
                        select sum(nvl(ras.INTEREST_AMT, 0)) as UNDUE_INTEREST_AMT
                          from RENTAL_AMORTIZATION_SCHEDULE ras
                         where ras.CONTRACT_ID = :contractId
                           and ras.RENTAL_ID in (
                               select rp.RENTAL_ID
                                 from REPAYMENT_PLAN rp, PROCESSING_DATE pd
                                where rp.CONTRACT_ID = :contractId
                                  and rp.DUE_DTE > pd.PROCESSING_DTE
                           )
                    ) undue_interest on 1 = 1
             left join (
                        select sum(nvl(ras.PRINCIPAL_AMT, 0)) as UNDUE_PRINCIPAL_AMT
                          from RENTAL_AMORTIZATION_SCHEDULE ras
                         where ras.CONTRACT_ID = :contractId
                           and ras.RENTAL_ID in (
                               select rp.RENTAL_ID
                                 from REPAYMENT_PLAN rp, PROCESSING_DATE pd
                                where rp.CONTRACT_ID = :contractId
                                  and rp.DUE_DTE > pd.PROCESSING_DTE
                           )
                    ) undue_principal on 1 = 1
                """;
    }

    private String buildOverduePrincipalSql() {
        return """
                select nvl(nvl(overdue_principal.PRINCIPAL_AMT, 0) + nvl(undue_principal.UNDUE_PRINCIPAL_AMT, 0), 0) as amt
                  from dual
             left join (
                        select sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.PRINCIPAL_AMT, 0) - nvl(rpn.PRINCIPAL_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ) as PRINCIPAL_AMT
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                    ) overdue_principal on 1 = 1
             left join (
                        select sum(nvl(ras.PRINCIPAL_AMT, 0)) as UNDUE_PRINCIPAL_AMT
                          from RENTAL_AMORTIZATION_SCHEDULE ras
                         where ras.CONTRACT_ID = :contractId
                           and ras.RENTAL_ID in (
                               select rp.RENTAL_ID
                                 from REPAYMENT_PLAN rp, PROCESSING_DATE pd
                                where rp.CONTRACT_ID = :contractId
                                  and rp.DUE_DTE > pd.PROCESSING_DTE
                           )
                    ) undue_principal on 1 = 1
                """;
    }

    private String buildTotalOdAmountSql() {
        return """
                select nvl(nvl(overdue_principal.PRINCIPAL_AMT, 0)
                         + nvl(overdue_interest.INTEREST_AMT, 0)
                         + nvl(overdue_net.NET_OVERDUE_AMT, 0)
                         + nvl(overdue_charge.OD_CHARGE_AMT, 0), 0) as amt
                  from dual
             left join (
                        select sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.PRINCIPAL_AMT, 0) - nvl(rpn.PRINCIPAL_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ) as PRINCIPAL_AMT
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                    ) overdue_principal on 1 = 1
             left join (
                        select sum(
                                   case
                                       when nvl(rpn.CMP_RECEIVABLE_AMT, 0) > 0 and rpn.DUE_DTE < pd.PROCESSING_DTE
                                           then nvl(ras.INTEREST_AMT, 0) - nvl(rpn.INTEREST_SETTLED_AMT, 0)
                                       else 0
                                   end
                               ) as INTEREST_AMT
                          from REPAYMENT_PLAN rpn
                          join RENTAL_AMORTIZATION_SCHEDULE ras
                            on ras.CONTRACT_ID = rpn.CONTRACT_ID
                           and ras.AGREEMENT_SEQ = rpn.AGREEMENT_SEQ
                           and ras.RENTAL_ID = rpn.RENTAL_ID
                          left join PROCESSING_DATE pd on 1 = 1
                         where rpn.CONTRACT_ID = :contractId
                    ) overdue_interest on 1 = 1
             left join (
                        select sum(
                                   case
                                       when nvl(od.OVERDUE_AMT, 0) - (nvl(od.SETTLE_AMT, 0) + nvl(od.CHARGE_WAIVE_AMT, 0)
                                               + nvl(od.ADJUSTED_AMT, 0)) > 0
                                            and nvl(od.REFUND_AMT, 0) = 0
                                           then nvl(od.NET_OVERDUE_AMT, 0)
                                       else 0
                                   end
                               ) as NET_OVERDUE_AMT
                          from RENTAL_OVERDUE od
                         where od.CONTRACT_ID = :contractId
                    ) overdue_net on 1 = 1
             left join (
                        select nvl(sum(ccr.TOTAL_CHARGE_AMT), 0)
                             - nvl(sum(ccr.SETTLE_AMT), 0)
                             - nvl(sum(ccr.CHARGE_WAIVE_AMT), 0)
                             - nvl(sum(ccr.ADJUSTED_AMT), 0)
                             - nvl(sum(ccr.TAX_SETTLE_AMT), 0) as OD_CHARGE_AMT
                          from CTR_CHARGE_RECEIVABLE ccr
                          left join PROCESSING_DATE pd on 1 = 1
                         where ccr.CONTRACT_ID = :contractId
                           and ccr.DUE_DTE < pd.PROCESSING_DTE
                    ) overdue_charge on 1 = 1
                """;
    }

    private int calculateCurrentTermOverdueDays(Long contractId) {
        LocalDate businessDate = businessDateService.businessDate();

        Map<String, Object> currentRental = findFirst("""
                select RENTAL_ID as rentalId
                  from (
                      select rp.RENTAL_ID,
                             row_number() over (order by rp.RENTAL_ID asc) as rn
                        from REPAYMENT_PLAN rp
                       where rp.CONTRACT_ID = :contractId
                         and add_months(rp.DUE_DTE, +1) >= :businessDate
                         and :businessDate > rp.DUE_DTE
                  )
                 where rn = 1
                """, new MapSqlParameterSource()
                .addValue("contractId", contractId)
                .addValue("businessDate", businessDate));
        if (currentRental == null) {
            return 0;
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("contractId", contractId)
                .addValue("rentalId", currentRental.get("RENTALID"));
        Map<String, Object> rentalNet = findFirst("""
                select NET_OVERDUE_AMT as netOverdueAmt
                  from RENTAL_OVERDUE
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, params);
        if (rentalNet == null || Objects.equals("0", asString(rentalNet, "NETOVERDUEAMT"))) {
            return 0;
        }

        Map<String, Object> dueDateRow = findFirst("""
                select DUE_DTE as dueDate
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, params);
        if (dueDateRow == null || dueDateRow.get("DUEDATE") == null) {
            return 0;
        }

        LocalDate dueDate = toLocalDate(dueDateRow.get("DUEDATE"));
        long days = ChronoUnit.DAYS.between(dueDate, businessDate);
        return Math.max((int) days, 0);
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().toLocalDate();
        }
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        if (value instanceof java.time.LocalDateTime localDateTime) {
            return localDateTime.toLocalDate();
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        throw new WcsException("CONTRACT_QUERY_INVALID_DATE", "日期字段类型不受支持");
    }

    private Long requireContractId(Long contractId) {
        if (contractId == null || contractId <= 0) {
            throw new WcsException("CONTRACT_QUERY_INVALID_REQUEST", "contractId 不能为空");
        }
        return contractId;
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

    private String value(String value) {
        return value == null ? "" : value;
    }

    private String asString(Map<String, Object> row, String key) {
        return row == null ? null : asString(row.get(key));
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }
}
