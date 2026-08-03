package com.worldline.wcs.web.outsource.casedefer.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.WfProcInst;
import com.worldline.wcs.base.jpa.proc.WfProcInstRepository;
import com.worldline.wcs.base.jpa.proc.WfTrace;
import com.worldline.wcs.base.jpa.proc.WfTraceRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.CaseDeferRow;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.OptionItem;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.PreApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.SelectionRequest;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包延案菜单服务：承接查询、延案日期校验、发起延案审批流程。
 * 审批通过后的实际改期落在独立待办菜单，不在本服务内处理。
 */
@Service
public class CaseDeferService {

    private static final String PROC_OUTSOURCE_DEFER = "OUTSOURCE_DEFER";
    private static final String PROC_ALIVE = "0";
    private static final String HANDLE_APPROVED = "0";
    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    private static final String PARAM_OUT_DEFER_CHECK = "OUT_DEFER_CHECK";
    private static final String SELECT_ALL = "all";
    private static final String SELECT_SELECTED = "selected";
    private static final int TITLE_MAX_LEN = 90;
    private static final int REASON_MAX_LEN = 500;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Map<String, String> ORDER_FIELD_MAP = Map.of(
            "dueDate", "oc.DUE_DATE");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;
    private final SystemParamLookupService systemParamLookupService;
    private final SystemBusinessDateService businessDateService;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final NodeDefRepository nodeDefRepository;
    private final WfProcInstRepository wfProcInstRepository;
    private final WfTraceRepository wfTraceRepository;

    public CaseDeferService(
            NamedParameterJdbcTemplate jdbcTemplate,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService,
            SystemParamLookupService systemParamLookupService,
            SystemBusinessDateService businessDateService,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            CaseSumNewRepository caseSumNewRepository,
            NodeDefRepository nodeDefRepository,
            WfProcInstRepository wfProcInstRepository,
            WfTraceRepository wfTraceRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
        this.systemParamLookupService = systemParamLookupService;
        this.businessDateService = businessDateService;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.nodeDefRepository = nodeDefRepository;
        this.wfProcInstRepository = wfProcInstRepository;
        this.wfTraceRepository = wfTraceRepository;
    }

    /**
     * 加载查询页选项与当前用户上下文。
     * 排除区域：当前用户岗位未分配的外包专员区域，前端需从区域下拉中移除。
     */
    @Transactional(readOnly = true)
    public OptionsResponse options() {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        Map<String, List<OptionItem>> options = new LinkedHashMap<>();
        options.put("agentList", toOptions(enumLoader.loadByName("agentList")));
        options.put("taskTypeName", toOptions(enumLoader.loadByName("taskTypeName")));
        // 区域下拉先取全量，再按 excludedRegionCodes 过滤，避免误展示无权限区域。
        List<String> excluded = loadExcludedRegionCodes(ctx.userId(), ctx.positionId());
        Set<String> excludedSet = new HashSet<>(excluded);
        List<OptionItem> regions = toOptions(enumLoader.loadByName("cityRegionList")).stream()
                .filter(item -> item.value() != null && !excludedSet.contains(item.value()))
                .toList();
        options.put("cityRegionList", regions);
        options.put("orderFields", List.of(new OptionItem("dueDate", "退案日期")));
        options.put("orderSort", List.of(
                new OptionItem("asc", "升序"),
                new OptionItem("desc", "倒序")));
        return new OptionsResponse(ctx.userId(), ctx.positionId(), excluded, options);
    }

    /**
     * 分页查询可延案的外包案件（非 SME、状态 A）。
     */
    @Transactional(readOnly = true)
    public QueryResponse query(QueryRequest request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        QueryRequest payload = request == null ? new QueryRequest() : request;
        requireRegion(payload.getRegionCde());
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : Math.min(payload.getSize(), 200);

        QueryParts parts = buildQueryParts(payload, ctx.userId(), ctx.positionId());
        long total = queryCount(parts.baseSql(), parts.params());
        Set<String> onWayCaseIds = loadOnWayCaseIds();
        List<CaseDeferRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size).stream()
                .map(row -> toRow(row, onWayCaseIds))
                .toList();
        return new QueryResponse(rows, total, page, size);
    }

    /**
     * 延案申请前校验：延案日期必须落在外包公司合同有效期内，且至少选中一笔可申请案件。
     */
    @Transactional(readOnly = true)
    public CheckResponse check(SelectionRequest request) {
        LocalDate prolongDate = parseProlongDate(request == null ? null : request.getProlongDate());
        ensureAfterToday(prolongDate);
        List<String> caseIds = resolveSelectableCaseIds(request);
        if (caseIds.isEmpty()) {
            return new CheckResponse(false, "请选择合同！");
        }
        String invalidMessage = validatePartnerDate(caseIds, prolongDate);
        if (invalidMessage != null) {
            return new CheckResponse(false, invalidMessage);
        }
        return new CheckResponse(true, "Y");
    }

    /**
     * 打开申请弹窗：返回复核人候选（岗位取系统参数 OUT_DEFER_CHECK）。
     */
    @Transactional(readOnly = true)
    public PreApplyResponse preApply(SelectionRequest request) {
        CheckResponse check = check(request);
        if (!check.passed()) {
            throw new WcsException("CASE_DEFER_CHECK_FAILED", check.message());
        }
        List<String> caseIds = resolveSelectableCaseIds(request);
        String checkPositionId = WcsValidation.requireText(
                systemParamLookupService.getParamValue(PARAM_OUT_DEFER_CHECK),
                "CASE_DEFER_PARAM_MISSING",
                "系统参数 OUT_DEFER_CHECK 未配置");
        List<OptionItem> approvers = loadUsersByPosition(checkPositionId);
        if (approvers.isEmpty()) {
            throw new WcsException("CASE_DEFER_NO_APPROVER", "复核岗位下没有可用用户");
        }
        return new PreApplyResponse(
                request.getProlongDate().trim(),
                caseIds,
                approvers);
    }

    /**
     * 提交延案申请：按案件逐笔启动 OUTSOURCE_DEFER 流程。
     * 延案日期写入流程 memo；申请岗位写入申请节点 trace.memo，供审批通过后回写使用。
     */
    @Transactional
    public ApplyResponse apply(ApplyRequest request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        SelectionRequest selection = toSelection(request);
        CheckResponse check = check(selection);
        if (!check.passed()) {
            throw new WcsException("CASE_DEFER_CHECK_FAILED", check.message());
        }
        String approver = WcsValidation.requireText(
                request == null ? null : request.getApprover(),
                "CASE_DEFER_BAD_REQUEST",
                "复核人不可为空");
        String reason = WcsStrings.blankToNull(request == null ? null : request.getDeferReason());
        if (reason != null && reason.length() > REASON_MAX_LEN) {
            throw new WcsException("CASE_DEFER_BAD_REQUEST", "备注不能超过500个字符");
        }
        String checkPositionId = WcsValidation.requireText(
                systemParamLookupService.getParamValue(PARAM_OUT_DEFER_CHECK),
                "CASE_DEFER_PARAM_MISSING",
                "系统参数 OUT_DEFER_CHECK 未配置");
        // 复核人必须属于配置岗位，防止前端伪造审批人。
        Set<String> allowed = loadUsersByPosition(checkPositionId).stream()
                .map(OptionItem::value)
                .collect(Collectors.toSet());
        if (!allowed.contains(approver)) {
            throw new WcsException("CASE_DEFER_BAD_REQUEST", "请选择有效的复核人");
        }

        List<String> caseIds = resolveSelectableCaseIds(selection);
        String prolongDate = request.getProlongDate().trim();
        List<NodeDef> nodes = nodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(List.of(PROC_OUTSOURCE_DEFER));
        if (nodes.size() < 2) {
            throw new WcsException("CASE_DEFER_PROC_DEF_MISSING", "未找到外包延案审批流程节点定义");
        }
        NodeDef firstNode = nodes.get(0);
        NodeDef nextNode = nodes.get(1);
        java.util.Date businessTime = java.util.Date.from(
                businessDateService
                        .businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)
                        .atZone(ZoneId.systemDefault())
                        .toInstant());

        int applied = 0;
        for (String caseId : caseIds) {
            CaseSumNew caseSum = caseSumNewRepository.findById(caseId)
                    .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在: " + caseId));
            String customer = WcsStrings.firstNonBlank(
                    caseSum.getBusinessPartnerName(), caseSum.getContractNo(), caseId);
            String title = truncateTitle("关于[" + customer + "]外包延案的申请");
            String contractNo = WcsStrings.firstNonBlank(caseSum.getContractNo(), "");

            String procInstId = WcsIds.newUuidHex();
            WfProcInst procInst = new WfProcInst();
            procInst.setProcInstId(procInstId);
            procInst.setProcDefKey(PROC_OUTSOURCE_DEFER);
            procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
            procInst.setTitle(title);
            procInst.setCaseId(caseId);
            procInst.setContractNo(contractNo);
            procInst.setCurrentUser(approver);
            procInst.setCurrentPosition(checkPositionId);
            procInst.setStatus(PROC_ALIVE);
            procInst.setApplyMan(ctx.userId());
            procInst.setCreateDate(businessTime);
            procInst.setLastApproveDate(businessTime);
            // memo 存延案日期，审批通过时据此回写退案日期。
            procInst.setMemo(prolongDate);
            wfProcInstRepository.save(procInst);

            WfTrace trace = new WfTrace();
            trace.setTraceId(WcsIds.newUuidHex());
            trace.setProcInstId(procInstId);
            trace.setNodeDefKey(firstNode.getNodeDefKey());
            trace.setNodeDefName(WcsStrings.firstNonBlank(firstNode.getNodeDefNameCn(), firstNode.getNodeDefKey()));
            trace.setHandleUser(ctx.userId());
            trace.setHandleTime(businessTime);
            trace.setHandleResult(HANDLE_APPROVED);
            trace.setCaseId(caseId);
            trace.setComments(reason);
            // 申请岗位写入 memo，审批落地时作为操作岗位。
            trace.setMemo(ctx.positionId());
            wfTraceRepository.save(trace);
            applied++;
        }
        return new ApplyResponse(applied);
    }

    private SelectionRequest toSelection(ApplyRequest request) {
        SelectionRequest selection = new SelectionRequest();
        if (request != null) {
            selection.setSelectMode(request.getSelectMode());
            selection.setCaseIds(request.getCaseIds());
            selection.setProlongDate(request.getProlongDate());
            selection.setQuery(request.getQuery());
        }
        return selection;
    }

    private List<String> resolveSelectableCaseIds(SelectionRequest request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        String mode = normalizeSelectMode(request == null ? null : request.getSelectMode());
        Set<String> onWay = loadOnWayCaseIds();
        if (SELECT_ALL.equals(mode)) {
            QueryRequest query = request.getQuery() == null ? new QueryRequest() : request.getQuery();
            requireRegion(query.getRegionCde());
            QueryParts parts = buildQueryParts(query, ctx.userId(), ctx.positionId());
            List<String> allCaseIds = jdbcTemplate.query(
                    "select caseId from (" + parts.baseSql() + parts.orderBy() + ")",
                    parts.params(),
                    (rs, rowNum) -> rs.getString("caseId"));
            return allCaseIds.stream()
                    .filter(StringUtils::hasText)
                    .filter(id -> !onWay.contains(id))
                    .distinct()
                    .toList();
        }
        List<String> raw = request == null || request.getCaseIds() == null ? List.of() : request.getCaseIds();
        return raw.stream()
                .map(WcsStrings::blankToNull)
                .filter(Objects::nonNull)
                .filter(id -> !onWay.contains(id))
                .collect(Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .toList();
    }

    private String validatePartnerDate(List<String> caseIds, LocalDate prolongDate) {
        if (caseIds.isEmpty()) {
            return null;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("caseIds", caseIds)
                .addValue("prolongDate", Date.valueOf(prolongDate));
        // 对齐旧 CheckDefer：按外包案件岗位关联外包公司合同期。
        List<String> invalidContractNos = jdbcTemplate.query(
                """
                        select cc.CONTRACT_NO as contractNo
                          from CM_CASE_SUM cc
                          join PM_OUTSOURCE_CASE oc on oc.CASE_ID = cc.CASE_ID
                          join BD_AGENT_INFOMATION ai on ai.POSITION_ID = oc.POSITION_ID
                         where oc.CASE_ID in (:caseIds)
                           and (ai.partner_Start_Date is null
                                or ai.partner_End_Date is null
                                or :prolongDate < trunc(ai.partner_Start_Date)
                                or :prolongDate > trunc(ai.partner_End_Date))
                        """,
                params,
                (rs, rowNum) -> rs.getString("contractNo"));
        if (invalidContractNos.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder("以下合同号：");
        for (String contractNo : invalidContractNos) {
            if (StringUtils.hasText(contractNo)) {
                sb.append(contractNo).append(";");
            }
        }
        sb.append("退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
        return sb.toString();
    }

    private QueryParts buildQueryParts(QueryRequest request, String userId, String positionId) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("userId", userId);
        params.addValue("positionId", positionId);

        StringBuilder sql = new StringBuilder("""
                select oc.TASK_ID as taskId,
                       cc.CASE_ID as caseId,
                       cr.REGION_NAME as regionName,
                       cc.CITY_NME as cityNme,
                       cc.STATE_NME as stateNme,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       cc.CONTRACT_NO as contractNo,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                       ai.AGENT_NAME as agentName,
                       oc.HAND as hand,
                       to_char(oc.PLAC_DATE, 'yyyy-MM-dd') as placDate,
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

        addEqual(sql, params, "ai.AGENT_ID", "agentId", request.getAgentId());
        addEqual(sql, params, "oc.TASK_CATEGORY_ID", "taskCategoryId", request.getTaskCategoryId());
        addDate(sql, params, "oc.DUE_DATE", "dueDate1", request.getDueDate1(), request.getDueDate1Operator());
        addDate(sql, params, "oc.DUE_DATE", "dueDate2", request.getDueDate2(), request.getDueDate2Operator());
        addEqual(sql, params, "cc.CASE_ID", "caseId", request.getCaseId());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr", request.getVehicleRegNbr(), request.getVehicleRegNbrOperator());
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName", request.getBusinessPartnerName(),
                request.getBusinessPartnerNameOperator());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo", request.getContractNo(), request.getContractNoOperator());
        addText(sql, params, "cc.CITY_NME", "cityNme", request.getCityNme(), request.getCityNmeOperator());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());
        addEqual(sql, params, "cc.REGION_CDE", "regionCde", request.getRegionCde());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    private String buildOrderBy(QueryRequest request) {
        String orderBy = WcsStrings.blankToNull(request.getOrderBy());
        String field = orderBy == null ? "oc.DUE_DATE" : ORDER_FIELD_MAP.getOrDefault(orderBy, "oc.DUE_DATE");
        String sort = "desc".equalsIgnoreCase(WcsStrings.blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + field + " " + sort + ", cc.CASE_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(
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
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private CaseDeferRow toRow(Map<String, Object> row, Set<String> onWayCaseIds) {
        String caseId = asString(row.get("CASEID"));
        return new CaseDeferRow(
                asString(row.get("TASKID")),
                caseId,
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
                asString(row.get("TASKCATEGORYNAME")),
                caseId != null && onWayCaseIds.contains(caseId));
    }

    private Set<String> loadOnWayCaseIds() {
        return new HashSet<>(wfProcInstRepository.findCaseIdsByProcDefKeyAndStatus(PROC_OUTSOURCE_DEFER, PROC_ALIVE));
    }

    private List<String> loadExcludedRegionCodes(String userId, String positionId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId)
                .addValue("taskCategory", CASE_TYPE_OUTSRC);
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
                params,
                (rs, rowNum) -> rs.getString("regionCode"));
    }

    private List<OptionItem> loadUsersByPosition(String positionId) {
        Map<String, OptionItem> options = new LinkedHashMap<>();
        for (UserPosition userPosition : userPositionRepository.findByPositionIdOrderByUserId(positionId)) {
            String userId = WcsStrings.blankToNull(userPosition.getUserId());
            if (userId == null || options.containsKey(userId)) {
                continue;
            }
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                continue;
            }
            String label = WcsStrings.firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), userId);
            options.put(userId, new OptionItem(userId, label));
        }
        return List.copyOf(options.values());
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

    private void requireRegion(String regionCde) {
        if (!StringUtils.hasText(regionCde)) {
            throw new WcsException("CASE_DEFER_REGION_REQUIRED", "区域代码不能为空，请确认已分配专员处理区域！");
        }
    }

    private LocalDate parseProlongDate(String raw) {
        String value = WcsValidation.requireText(raw, "CASE_DEFER_BAD_REQUEST", "延案日期不可为空");
        try {
            return LocalDate.parse(value.trim(), DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new WcsException("CASE_DEFER_BAD_REQUEST", "延案日期格式应为 yyyy-MM-dd");
        }
    }

    private void ensureAfterToday(LocalDate prolongDate) {
        LocalDate today = LocalDate.now();
        if (!prolongDate.isAfter(today)) {
            throw new WcsException("CASE_DEFER_BAD_REQUEST", "延案日期必须大于当前日期");
        }
    }

    private String normalizeSelectMode(String mode) {
        String normalized = WcsStrings.blankToNull(mode);
        if (normalized == null || SELECT_SELECTED.equalsIgnoreCase(normalized) || "_page".equalsIgnoreCase(normalized)) {
            return SELECT_SELECTED;
        }
        if (SELECT_ALL.equalsIgnoreCase(normalized) || "_all".equalsIgnoreCase(normalized)) {
            return SELECT_ALL;
        }
        return SELECT_SELECTED;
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
            throw new WcsException("CASE_DEFER_BAD_REQUEST", "日期格式应为 yyyy-MM-dd");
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
        List<String> values = new ArrayList<>();
        for (String part : raw.split("[,;\\s]+")) {
            String value = WcsStrings.blankToNull(part);
            if (value != null) {
                values.add(value);
            }
        }
        return values;
    }

    private String truncateTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.length() <= TITLE_MAX_LEN ? title : title.substring(0, TITLE_MAX_LEN);
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }
}
