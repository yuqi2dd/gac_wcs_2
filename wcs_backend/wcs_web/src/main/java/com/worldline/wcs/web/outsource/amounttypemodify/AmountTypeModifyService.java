package com.worldline.wcs.web.outsource.amounttypemodify;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfo;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.InitResponse;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyResult;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.OptionItem;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.QueryRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.Row;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包金额类型修改业务服务。
 * <p>承接非 SME 在案外包案件查询，以及批量修改委外金额类型并同步重算外包金额 / 佣金基数。</p>
 */
@Service
public class AmountTypeModifyService {

    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    private static final Set<String> SELECTABLE_SCOPES = Set.of("PAGE", "ALL");
    private static final Set<String> PLAC_TYPES = Set.of("A", "O", "C");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;
    private final OutsourceCaseRepository outsourceCaseRepository;
    private final ContractSumRepository contractSumRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final AgentCommissionInfoRepository agentCommissionInfoRepository;

    public AmountTypeModifyService(
            NamedParameterJdbcTemplate jdbcTemplate,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService,
            OutsourceCaseRepository outsourceCaseRepository,
            ContractSumRepository contractSumRepository,
            WriteoffsRepository writeoffsRepository,
            AgentCommissionInfoRepository agentCommissionInfoRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
        this.outsourceCaseRepository = outsourceCaseRepository;
        this.contractSumRepository = contractSumRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.agentCommissionInfoRepository = agentCommissionInfoRepository;
    }

    /**
     * 装载查询页下拉与当前用户/岗位。
     * 区域选项会排除当前用户岗位未分配的外包专员区域。
     */
    @Transactional(readOnly = true)
    public InitResponse init() {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        Set<String> excluded = new HashSet<>(loadExcludedRegionCodes(ctx.userId(), ctx.positionId()));
        List<OptionItem> regions = toOptions(enumLoader.loadByName("cityRegionList")).stream()
                .filter(item -> item.value() != null && !excluded.contains(item.value()))
                .toList();
        return new InitResponse(
                ctx.userId(),
                ctx.positionId(),
                toOptions(enumLoader.loadByName("agentList")),
                toOptions(enumLoader.loadByName("taskTypeName")),
                regions,
                toOptions(enumLoader.loadByName("outTypeList")),
                List.of(new OptionItem("ASC", "升序"), new OptionItem("DESC", "倒序")));
    }

    /**
     * 分页查询可修改金额类型的外包案件（非 SME、状态 A）。
     * 区域代码必填，与旧页面前置校验一致。
     */
    @Transactional(readOnly = true)
    public PageInfo<Row> query(SearchCommonVO<QueryRequest> request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        QueryRequest filters = request == null ? null : request.getFilters();
        requireRegion(filters == null ? null : filters.regionCode());

        QueryParts parts = buildQueryParts(filters, ctx.userId(), ctx.positionId());
        long total = queryCount(parts.baseSql(), parts.params());
        Map<String, String> placTypeLabels = placTypeLabelMap();
        List<Row> list = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), pageIndex, pageSize).stream()
                .map(row -> toRow(row, placTypeLabels))
                .toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    /**
     * 批量修改委外金额类型：按本页勾选或当前筛选全部案件重算外包金额，并同步佣金信息。
     *
     * @param request 勾选范围、目标类型与查询条件
     * @return 成功更新条数
     */
    @Transactional
    public ModifyResult modify(ModifyRequest request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        String placType = requirePlacType(request == null ? null : request.placType());
        String scope = normalizeScope(request == null ? null : request.selectScope());
        List<String> caseIds = "ALL".equals(scope)
                ? resolveCaseIdsByFilters(request == null ? null : request.filters(), ctx.userId(), ctx.positionId())
                : normalizeCaseIds(request == null ? null : request.caseIds());
        if (caseIds.isEmpty()) {
            throw new WcsException("AMOUNT_TYPE_MODIFY_EMPTY", "请选择需要处理的案件");
        }

        int updated = 0;
        for (String caseId : caseIds) {
            // 单案失败直接中断，避免部分成功导致金额类型不一致难排查。
            modifyOne(caseId, placType);
            updated++;
        }
        return new ModifyResult(updated);
    }

    /**
     * 单案修改：更新外包案件 placType/placAmount，并在存在佣金信息时同步基数。
     */
    private void modifyOne(String caseId, String placType) {
        OutsourceCase outsourceCase = outsourceCaseRepository.findFirstByCaseId(caseId)
                .orElseThrow(() -> new WcsException("AMOUNT_TYPE_MODIFY_NOT_FOUND", "未找到外包案件: " + caseId));
        ContractSum contractSum = contractSumRepository.findFirstByContractNo(outsourceCase.getContractNo())
                .orElseThrow(() -> new WcsException(
                        "AMOUNT_TYPE_MODIFY_CONTRACT_MISSING",
                        "未找到合同汇总: " + outsourceCase.getContractNo()));

        // A/C 取结清/核销打包金额；O 取逾期总额。
        BigDecimal placAmount = resolveCasePlacAmount(contractSum, placType);
        outsourceCase.setPlacType(placType);
        outsourceCase.setPlacAmount(placAmount);
        outsourceCaseRepository.save(outsourceCase);

        agentCommissionInfoRepository
                .findFirstByCaseIdAndTaskId(outsourceCase.getCaseId(), outsourceCase.getTaskId())
                .ifPresent(info -> syncCommissionInfo(info, placType, placAmount, contractSum));
    }

    /**
     * 同步佣金信息：A/O 直接用外包金额；收车(C) 用核销前后不同的佣金基数口径。
     */
    private void syncCommissionInfo(
            AgentCommissionInfo info,
            String placType,
            BigDecimal casePlacAmount,
            ContractSum contractSum) {
        if ("A".equals(placType) || "O".equals(placType)) {
            info.setPlacAmount(casePlacAmount);
        } else {
            BigDecimal placEtAmt = resolvePlacEtAmt(contractSum);
            info.setPlacAmount(placEtAmt == null ? BigDecimal.ZERO : placEtAmt);
        }
        info.setPlacType(placType);
        agentCommissionInfoRepository.save(info);
    }

    /**
     * 外包案件金额：核销后取打包金额合计；未核销取当天 ET 结清金额；O 类型取逾期总额。
     */
    private BigDecimal resolveCasePlacAmount(ContractSum contractSum, String placType) {
        if ("O".equals(placType)) {
            return nullToZero(contractSum.getTotalOdAmt());
        }
        return nullToZero(resolveCasePlacAmountCore(contractSum));
    }

    private BigDecimal resolveCasePlacAmountCore(ContractSum contractSum) {
        if ("Y".equals(contractSum.getWriteOffFlag())) {
            return writeoffsRepository.findFirstByContractId(contractSum.getContractId())
                    .map(this::sumWriteoffPackageAmount)
                    .orElse(BigDecimal.ZERO);
        }
        return resolveContractEtAmt(contractSum);
    }

    /**
     * 收车佣金基数：核销后取打包本金+申请利息；未核销取剩余本金+逾期利息（合同状态 24/25 为 0）。
     */
    private BigDecimal resolvePlacEtAmt(ContractSum contractSum) {
        if ("Y".equals(contractSum.getWriteOffFlag())) {
            return writeoffsRepository.findFirstByContractId(contractSum.getContractId())
                    .map(wf -> scaleMoney(nullToZero(wf.getPackagePrincipal()).add(nullToZero(wf.getApplyInterest()))))
                    .orElse(BigDecimal.ZERO);
        }
        String status = WcsStrings.blankToNull(contractSum.getRequestStatusCde());
        if ("24".equals(status) || "25".equals(status)) {
            return BigDecimal.ZERO;
        }
        return scaleMoney(nullToZero(contractSum.getResiduePrincipalAmt()).add(nullToZero(contractSum.getOdInterestAmt())));
    }

    private BigDecimal sumWriteoffPackageAmount(Writeoffs writeoffs) {
        BigDecimal total = nullToZero(writeoffs.getPackagePrincipal())
                .add(nullToZero(writeoffs.getPackageInterest()))
                .add(nullToZero(writeoffs.getPackageCharge()))
                .add(nullToZero(writeoffs.getWcsInterest()))
                .add(nullToZero(writeoffs.getWcsCharge()));
        return scaleMoney(total);
    }

    /**
     * 未核销合同的 ET 结清金额：补偿金 + 次期利息 + 逾期总额 + 未到期本金 - 待分配金额。
     */
    private BigDecimal resolveContractEtAmt(ContractSum contractSum) {
        BigDecimal etCharge = nullToZero(contractSum.getEtCharge());
        BigDecimal preInterest = loadContractPreInterest(contractSum);
        BigDecimal totalOdAmt = nullToZero(contractSum.getTotalOdAmt());
        BigDecimal unduePrincipalAmt = nullToZero(contractSum.getUnduePrincipalAmt());
        BigDecimal unallocatedAmt = loadUnallocatedAmt(contractSum.getContractId());
        return etCharge.add(preInterest).add(totalOdAmt).add(unduePrincipalAmt).subtract(unallocatedAmt);
    }

    private BigDecimal loadContractPreInterest(ContractSum contractSum) {
        if (contractSum.getContractId() == null || contractSum.getCurrRentalId() == null) {
            return BigDecimal.ZERO;
        }
        Integer rentalId = contractSum.getCurrRentalId();
        String businessDay = loadBusinessDay();
        String paymentDd = WcsStrings.blankToNull(contractSum.getPaymentDD());
        // 业务日等于还款日时取下一期利息，与旧 TaskHelper.getContractPreInterest 一致。
        if (paymentDd != null && businessDay != null && parseIntSafe(businessDay) == parseIntSafe(paymentDd)) {
            rentalId = rentalId + 1;
        }
        BigDecimal amount = jdbcTemplate.query(
                """
                        select INTEREST_AMT as amt
                          from RENTAL_AMORTIZATION_SCHEDULE
                         where CONTRACT_ID = :contractId
                           and RENTAL_ID = :rentalId
                        """,
                new MapSqlParameterSource()
                        .addValue("contractId", contractSum.getContractId())
                        .addValue("rentalId", rentalId),
                rs -> rs.next() ? (BigDecimal) rs.getObject("amt") : null);
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private BigDecimal loadUnallocatedAmt(Long contractId) {
        if (contractId == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = jdbcTemplate.query(
                """
                        select sum(rp.UNALLOCATED_AMT) as unallocatedAmt
                          from RECEIVABLE_PAID rp, CM_CASE_SUM c
                         where NVL(rp.RECEIPT_STS, 'XXXXX') <> upper('C')
                           and NVL(rp.RECEIPT_TYP, 'XXXXX') not in ('7')
                           and ((rp.RECEIPT_TYP in ('R','E') and rp.CONTRACT_REFERENCE_ID = c.CONTRACT_ID)
                                or (rp.RECEIPT_TYP not in ('R','E') and rp.CONTRACT_ID = c.CONTRACT_ID))
                           and c.CONTRACT_ID = :contractId
                        """,
                new MapSqlParameterSource("contractId", contractId),
                rs -> rs.next() ? (BigDecimal) rs.getObject("unallocatedAmt") : null);
        return amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.HALF_UP);
    }

    private String loadBusinessDay() {
        return jdbcTemplate.query(
                "select to_char(CURR_DATE, 'DD') as businessDay from SM_CUTOVER where CASE_TYPE_ID = '0001'",
                new MapSqlParameterSource(),
                rs -> rs.next() ? rs.getString("businessDay") : null);
    }

    private List<String> resolveCaseIdsByFilters(QueryRequest filters, String userId, String positionId) {
        requireRegion(filters == null ? null : filters.regionCode());
        QueryParts parts = buildQueryParts(filters, userId, positionId);
        return jdbcTemplate.queryForList(
                "select caseId from (" + parts.baseSql() + parts.orderBy() + ")",
                parts.params(),
                String.class);
    }

    private QueryParts buildQueryParts(QueryRequest request, String userId, String positionId) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("userId", userId);
        params.addValue("positionId", positionId);

        StringBuilder sql = new StringBuilder("""
                select oc.TASK_ID as taskId,
                       cc.CASE_ID as caseId,
                       cr.REGION_NAME as regionName,
                       cc.CITY_NME as cityName,
                       cc.STATE_NME as stateName,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       cc.CONTRACT_NO as contractNo,
                       cc.OVERDUE_DD as overdueDays,
                       to_char(cc.TOTAL_OD_AMT) as totalOverdueAmount,
                       ai.AGENT_NAME as agentName,
                       oc.HAND as hand,
                       to_char(oc.PLAC_DATE, 'yyyy-MM-dd') as placDate,
                       oc.PLAC_TYPE as placType,
                       to_char(oc.DUE_DATE, 'yyyy-MM-dd') as dueDate,
                       to_char(oc.PLAC_AMOUNT) as placAmount,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryName
                  from CM_CASE_SUM cc
                  join PM_OUTSOURCE_CASE oc on oc.CASE_ID = cc.CASE_ID
                  join TH_TASK_CATEGORY tc on tc.TASK_CATEGORY_ID = oc.TASK_CATEGORY_ID
                  join CT_REGION cr on cr.REGION_CODE = cc.REGION_CDE
                  join BD_AGENT_INFOMATION ai on ai.AGENT_ID = oc.AGENT_CODE
                  join CT_CSUSER_AREA cua
                    on cua.AREA_CODE = cc.REGION_CDE
                   and cua.USER_ID = :userId
                   and cua.POSITION_ID = :positionId
                   and cc.OVERDUE_DD >= cua.OD_DAYS_START
                   and cc.OVERDUE_DD <= cua.OD_DAYS_END
                   and cua.TASK_CATEGORY = tc.CASE_TYPE_ID
                   and (cua.OUTSOURCE_LITIGA_FLAG = 'A'
                        or cua.OUTSOURCE_LITIGA_FLAG = cc.OUTSOURCE_LITIGA_FLAG)
                  join TH_CASE_TYPE tct on tct.CASE_TYPE_ID = tc.CASE_TYPE_ID
                  join TH_RU_TASK rt
                    on rt.TASK_ID = oc.TASK_ID
                   and rt.CASE_ID = cc.CASE_ID
                   and rt.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                 where oc.STATUS = 'A'
                   and cc.SME_FLAG = 'N'
                """);

        QueryRequest filters = request == null
                ? new QueryRequest(
                        null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null, null, null)
                : request;

        addEqual(sql, params, "ai.AGENT_ID", "agentId", filters.agentId());
        addEqual(sql, params, "oc.TASK_CATEGORY_ID", "taskCategoryId", filters.taskCategoryId());
        addDate(sql, params, "oc.DUE_DATE", "dueDate1", filters.dueDate1(), filters.dueDate1Op());
        addDate(sql, params, "oc.DUE_DATE", "dueDate2", filters.dueDate2(), filters.dueDate2Op());
        addEqual(sql, params, "cc.CASE_ID", "caseId", filters.caseId());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr", filters.vehicleRegNbr(), filters.vehicleRegNbrOp());
        addText(
                sql,
                params,
                "cc.BUSINESS_PARTNER_NME",
                "businessPartnerName",
                filters.businessPartnerName(),
                filters.businessPartnerNameOp());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo", filters.contractNo(), filters.contractNoOp());
        addText(sql, params, "cc.CITY_NME", "cityName", filters.cityName(), filters.cityNameOp());
        addText(sql, params, "cc.STATE_NME", "stateName", filters.stateName(), filters.stateNameOp());
        addEqual(sql, params, "cc.REGION_CDE", "regionCode", filters.regionCode());
        addEqual(sql, params, "oc.PLAC_TYPE", "placType", filters.placType());

        String sort = "DESC".equalsIgnoreCase(WcsStrings.blankToNull(filters.orderSort())) ? "desc" : "asc";
        String orderBy = " order by oc.DUE_DATE " + sort + ", cc.CASE_ID asc";
        return new QueryParts(sql.toString(), orderBy, params);
    }

    private List<String> loadExcludedRegionCodes(String userId, String positionId) {
        return jdbcTemplate.query(
                """
                        select cr.REGION_CODE as regionCode
                          from CT_REGION cr
                         where cr.REGION_CODE not in (
                               select cua.AREA_CODE
                                 from CT_CSUSER_AREA cua
                                where cua.TASK_CATEGORY = :taskCategory
                                  and cua.USER_ID = :userId
                                  and cua.POSITION_ID = :positionId
                         )
                        """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("positionId", positionId)
                        .addValue("taskCategory", CASE_TYPE_OUTSRC),
                (rs, rowNum) -> rs.getString("regionCode"));
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(
            String baseSql, String orderBy, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = startRow + pageSize;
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
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private Row toRow(Map<String, Object> row, Map<String, String> placTypeLabels) {
        String placType = asString(row.get("PLACTYPE"));
        return new Row(
                asString(row.get("TASKID")),
                asString(row.get("CASEID")),
                asString(row.get("REGIONNAME")),
                asString(row.get("CITYNAME")),
                asString(row.get("STATENAME")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("CONTRACTNO")),
                asInteger(row.get("OVERDUEDAYS")),
                asString(row.get("TOTALOVERDUEAMOUNT")),
                asString(row.get("AGENTNAME")),
                asString(row.get("HAND")),
                asString(row.get("PLACDATE")),
                placType,
                placTypeLabels.getOrDefault(placType, placType),
                asString(row.get("DUEDATE")),
                asString(row.get("PLACAMOUNT")),
                asString(row.get("TASKCATEGORYNAME")));
    }

    private Map<String, String> placTypeLabelMap() {
        Map<String, String> labels = new LinkedHashMap<>();
        for (OptionItem item : toOptions(enumLoader.loadByName("outTypeList"))) {
            labels.put(item.value(), item.label());
        }
        return labels;
    }

    private List<OptionItem> toOptions(EnumLoader.EnumData enumData) {
        if (enumData == null || enumData.getData() == null) {
            return List.of();
        }
        List<OptionItem> items = new ArrayList<>();
        for (EnumLoader.EnumEntry entry : enumData.getData()) {
            String value = WcsStrings.blankToNull(entry.id());
            if (value == null) {
                continue;
            }
            items.add(new OptionItem(value, WcsStrings.firstNonBlank(entry.value(), value)));
        }
        return items;
    }

    private void requireRegion(String regionCode) {
        if (!StringUtils.hasText(regionCode)) {
            throw new WcsException("AMOUNT_TYPE_MODIFY_REGION_REQUIRED", "区域代码不能为空，请确认已分配专员处理区域！");
        }
    }

    private String requirePlacType(String placType) {
        String normalized = WcsStrings.blankToNull(placType);
        if (normalized == null || !PLAC_TYPES.contains(normalized)) {
            throw new WcsException("AMOUNT_TYPE_MODIFY_INVALID_TYPE", "请选择有效的委外金额类型");
        }
        return normalized;
    }

    private String normalizeScope(String selectScope) {
        String normalized = WcsStrings.blankToNull(selectScope);
        if (normalized == null) {
            return "PAGE";
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if (!SELECTABLE_SCOPES.contains(upper)) {
            throw new WcsException("AMOUNT_TYPE_MODIFY_INVALID_SCOPE", "不支持的选择范围");
        }
        return upper;
    }

    private List<String> normalizeCaseIds(List<String> caseIds) {
        if (caseIds == null) {
            return List.of();
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String caseId : caseIds) {
            String value = WcsStrings.blankToNull(caseId);
            if (value != null) {
                normalized.add(value);
            }
        }
        return List.copyOf(normalized);
    }

    private int normalizePageIndex(Integer pageIndex) {
        return pageIndex == null || pageIndex < 1 ? 1 : pageIndex;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 200);
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(' ');
        params.addValue(paramName, normalized);
    }

    private void addText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null) {
            return;
        }
        String op = normalizeTextOperator(operator);
        if ("in".equals(op)) {
            List<String> values = splitValues(normalized);
            if (values.isEmpty()) {
                return;
            }
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(") ");
            params.addValue(paramName, values);
        } else if ("like".equals(op)) {
            sql.append(" and ").append(column).append(" like :").append(paramName).append(' ');
            params.addValue(paramName, "%" + normalized + "%");
        } else {
            sql.append(" and ").append(column).append(" = :").append(paramName).append(' ');
            params.addValue(paramName, normalized);
        }
    }

    private void addDate(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null) {
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(normalized, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new WcsException("AMOUNT_TYPE_MODIFY_BAD_DATE", "日期格式应为 yyyy-MM-dd");
        }
        String op = normalizeCompareOperator(operator);
        sql.append(" and trunc(").append(column).append(") ").append(op).append(" :").append(paramName).append(' ');
        params.addValue(paramName, Date.valueOf(date));
    }

    private String normalizeTextOperator(String operator) {
        String op = WcsStrings.blankToNull(operator);
        if (op == null) {
            return "=";
        }
        String lower = op.toLowerCase(Locale.ROOT);
        if ("like".equals(lower) || "in".equals(lower) || "=".equals(lower)) {
            return lower;
        }
        return "=";
    }

    private String normalizeCompareOperator(String operator) {
        String op = WcsStrings.blankToNull(operator);
        if (op == null) {
            return "=";
        }
        if ("<=".equals(op) || ">=".equals(op) || "=".equals(op) || "<".equals(op) || ">".equals(op)) {
            return op;
        }
        return "=";
    }

    private List<String> splitValues(String raw) {
        String[] parts = raw.split("[,;\\s]+");
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (String part : parts) {
            String value = WcsStrings.blankToNull(part);
            if (value != null) {
                values.add(value);
            }
        }
        return List.copyOf(values);
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        String text = WcsStrings.blankToNull(String.valueOf(value));
        return text == null ? null : Integer.valueOf(text);
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal nullToZero(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value);
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        return nullToZero(value).setScale(2, RoundingMode.HALF_UP);
    }

    private int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return Integer.MIN_VALUE;
        }
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }
}
