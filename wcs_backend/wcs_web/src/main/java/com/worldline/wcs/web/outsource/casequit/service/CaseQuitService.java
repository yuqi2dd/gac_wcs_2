package com.worldline.wcs.web.outsource.casequit.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCode;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.jpa.collectioncode.SysCollection;
import com.worldline.wcs.base.jpa.collectioncode.SysCollectionRepository;
import com.worldline.wcs.base.jpa.csuserarea.CsUserArea;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHs;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHsRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.InitResponse;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.OptionItem;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitResult;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.Row;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

/**
 * 外包案件手工退案业务：
 * 查询可退案列表，并将选中任务转回待外包队列、归档外包案件、写入系统催收记录。
 */
@Service
public class CaseQuitService {

    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    private static final String CATEGORY_PRE_OUTSOURCE = "PRE_OUTSOC";
    private static final String OUTSOURCE_STATUS_ASSIGNING = "A";
    private static final String OUTSOURCE_STATUS_RETURN = "R";
    private static final String COLLECTION_CODE_USER_QUIT = "USQT";
    private static final String TASK_STATUS_CLOSED = "0500";
    private static final String TASK_STATUS_NEW = "0300";
    private static final String SYSTEM_OPERATOR = "SYSTEM";
    private static final String SCOPE_PAGE = "PAGE";
    private static final String SCOPE_ALL = "ALL";
    private static final Set<String> SELECTABLE_SCOPES = Set.of(SCOPE_PAGE, SCOPE_ALL);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final CurrentRequestContextService currentRequestContextService;
    private final EnumLoader enumLoader;
    private final SystemBusinessDateService businessDateService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final OutsourceCaseRepository outsourceCaseRepository;
    private final OutsourceCaseHsRepository outsourceCaseHsRepository;
    private final CollectionCodeRepository collectionCodeRepository;
    private final SysCollectionRepository sysCollectionRepository;
    private final CsUserAreaRepository csUserAreaRepository;
    private final UserPositionRepository userPositionRepository;
    private final TransactionTemplate transactionTemplate;

    public CaseQuitService(
            NamedParameterJdbcTemplate jdbcTemplate,
            CurrentRequestContextService currentRequestContextService,
            EnumLoader enumLoader,
            SystemBusinessDateService businessDateService,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            TaskCategoryRepository taskCategoryRepository,
            OutsourceCaseRepository outsourceCaseRepository,
            OutsourceCaseHsRepository outsourceCaseHsRepository,
            CollectionCodeRepository collectionCodeRepository,
            SysCollectionRepository sysCollectionRepository,
            CsUserAreaRepository csUserAreaRepository,
            UserPositionRepository userPositionRepository,
            PlatformTransactionManager transactionManager) {
        this.jdbcTemplate = jdbcTemplate;
        this.currentRequestContextService = currentRequestContextService;
        this.enumLoader = enumLoader;
        this.businessDateService = businessDateService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.outsourceCaseRepository = outsourceCaseRepository;
        this.outsourceCaseHsRepository = outsourceCaseHsRepository;
        this.collectionCodeRepository = collectionCodeRepository;
        this.sysCollectionRepository = sysCollectionRepository;
        this.csUserAreaRepository = csUserAreaRepository;
        this.userPositionRepository = userPositionRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * 装载页面初始化数据。
     * 区域下拉会剔除当前用户岗位未管辖的区域，避免无权限查询。
     */
    public InitResponse init() {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        Set<String> unmanagedRegions = loadUnmanagedRegionCodes(userId, positionId);
        List<OptionItem> regions = toOptions(enumLoader.loadByName("cityRegionList")).stream()
                .filter(item -> !unmanagedRegions.contains(item.value()))
                .toList();
        return new InitResponse(
                userId,
                positionId,
                toOptions(enumLoader.loadByName("agentList")),
                toOptions(enumLoader.loadByName("taskTypeName")),
                regions);
    }

    /**
     * 分页查询外包中且当前岗位可管辖的案件。
     * 区域代码必填，岗位必须与请求头一致，防止越权。
     */
    public PageInfo<Row> query(SearchCommonVO<QueryRequest> request) {
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        QueryRequest filters = request == null ? null : request.getFilters();
        requireRegion(filters);
        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildListBaseSql(filters, params);
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        return PageInfo.of(pageIndex, pageSize, total, rows.stream().map(this::toRow).toList());
    }

    /**
     * 批量手工退案。
     * 每个任务独立事务：转 PRE_OUTSOC → 外包案件归档 → 写系统催收 USQT。
     */
    public QuitResult quit(QuitRequest request) {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        List<String> taskIds = resolveTaskIds(request);
        if (taskIds.isEmpty()) {
            throw new WcsException("CASE_QUIT_EMPTY", "请选择需要退案的任务");
        }
        CollectionCode collectionCode = collectionCodeRepository
                .findFirstByCollectionCodeName(COLLECTION_CODE_USER_QUIT)
                .orElseThrow(() -> new WcsException("COLLECTION_CODE_MISSING", "未配置手工退案催收代码 USQT"));
        TaskCategory preOutCategory = taskCategoryRepository.findById(CATEGORY_PRE_OUTSOURCE)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "待外包队列不存在"));
        int quitCount = 0;
        for (String taskId : taskIds) {
            if (!StringUtils.hasText(taskId)) {
                continue;
            }
            String normalizedTaskId = taskId.trim();
            try {
                transactionTemplate.executeWithoutResult(status ->
                        quitOne(normalizedTaskId, userId, positionId, collectionCode, preOutCategory));
                quitCount++;
            } catch (WcsException ex) {
                throw ex;
            } catch (RuntimeException ex) {
                throw new WcsException("CASE_QUIT_FAILED", "退案失败：" + firstMessage(ex), ex);
            }
        }
        if (quitCount == 0) {
            throw new WcsException("CASE_QUIT_EMPTY", "未找到可退案的任务");
        }
        return new QuitResult(quitCount);
    }

    /**
     * 单笔退案：关旧建新到待外包、归档外包案件、写系统催收。
     */
    private void quitOne(
            String taskId,
            String operatorUserId,
            String operatorPositionId,
            CollectionCode collectionCode,
            TaskCategory preOutCategory) {
        RuTask sourceTask = ruTaskRepository.findById(taskId)
                .orElseThrow(() -> new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在：" + taskId));
        if (sourceTask.getClosedTime() != null) {
            throw new WcsException("TASK_CLOSED", "任务已关闭，无法退案：" + taskId);
        }
        CaseSumNew caseSum = caseSumNewRepository.findById(sourceTask.getCaseId())
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在：" + sourceTask.getCaseId()));
        String targetPositionId = resolvePreOutPosition(caseSum, preOutCategory);
        String targetUserId = resolvePreOutUser(preOutCategory, targetPositionId);
        assertUniqueOpenTask(sourceTask, preOutCategory);

        LocalDateTime bizNow = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        Date bizDate = Date.from(bizNow.atZone(ZoneId.systemDefault()).toInstant());
        LocalDate bizDay = businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE);
        Date realDueDate = Date.from(bizDay.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // 对齐旧 transferCase：关闭原外包任务，创建系统待外包任务。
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
                .addValue("operator", SYSTEM_OPERATOR)
                .addValue("taskId", taskId));
        if (closed == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭：" + taskId);
        }

        RuTask newTask = new RuTask();
        newTask.setTaskId(uuidHex());
        newTask.setCaseId(sourceTask.getCaseId());
        newTask.setTaskCategoryId(preOutCategory.getTaskCategoryId());
        newTask.setTaskCategoryName(firstNonBlank(
                preOutCategory.getTaskCategoryNameCn(), preOutCategory.getTaskCategoryId()));
        newTask.setPositionId(targetPositionId);
        newTask.setUserId(targetUserId);
        newTask.setCreateTime(bizDate);
        newTask.setLastUpdateTime(bizDate);
        newTask.setStatus(TASK_STATUS_NEW);
        newTask.setCreateType("S");
        ruTaskRepository.save(newTask);

        OutsourceCase outsourceCase = outsourceCaseRepository.findFirstByTaskId(taskId)
                .or(() -> outsourceCaseRepository.findFirstByCaseIdAndStatus(
                        sourceTask.getCaseId(), OUTSOURCE_STATUS_ASSIGNING))
                .or(() -> outsourceCaseRepository.findFirstByCaseId(sourceTask.getCaseId()))
                .orElseThrow(() -> new WcsException("OUTSOURCE_CASE_NOT_FOUND", "外包案件不存在：" + taskId));
        archiveOutsourceCase(outsourceCase, realDueDate);
        writeSysCollection(collectionCode, operatorUserId, operatorPositionId, sourceTask);
    }

    /**
     * 将外包案件写入历史并置为退案状态。
     */
    private void archiveOutsourceCase(OutsourceCase outsourceCase, Date realDueDate) {
        OutsourceCaseHs history = new OutsourceCaseHs();
        history.setId(uuidHex());
        history.setTaskId(outsourceCase.getTaskId());
        history.setCaseId(outsourceCase.getCaseId());
        history.setTaskCategoryId(outsourceCase.getTaskCategoryId());
        history.setOutsourceTimes(outsourceCase.getOutsourceTimes() == null
                ? null
                : outsourceCase.getOutsourceTimes().longValue());
        history.setHand(outsourceCase.getHand());
        history.setDueDate(outsourceCase.getDueDate());
        history.setPlacDate(outsourceCase.getPlacDate());
        history.setSysPlacDate(outsourceCase.getSysPlacDate());
        history.setPlacAmount(outsourceCase.getPlacAmount() == null
                ? null
                : outsourceCase.getPlacAmount().doubleValue());
        history.setPlacType(outsourceCase.getPlacType());
        history.setStatus(outsourceCase.getStatus());
        history.setSustainedDays(outsourceCase.getSustainedDays() == null
                ? null
                : outsourceCase.getSustainedDays().longValue());
        history.setPositionId(outsourceCase.getPositionId());
        history.setAgentCode(outsourceCase.getAgentCode());
        history.setLastAssignedAgentCode(outsourceCase.getLastAssignedAgentCode());
        history.setContractNo(outsourceCase.getContractNo());
        history.setRealDueDate(realDueDate);
        history.setAssignPerson(outsourceCase.getAssignPerson());
        history.setAssignOverdueDD(outsourceCase.getAssignOverdueDD());
        history.setAssignM2RiskLevel(outsourceCase.getAssignM2RiskLevel());
        history.setAssignEtAmt(outsourceCase.getAssignEtAmt());
        outsourceCaseHsRepository.save(history);

        outsourceCase.setStatus(OUTSOURCE_STATUS_RETURN);
        outsourceCaseRepository.save(outsourceCase);
    }

    /** 写入系统催收记录（手工退案代码 USQT）。 */
    private void writeSysCollection(
            CollectionCode collectionCode,
            String userId,
            String positionId,
            RuTask sourceTask) {
        SysCollection sysCollection = new SysCollection();
        sysCollection.setCollectionId(uuidHex());
        sysCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
        sysCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
        sysCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
        sysCollection.setCollectionUser(userId);
        sysCollection.setPositionId(positionId);
        sysCollection.setCaseId(sourceTask.getCaseId());
        sysCollection.setTaskId(sourceTask.getTaskId());
        sysCollection.setContractNo("");
        sysCollection.setCommitDate(Date.from(
                businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()));
        sysCollectionRepository.save(sysCollection);
    }

    /**
     * 待外包队列岗位：按区域 + 外包诉讼标识 + 案型取专员区域映射。
     */
    private String resolvePreOutPosition(CaseSumNew caseSum, TaskCategory preOutCategory) {
        if (!StringUtils.hasText(caseSum.getRegionCde())
                || !StringUtils.hasText(caseSum.getOutsourceLitigaFlag())
                || !StringUtils.hasText(preOutCategory.getCaseTypeId())) {
            throw new WcsException("ASSIGNED_POSITION_EMPTY", "无法确定待外包岗位，请检查专员区域配置");
        }
        List<CsUserArea> mappings = csUserAreaRepository
                .findByIdTypeAndIdOutsourceLitigaFlagAndIdAreaCodeAndIdTaskCategoryOrderByIdPositionId(
                        "N",
                        caseSum.getOutsourceLitigaFlag(),
                        caseSum.getRegionCde(),
                        preOutCategory.getCaseTypeId());
        if (mappings.isEmpty()) {
            throw new WcsException(
                    "ASSIGNED_POSITION_EMPTY",
                    "待外包队列未匹配到岗位：" + preOutCategory.getTaskCategoryId());
        }
        String positionId = blankToNull(mappings.get(0).getId().getPositionId());
        if (!StringUtils.hasText(positionId)) {
            throw new WcsException("ASSIGNED_POSITION_EMPTY", "待外包队列岗位为空");
        }
        return positionId;
    }

    /** USER 分配方式时取岗位下第一个用户；GROUP 清空用户。 */
    private String resolvePreOutUser(TaskCategory preOutCategory, String positionId) {
        if (!"USER".equalsIgnoreCase(blankToNull(preOutCategory.getAssignMethod()))) {
            return null;
        }
        List<UserPosition> users = userPositionRepository.findByPositionIdOrderByUserId(positionId);
        if (users.isEmpty() || !StringUtils.hasText(users.get(0).getUserId())) {
            throw new WcsException(
                    "ASSIGNED_USER_EMPTY",
                    "待外包队列未匹配到处理人：" + preOutCategory.getTaskCategoryId() + "/" + positionId);
        }
        return users.get(0).getUserId();
    }

    /**
     * 同案同案型未关闭任务唯一性校验（对齐旧 StepUniqueTaskRule）。
     */
    private void assertUniqueOpenTask(RuTask sourceTask, TaskCategory targetCategory) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select task.TASK_ID as taskId,
                       nvl(ccs.SME_FLAG, 'N') as smeFlag,
                       cate.CASE_TYPE_ID as caseTypeId,
                       task.TASK_CATEGORY_ID as taskCategoryId
                  from TH_RU_TASK task
                  join CM_CASE_SUM ccs on ccs.CASE_ID = task.CASE_ID
                  join TH_TASK_CATEGORY cate on cate.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                 where task.CASE_ID = :caseId
                   and task.TASK_ID <> :taskId
                   and task.CLOSED_TIME is null
                   and cate.CASE_TYPE_ID in (
                        select CASE_TYPE_ID from TH_TASK_CATEGORY where TASK_CATEGORY_ID = :targetCategoryId
                   )
                """, new MapSqlParameterSource()
                .addValue("caseId", sourceTask.getCaseId())
                .addValue("taskId", sourceTask.getTaskId())
                .addValue("targetCategoryId", targetCategory.getTaskCategoryId()));
        if (rows.isEmpty()) {
            return;
        }
        Map<String, Object> first = rows.get(0);
        String smeFlag = asString(first.get("SMEFLAG"));
        String caseTypeId = asString(first.get("CASETYPEID"));
        String existingCategoryId = asString(first.get("TASKCATEGORYID"));
        if ("Y".equalsIgnoreCase(smeFlag)
                && CASE_TYPE_OUTSRC.equals(caseTypeId)
                && rows.size() == 1
                && !Objects.equals(existingCategoryId, blankToNull(targetCategory.getTaskCategoryId()))) {
            return;
        }
        throw new WcsException(
                "UNIQUE_TASK_CHECK_FAILED",
                "同案同案型已存在未关闭任务：" + asString(first.get("TASKID")));
    }

    private List<String> resolveTaskIds(QuitRequest request) {
        String scope = normalizeScope(request == null ? null : request.selectScope());
        QueryRequest filters = request == null ? null : request.filters();
        if (SCOPE_ALL.equals(scope)) {
            requireRegion(filters);
            MapSqlParameterSource params = new MapSqlParameterSource();
            String sql = "select taskId from (" + buildListBaseSql(filters, params) + ")";
            return jdbcTemplate.queryForList(sql, params, String.class).stream()
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .distinct()
                    .toList();
        }
        List<String> taskIds = request == null || request.taskIds() == null
                ? List.of()
                : request.taskIds().stream()
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .filter(id -> !id.isEmpty())
                        .distinct()
                        .toList();
        return taskIds;
    }

    private String buildListBaseSql(QueryRequest filters, MapSqlParameterSource params) {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        params.addValue("userId", userId);
        params.addValue("positionId", positionId);
        params.addValue("statusAssigning", OUTSOURCE_STATUS_ASSIGNING);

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
                       to_char(oc.PLAC_DATE, 'yyyy-mm-dd') as placDate,
                       to_char(oc.DUE_DATE, 'yyyy-mm-dd') as dueDate,
                       oc.PLAC_AMOUNT as placAmount,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryName
                  from PM_OUTSOURCE_CASE oc
                  join CM_CASE_SUM cs
                    on oc.CASE_ID = cs.CASE_ID
                  join TH_TASK_CATEGORY tc
                    on oc.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                  join CT_REGION cr
                    on cs.REGION_CDE = cr.REGION_CODE
                  join BD_AGENT_INFOMATION ai
                    on oc.AGENT_CODE = ai.AGENT_ID
                  join CT_CSUSER_AREA cua
                    on cs.REGION_CDE = cua.AREA_CODE
                   and cua.TASK_CATEGORY = tc.CASE_TYPE_ID
                  join TH_RU_TASK rt
                    on oc.TASK_ID = rt.TASK_ID
                   and rt.CASE_ID = cs.CASE_ID
                   and rt.TASK_CATEGORY_ID = tc.TASK_CATEGORY_ID
                 where oc.STATUS = :statusAssigning
                   and nvl(cs.SME_FLAG, 'N') = 'N'
                   and cs.OVERDUE_DD >= cua.OD_DAYS_START
                   and cs.OVERDUE_DD <= cua.OD_DAYS_END
                   and (cua.OUTSOURCE_LITIGA_FLAG = 'A'
                        or cua.OUTSOURCE_LITIGA_FLAG = cs.OUTSOURCE_LITIGA_FLAG)
                   and cua.USER_ID = :userId
                   and cua.POSITION_ID = :positionId
                """);

        appendEqualsOrOp(sql, params, "ai.AGENT_ID", "agentId", filters == null ? null : filters.agentId(),
                filters == null ? null : filters.agentIdOp(), "=");
        appendEqualsOrOp(sql, params, "oc.TASK_CATEGORY_ID", "taskCategoryId",
                filters == null ? null : filters.taskCategoryId(),
                filters == null ? null : filters.taskCategoryIdOp(), "=");
        appendDateOp(sql, params, "oc.DUE_DATE", "dueDate1",
                filters == null ? null : filters.dueDate1(),
                filters == null ? null : filters.dueDate1Op());
        appendDateOp(sql, params, "oc.DUE_DATE", "dueDate2",
                filters == null ? null : filters.dueDate2(),
                filters == null ? null : filters.dueDate2Op());
        appendEqualsOrOp(sql, params, "cs.CASE_ID", "caseId",
                filters == null ? null : filters.caseId(),
                filters == null ? null : filters.caseIdOp(), "=");
        appendTextOp(sql, params, "cs.VEHICLE_REG_NBR", "vehicleRegNbr",
                filters == null ? null : filters.vehicleRegNbr(),
                filters == null ? null : filters.vehicleRegNbrOp());
        appendTextOp(sql, params, "cs.BUSINESS_PARTNER_NME", "bpName",
                filters == null ? null : filters.bpName(),
                filters == null ? null : filters.bpNameOp());
        appendTextOp(sql, params, "cs.CONTRACT_NO", "contractNo",
                filters == null ? null : filters.contractNo(),
                filters == null ? null : filters.contractNoOp());
        appendTextOp(sql, params, "cs.CITY_NME", "cityNme",
                filters == null ? null : filters.cityNme(),
                filters == null ? null : filters.cityNmeOp());
        appendTextOp(sql, params, "cs.STATE_NME", "stateNme",
                filters == null ? null : filters.stateNme(),
                filters == null ? null : filters.stateNmeOp());
        appendEqualsOrOp(sql, params, "cs.REGION_CDE", "regionCde",
                filters == null ? null : filters.regionCde(),
                filters == null ? null : filters.regionCdeOp(), "=");

        sql.append(" order by ").append(resolveOrderBy(filters == null ? null : filters.orderBy()))
                .append(' ')
                .append(resolveOrderSort(filters == null ? null : filters.orderSort()));
        return sql.toString();
    }

    private void appendEqualsOrOp(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String rawValue,
            String rawOp,
            String defaultOp) {
        String value = blankToNull(rawValue);
        if (value == null) {
            return;
        }
        String op = normalizeOp(rawOp, defaultOp);
        if ("in".equals(op)) {
            List<String> values = splitInValues(value);
            if (values.isEmpty()) {
                return;
            }
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(')');
            params.addValue(paramName, values);
            return;
        }
        sql.append(" and ").append(column).append(' ').append(op).append(" :").append(paramName);
        params.addValue(paramName, value);
    }

    private void appendTextOp(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String rawValue,
            String rawOp) {
        String value = blankToNull(rawValue);
        if (value == null) {
            return;
        }
        String op = normalizeOp(rawOp, "=");
        if ("like".equals(op)) {
            sql.append(" and ").append(column).append(" like :").append(paramName);
            params.addValue(paramName, "%" + value + "%");
            return;
        }
        if ("in".equals(op)) {
            List<String> values = splitInValues(value);
            if (values.isEmpty()) {
                return;
            }
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(')');
            params.addValue(paramName, values);
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName);
        params.addValue(paramName, value);
    }

    private void appendDateOp(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String rawValue,
            String rawOp) {
        String value = blankToNull(rawValue);
        if (value == null) {
            return;
        }
        String op = normalizeOp(rawOp, "=");
        if (!Set.of("=", "<=", ">=").contains(op)) {
            op = "=";
        }
        LocalDate date = parseDate(value);
        sql.append(" and trunc(").append(column).append(") ").append(op)
                .append(" trunc(:").append(paramName).append(')');
        params.addValue(paramName, java.sql.Date.valueOf(date));
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject(
                "select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0L : total;
    }

    private List<Map<String, Object>> queryPage(
            String baseSql, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = pageIndex * pageSize;
        params.addValue("startRow", startRow);
        params.addValue("endRow", endRow);
        return jdbcTemplate.queryForList("""
                select * from (
                    select page_data.*, rownum as rn from (
                        %s
                    ) page_data where rownum <= :endRow
                ) where rn > :startRow
                """.formatted(baseSql), params);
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
                toInteger(row.get("OVERDUEDAYS")),
                toBigDecimal(row.get("TOTALODAMT")),
                asString(row.get("AGENTNAME")),
                asString(row.get("HAND")),
                asString(row.get("PLACDATE")),
                asString(row.get("DUEDATE")),
                toBigDecimal(row.get("PLACAMOUNT")),
                asString(row.get("TASKCATEGORYNAME")));
    }

    private Set<String> loadUnmanagedRegionCodes(String userId, String positionId) {
        List<String> codes = jdbcTemplate.queryForList("""
                select REGION_CODE
                  from CT_REGION
                 where REGION_CODE not in (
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
        return new HashSet<>(codes);
    }

    private List<OptionItem> toOptions(EnumLoader.EnumData enumData) {
        if (enumData == null || enumData.getData() == null) {
            return List.of();
        }
        return enumData.getData().stream()
                .map(item -> new OptionItem(blankToNull(item.id()), blankToNull(item.value())))
                .filter(item -> StringUtils.hasText(item.value()))
                .toList();
    }

    private void requireRegion(QueryRequest filters) {
        if (filters == null || !StringUtils.hasText(filters.regionCde())) {
            throw new WcsException("AREA_CODE_NULL", "区域代码不能为空，请确认已分配专员处理区域！");
        }
    }

    private String resolveOrderBy(String orderBy) {
        String normalized = blankToNull(orderBy);
        if ("OutsourceCase.dueDate".equals(normalized) || "oc.DUE_DATE".equalsIgnoreCase(normalized)) {
            return "oc.DUE_DATE";
        }
        return "oc.DUE_DATE";
    }

    private String resolveOrderSort(String orderSort) {
        String normalized = blankToNull(orderSort);
        if (normalized == null) {
            return "asc";
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if ("DESC".equals(upper) || "D".equals(upper)) {
            return "desc";
        }
        return "asc";
    }

    private String normalizeScope(String selectScope) {
        String normalized = blankToNull(selectScope);
        if (normalized == null) {
            return SCOPE_PAGE;
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if ("_PAGE".equals(upper) || SCOPE_PAGE.equals(upper)) {
            return SCOPE_PAGE;
        }
        if ("_ALL".equals(upper) || SCOPE_ALL.equals(upper)) {
            return SCOPE_ALL;
        }
        if (!SELECTABLE_SCOPES.contains(upper)) {
            throw new WcsException("CASE_QUIT_SCOPE_INVALID", "选择范围无效");
        }
        return upper;
    }

    private String normalizeOp(String rawOp, String defaultOp) {
        String op = blankToNull(rawOp);
        if (op == null) {
            return defaultOp;
        }
        return op.trim().toLowerCase(Locale.ROOT);
    }

    private List<String> splitInValues(String value) {
        return Arrays.stream(value.split("[,;\\s]+"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .toList();
    }

    private LocalDate parseDate(String value) {
        String text = value.trim();
        try {
            if (text.length() > 10) {
                return LocalDateTime.parse(text, DATE_TIME_FMT).toLocalDate();
            }
            return LocalDate.parse(text, DATE_FMT);
        } catch (Exception ex) {
            throw new WcsException("DATE_FORMAT_ERROR", "日期格式错误：" + value);
        }
    }

    private int normalizePageIndex(Integer pageIndex) {
        return pageIndex == null || pageIndex < 1 ? 1 : pageIndex;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 500);
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        String text = asString(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return Integer.valueOf(text);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        String text = asString(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return new BigDecimal(text);
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String first, String second) {
        if (StringUtils.hasText(first)) {
            return first.trim();
        }
        return blankToNull(second);
    }

    private String uuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String firstMessage(Throwable ex) {
        Throwable cursor = ex;
        while (cursor.getCause() != null && cursor.getCause() != cursor) {
            cursor = cursor.getCause();
        }
        return StringUtils.hasText(cursor.getMessage()) ? cursor.getMessage() : ex.toString();
    }
}
