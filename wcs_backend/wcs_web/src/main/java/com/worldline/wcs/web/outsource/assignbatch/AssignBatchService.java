package com.worldline.wcs.web.outsource.assignbatch;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agent.AgentInfomation;
import com.worldline.wcs.base.jpa.agent.AgentInfomationRepository;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfo;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.fieldcity.CityCode;
import com.worldline.wcs.base.jpa.fieldcity.CityCodeRepository;
import com.worldline.wcs.base.jpa.fieldcity.StateCode;
import com.worldline.wcs.base.jpa.fieldcity.StateCodeRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCity;
import com.worldline.wcs.base.jpa.outsource.OutsourceCityRepository;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegion;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSendRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.service.MessageManageService;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignErrorItem;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.AssignResultRow;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CancelAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CheckAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CheckAssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CityOption;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.DownloadRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.OptionItem;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.PreAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.PreAssignResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.RegionQueryResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.RegionRow;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultOptionsResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultQueryRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultQueryResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.ResultRow;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdateDueDateBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdateDueDateRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePlacTypeResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionBatchRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionBatchResponse;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionRequest;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 批量外包派案业务服务。
 * <p>
 * 负责区域汇总、预派案、结果筛选、三要素调整、派案校验/确认、取消与导出。
 * 区域权限条件对齐旧 OutSourceHelper.addRegionCndt（外包案型）。
 */
@Service
public class AssignBatchService {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final SimpleDateFormat DAY_SDF = new SimpleDateFormat("yyyy-MM-dd");
    private static final Object ASSIGN_LOCK = new Object();

    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;
    private final SystemBusinessDateService businessDateService;
    private final OutsourceCaseRepository outsourceCaseRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final AgentInfomationRepository agentInfomationRepository;
    private final AgentCommissionInfoRepository agentCommissionInfoRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final RuTaskRepository ruTaskRepository;
    private final PositionRepository positionRepository;
    private final CityRegionRepository cityRegionRepository;
    private final StateCodeRepository stateCodeRepository;
    private final CityCodeRepository cityCodeRepository;
    private final OutsourceCityRepository outsourceCityRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final MessageManageService messageManageService;

    public AssignBatchService(
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            EnumLoader enumLoader,
            SystemBusinessDateService businessDateService,
            OutsourceCaseRepository outsourceCaseRepository,
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            AgentInfomationRepository agentInfomationRepository,
            AgentCommissionInfoRepository agentCommissionInfoRepository,
            TaskCategoryRepository taskCategoryRepository,
            RuTaskRepository ruTaskRepository,
            PositionRepository positionRepository,
            CityRegionRepository cityRegionRepository,
            StateCodeRepository stateCodeRepository,
            CityCodeRepository cityCodeRepository,
            OutsourceCityRepository outsourceCityRepository,
            WriteoffsRepository writeoffsRepository,
            MessageManageService messageManageService) {
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
        this.businessDateService = businessDateService;
        this.outsourceCaseRepository = outsourceCaseRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.agentInfomationRepository = agentInfomationRepository;
        this.agentCommissionInfoRepository = agentCommissionInfoRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.positionRepository = positionRepository;
        this.cityRegionRepository = cityRegionRepository;
        this.stateCodeRepository = stateCodeRepository;
        this.cityCodeRepository = cityCodeRepository;
        this.outsourceCityRepository = outsourceCityRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.messageManageService = messageManageService;
    }

    public record ExportResult(String fileName, byte[] content) {
    }

    /**
     * 区域汇总：PRE_OUTSOC 未关闭任务按区域聚合，排除已有未关闭 PRE_LITIGA 的案件。
     */
    @Transactional(readOnly = true)
    public RegionQueryResponse queryRegions() {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();

        StringBuilder sql = new StringBuilder("""
                select cc.region_cde as REGION, count(0) as COUNT, sum(cc.total_od_amt) as AMOUNT
                  from cm_case_sum cc, th_ru_task tt
                 where cc.case_id = tt.case_id
                   and cc.sme_flag = 'N'
                   and tt.task_category_id = :preOut
                   and tt.case_id not in (
                        select case_id from th_ru_task
                         where task_category_id = :preLit and closed_time is null)
                   and tt.closed_time is null
                """);
        MapSqlParameterSource params = baseRegionParams(userId, positionId);
        appendRegionCondition(sql, params, "cc", "tt", false);
        sql.append(" group by cc.region_cde");

        List<RegionRow> regions = jdbcTemplate.query(sql.toString(), params, (rs, i) ->
                new RegionRow(
                        rs.getString("REGION"),
                        rs.getLong("COUNT"),
                        rs.getBigDecimal("AMOUNT")));
        return new RegionQueryResponse(regions, countPreAssigned(userId, positionId));
    }

    /**
     * 结果页选项：区域、省份、城市、外包类型、可派外包岗位。
     */
    @Transactional(readOnly = true)
    public ResultOptionsResponse resultOptions() {
        validateBatchAuth();
        List<OptionItem> regions = cityRegionRepository.findAll().stream()
                .sorted(Comparator.comparing(r -> nullToEmpty(r.getRegionCode())))
                .map(r -> new OptionItem(r.getRegionCode(), firstNonBlank(r.getRegionName(), r.getRegionCode())))
                .toList();
        List<OptionItem> states = stateCodeRepository.findAll().stream()
                .sorted(Comparator.comparing(s -> nullToEmpty(s.getStateCde())))
                .map(s -> new OptionItem(s.getStateCde(), firstNonBlank(s.getStateNme(), s.getStateCde())))
                .toList();
        List<CityOption> cities = cityCodeRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((CityCode c) -> nullToEmpty(c.getStateCde()))
                        .thenComparing(c -> nullToEmpty(c.getCityCde())))
                .map(c -> new CityOption(
                        c.getStateCde(),
                        c.getCityCde(),
                        firstNonBlank(c.getCityNme(), c.getCityCde())))
                .toList();
        List<OptionItem> placTypes = enumLoader.loadByName(AssignBatchConstants.OUT_TYPE_ENUM).getData().stream()
                .map(item -> new OptionItem(item.id(), item.value()))
                .toList();
        return new ResultOptionsResponse(regions, states, cities, placTypes, loadOutsourcePositions());
    }

    /**
     * 预派案：按区域拉取 PRE_OUTSOC 案件，写入/更新外包预派记录。
     * <p>
     * 目标队列与外包类型：旧系统依赖 calcOutDistCaseRule / calcOutTypeRule；
     * 新系统在规则运行时未接通前，使用手别映射到 OUTSR_COLL 队列，外包类型默认 O（结果页可改）。
     * 岗位：按 CT_OUTSOURCE_CITY 对应手别权重选取（简化旧权重决策器）。
     */
    @Transactional
    public PreAssignResponse preAssign(PreAssignRequest request) {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        String regionCode = requireText(request == null ? null : request.regionCode(), "请选择要派的案件区域");
        Date dueDate = parseDueDate(request == null ? null : request.dueDate());

        List<Map<String, Object>> caseRows = loadPreAssignCandidates(userId, positionId, regionCode);
        Map<String, TaskCategory> categoryByHand = loadOutsourceCategoriesByHand();
        Map<String, String> agentByPosition = loadAgentPositionMap();
        Map<String, Integer> positionLoad = new HashMap<>();
        List<AssignErrorItem> errors = new ArrayList<>();

        for (Map<String, Object> row : caseRows) {
            String caseId = asString(row.get("CASEID"));
            String taskId = asString(row.get("TASKID"));
            String cityCde = asString(row.get("CITYCDE"));
            Integer overdueDD = asInteger(row.get("OVERDUEDD"));
            CaseSumNew caseSum = caseSumNewRepository.findById(caseId).orElse(null);
            if (caseSum == null) {
                errors.add(new AssignErrorItem("CASE_NOT_FOUND", "案件号:" + caseId));
                continue;
            }
            // 手别近似：逾期天数落档 -> 目标外包队列 hand（完整规则引擎暂缓）
            String hand = resolveHandByOverdue(overdueDD);
            TaskCategory targetCat = categoryByHand.get(hand);
            if (targetCat == null) {
                errors.add(new AssignErrorItem(
                        "UNMATCHED_TASKCATEGORY",
                        "合同号:" + caseSum.getContractNo() + " 案件号:" + caseId));
                continue;
            }
            String assigneePosition = pickOutsourcePosition(cityCde, hand, positionLoad);
            if (!StringUtils.hasText(assigneePosition)) {
                errors.add(new AssignErrorItem(
                        "UNMATCHED_POSITION",
                        "队列信息:[" + targetCat.getTaskCategoryId() + "]"
                                + targetCat.getTaskCategoryNameCn()
                                + " 合同号:" + caseSum.getContractNo()
                                + " 案件号:" + caseId));
                continue;
            }
            String agentId = agentByPosition.get(assigneePosition);
            if (!StringUtils.hasText(agentId)) {
                errors.add(new AssignErrorItem(
                        "UNMATCHED_AGENT",
                        "岗位编号:" + assigneePosition
                                + " 合同号:" + caseSum.getContractNo()
                                + " 案件号:" + caseId));
                continue;
            }
            List<ContractSum> contracts = contractSumRepository.findByCaseId(caseId).stream()
                    .filter(c -> outsourceCaseRepository.findFirstByContractNo(c.getContractNo())
                            .map(oc -> !AssignBatchConstants.STATUS_ASSIGNING.equals(oc.getStatus()))
                            .orElse(true))
                    .toList();
            // 优先按合同表查未在派合同；空则用案件合同号兜底一条
            if (contracts.isEmpty()) {
                ContractSum fallback = contractSumRepository.findFirstByCaseIdAndContractNo(
                                caseId, caseSum.getContractNo())
                        .orElseGet(() -> {
                            ContractSum cs = new ContractSum();
                            cs.setCaseId(caseId);
                            cs.setContractNo(caseSum.getContractNo());
                            cs.setTotalOdAmt(caseSum.getTotalOdAmt());
                            cs.setOverdueDD(caseSum.getOverdueDD());
                            cs.setWriteOffFlag(caseSum.getWriteOffFlag());
                            cs.setRiskLevel(caseSum.getRiskLevel());
                            return cs;
                        });
                contracts = List.of(fallback);
            }
            for (ContractSum contract : contracts) {
                upsertPreOutsourceCase(
                        contract, caseSum, dueDate, targetCat,
                        assigneePosition, agentId, userId, positionId, taskId);
            }
            positionLoad.merge(assigneePosition, 1, Integer::sum);
        }
        return new PreAssignResponse(errors, countPreAssigned(userId, positionId));
    }

    /**
     * 分页查询预派案结果，筛选条件对齐旧 getConditionClause。
     */
    @Transactional(readOnly = true)
    public ResultQueryResponse queryResult(ResultQueryRequest request) {
        validateBatchAuth();
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        ResultQueryRequest q = request == null ? new ResultQueryRequest(
                1, 20, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null) : request;
        int page = q.page() == null || q.page() < 1 ? 1 : q.page();
        int size = q.size() == null || q.size() < 1 ? 20 : q.size();

        StringBuilder sql = new StringBuilder("""
                select o.case_id as caseId,
                       o.contract_no as contractNo,
                       csn.state_nme as stateNme,
                       csn.business_partner_nme as customerName,
                       o.task_category_id as taskCategoryId,
                       csn.overdue_dd as overdueDD,
                       o.plac_type as placType,
                       o.plac_amount as placAmount,
                       o.position_id as positionId,
                       p.position_name as positionName,
                       csn.abs_flag as absFlag,
                       o.due_date as dueDate,
                       o.hand as hand
                  from pm_outsource_case o
                  join th_ru_task task on o.task_id = task.task_id
                  join cm_case_sum csn on o.contract_no = csn.contract_no
                  join sm_position p on o.position_id = p.position_id
                 where task.closed_time is null
                   and task.case_id not in (
                        select rt.case_id from th_ru_task rt
                         where rt.task_category_id = :preLit and rt.closed_time is null)
                   and csn.sme_flag = 'N'
                   and o.status = :statusPre
                """);
        MapSqlParameterSource params = baseRegionParams(userId, positionId);
        params.addValue("preLit", AssignBatchConstants.PRE_LITIGAT_CATEGORY);
        params.addValue("statusPre", AssignBatchConstants.STATUS_PRE);
        appendRegionCondition(sql, params, "csn", "task", false);
        appendResultFilters(sql, params, q);
        sql.append(" order by csn.overdue_dd desc");

        String countSql = "select count(0) from (" + sql + ")";
        Long total = jdbcTemplate.queryForObject(countSql, params, Long.class);
        long totalVal = total == null ? 0L : total;

        params.addValue("offset", (page - 1L) * size);
        params.addValue("limit", size);
        String pageSql = "select * from (" + sql + ") t offset :offset rows fetch next :limit rows only";

        Map<String, String> placTypeMap = placTypeMap();
        Map<String, String> categoryNames = taskCategoryRepository.findAll().stream()
                .collect(Collectors.toMap(
                        TaskCategory::getTaskCategoryId,
                        c -> firstNonBlank(c.getTaskCategoryNameCn(), c.getTaskCategoryId()),
                        (a, b) -> a));

        List<ResultRow> list = jdbcTemplate.query(pageSql, params, (rs, i) -> {
            String placType = rs.getString("PLACTYPE");
            String catId = rs.getString("TASKCATEGORYID");
            Date due = rs.getDate("DUEDATE");
            return new ResultRow(
                    rs.getString("CASEID"),
                    rs.getString("CONTRACTNO"),
                    rs.getString("STATENME"),
                    rs.getString("CUSTOMERNAME"),
                    catId,
                    categoryNames.getOrDefault(catId, catId),
                    asInteger(rs.getObject("OVERDUEDD")),
                    placType,
                    placTypeMap.getOrDefault(placType, placType),
                    rs.getBigDecimal("PLACAMOUNT"),
                    rs.getString("POSITIONID"),
                    rs.getString("POSITIONNAME"),
                    rs.getString("ABSFLAG"),
                    formatDay(due),
                    rs.getString("HAND"));
        });
        return new ResultQueryResponse(list, totalVal, page, size);
    }

    /** 单笔改岗位：岗位必须已绑定外包公司。 */
    @Transactional
    public void updatePosition(UpdatePositionRequest request) {
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String positionId = requireText(request == null ? null : request.positionId(), "岗位不能为空");
        String agentId = requireAgentId(positionId);
        OutsourceCase outCase = requirePreOutsourceCase(caseId);
        outCase.setPositionId(positionId);
        outCase.setAgentCode(agentId);
        outsourceCaseRepository.save(outCase);
    }

    /**
     * 批量改岗位：跳过历史最近一次派案同公司的案件，返回重复合同号。
     */
    @Transactional
    public UpdatePositionBatchResponse updatePositionBatch(UpdatePositionBatchRequest request) {
        validateBatchAuth();
        List<String> caseIds = requireCaseIds(request == null ? null : request.caseIds());
        String positionId = requireText(request == null ? null : request.positionId(), "岗位不能为空");
        String agentId = requireAgentId(positionId);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("agentId", agentId)
                .addValue("caseIds", caseIds);
        List<Map<String, Object>> repeats = jdbcTemplate.queryForList("""
                select case_id as CASE_ID, contract_no as CONTRACT_NO
                  from (
                    select case_id, contract_no, agent_code,
                           row_number() over (partition by case_id order by sys_plac_date desc) as rn
                      from pm_outsource_case_hs
                  ) subquery
                 where rn = 1
                   and agent_code = :agentId
                   and case_id in (:caseIds)
                """, params);

        Set<String> repeatedCaseIds = new HashSet<>();
        List<String> repeatedContractNos = new ArrayList<>();
        for (Map<String, Object> row : repeats) {
            repeatedCaseIds.add(asString(row.get("CASE_ID")));
            repeatedContractNos.add(asString(row.get("CONTRACT_NO")));
        }
        List<String> nonRepeated = caseIds.stream()
                .filter(id -> !repeatedCaseIds.contains(id))
                .toList();
        if (!nonRepeated.isEmpty()) {
            List<OutsourceCase> cases = outsourceCaseRepository.findByCaseIdIn(nonRepeated);
            for (OutsourceCase outCase : cases) {
                outCase.setPositionId(positionId);
                outCase.setAgentCode(agentId);
            }
            outsourceCaseRepository.saveAll(cases);
        }
        return new UpdatePositionBatchResponse(repeatedContractNos, nonRepeated);
    }

    /** 单笔改退案日期。 */
    @Transactional
    public void updateDueDate(UpdateDueDateRequest request) {
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        Date dueDate = parseDueDate(request == null ? null : request.dueDate());
        OutsourceCase outCase = requirePreOutsourceCase(caseId);
        outCase.setDueDate(dueDate);
        outsourceCaseRepository.save(outCase);
    }

    /** 批量改退案日期。 */
    @Transactional
    public void updateDueDateBatch(UpdateDueDateBatchRequest request) {
        validateBatchAuth();
        List<String> caseIds = requireCaseIds(request == null ? null : request.caseIds());
        Date dueDate = parseDueDate(request == null ? null : request.dueDate());
        List<OutsourceCase> cases = outsourceCaseRepository.findByCaseIdIn(caseIds);
        for (OutsourceCase outCase : cases) {
            outCase.setDueDate(dueDate);
        }
        outsourceCaseRepository.saveAll(cases);
    }

    /** 单笔改外包类型并按类型重算外包金额。 */
    @Transactional
    public UpdatePlacTypeResponse updatePlacType(UpdatePlacTypeRequest request) {
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String placType = requireText(request == null ? null : request.placType(), "外包类型不能为空");
        OutsourceCase outCase = requirePreOutsourceCase(caseId);
        CaseSumNew caseSum = caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
        ContractSum contract = contractSumRepository
                .findFirstByCaseIdAndContractNo(caseId, outCase.getContractNo())
                .orElseGet(() -> contractSumRepository.findFirstByContractNo(outCase.getContractNo()).orElse(null));
        BigDecimal placAmount = resolvePlacAmount(placType, caseSum, contract);
        outCase.setPlacType(placType);
        outCase.setPlacAmount(placAmount);
        outsourceCaseRepository.save(outCase);
        return new UpdatePlacTypeResponse(true, placAmount, null);
    }

    /** 批量改外包类型。 */
    @Transactional
    public void updatePlacTypeBatch(UpdatePlacTypeBatchRequest request) {
        validateBatchAuth();
        List<String> caseIds = requireCaseIds(request == null ? null : request.caseIds());
        String placType = requireText(request == null ? null : request.placType(), "外包类型不能为空");
        List<OutsourceCase> cases = outsourceCaseRepository.findByCaseIdIn(caseIds);
        for (OutsourceCase outCase : cases) {
            CaseSumNew caseSum = caseSumNewRepository.findById(outCase.getCaseId()).orElse(null);
            ContractSum contract = contractSumRepository
                    .findFirstByCaseIdAndContractNo(outCase.getCaseId(), outCase.getContractNo())
                    .orElse(null);
            BigDecimal placAmount = resolvePlacAmount(placType, caseSum, contract);
            outCase.setPlacType(placType);
            if (placAmount != null) {
                outCase.setPlacAmount(placAmount);
            }
        }
        outsourceCaseRepository.saveAll(cases);
    }

    /**
     * 派案前校验：退案日期须落在外包公司签约有效期内。
     */
    @Transactional(readOnly = true)
    public CheckAssignResponse checkAssign(CheckAssignRequest request) {
        String type = requireAssignType(request == null ? null : request.type());
        List<String> caseIds = request == null ? List.of() : nullToEmptyList(request.caseIds());
        if ("PART".equals(type) && caseIds.isEmpty()) {
            throw new WcsException("CASE_IDS_REQUIRED", "请选择要派的案件");
        }
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        List<Map<String, Object>> rows = loadAssignCandidates(userId, positionId, type, caseIds);
        StringBuilder bad = new StringBuilder("以下合同号：");
        boolean hasBad = false;
        for (Map<String, Object> row : rows) {
            Date dueDate = (Date) row.get("DUEDATE");
            Date start = (Date) row.get("PARTNERSTART");
            Date end = (Date) row.get("PARTNEREND");
            if (dueDate == null || start == null || end == null) {
                continue;
            }
            if (dueDate.before(start) || dueDate.after(end)) {
                bad.append(asString(row.get("CONTRACTNO"))).append(";");
                hasBad = true;
            }
        }
        if (!hasBad) {
            return new CheckAssignResponse(true, "Y");
        }
        return new CheckAssignResponse(
                false,
                bad + "退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
    }

    /**
     * 确认派案：同步锁防并发；关 PRE_OUTSOC 任务、开目标队列任务；写佣金快照；批量委案消息。
     */
    @Transactional
    public AssignResponse assign(AssignRequest request) {
        synchronized (ASSIGN_LOCK) {
            String type = requireAssignType(request == null ? null : request.type());
            List<String> caseIds = request == null ? List.of() : nullToEmptyList(request.caseIds());
            if ("PART".equals(type) && caseIds.isEmpty()) {
                throw new WcsException("CASE_IDS_REQUIRED", "请选择要派的案件");
            }
            String userId = currentRequestContextService.currentUserId();
            String positionId = currentRequestContextService.currentPositionId();
            List<Map<String, Object>> rows = loadAssignCandidates(userId, positionId, type, caseIds);
            if (rows.isEmpty()) {
                return new AssignResponse(List.of(), List.of());
            }

            Map<String, TaskCategory> categories = taskCategoryRepository.findAll().stream()
                    .collect(Collectors.toMap(TaskCategory::getTaskCategoryId, c -> c, (a, b) -> a));
            Map<String, String> placTypeMap = placTypeMap();
            List<String> assignedCaseIds = new ArrayList<>();
            List<OutsourceCase> successCases = new ArrayList<>();
            Map<String, Integer> positionStats = new LinkedHashMap<>();

            LocalDateTime bizNow = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
            Date bizDate = Date.from(bizNow.atZone(ZoneId.systemDefault()).toInstant());

            for (Map<String, Object> row : rows) {
                String caseId = asString(row.get("CASEID"));
                String outId = asString(row.get("OUTID"));
                String oldTaskId = asString(row.get("TASKID"));
                OutsourceCase outCase = outsourceCaseRepository.findById(outId)
                        .orElseGet(() -> outsourceCaseRepository.findFirstByCaseId(caseId).orElse(null));
                if (outCase == null) {
                    continue;
                }
                CaseSumNew caseSum = caseSumNewRepository.findById(caseId).orElse(null);
                ContractSum contract = contractSumRepository
                        .findFirstByContractNo(outCase.getContractNo())
                        .orElse(null);
                TaskCategory targetCat = categories.get(outCase.getTaskCategoryId());
                RuTask oldTask = ruTaskRepository.findById(oldTaskId).orElse(null);
                if (caseSum == null || contract == null || targetCat == null || oldTask == null
                        || oldTask.getClosedTime() != null) {
                    continue;
                }

                // 关闭预外包任务并新建目标队列任务（对齐 TaskEngineFactory.transferCase 最小字段集）
                jdbcTemplate.update("""
                        update th_ru_task
                           set last_update_time = :bizNow,
                               closed_time = :bizNow,
                               status = :status,
                               handler = :operator
                         where task_id = :taskId
                           and closed_time is null
                        """, new MapSqlParameterSource()
                        .addValue("bizNow", Timestamp.valueOf(bizNow))
                        .addValue("status", AssignBatchConstants.TASK_STATUS_CLOSED)
                        .addValue("operator", userId)
                        .addValue("taskId", oldTaskId));

                RuTask newTask = new RuTask();
                newTask.setTaskId(WcsIds.newUuidHex());
                newTask.setCaseId(caseId);
                newTask.setTaskCategoryId(targetCat.getTaskCategoryId());
                newTask.setTaskCategoryName(firstNonBlank(
                        targetCat.getTaskCategoryNameCn(), targetCat.getTaskCategoryId()));
                newTask.setPositionId(outCase.getPositionId());
                newTask.setUserId(outCase.getUserId());
                newTask.setCreateTime(bizDate);
                newTask.setLastUpdateTime(bizDate);
                newTask.setStatus(AssignBatchConstants.TASK_STATUS_NEW);
                newTask.setCreateType("M");
                newTask.setFollowUpPs(oldTask.getFollowUpPs());
                newTask.setTaskCategoryIdFrom(oldTask.getTaskCategoryId());
                ruTaskRepository.save(newTask);

                applyAssignAgentCase(outCase, caseSum, contract, newTask.getTaskId(), userId, bizDate);
                successCases.add(outCase);
                assignedCaseIds.add(caseId);
                positionStats.merge(outCase.getPositionId(), 1, Integer::sum);

                jdbcTemplate.update(
                        "delete from pm_temp_outsource_litiga where case_id = :caseId",
                        new MapSqlParameterSource("caseId", caseId));
            }

            sendBatchAssignMessages(positionStats);

            Map<String, String> categoryNames = categories.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> firstNonBlank(e.getValue().getTaskCategoryNameCn(), e.getKey())));
            Map<String, String> positionNames = positionRepository.findAllById(
                            successCases.stream().map(OutsourceCase::getPositionId).filter(Objects::nonNull).distinct().toList())
                    .stream()
                    .collect(Collectors.toMap(Position::getPositionId, Position::getPositionName, (a, b) -> a));

            List<AssignResultRow> resultRows = new ArrayList<>();
            for (OutsourceCase oc : successCases) {
                CaseSumNew cs = caseSumNewRepository.findById(oc.getCaseId()).orElse(null);
                resultRows.add(new AssignResultRow(
                        oc.getCaseId(),
                        oc.getContractNo(),
                        cs == null ? null : cs.getStateNme(),
                        cs == null ? null : cs.getBusinessPartnerName(),
                        categoryNames.getOrDefault(oc.getTaskCategoryId(), oc.getTaskCategoryId()),
                        placTypeMap.getOrDefault(oc.getPlacType(), oc.getPlacType()),
                        oc.getPlacAmount(),
                        positionNames.getOrDefault(oc.getPositionId(), oc.getPositionId()),
                        AssignBatchConstants.STATUS_ASSIGNING.equals(oc.getStatus())));
            }
            return new AssignResponse(resultRows, assignedCaseIds);
        }
    }

    /** 取消预派案：将勾选案件 status 置为 C。 */
    @Transactional
    public void cancelAssign(CancelAssignRequest request) {
        List<String> caseIds = requireCaseIds(request == null ? null : request.caseIds());
        List<OutsourceCase> cases = outsourceCaseRepository.findByCaseIdInAndStatus(
                caseIds, AssignBatchConstants.STATUS_PRE);
        for (OutsourceCase outCase : cases) {
            outCase.setStatus(AssignBatchConstants.STATUS_CANCEL);
        }
        outsourceCaseRepository.saveAll(cases);
    }

    /** 按派案 caseIds 导出结果 Excel。 */
    @Transactional(readOnly = true)
    public ExportResult download(DownloadRequest request) {
        List<String> caseIds = requireCaseIds(request == null ? null : request.caseIds());
        Map<String, String> placTypeMap = placTypeMap();
        Map<String, String> categoryNames = taskCategoryRepository.findAll().stream()
                .collect(Collectors.toMap(
                        TaskCategory::getTaskCategoryId,
                        c -> firstNonBlank(c.getTaskCategoryNameCn(), c.getTaskCategoryId()),
                        (a, b) -> a));
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select o.contract_no as contractNo,
                       csn.state_nme as stateNme,
                       csn.business_partner_nme as customerName,
                       o.task_category_id as taskCategoryId,
                       o.plac_type as placType,
                       o.plac_amount as placAmount,
                       p.position_name as positionName,
                       o.status as status
                  from pm_outsource_case o
                  join sm_position p on o.position_id = p.position_id
                  join cm_case_sum csn on o.contract_no = csn.contract_no
                 where o.case_id in (:caseIds)
                """, new MapSqlParameterSource("caseIds", caseIds));

        try (HSSFWorkbook wb = new HSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            HSSFSheet sheet = wb.createSheet("批量派案结果");
            String[] headers = {"合同号", "省份", "客户姓名", "任务队列ID", "外包类型", "外包金额", "岗位ID", "是否成功"};
            HSSFRow headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            int rowNum = 1;
            for (Map<String, Object> row : rows) {
                HSSFRow dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(asString(row.get("CONTRACTNO")));
                dataRow.createCell(1).setCellValue(asString(row.get("STATENME")));
                dataRow.createCell(2).setCellValue(asString(row.get("CUSTOMERNAME")));
                String catId = asString(row.get("TASKCATEGORYID"));
                dataRow.createCell(3).setCellValue(categoryNames.getOrDefault(catId, catId));
                String placType = asString(row.get("PLACTYPE"));
                dataRow.createCell(4).setCellValue(placTypeMap.getOrDefault(placType, placType));
                BigDecimal amt = (BigDecimal) row.get("PLACAMOUNT");
                dataRow.createCell(5).setCellValue(amt == null ? "" : amt.toPlainString());
                dataRow.createCell(6).setCellValue(asString(row.get("POSITIONNAME")));
                dataRow.createCell(7).setCellValue(
                        AssignBatchConstants.STATUS_ASSIGNING.equals(asString(row.get("STATUS"))) ? "Y" : "N");
            }
            wb.write(out);
            String fileName = "批量派案结果_" + DAY_FMT.format(java.time.LocalDate.now()) + ".xls";
            return new ExportResult(fileName, out.toByteArray());
        } catch (Exception ex) {
            throw new WcsException("ASSIGN_EXPORT_FAILED", "导出派案结果失败");
        }
    }

    // -------------------- 内部实现 --------------------

    private void validateBatchAuth() {
        String positionId = currentRequestContextService.currentPositionId();
        Integer count = jdbcTemplate.queryForObject("""
                select count(0)
                  from sm_role_model srm, sm_role_position srp
                 where srm.role_id = srp.role_id
                   and srp.position_id = :positionId
                   and srm.model_id = :modelId
                """, new MapSqlParameterSource()
                .addValue("positionId", positionId)
                .addValue("modelId", AssignBatchConstants.MENU_MODEL_ID), Integer.class);
        if (count == null || count <= 0) {
            throw new WcsException("ASSIGN_BATCH_FORBIDDEN", "警告：禁止越权操作[批量外包派案]");
        }
    }

    private int countPreAssigned(String userId, String positionId) {
        StringBuilder sql = new StringBuilder("""
                select count(0)
                  from pm_outsource_case po, th_ru_task tt, cm_case_sum cc
                 where po.task_id = tt.task_id
                   and po.case_id = cc.case_id
                   and cc.sme_flag = 'N'
                   and tt.case_id not in (
                        select case_id from th_ru_task
                         where task_category_id = :preLit and closed_time is null)
                   and tt.closed_time is null
                   and po.status = :statusPre
                """);
        MapSqlParameterSource params = baseRegionParams(userId, positionId);
        params.addValue("preLit", AssignBatchConstants.PRE_LITIGAT_CATEGORY);
        params.addValue("statusPre", AssignBatchConstants.STATUS_PRE);
        appendRegionCondition(sql, params, "cc", "tt", false);
        Integer count = jdbcTemplate.queryForObject(sql.toString(), params, Integer.class);
        return count == null ? 0 : count;
    }

    private List<Map<String, Object>> loadPreAssignCandidates(
            String userId, String positionId, String regionCode) {
        StringBuilder sql = new StringBuilder("""
                select cc.case_id as caseId,
                       tt.task_id as taskId,
                       cc.city_cde as cityCde,
                       cc.overdue_dd as overdueDD,
                       cc.contract_no as contractNo
                  from cm_case_sum cc, th_ru_task tt
                 where cc.case_id = tt.case_id
                   and tt.task_category_id = :preOut
                   and tt.case_id not in (
                        select case_id from th_ru_task
                         where task_category_id = :preLit and closed_time is null)
                   and cc.region_cde = :regionCode
                   and tt.closed_time is null
                   and cc.sme_flag = 'N'
                """);
        MapSqlParameterSource params = baseRegionParams(userId, positionId);
        params.addValue("regionCode", regionCode);
        appendRegionCondition(sql, params, "cc", "tt", false);
        return jdbcTemplate.queryForList(sql.toString(), params);
    }

    private List<Map<String, Object>> loadAssignCandidates(
            String userId, String positionId, String type, List<String> caseIds) {
        StringBuilder sql = new StringBuilder("""
                select csn.case_id as caseId,
                       csn.contract_no as contractNo,
                       o.id as outId,
                       o.task_id as taskId,
                       o.due_date as dueDate,
                       o.position_id as positionId,
                       ai.partner_start_date as partnerStart,
                       ai.partner_end_date as partnerEnd
                  from cm_case_sum csn
                  join pm_outsource_case o on csn.case_id = o.case_id
                  join th_ru_task t on o.task_id = t.task_id
                  join bd_agent_infomation ai on ai.position_id = o.position_id
                 where t.case_id not in (
                        select rt.case_id from th_ru_task rt
                         where rt.task_category_id = :preLit and rt.closed_time is null)
                   and o.status = :statusPre
                   and t.closed_time is null
                """);
        MapSqlParameterSource params = baseRegionParams(userId, positionId);
        params.addValue("preLit", AssignBatchConstants.PRE_LITIGAT_CATEGORY);
        params.addValue("statusPre", AssignBatchConstants.STATUS_PRE);
        appendRegionCondition(sql, params, "csn", "t", false);
        if ("PART".equals(type)) {
            sql.append(" and o.case_id in (:caseIds)");
            params.addValue("caseIds", caseIds);
        }
        return jdbcTemplate.queryForList(sql.toString(), params);
    }

    /**
     * 追加区域权限：跟进人本人，或专员区域配置覆盖的区域/逾期天数/案型。
     */
    private void appendRegionCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String caseAlias,
            String taskAlias,
            boolean unused) {
        sql.append(" and (")
                .append(taskAlias).append(".follow_up_ps = :userId or (")
                .append(taskAlias).append(".follow_up_ps is null and ")
                .append(caseAlias).append(".region_cde in (")
                .append(" select cca.area_code from ct_csuser_area cca")
                .append("  where cca.user_id = :areaUserId")
                .append("    and cca.position_id = :areaPositionId")
                .append("    and ").append(caseAlias).append(".overdue_dd >= cca.od_days_start")
                .append("    and ").append(caseAlias).append(".overdue_dd <= cca.od_days_end")
                .append("    and cca.type = :areaType")
                .append("    and (cca.outsource_litiga_flag = 'A'")
                .append("         or cca.outsource_litiga_flag = ")
                .append(caseAlias).append(".outsource_litiga_flag)")
                .append("    and cca.task_category = :areaTaskCategory")
                .append(" )))");
        params.addValue("areaUserId", params.getValue("userId"));
        params.addValue("areaPositionId", params.getValue("positionId"));
        params.addValue("areaType", "N");
        params.addValue("areaTaskCategory", AssignBatchConstants.CASE_TYPE_OUTSRC);
    }

    private MapSqlParameterSource baseRegionParams(String userId, String positionId) {
        return new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId)
                .addValue("preOut", AssignBatchConstants.PRE_OUTSOURCE_CATEGORY)
                .addValue("preLit", AssignBatchConstants.PRE_LITIGAT_CATEGORY);
    }

    private void appendResultFilters(
            StringBuilder sql, MapSqlParameterSource params, ResultQueryRequest q) {
        if (StringUtils.hasText(q.regionCde())) {
            sql.append(" and csn.region_cde = :regionCde");
            params.addValue("regionCde", q.regionCde().trim());
        }
        if (StringUtils.hasText(q.state())) {
            sql.append(" and csn.state_cde = :state");
            params.addValue("state", q.state().trim());
        }
        if (StringUtils.hasText(q.city())) {
            sql.append(" and csn.city_cde = :city");
            params.addValue("city", q.city().trim());
        }
        if (StringUtils.hasText(q.lastHand())) {
            sql.append(" and o.hand = :lastHand");
            params.addValue("lastHand", q.lastHand().trim());
        }
        if (StringUtils.hasText(q.placType())) {
            sql.append(" and o.plac_type = :placType");
            params.addValue("placType", q.placType().trim());
        }
        String od1 = StringUtils.hasText(q.overdueDD1()) ? q.overdueDD1().trim() : "0";
        String od2 = StringUtils.hasText(q.overdueDD2()) ? q.overdueDD2().trim() : "999999";
        sql.append(" and csn.overdue_dd between :od1 and :od2");
        params.addValue("od1", Integer.parseInt(od1));
        params.addValue("od2", Integer.parseInt(od2));

        String amt1 = StringUtils.hasText(q.placAmount1()) ? q.placAmount1().trim() : "0";
        String amt2 = StringUtils.hasText(q.placAmount2()) ? q.placAmount2().trim() : "9999999";
        sql.append(" and o.plac_amount between :amt1 and :amt2");
        params.addValue("amt1", new BigDecimal(amt1));
        params.addValue("amt2", new BigDecimal(amt2));

        if ("0".equals(q.fraudCode())) {
            sql.append("""
                     and exists (
                        select 1 from ct_fraud ff
                         where ff.order_id is not null
                           and instr(csn.fraud_code, ff.fraud_id) > 0)
                    """);
        } else if ("1".equals(q.fraudCode())) {
            sql.append("""
                     and not exists (
                        select 1 from ct_fraud ff
                         where ff.order_id is not null
                           and instr(csn.fraud_code, ff.fraud_id) > 0)
                    """);
        }
        if ("0".equals(q.writeOffFlag())) {
            sql.append(" and csn.write_off_flag = 'Y'");
        } else if ("1".equals(q.writeOffFlag())) {
            sql.append(" and (csn.write_off_flag <> 'Y' or csn.write_off_flag is null)");
        }
        if ("T".equals(q.vpsFlag())) {
            sql.append(" and csn.vps_flag = 'T'");
        } else if ("F".equals(q.vpsFlag())) {
            sql.append(" and (csn.vps_flag = 'F' or csn.vps_flag is null)");
        }
        if ("Y".equals(q.absFlag())) {
            sql.append(" and csn.abs_flag = 'Y'");
        } else if ("N".equals(q.absFlag())) {
            sql.append(" and csn.abs_flag is null");
        }
        if (StringUtils.hasText(q.repossStatus())) {
            sql.append(" and csn.reposs_status = :repossStatus");
            params.addValue("repossStatus", q.repossStatus().trim());
        }
        if ("Y".equals(q.mortageFlag())) {
            sql.append(" and csn.mortage_flag = 'Y'");
        } else if ("N".equals(q.mortageFlag())) {
            sql.append(" and (csn.mortage_flag = 'N' or csn.mortage_flag is null)");
        }
        if (StringUtils.hasText(q.riskLevel())) {
            sql.append(" and csn.risk_level = :riskLevel");
            params.addValue("riskLevel", q.riskLevel().trim());
        }
    }

    private void upsertPreOutsourceCase(
            ContractSum contract,
            CaseSumNew caseSum,
            Date dueDate,
            TaskCategory targetCat,
            String positionId,
            String agentId,
            String operator,
            String operatePosition,
            String taskId) {
        OutsourceCase outCase = outsourceCaseRepository
                .findFirstByContractNo(contract.getContractNo())
                .orElseGet(OutsourceCase::new);
        if (!StringUtils.hasText(outCase.getId())) {
            outCase.setId(WcsIds.newUuidHex());
            outCase.setOutsourceTimes(0);
        }
        outCase.setCaseId(caseSum.getCaseId());
        outCase.setContractNo(contract.getContractNo());
        outCase.setDueDate(dueDate);
        outCase.setHand(targetCat.getHand());
        outCase.setAssignM2RiskLevel(caseSum.getM2RiskLevel());
        outCase.setPlacType(AssignBatchConstants.PLAC_TYPE_O);
        BigDecimal etAmt = getCasePlacAmount(contract);
        outCase.setPlacAmount(caseSum.getTotalOdAmt());
        outCase.setAssignEtAmt(etAmt);
        outCase.setPlacDate(null);
        outCase.setStatus(AssignBatchConstants.STATUS_PRE);
        outCase.setTaskCategoryId(targetCat.getTaskCategoryId());
        outCase.setTaskId(taskId);
        outCase.setOperatePosition(operatePosition);
        outCase.setOperator(operator);
        outCase.setPositionId(positionId);
        outCase.setAgentCode(agentId);
        outsourceCaseRepository.save(outCase);
    }

    /**
     * 正式派案后更新外包案件与佣金快照（对齐 OutsourceCommand.assignAgentCase）。
     */
    private void applyAssignAgentCase(
            OutsourceCase outsourceCase,
            CaseSumNew caseMan,
            ContractSum caseSum,
            String newTaskId,
            String assignPerson,
            Date bizDate) {
        outsourceCase.setTaskId(newTaskId);
        outsourceCase.setStatus(AssignBatchConstants.STATUS_ASSIGNING);
        BigDecimal etAmt = Optional.ofNullable(getCasePlacAmount(caseSum)).orElse(BigDecimal.ZERO);
        String placType = outsourceCase.getPlacType();
        AgentCommissionInfo info = new AgentCommissionInfo();
        info.setId(WcsIds.newUuidHex());
        if (AssignBatchConstants.PLAC_TYPE_A.equals(placType)) {
            outsourceCase.setPlacAmount(etAmt);
            info.setPlacAmount(etAmt);
        } else if (AssignBatchConstants.PLAC_TYPE_O.equals(placType)) {
            outsourceCase.setPlacAmount(caseSum.getTotalOdAmt());
            info.setPlacAmount(outsourceCase.getPlacAmount());
        } else {
            outsourceCase.setPlacAmount(etAmt);
            BigDecimal placEt = Optional.ofNullable(getPlacEtAmt(caseSum)).orElse(BigDecimal.ZERO);
            info.setPlacAmount(placEt);
        }
        outsourceCase.setPlacDate(bizDate);
        outsourceCase.setAssignOverdueDD(caseSum.getOverdueDD());
        outsourceCase.setSysPlacDate(new Date());
        processSmeOutsourceLogic(outsourceCase);
        outsourceCase.setAssignPerson(assignPerson);
        outsourceCase.setAssignM2RiskLevel(caseSum.getRiskLevel());
        outsourceCase.setAssignEtAmt(etAmt);

        caseSum.setLastHand(outsourceCase.getHand());
        caseMan.setLastHand(outsourceCase.getHand());
        contractSumRepository.save(caseSum);
        caseSumNewRepository.save(caseMan);
        outsourceCaseRepository.save(outsourceCase);

        info.setTaskCategoryId(outsourceCase.getTaskCategoryId());
        info.setAgentCode(outsourceCase.getAgentCode());
        info.setAssignOverdueDD(outsourceCase.getAssignOverdueDD());
        info.setAssignPerson(outsourceCase.getAssignPerson());
        info.setCaseId(outsourceCase.getCaseId());
        info.setContractNo(outsourceCase.getContractNo());
        info.setPlacDate(outsourceCase.getPlacDate());
        info.setPlacType(outsourceCase.getPlacType());
        info.setPositionId(outsourceCase.getPositionId());
        info.setTaskId(outsourceCase.getTaskId());
        agentCommissionInfoRepository.save(info);
    }

    /**
     * 15 天内同公司历史复派：回溯 placDate / assignOverdueDD。
     */
    private void processSmeOutsourceLogic(OutsourceCase outsourceCase) {
        List<Map<String, Object>> history = jdbcTemplate.queryForList("""
                select p.plac_date as PLAC_DATE,
                       t.closed_time as CLOSED_TIME,
                       p.assign_overdue_dd as ASSIGN_OVERDUE_DD
                  from pm_outsource_case_hs p
                  left join th_ru_task t on p.task_id = t.task_id
                  left join bd_agent_infomation b on p.agent_code = b.agent_id
                 where b.agent_type = 'OCA'
                   and t.closed_time is not null
                   and p.case_id = :caseId
                   and p.agent_code = :agentCode
                 order by t.closed_time desc
                """, new MapSqlParameterSource()
                .addValue("caseId", outsourceCase.getCaseId())
                .addValue("agentCode", outsourceCase.getAgentCode()));
        Date currentDate = outsourceCase.getPlacDate();
        for (Map<String, Object> record : history) {
            Date closedTime = (Date) record.get("CLOSED_TIME");
            if (currentDate != null && closedTime != null
                    && currentDate.getTime() - closedTime.getTime() <= TimeUnit.DAYS.toMillis(15)) {
                currentDate = (Date) record.get("PLAC_DATE");
                outsourceCase.setPlacDate(currentDate);
                Object od = record.get("ASSIGN_OVERDUE_DD");
                if (od != null) {
                    outsourceCase.setAssignOverdueDD(Integer.parseInt(String.valueOf(od)));
                }
            } else {
                break;
            }
        }
    }

    private void sendBatchAssignMessages(Map<String, Integer> positionStats) {
        if (positionStats.isEmpty()) {
            return;
        }
        String today = DAY_FMT.format(java.time.LocalDate.now());
        for (Map.Entry<String, Integer> entry : positionStats.entrySet()) {
            String posId = entry.getKey();
            Integer count = entry.getValue();
            AgentInfomation agent = agentInfomationRepository.findFirstByPositionId(posId).orElse(null);
            if (agent == null) {
                continue;
            }
            try {
                messageManageService.send(new MessageSendRequest(
                        "批量委案跟进！",
                        agent.getAgentName() + "：" + today + "批量委案申请（合计" + count + "个），烦请跟进！",
                        "position",
                        "N",
                        List.of(posId),
                        List.of()));
            } catch (Exception ignored) {
                // 消息失败不阻断派案主流程
            }
        }
    }

    private BigDecimal resolvePlacAmount(String placType, CaseSumNew caseSum, ContractSum contract) {
        if (AssignBatchConstants.PLAC_TYPE_O.equals(placType)) {
            return caseSum == null ? null : caseSum.getTotalOdAmt();
        }
        return contract == null ? null : getCasePlacAmount(contract);
    }

    /** 外包金额：核销取打包金额，否则取合同 ET 金额（简化 TaskHelper.getContractEtAmt）。 */
    private BigDecimal getCasePlacAmount(ContractSum caseSum) {
        if (caseSum == null) {
            return null;
        }
        if ("Y".equals(caseSum.getWriteOffFlag()) && caseSum.getContractId() != null) {
            return writeoffsRepository.findFirstByContractId(caseSum.getContractId())
                    .map(this::packageAmt)
                    .orElse(BigDecimal.ZERO);
        }
        BigDecimal residue = caseSum.getResiduePrincipalAmt() == null
                ? BigDecimal.ZERO : caseSum.getResiduePrincipalAmt();
        BigDecimal interest = caseSum.getOdInterestAmt() == null
                ? BigDecimal.ZERO : caseSum.getOdInterestAmt();
        return residue.add(interest).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getPlacEtAmt(ContractSum caseSum) {
        if (caseSum == null) {
            return BigDecimal.ZERO;
        }
        if ("Y".equals(caseSum.getWriteOffFlag()) && caseSum.getContractId() != null) {
            return writeoffsRepository.findFirstByContractId(caseSum.getContractId())
                    .map(w -> {
                        double principal = w.getPackagePrincipal() == null ? 0D : w.getPackagePrincipal();
                        // 旧逻辑取 applyInterest；实体若无该字段则退回 packageInterest
                        double interest = w.getPackageInterest() == null ? 0D : w.getPackageInterest();
                        return BigDecimal.valueOf(principal + interest).setScale(2, RoundingMode.HALF_UP);
                    })
                    .orElse(BigDecimal.ZERO);
        }
        if ("24".equals(caseSum.getRequestStatusCde()) || "25".equals(caseSum.getRequestStatusCde())) {
            return BigDecimal.ZERO;
        }
        BigDecimal residue = caseSum.getResiduePrincipalAmt() == null
                ? BigDecimal.ZERO : caseSum.getResiduePrincipalAmt();
        BigDecimal interest = caseSum.getOdInterestAmt() == null
                ? BigDecimal.ZERO : caseSum.getOdInterestAmt();
        return residue.add(interest).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal packageAmt(Writeoffs wf) {
        double total = nz(wf.getPackagePrincipal())
                + nz(wf.getPackageInterest())
                + nz(wf.getPackageCharge())
                + nz(wf.getWcsInterest())
                + nz(wf.getWcsCharge());
        return BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP);
    }

    private double nz(Double v) {
        return v == null ? 0D : v;
    }

    private String pickOutsourcePosition(String cityCde, String hand, Map<String, Integer> load) {
        if (!StringUtils.hasText(cityCde)) {
            return null;
        }
        List<OutsourceCity> cities = outsourceCityRepository.findByCityCde(cityCde).stream()
                .filter(c -> powerOf(c, hand) != null && powerOf(c, hand) > 0)
                .sorted(Comparator
                        .comparing((OutsourceCity c) -> load.getOrDefault(c.getPositionId(), 0))
                        .thenComparing(c -> -powerOf(c, hand)))
                .toList();
        return cities.isEmpty() ? null : cities.get(0).getPositionId();
    }

    private Integer powerOf(OutsourceCity city, String hand) {
        return switch (nullToEmpty(hand)) {
            case "1" -> city.getPowerOne();
            case "2" -> city.getPowerTwo();
            case "3" -> city.getPowerThr();
            case "4" -> city.getPowerFour();
            case "5" -> city.getPowerFive();
            case "6" -> city.getPowerSix();
            case "7" -> city.getPowerSeven();
            case "8" -> city.getPowerEight();
            default -> city.getPowerOne();
        };
    }

    /** 逾期天数到手别的近似映射（完整规则引擎暂缓期间的可运行替代）。 */
    private String resolveHandByOverdue(Integer overdueDD) {
        int od = overdueDD == null ? 0 : overdueDD;
        if (od <= 30) {
            return "1";
        }
        if (od <= 60) {
            return "2";
        }
        if (od <= 90) {
            return "3";
        }
        if (od <= 120) {
            return "4";
        }
        return "5";
    }

    private Map<String, TaskCategory> loadOutsourceCategoriesByHand() {
        return taskCategoryRepository.findAll().stream()
                .filter(c -> AssignBatchConstants.CASE_TYPE_OUTSRC.equals(c.getCaseTypeId()))
                .filter(c -> !AssignBatchConstants.PRE_OUTSOURCE_CATEGORY.equals(c.getTaskCategoryId()))
                .filter(c -> StringUtils.hasText(c.getHand()))
                .collect(Collectors.toMap(
                        TaskCategory::getHand,
                        c -> c,
                        (a, b) -> a));
    }

    private Map<String, String> loadAgentPositionMap() {
        Map<String, String> map = new HashMap<>();
        for (AgentInfomation agent : agentInfomationRepository.findAll()) {
            if (StringUtils.hasText(agent.getPositionId())) {
                map.put(agent.getPositionId(), agent.getAgentId());
            }
        }
        return map;
    }

    private List<OptionItem> loadOutsourcePositions() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select p.position_id as positionId, p.position_name as positionName
                  from sm_position p
                  join bd_agent_infomation a on p.position_id = a.position_id
                 where a.partner_ship = :partnerShip
                   and p.is_outsource = 'Y'
                   and p.position_id not in (
                        select tcp.position_id
                          from th_task_category_position tcp
                          join th_task_category tc on tcp.task_category_id = tc.task_category_id
                         where tc.case_type_id = :litig
                           and tc.task_category_id not in (:litInternal, :preLit))
                 order by nlssort(p.position_name, 'NLS_SORT=SCHINESE_PINYIN_M')
                """, new MapSqlParameterSource()
                .addValue("partnerShip", AssignBatchConstants.PARTNER_SHIP_NORMAL)
                .addValue("litig", AssignBatchConstants.CASE_TYPE_LITIG)
                .addValue("litInternal", AssignBatchConstants.LITIGA_INTERNAL_CATEGORY)
                .addValue("preLit", AssignBatchConstants.PRE_LITIGAT_CATEGORY));
        return rows.stream()
                .map(r -> new OptionItem(asString(r.get("POSITIONID")), asString(r.get("POSITIONNAME"))))
                .toList();
    }

    private Map<String, String> placTypeMap() {
        return enumLoader.loadByName(AssignBatchConstants.OUT_TYPE_ENUM).getDataMap();
    }

    private OutsourceCase requirePreOutsourceCase(String caseId) {
        return outsourceCaseRepository.findFirstByCaseIdAndStatus(caseId, AssignBatchConstants.STATUS_PRE)
                .or(() -> outsourceCaseRepository.findFirstByCaseId(caseId))
                .orElseThrow(() -> new WcsException("OUTSOURCE_CASE_NOT_FOUND", "预派案记录不存在"));
    }

    private String requireAgentId(String positionId) {
        return agentInfomationRepository.findFirstByPositionId(positionId)
                .map(AgentInfomation::getAgentId)
                .filter(StringUtils::hasText)
                .orElseThrow(() -> new WcsException("AGENT_NOT_BOUND", "该岗位未对应外包公司"));
    }

    private Date parseDueDate(String dueDate) {
        if (!StringUtils.hasText(dueDate) || dueDate.trim().length() != 10) {
            throw new WcsException("DUE_DATE_INVALID", "退案日期不可为空或格式错误");
        }
        try {
            synchronized (DAY_SDF) {
                return DAY_SDF.parse(dueDate.trim());
            }
        } catch (ParseException ex) {
            throw new WcsException("DUE_DATE_INVALID", "退案日期解析失败");
        }
    }

    private List<String> requireCaseIds(List<String> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            throw new WcsException("CASE_IDS_REQUIRED", "请选择要操作的案件");
        }
        return caseIds.stream().filter(StringUtils::hasText).distinct().toList();
    }

    private String requireAssignType(String type) {
        String normalized = requireText(type, "派案类型不能为空");
        if (!"ALL".equals(normalized) && !"PART".equals(normalized)) {
            throw new WcsException("ASSIGN_TYPE_INVALID", "派案类型仅支持 ALL/PART");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("INVALID_ARGUMENT", message);
        }
        return value.trim();
    }

    private List<String> nullToEmptyList(List<String> list) {
        return list == null ? List.of() : list;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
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
        return Integer.parseInt(String.valueOf(value));
    }

    private String formatDay(Date due) {
        if (due == null) {
            return null;
        }
        synchronized (DAY_SDF) {
            return DAY_SDF.format(due);
        }
    }
}
