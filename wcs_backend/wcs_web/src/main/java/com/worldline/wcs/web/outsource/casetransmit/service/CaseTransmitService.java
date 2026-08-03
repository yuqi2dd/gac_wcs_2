package com.worldline.wcs.web.outsource.casetransmit.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agent.AgentInfomation;
import com.worldline.wcs.base.jpa.agent.AgentInfomationRepository;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfo;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHs;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHsRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.OptionItem;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.Row;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.TransmitRequest;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.TransmitResult;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包案件转派：查询活动外包案、校验退案日期与合同有效期、批量转派到新队列与外包公司。
 * <p>
 * 转派副作用包括关旧建新任务、外包案历史归档、更新派案信息、关闭旧佣金并开新佣金记录。
 */
@Service
public class CaseTransmitService {

    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    private static final String PRE_OUTSOURCE_CATEGORY = "PRE_OUTSOC";
    private static final String EXCLUDED_TRANSMIT_TASK = "SATISFY_QU";
    private static final String OUTSOURCE_STATUS_ACTIVE = "A";
    private static final String TASK_STATUS_CLOSED = "0500";
    private static final String TASK_STATUS_NEW = "0300";
    private static final Set<String> SELECTABLE_SCOPES = Set.of("PAGE", "ALL");
    private static final Set<String> ALLOWED_OPS = Set.of("=", "like", "in", "<=", ">=");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;
    private final SystemBusinessDateService businessDateService;
    private final RuTaskRepository ruTaskRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final OutsourceCaseRepository outsourceCaseRepository;
    private final OutsourceCaseHsRepository outsourceCaseHsRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final AgentInfomationRepository agentInfomationRepository;
    private final AgentCommissionInfoRepository agentCommissionInfoRepository;
    private final WriteoffsRepository writeoffsRepository;

    public CaseTransmitService(
            NamedParameterJdbcTemplate jdbcTemplate,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService,
            SystemBusinessDateService businessDateService,
            RuTaskRepository ruTaskRepository,
            TaskCategoryRepository taskCategoryRepository,
            OutsourceCaseRepository outsourceCaseRepository,
            OutsourceCaseHsRepository outsourceCaseHsRepository,
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            AgentInfomationRepository agentInfomationRepository,
            AgentCommissionInfoRepository agentCommissionInfoRepository,
            WriteoffsRepository writeoffsRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
        this.businessDateService = businessDateService;
        this.ruTaskRepository = ruTaskRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.outsourceCaseRepository = outsourceCaseRepository;
        this.outsourceCaseHsRepository = outsourceCaseHsRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.agentInfomationRepository = agentInfomationRepository;
        this.agentCommissionInfoRepository = agentCommissionInfoRepository;
        this.writeoffsRepository = writeoffsRepository;
    }

    /**
     * 装载查询页与转派操作所需下拉；区域下拉会剔除当前用户未授权的区域。
     */
    @Transactional(readOnly = true)
    public OptionsResponse options() {
        var ctx = currentRequestContextService.current();
        List<String> excluded = loadExcludedRegionCodes(ctx.userId(), ctx.positionId());
        List<OptionItem> regions = toOptions(enumLoader.loadByName("cityRegionList")).stream()
                .filter(item -> !excluded.contains(item.value()))
                .toList();
        return new OptionsResponse(
                ctx.userId(),
                ctx.positionId(),
                excluded,
                toOptions(enumLoader.loadByName("agentList")),
                toOptions(enumLoader.loadByName("taskTypeName")),
                regions,
                loadTransmitTaskTypes(),
                toOptions(enumLoader.loadByName("agentInfoPosition")));
    }

    /**
     * 分页查询活动外包案（SME_FLAG='N'），强制按当前登录用户岗位做专员区域过滤。
     */
    @Transactional(readOnly = true)
    public PageInfo<Row> query(SearchCommonVO<QueryRequest> request) {
        var ctx = currentRequestContextService.current();
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        QueryRequest filters = request == null ? null : request.getFilters();
        requireRegion(filters);

        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildListBaseSql(filters, params, ctx.userId(), ctx.positionId());
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        return PageInfo.of(pageIndex, pageSize, total, rows.stream().map(this::toRow).toList());
    }

    /**
     * 转派前校验：退案日期必须落在目标外包公司签约有效期内。
     *
     * @return passed=false 时 message 列出不合规合同号
     */
    @Transactional(readOnly = true)
    public CheckResponse checkTransmit(TransmitRequest request) {
        currentRequestContextService.current();
        String agentPosition = requireText(request == null ? null : request.agentPosition(), "目标外包公司不能为空");
        String agentId = parseAgentId(agentPosition);
        AgentInfomation agent = agentInfomationRepository.findById(agentId)
                .orElseThrow(() -> new WcsException("CASE_TRANSMIT_AGENT_NOT_FOUND", "目标外包公司不存在"));
        List<String> taskIds = resolveTaskIds(request);
        StringBuilder invalidContracts = new StringBuilder();
        for (String taskId : taskIds) {
            RuTask task = ruTaskRepository.findById(taskId).orElse(null);
            if (task == null) {
                continue;
            }
            OutsourceCase outCase = outsourceCaseRepository
                    .findFirstByCaseIdAndStatus(task.getCaseId(), OUTSOURCE_STATUS_ACTIVE)
                    .orElse(null);
            CaseSumNew caseSum = caseSumNewRepository.findById(task.getCaseId()).orElse(null);
            if (outCase == null || outCase.getDueDate() == null || caseSum == null) {
                continue;
            }
            // 退案日期早于合作开始或晚于合作结束则拦截
            if (isDueDateOutOfPartnerRange(outCase.getDueDate(), agent)) {
                if (!invalidContracts.isEmpty()) {
                    invalidContracts.append(';');
                }
                invalidContracts.append(caseSum.getContractNo());
            }
        }
        if (invalidContracts.isEmpty()) {
            return new CheckResponse(true, "Y");
        }
        return new CheckResponse(
                false,
                "以下合同号：" + invalidContracts
                        + "退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
    }

    /**
     * 批量转派：关旧任务、建新任务、归档外包历史并更新派案/佣金。
     */
    @Transactional
    public TransmitResult transmit(TransmitRequest request) {
        String operator = currentRequestContextService.currentUserId();
        String taskTypeId = requireText(request == null ? null : request.taskTypeId(), "目标外包队列不能为空");
        String agentPosition = requireText(request == null ? null : request.agentPosition(), "目标外包公司不能为空");
        String positionId = parsePositionId(agentPosition);
        String agentId = parseAgentId(agentPosition);
        TaskCategory targetCategory = taskCategoryRepository.findById(taskTypeId)
                .orElseThrow(() -> new WcsException("CASE_TRANSMIT_CATEGORY_NOT_FOUND", "目标外包队列不存在"));
        if (PRE_OUTSOURCE_CATEGORY.equals(taskTypeId) || EXCLUDED_TRANSMIT_TASK.equals(taskTypeId)) {
            throw new WcsException("CASE_TRANSMIT_INVALID_CATEGORY", "不允许转派到该队列");
        }

        CheckResponse check = checkTransmit(request);
        if (!check.passed()) {
            throw new WcsException("CASE_TRANSMIT_CHECK_FAILED", check.message());
        }

        List<String> taskIds = resolveTaskIds(request);
        int count = 0;
        for (String taskId : taskIds) {
            RuTask source = ruTaskRepository.findById(taskId).orElse(null);
            if (source == null || source.getClosedTime() != null) {
                continue;
            }
            transmitOne(source, targetCategory, operator, positionId, agentId);
            count++;
        }
        if (count == 0) {
            throw new WcsException("CASE_TRANSMIT_EMPTY", "未找到可转派的任务");
        }
        return new TransmitResult(count);
    }

    /**
     * 单案转派：先关旧建新任务，再同步外包案与佣金。
     */
    private void transmitOne(
            RuTask source,
            TaskCategory targetCategory,
            String operator,
            String positionId,
            String agentId) {
        LocalDateTime bizNow = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        Date bizDate = Date.from(bizNow.atZone(ZoneId.systemDefault()).toInstant());
        Date businessDate = Date.from(businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant());

        int closed = jdbcTemplate.update("""
                update TH_RU_TASK
                   set LAST_UPDATE_TIME = :bizNow,
                       CLOSED_TIME = :bizNow,
                       STATUS = :status,
                       HANDLER = :operator
                 where TASK_ID = :taskId
                   and CLOSED_TIME is null
                """, new MapSqlParameterSource()
                .addValue("bizNow", Timestamp.valueOf(bizNow))
                .addValue("status", TASK_STATUS_CLOSED)
                .addValue("operator", operator)
                .addValue("taskId", source.getTaskId()));
        if (closed == 0) {
            throw new WcsException("CASE_TRANSMIT_TASK_CLOSED", "任务不存在或已关闭：" + source.getTaskId());
        }

        RuTask newTask = new RuTask();
        newTask.setTaskId(uuidHex());
        newTask.setCaseId(source.getCaseId());
        newTask.setTaskCategoryId(targetCategory.getTaskCategoryId());
        newTask.setTaskCategoryName(firstNonBlank(
                targetCategory.getTaskCategoryNameCn(), targetCategory.getTaskCategoryId()));
        newTask.setPositionId(positionId);
        newTask.setUserId(null);
        newTask.setCreateTime(bizDate);
        newTask.setLastUpdateTime(bizDate);
        newTask.setStatus(TASK_STATUS_NEW);
        newTask.setCreateType("M");
        ruTaskRepository.save(newTask);

        CaseSumNew caseSum = caseSumNewRepository.findById(source.getCaseId())
                .orElseThrow(() -> new WcsException("CASE_TRANSMIT_CASE_NOT_FOUND", "案件不存在"));
        caseSum.setLastHand(targetCategory.getHand());
        caseSumNewRepository.save(caseSum);

        OutsourceCase outCase = outsourceCaseRepository
                .findFirstByCaseIdAndStatus(source.getCaseId(), OUTSOURCE_STATUS_ACTIVE)
                .orElseThrow(() -> new WcsException("CASE_TRANSMIT_OUTCASE_NOT_FOUND", "外包案件不存在"));
        transferOutCase(outCase, newTask, targetCategory, positionId, agentId, operator, caseSum, businessDate);
    }

    /**
     * 归档原外包案快照，更新派案字段，关闭旧佣金并新建佣金。
     */
    private void transferOutCase(
            OutsourceCase outSourceCase,
            RuTask newTask,
            TaskCategory targetCategory,
            String positionId,
            String agentCode,
            String currUserId,
            CaseSumNew casesum,
            Date businessDate) {
        AgentCommissionInfo infoHis = agentCommissionInfoRepository
                .findFirstByCaseIdAndTaskId(outSourceCase.getCaseId(), outSourceCase.getTaskId())
                .orElse(null);

        OutsourceCaseHs hs = copyToHistory(outSourceCase);
        outsourceCaseHsRepository.save(hs);

        ContractSum contractSum = contractSumRepository
                .findFirstByContractNo(outSourceCase.getContractNo())
                .orElse(null);

        outSourceCase.setPositionId(positionId);
        outSourceCase.setTaskId(newTask.getTaskId());
        outSourceCase.setHand(targetCategory.getHand());
        outSourceCase.setOperator(currUserId);
        outSourceCase.setTaskCategoryId(targetCategory.getTaskCategoryId());
        outSourceCase.setAgentCode(agentCode);
        outSourceCase.setAssignOverdueDD(casesum.getOverdueDD());
        outSourceCase.setAssignM2RiskLevel(casesum.getM2RiskLevel());
        outSourceCase.setAssignPerson(currUserId);
        outSourceCase.setSysPlacDate(new Date());
        outSourceCase.setPlacDate(businessDate);
        outSourceCase.setAssignEtAmt(resolveCasePlacAmount(contractSum, casesum));
        outsourceCaseRepository.save(outSourceCase);

        if (infoHis != null) {
            infoHis.setCloseTime(businessDate);
            agentCommissionInfoRepository.save(infoHis);
        }

        AgentCommissionInfo info = new AgentCommissionInfo();
        info.setId(uuidHex());
        info.setAssignOverdueDD(casesum.getOverdueDD());
        info.setAssignPerson(currUserId);
        info.setCaseId(outSourceCase.getCaseId());
        info.setContractNo(outSourceCase.getContractNo());
        info.setPlacDate(businessDate);
        info.setPlacType(infoHis != null ? infoHis.getPlacType() : outSourceCase.getPlacType());
        info.setPositionId(positionId);
        info.setTaskId(newTask.getTaskId());
        info.setPlacAmount(outSourceCase.getPlacAmount());
        info.setAgentCode(agentCode);
        info.setTaskCategoryId(targetCategory.getTaskCategoryId());
        agentCommissionInfoRepository.save(info);
    }

    private OutsourceCaseHs copyToHistory(OutsourceCase source) {
        OutsourceCaseHs hs = new OutsourceCaseHs();
        hs.setId(uuidHex());
        hs.setTaskId(source.getTaskId());
        hs.setCaseId(source.getCaseId());
        hs.setTaskCategoryId(source.getTaskCategoryId());
        hs.setOutsourceTimes(source.getOutsourceTimes() == null ? null : source.getOutsourceTimes().longValue());
        hs.setHand(source.getHand());
        hs.setDueDate(source.getDueDate());
        hs.setPlacDate(source.getPlacDate());
        hs.setSysPlacDate(source.getSysPlacDate());
        hs.setPlacAmount(source.getPlacAmount() == null ? null : source.getPlacAmount().doubleValue());
        hs.setPlacType(source.getPlacType());
        hs.setStatus(source.getStatus());
        hs.setSustainedDays(source.getSustainedDays() == null ? null : source.getSustainedDays().longValue());
        hs.setPositionId(source.getPositionId());
        hs.setAgentCode(source.getAgentCode());
        hs.setLastAssignedAgentCode(source.getLastAssignedAgentCode());
        hs.setContractNo(source.getContractNo());
        hs.setAssignOverdueDD(source.getAssignOverdueDD());
        hs.setAssignM2RiskLevel(source.getAssignM2RiskLevel());
        hs.setAssignPerson(source.getAssignPerson());
        hs.setAssignEtAmt(source.getAssignEtAmt());
        return hs;
    }

    /**
     * 派案 ET 结清金额：核销后取打包金额合计，否则按 ET 公式计算。
     */
    private BigDecimal resolveCasePlacAmount(ContractSum contractSum, CaseSumNew caseSum) {
        if (contractSum == null) {
            return BigDecimal.ZERO;
        }
        if ("Y".equalsIgnoreCase(blankToNull(contractSum.getWriteOffFlag()))) {
            Writeoffs wf = writeoffsRepository.findFirstByContractId(contractSum.getContractId()).orElse(null);
            if (wf == null) {
                return BigDecimal.ZERO;
            }
            double total = nullToZero(wf.getPackagePrincipal())
                    + nullToZero(wf.getPackageInterest())
                    + nullToZero(wf.getPackageCharge())
                    + nullToZero(wf.getWcsInterest())
                    + nullToZero(wf.getWcsCharge());
            return BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal etCharge = nullToZero(contractSum.getEtCharge());
        BigDecimal preInterest = nullToZero(contractSum.getPreInterest());
        BigDecimal totalOd = nullToZero(contractSum.getTotalOdAmt());
        if (totalOd.signum() == 0) {
            totalOd = nullToZero(caseSum.getTotalOdAmt());
        }
        BigDecimal undue = nullToZero(contractSum.getUnduePrincipalAmt());
        if (undue.signum() == 0) {
            undue = nullToZero(caseSum.getUnduePrincipalAmt());
        }
        BigDecimal unallocated = loadUnallocatedAmt(contractSum.getContractId());
        return etCharge.add(preInterest).add(totalOd).add(undue).subtract(unallocated)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal loadUnallocatedAmt(Long contractId) {
        if (contractId == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = jdbcTemplate.query("""
                select sum(rp.UNALLOCATED_AMT) as unallocatedAmt
                  from RECEIVABLE_PAID rp, CM_CASE_SUM c
                 where NVL(rp.RECEIPT_STS, 'XXXXX') <> upper('C')
                   and NVL(rp.RECEIPT_TYP, 'XXXXX') not in ('7')
                   and ((rp.RECEIPT_TYP in ('R','E') and rp.CONTRACT_REFERENCE_ID = c.CONTRACT_ID)
                        or (rp.RECEIPT_TYP not in ('R','E') and rp.CONTRACT_ID = c.CONTRACT_ID))
                   and c.CONTRACT_ID = :contractId
                """, new MapSqlParameterSource("contractId", contractId), rs -> {
            if (!rs.next()) {
                return BigDecimal.ZERO;
            }
            BigDecimal value = rs.getBigDecimal(1);
            return value == null ? BigDecimal.ZERO : value.setScale(2, RoundingMode.HALF_UP);
        });
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private List<OptionItem> loadTransmitTaskTypes() {
        return jdbcTemplate.queryForList("""
                select ctt.TASK_CATEGORY_ID as taskTypeId,
                       ctt.TASK_CATEGORY_NAME_CN as taskTypeName
                  from TH_TASK_CATEGORY ctt
                 where ctt.CASE_TYPE_ID = :caseType
                   and ctt.TASK_CATEGORY_ID <> :preOut
                 order by ctt.TASK_CATEGORY_ID
                """, new MapSqlParameterSource()
                .addValue("caseType", CASE_TYPE_OUTSRC)
                .addValue("preOut", PRE_OUTSOURCE_CATEGORY)).stream()
                .map(row -> new OptionItem(asString(row.get("TASKTYPEID")), asString(row.get("TASKTYPENAME"))))
                .filter(item -> item.value() != null && !EXCLUDED_TRANSMIT_TASK.equals(item.value()))
                .toList();
    }

    private List<String> loadExcludedRegionCodes(String userId, String positionId) {
        return jdbcTemplate.queryForList("""
                select REGION_CODE
                  from CT_REGION cr
                 where cr.REGION_CODE not in (
                       select AREA_CODE
                         from CT_CSUSER_AREA
                        where TASK_CATEGORY = :caseType
                          and USER_ID = :userId
                          and POSITION_ID = :positionId
                 )
                """, new MapSqlParameterSource()
                .addValue("caseType", CASE_TYPE_OUTSRC)
                .addValue("userId", userId)
                .addValue("positionId", positionId), String.class);
    }

    private String buildListBaseSql(
            QueryRequest filters,
            MapSqlParameterSource params,
            String userId,
            String positionId) {
        StringBuilder sql = new StringBuilder("""
                select oc.TASK_ID as taskId,
                       cs.CASE_ID as caseId,
                       cr.REGION_NAME as regionName,
                       cs.CITY_NME as cityName,
                       cs.STATE_NME as stateName,
                       cs.BUSINESS_PARTNER_NME as businessPartnerName,
                       cs.CONTRACT_NO as contractNo,
                       cs.OVERDUE_DD as overdueDays,
                       cs.TOTAL_OD_AMT as totalOdAmt,
                       ai.AGENT_NAME as agentName,
                       oc.HAND as hand,
                       to_char(oc.PLAC_DATE, 'YYYY-MM-DD') as placDate,
                       to_char(oc.DUE_DATE, 'YYYY-MM-DD') as dueDate,
                       oc.PLAC_AMOUNT as placAmount,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryName
                  from PM_OUTSOURCE_CASE oc
                  join CM_CASE_SUM cs on oc.CASE_ID = cs.CASE_ID
                  join TH_TASK_CATEGORY tc on oc.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                  join CT_REGION cr on cs.REGION_CDE = cr.REGION_CODE
                  join BD_AGENT_INFOMATION ai on oc.AGENT_CODE = ai.AGENT_ID
                  join TH_RU_TASK rt
                    on oc.TASK_ID = rt.TASK_ID
                   and rt.CASE_ID = cs.CASE_ID
                   and rt.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                  join CT_CSUSER_AREA cua
                    on cs.REGION_CDE = cua.AREA_CODE
                   and cua.USER_ID = :userId
                   and cua.POSITION_ID = :positionId
                   and cua.TASK_CATEGORY = tc.CASE_TYPE_ID
                   and cs.OVERDUE_DD >= cua.OD_DAYS_START
                   and cs.OVERDUE_DD <= cua.OD_DAYS_END
                   and (cua.OUTSOURCE_LITIGA_FLAG = 'A'
                        or cua.OUTSOURCE_LITIGA_FLAG = cs.OUTSOURCE_LITIGA_FLAG)
                 where oc.STATUS = 'A'
                   and nvl(cs.SME_FLAG, 'N') = 'N'
                   and rt.CLOSED_TIME is null
                """);
        params.addValue("userId", userId);
        params.addValue("positionId", positionId);

        addTextCondition(sql, params, "ai.AGENT_ID", "agentId",
                filters == null ? null : filters.agentId(),
                filters == null ? null : filters.agentIdOp(), "=");
        addTextCondition(sql, params, "oc.TASK_CATEGORY_ID", "taskCategoryId",
                filters == null ? null : filters.taskCategoryId(),
                filters == null ? null : filters.taskCategoryIdOp(), "=");
        addDateCondition(sql, params, "oc.DUE_DATE", "dueDate1",
                filters == null ? null : filters.dueDate1(),
                filters == null ? null : filters.dueDate1Op(), ">=");
        addDateCondition(sql, params, "oc.DUE_DATE", "dueDate2",
                filters == null ? null : filters.dueDate2(),
                filters == null ? null : filters.dueDate2Op(), "<=");
        addTextCondition(sql, params, "cs.CASE_ID", "caseId",
                filters == null ? null : filters.caseId(),
                filters == null ? null : filters.caseIdOp(), "=");
        addTextCondition(sql, params, "cs.VEHICLE_REG_NBR", "vehicleRegNbr",
                filters == null ? null : filters.vehicleRegNbr(),
                filters == null ? null : filters.vehicleRegNbrOp(), "=");
        addTextCondition(sql, params, "cs.BUSINESS_PARTNER_NME", "bpName",
                filters == null ? null : filters.bpName(),
                filters == null ? null : filters.bpNameOp(), "=");
        addTextCondition(sql, params, "cs.CONTRACT_NO", "contractNo",
                filters == null ? null : filters.contractNo(),
                filters == null ? null : filters.contractNoOp(), "=");
        addTextCondition(sql, params, "cs.CITY_NME", "cityNme",
                filters == null ? null : filters.cityNme(),
                filters == null ? null : filters.cityNmeOp(), "=");
        addTextCondition(sql, params, "cs.STATE_NME", "stateNme",
                filters == null ? null : filters.stateNme(),
                filters == null ? null : filters.stateNmeOp(), "=");
        addTextCondition(sql, params, "cs.REGION_CDE", "regionCde",
                filters == null ? null : filters.regionCde(),
                filters == null ? null : filters.regionCdeOp(), "=");

        sql.append(" order by ").append(resolveOrderBy(filters)).append(' ').append(resolveOrderSort(filters));
        return sql.toString();
    }

    private void addTextCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator,
            String defaultOp) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        String op = normalizeOperator(operator, defaultOp);
        if ("like".equals(op)) {
            sql.append(" and ").append(column).append(" like :").append(paramName).append(' ');
            params.addValue(paramName, "%" + normalized + "%");
            return;
        }
        if ("in".equals(op)) {
            List<String> values = splitInValues(normalized);
            if (values.isEmpty()) {
                return;
            }
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(") ");
            params.addValue(paramName, values);
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(' ');
        params.addValue(paramName, normalized);
    }

    private void addDateCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator,
            String defaultOp) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        String op = normalizeOperator(operator, defaultOp);
        if (!Set.of("=", "<=", ">=").contains(op)) {
            op = defaultOp;
        }
        LocalDate date = LocalDate.parse(normalized.substring(0, Math.min(10, normalized.length())));
        sql.append(" and trunc(").append(column).append(") ").append(op).append(" :").append(paramName).append(' ');
        params.addValue(paramName, java.sql.Date.valueOf(date));
    }

    private List<String> resolveTaskIds(TransmitRequest request) {
        String scope = normalizeScope(request == null ? null : request.selectScope());
        if ("ALL".equals(scope)) {
            var ctx = currentRequestContextService.current();
            QueryRequest filters = request == null ? null : request.filters();
            requireRegion(filters);
            MapSqlParameterSource params = new MapSqlParameterSource();
            String sql = "select taskId from (" + buildListBaseSql(filters, params, ctx.userId(), ctx.positionId()) + ")";
            return jdbcTemplate.queryForList(sql, params, String.class);
        }
        List<String> taskIds = normalizeTaskIds(request == null ? null : request.taskIds());
        if (taskIds.isEmpty()) {
            throw new WcsException("CASE_TRANSMIT_EMPTY", "请选择需要转派的任务");
        }
        return taskIds;
    }

    private void requireRegion(QueryRequest filters) {
        if (filters == null || !StringUtils.hasText(filters.regionCde())) {
            throw new WcsException("CASE_TRANSMIT_REGION_REQUIRED", "区域代码不能为空，请确认已分配专员处理区域！");
        }
    }

    private boolean isDueDateOutOfPartnerRange(Date dueDate, AgentInfomation agent) {
        if (agent.getPartnerStartDate() != null && dueDate.before(truncate(agent.getPartnerStartDate()))) {
            return true;
        }
        if (agent.getPartnerEndDate() != null && dueDate.after(truncate(agent.getPartnerEndDate()))) {
            return true;
        }
        return false;
    }

    private Date truncate(Date date) {
        LocalDate local = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(local.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String parsePositionId(String agentPosition) {
        int idx = agentPosition.indexOf(':');
        if (idx <= 0 || idx >= agentPosition.length() - 1) {
            throw new WcsException("CASE_TRANSMIT_INVALID_AGENT", "目标外包公司格式无效");
        }
        return agentPosition.substring(0, idx).trim();
    }

    private String parseAgentId(String agentPosition) {
        int idx = agentPosition.indexOf(':');
        if (idx <= 0 || idx >= agentPosition.length() - 1) {
            throw new WcsException("CASE_TRANSMIT_INVALID_AGENT", "目标外包公司格式无效");
        }
        return agentPosition.substring(idx + 1).trim();
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(
            String baseSql, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = startRow + pageSize;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private Row toRow(Map<String, Object> row) {
        return new Row(
                asString(row.get("TASKID")),
                asString(row.get("CASEID")),
                asString(row.get("REGIONNAME")),
                asString(row.get("CITYNAME")),
                asString(row.get("STATENAME")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("CONTRACTNO")),
                asInteger(row.get("OVERDUEDAYS")),
                asBigDecimal(row.get("TOTALODAMT")),
                asString(row.get("AGENTNAME")),
                asString(row.get("HAND")),
                asString(row.get("PLACDATE")),
                asString(row.get("DUEDATE")),
                asBigDecimal(row.get("PLACAMOUNT")),
                asString(row.get("TASKCATEGORYNAME")));
    }

    private List<OptionItem> toOptions(EnumLoader.EnumData enumData) {
        if (enumData == null || enumData.getData() == null) {
            return List.of();
        }
        return enumData.getData().stream()
                .map(entry -> new OptionItem(entry.id(), entry.value()))
                .filter(item -> StringUtils.hasText(item.value()))
                .toList();
    }

    private String resolveOrderBy(QueryRequest filters) {
        String orderBy = trimToNull(filters == null ? null : filters.orderBy());
        if ("OutsourceCase.dueDate".equals(orderBy) || "dueDate".equalsIgnoreCase(orderBy) || orderBy == null) {
            return "oc.DUE_DATE";
        }
        return "oc.DUE_DATE";
    }

    private String resolveOrderSort(QueryRequest filters) {
        String sort = trimToNull(filters == null ? null : filters.orderSort());
        if (sort == null) {
            return "asc";
        }
        String upper = sort.toUpperCase(Locale.ROOT);
        if ("D".equals(upper) || "DESC".equals(upper)) {
            return "desc";
        }
        return "asc";
    }

    private String normalizeOperator(String operator, String defaultOp) {
        String op = trimToNull(operator);
        if (op == null) {
            return defaultOp;
        }
        String lower = op.toLowerCase(Locale.ROOT);
        if (!ALLOWED_OPS.contains(lower)) {
            return defaultOp;
        }
        return lower;
    }

    private List<String> splitInValues(String raw) {
        String[] parts = raw.split("[,;\\s]+");
        List<String> values = new ArrayList<>();
        for (String part : parts) {
            String value = trimToNull(part);
            if (value != null) {
                values.add(value);
            }
        }
        return values;
    }

    private String normalizeScope(String selectScope) {
        String normalized = trimToNull(selectScope);
        if (normalized == null) {
            return "PAGE";
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if (!SELECTABLE_SCOPES.contains(upper)) {
            throw new WcsException("CASE_TRANSMIT_INVALID_SCOPE", "不支持的选择范围");
        }
        return upper;
    }

    private List<String> normalizeTaskIds(List<String> taskIds) {
        if (taskIds == null) {
            return List.of();
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String taskId : taskIds) {
            String value = trimToNull(taskId);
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
        return pageSize;
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("CASE_TRANSMIT_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String blankToNull(String value) {
        return trimToNull(value);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return new SimpleDateFormat("yyyy-MM-dd").format(date);
        }
        return String.valueOf(value);
    }

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private BigDecimal asBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(String.valueOf(value));
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private double nullToZero(Double value) {
        return value == null ? 0D : value;
    }

    private String uuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
