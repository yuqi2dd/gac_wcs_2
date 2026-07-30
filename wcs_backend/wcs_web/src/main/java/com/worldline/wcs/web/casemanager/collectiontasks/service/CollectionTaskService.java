package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.jpa.operationlink.OperationDefinition;
import com.worldline.wcs.base.jpa.operationlink.OperationLink;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.operationlink.OperationDefinitionRepository;
import com.worldline.wcs.base.jpa.operationlink.OperationLinkRepository;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageDto;
import com.worldline.wcs.web.bizparameters.tabpagelink.service.TabPageResolveService;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCategoryDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCloseRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskDetailDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskListItem;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNavigationContextDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskOperationDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTabPageDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferRequest;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.base.jpa.categoryposition.CategoryPositionRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.RolePositionRepository;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理核心服务：队列概览、任务列表/详情、下一条、转派、关闭与批量脱敏。
 * <p>
 * 列表与计数依赖 Oracle SQL（岗位/USER|GROUP/区域权限较复杂），写操作直接更新 {@code TH_RU_TASK}。
 * 当前登录用户与岗位一律取自 {@link CurrentRequestContextService}。
 */
@Service
public class CollectionTaskService {

    /** 允许执行「关闭关闭队列任务」的队列集合。 */
    private static final Set<String> CLOSE_CLOSING_CATEGORIES = Set.of(
            "OUTSRC_CLS",
            "SKIP_TRACE",
            "PRE_OUTINF",
            "INF_STOCK");

    /** 前端排序字段到实际列名的白名单映射，防止任意列注入。 */
    private static final Map<String, String> ORDER_FIELD_MAP = Map.ofEntries(
            Map.entry("cc.region_cde", "cc.REGION_CDE"),
            Map.entry("cc.state_cde", "cc.STATE_CDE"),
            Map.entry("cc.city_cde", "cc.CITY_CDE"),
            Map.entry("cc.ptp_result", "cc.PTP_RESULT"),
            Map.entry("contract.EXTERNAL_CONTRACT_NBR", "contract.EXTERNAL_CONTRACT_NBR"),
            Map.entry("cc.WRITE_OFF_FLAG", "cc.WRITE_OFF_FLAG"),
            Map.entry("cc.RESIDE_DUE_PRINCIPAL_AMT", "cc.RESIDE_DUE_PRINCIPAL_AMT"),
            Map.entry("cc.risk_level", "cc.RISK_LEVEL"),
            Map.entry("task.create_time", "task.CREATE_TIME"),
            Map.entry("task.appoint_date", "task.APPOINT_DATE"),
            Map.entry("cc.last_collection_code", "cc.LAST_COLLECTION_CODE"),
            Map.entry("cc.last_collection_time", "cc.LAST_COLLECTION_TIME"),
            Map.entry("cc.overdue_dd", "cc.OVERDUE_DD"),
            Map.entry("cc.total_Od_Amt", "cc.TOTAL_OD_AMT"),
            Map.entry("cc.curr_Rental_Id", "cc.CURR_RENTAL_ID"));

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final TaskCategoryRepository taskCategoryRepository;
    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final UserPositionRepository userPositionRepository;
    private final RolePositionRepository rolePositionRepository;
    private final CategoryPositionRepository categoryPositionRepository;
    private final OperationLinkRepository operationLinkRepository;
    private final OperationDefinitionRepository operationDefinitionRepository;
    private final TabPageResolveService tabPageResolveService;
    private final CurrentRequestContextService currentRequestContextService;

    public CollectionTaskService(
            NamedParameterJdbcTemplate jdbcTemplate,
            TaskCategoryRepository taskCategoryRepository,
            PositionRepository positionRepository,
            UserRepository userRepository,
            UserPositionRepository userPositionRepository,
            RolePositionRepository rolePositionRepository,
            CategoryPositionRepository categoryPositionRepository,
            OperationLinkRepository operationLinkRepository,
            OperationDefinitionRepository operationDefinitionRepository,
            TabPageResolveService tabPageResolveService,
            CurrentRequestContextService currentRequestContextService) {
        this.jdbcTemplate = jdbcTemplate;
        this.taskCategoryRepository = taskCategoryRepository;
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.userPositionRepository = userPositionRepository;
        this.rolePositionRepository = rolePositionRepository;
        this.categoryPositionRepository = categoryPositionRepository;
        this.operationLinkRepository = operationLinkRepository;
        this.operationDefinitionRepository = operationDefinitionRepository;
        this.tabPageResolveService = tabPageResolveService;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 查询当前用户可见的任务队列概览（含总数/未处理/已处理）。
     */
    @Transactional(readOnly = true)
    public List<CollectionTaskCategoryDto> categories() {
        String normalizedUserId = currentRequestContextService.currentUserId();
        String normalizedPositionId = currentRequestContextService.currentPositionId();
        return queryCategories(normalizedUserId, normalizedPositionId);
    }

    /**
     * 分页查询任务列表，并附带队列概览。
     * <p>
     * 未指定队列或类型时，默认取当前可见队列中的第一条；返回中的 {@code csUser} 控制前端专员能力入口。
     *
     * @param request 筛选、排序与分页条件；可为空
     */
    @Transactional(readOnly = true)
    public CollectionTaskQueryResponse query(CollectionTaskQueryRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        String normalizedPositionId = currentRequestContextService.currentPositionId();
        CollectionTaskQueryRequest payload = request == null ? new CollectionTaskQueryRequest() : request;
        List<CollectionTaskCategoryDto> categories = queryCategories(normalizedUserId, normalizedPositionId);
        boolean csUser = isCsUser(normalizedPositionId);
        if (categories.isEmpty()) {
            return new CollectionTaskQueryResponse(List.of(), null, null, List.of(), 0, 1, 10, csUser);
        }

        String taskCategoryId = blankToNull(payload.getTaskCategoryId());
        String type = blankToNull(payload.getType());
        // 首次进入页面未选队列时，落到第一条可见队列，避免前端空态
        if (taskCategoryId == null || type == null) {
            CollectionTaskCategoryDto fallback = categories.get(0);
            taskCategoryId = fallback.taskCategoryId();
            type = fallback.type();
        }

        payload.setTaskCategoryId(taskCategoryId);
        payload.setType(type);

        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 10 : payload.getSize();

        QueryParts queryParts = buildTaskListQuery(normalizedUserId, normalizedPositionId, payload, false);
        long total = queryCount(queryParts.baseSql(), queryParts.params());
        List<CollectionTaskListItem> list = queryTaskPage(queryParts.baseSql(), queryParts.orderBy(), queryParts.params(), page, size);

        return new CollectionTaskQueryResponse(categories, taskCategoryId, type, list, total, page, size, csUser);
    }

    /**
     * 判断当前岗位是否为外包/诉讼/收车等信息专员岗位。
     * 用于控制车辆信息导入等专员能力入口。
     */
    public boolean currentUserIsCsUser() {
        return isCsUser(currentRequestContextService.currentPositionId());
    }

    /**
     * 校验合同号是否落在当前用户指定队列的可处理任务范围内。
     * 车辆信息导入前调用，防止导入非本人队列合同。
     *
     * @param taskCategoryId 当前任务队列
     * @param type           USER（个人）或 GROUP（组）
     * @param contractNo     待导入合同号
     * @return true 表示当前用户对该合同有操作权限
     */
    @Transactional(readOnly = true)
    public boolean ownsContractInTaskList(String taskCategoryId, String type, String contractNo) {
        String normalizedContractNo = blankToNull(contractNo);
        if (normalizedContractNo == null) {
            return false;
        }
        String normalizedUserId = currentRequestContextService.currentUserId();
        String normalizedPositionId = currentRequestContextService.currentPositionId();
        String resolvedCategoryId = requireText(taskCategoryId, "taskCategoryId 不能为空");
        String resolvedType = requireText(type, "type 不能为空").toUpperCase(Locale.ROOT);
        boolean csUser = isCsUser(normalizedPositionId);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", normalizedUserId)
                .addValue("positionId", normalizedPositionId)
                .addValue("taskCategoryId", resolvedCategoryId)
                .addValue("exactContractNo", normalizedContractNo);
        // 仅复用任务列表权限 where，追加合同精确匹配；不带 order by，便于 count 子查询。
        String sql = "select count(1) from ("
                + baseSelectSql(resolvedType, csUser, true)
                + " and (contract.EXTERNAL_CONTRACT_NBR = :exactContractNo or cc.CONTRACT_NO = :exactContractNo)"
                + ") owned_contract";
        Long count = jdbcTemplate.queryForObject(sql, params, Long.class);
        return count != null && count > 0;
    }

    /**
     * 加载任务办理工作台详情：案件摘要、动态功能按钮与动态页签。
     *
     * @param taskId         任务主键
     * @param taskCategoryId 前端携带的队列（导航用）；为空时回退任务自身队列
     * @param type           USER / GROUP；为空时按任务是否有承办人推断
     */
    @Transactional(readOnly = true)
    public CollectionTaskDetailDto detail(String taskId, String taskCategoryId, String type) {
        String normalizedPositionId = currentRequestContextService.currentPositionId();
        TaskSnapshot task = loadTaskSnapshot(requireText(taskId, "taskId 不能为空"));
        // 无显式 type 时：无承办人视为组任务，否则个人任务
        String resolvedType = StringUtils.hasText(type)
                ? type.trim().toUpperCase(Locale.ROOT)
                : (task.userId() == null ? "GROUP" : "USER");
        List<CollectionTaskOperationDto> operations = resolveOperations(
                task.caseTypeId(),
                task.taskCategoryId(),
                normalizedPositionId,
                task.smeFlag());
        List<CollectionTaskTabPageDto> tabs = resolveTabs(
                task.caseTypeId(),
                task.taskCategoryId(),
                normalizedPositionId,
                task.smeFlag());
        Position currentPosition = positionRepository.findById(normalizedPositionId).orElse(null);
        User currentUser = task.userId() == null ? null : userRepository.findById(task.userId()).orElse(null);
        return new CollectionTaskDetailDto(
                task.taskId(),
                task.taskCategoryId(),
                task.taskCategoryName(),
                task.caseTypeId(),
                task.caseId(),
                task.contractNo(),
                task.contractId(),
                task.bpName(),
                normalizedPositionId,
                currentPosition == null ? null : blankToNull(currentPosition.getPositionName()),
                task.userId(),
                currentUser == null ? null : firstNonBlank(currentUser.getUserNameCn(), currentUser.getUserNameEn(), currentUser.getUserId()),
                task.provinceName(),
                task.cityName(),
                task.regionName(),
                task.dealerName(),
                task.occupation(),
                task.product(),
                task.carStyle(),
                task.appointTime(),
                task.createTime(),
                task.lastActionName(),
                task.lastActionTime(),
                task.riskLevel(),
                task.scoreCard(),
                task.m2RiskLevel(),
                task.m2ScoreCard(),
                task.totalOdDays(),
                task.totalOdAmt(),
                task.writeOffFlagRaw(),
                task.writeoffStatus(),
                task.repossStatus(),
                task.jlFlag(),
                task.absFlag(),
                task.lawstep(),
                task.repairStatus(),
                task.parallelFlag(),
                true,
                true,
                // 仅特定关闭类队列开放「关闭关闭队列任务」
                CLOSE_CLOSING_CATEGORIES.contains(task.taskCategoryId()),
                operations,
                tabs,
                new CollectionTaskNavigationContextDto(
                        blankToNull(taskCategoryId) == null ? task.taskCategoryId() : blankToNull(taskCategoryId),
                        resolvedType,
                        task.taskId()));
    }

    /**
     * 在当前筛选条件下取下一条未处理任务。
     * <p>
     * 仅轮询状态为新任务/未处理（0300/0420）的记录；已处理（0410）不参与。
     * 没有下一条时 {@code taskId} 为 null，前端应回到任务列表。
     *
     * @param currentTaskId 当前正在办理的任务
     * @param request       与列表一致的筛选条件（须含 taskCategoryId、type）
     */
    @Transactional(readOnly = true)
    public CollectionTaskNextTaskResponse nextTask(String currentTaskId, CollectionTaskQueryRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        String normalizedPositionId = currentRequestContextService.currentPositionId();
        CollectionTaskQueryRequest payload = request == null ? new CollectionTaskQueryRequest() : request;
        requireText(currentTaskId, "currentTaskId 不能为空");
        QueryParts queryParts = buildTaskListQuery(normalizedUserId, normalizedPositionId, payload, true);
        // 必须插在 order by 之前，否则条件会落在排序子句后导致语法错误
        String nextSql = injectBeforeOrderBy(
                queryParts.baseSql(),
                " and task.STATUS in ('0300', '0420') ");
        List<String> taskIds = queryTaskIds(nextSql, queryParts.orderBy(), queryParts.params());
        if (taskIds.isEmpty()) {
            return new CollectionTaskNextTaskResponse(
                    null, blankToNull(payload.getTaskCategoryId()), blankToNull(payload.getType()));
        }
        int currentIndex = taskIds.indexOf(currentTaskId);
        // 当前任务已不在未处理列表（例如刚保存为 0410）时，从列表头开始取
        String nextTaskId = currentIndex < 0
                ? taskIds.get(0)
                : taskIds.get((currentIndex + 1) % taskIds.size());
        // 环绕后又回到自己，说明队列里没有其它未处理任务
        if (Objects.equals(nextTaskId, currentTaskId)) {
            return new CollectionTaskNextTaskResponse(
                    null, blankToNull(payload.getTaskCategoryId()), blankToNull(payload.getType()));
        }
        return new CollectionTaskNextTaskResponse(
                nextTaskId, blankToNull(payload.getTaskCategoryId()), blankToNull(payload.getType()));
    }

    /**
     * 在 SQL 的 order by 之前插入附加 where 条件；无 order by 时追加到末尾。
     */
    private String injectBeforeOrderBy(String sql, String clause) {
        String normalized = sql == null ? "" : sql;
        int orderAt = normalized.toLowerCase(Locale.ROOT).lastIndexOf(" order by ");
        if (orderAt < 0) {
            return normalized + clause;
        }
        return normalized.substring(0, orderAt) + clause + normalized.substring(orderAt);
    }

    /**
     * 组装转派候选：同案型下的目标队列、队列绑定岗位、岗位下用户。
     * 未指定目标队列/岗位时，默认当前任务队列及该队列第一个岗位。
     */
    @Transactional(readOnly = true)
    public CollectionTaskTransferOptionsResponse transferOptions(
            String taskId,
            String targetTaskCategoryId,
            String targetPositionId) {
        currentRequestContextService.current();
        TaskSnapshot task = loadTaskSnapshot(requireText(taskId, "taskId 不能为空"));
        String selectedTaskCategoryId = blankToNull(targetTaskCategoryId);
        if (selectedTaskCategoryId == null) {
            selectedTaskCategoryId = task.taskCategoryId();
        }
        // 转派目标队列限制在同一案型内，避免跨阶段误转
        List<CollectionTaskTransferOptionDto> categoryOptions = taskCategoryRepository.findAll(Sort.by("taskCategoryId")).stream()
                .filter(item -> Objects.equals(blankToNull(item.getCaseTypeId()), task.caseTypeId()))
                .map(item -> new CollectionTaskTransferOptionDto(
                        blankToNull(item.getTaskCategoryId()),
                        blankToNull(item.getTaskCategoryNameCn()),
                        blankToNull(item.getTaskCategoryNameEn())))
                .toList();
        List<CollectionTaskTransferOptionDto> positionOptions = loadPositionsByTaskCategory(selectedTaskCategoryId);
        String selectedPosition = blankToNull(targetPositionId);
        if (selectedPosition == null && !positionOptions.isEmpty()) {
            selectedPosition = positionOptions.get(0).value();
        }
        List<CollectionTaskTransferOptionDto> userOptions = loadUsersByPosition(selectedPosition);
        return new CollectionTaskTransferOptionsResponse(
                taskId,
                task.taskCategoryId(),
                selectedTaskCategoryId,
                selectedPosition,
                categoryOptions,
                positionOptions,
                userOptions);
    }

    /**
     * 转派任务到目标队列/岗位/用户。
     * 目标队列分配方式为 GROUP 时强制清空承办人，只落到岗位池。
     * 已关闭任务不可转派。
     */
    @Transactional
    public void transfer(CollectionTaskTransferRequest request) {
        String operator = currentRequestContextService.currentUserId();
        currentRequestContextService.currentPositionId();
        String taskId = requireText(request == null ? null : request.getTaskId(), "taskId 不能为空");
        String targetTaskCategoryId = requireText(request == null ? null : request.getTargetTaskCategoryId(), "目标任务队列不能为空");
        String targetPositionId = requireText(request == null ? null : request.getTargetPositionId(), "目标岗位不能为空");
        String targetUserId = blankToNull(request == null ? null : request.getTargetUserId());

        TaskCategory targetCategory = taskCategoryRepository.findById(targetTaskCategoryId)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "目标任务队列不存在"));
        // 组分配队列不能指定个人，避免任务挂到个人却不出现在组池
        if ("GROUP".equalsIgnoreCase(blankToNull(targetCategory.getAssignMethod()))) {
            targetUserId = null;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("taskId", taskId)
                .addValue("taskCategoryId", targetTaskCategoryId)
                .addValue("positionId", targetPositionId)
                .addValue("userId", targetUserId)
                .addValue("operator", operator)
                .addValue("updateTime", Timestamp.valueOf(LocalDateTime.now()));
        // TH_RU_TASK 无 UPDATE_BY 列，承办人变更体现在 USER_ID / POSITION_ID
        int updated = jdbcTemplate.update("""
                update TH_RU_TASK
                   set TASK_CATEGORY_ID = :taskCategoryId,
                       POSITION_ID = :positionId,
                       USER_ID = :userId,
                       LAST_UPDATE_TIME = :updateTime,
                       HANDLER = :operator
                 where TASK_ID = :taskId
                   and CLOSED_TIME is null
                """, params);
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    /**
     * 手工关闭任务：写入关闭时间与关闭人，已关闭任务不可重复关闭。
     */
    @Transactional
    public void closeManual(CollectionTaskCloseRequest request) {
        String operator = currentRequestContextService.currentUserId();
        currentRequestContextService.currentPositionId();
        int updated = jdbcTemplate.update("""
                update TH_RU_TASK
                   set CLOSED_TIME = :closedTime,
                       CLOSE_BY = :closeBy
                 where TASK_ID = :taskId
                   and CLOSED_TIME is null
                """, new MapSqlParameterSource()
                .addValue("closedTime", Timestamp.valueOf(LocalDateTime.now()))
                .addValue("closeBy", operator)
                .addValue("taskId", requireText(request == null ? null : request.getTaskId(), "taskId 不能为空")));
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    /**
     * 关闭「关闭类」队列中的任务。
     * 仅 {@link #CLOSE_CLOSING_CATEGORIES} 内的队列允许调用，否则拒绝。
     */
    @Transactional
    public void closeClosing(CollectionTaskCloseRequest request) {
        String taskId = requireText(request == null ? null : request.getTaskId(), "taskId 不能为空");
        String operator = currentRequestContextService.currentUserId();
        currentRequestContextService.currentPositionId();
        TaskSnapshot snapshot = loadTaskSnapshot(taskId);
        if (!CLOSE_CLOSING_CATEGORIES.contains(snapshot.taskCategoryId())) {
            throw new WcsException("COLLECTION_TASK_CLOSE_FORBIDDEN", "当前任务队列不支持关闭关闭队列任务");
        }
        int updated = jdbcTemplate.update("""
                update TH_RU_TASK
                   set CLOSED_TIME = :closedTime,
                       CLOSE_BY = :closeBy
                 where TASK_ID = :taskId
                   and CLOSED_TIME is null
                """, new MapSqlParameterSource()
                .addValue("closedTime", Timestamp.valueOf(LocalDateTime.now()))
                .addValue("closeBy", operator)
                .addValue("taskId", taskId));
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    /**
     * 批量提交合同脱敏查看申请。
     * 同一用户同一合同当日已有申请则记为失败，不中断其余合同处理。
     *
     * @return 成功/失败件数及失败明细
     */
    @Transactional
    public CollectionTaskBatchDesensitizationResponse batchDesensitization(
            CollectionTaskBatchDesensitizationRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        currentRequestContextService.currentPositionId();
        List<String> contractNos = request == null || request.getContractNos() == null
                ? List.of()
                : request.getContractNos().stream()
                        .map(this::blankToNull)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (contractNos.isEmpty()) {
            throw new WcsException("COLLECTION_TASK_INVALID_REQUEST", "合同号列表不能为空");
        }

        User user = userRepository.findById(normalizedUserId).orElse(null);
        String userName = user == null ? normalizedUserId : firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId());
        int successCount = 0;
        int failCount = 0;
        List<String> failMessages = new ArrayList<>();
        for (String contractNo : contractNos) {
            try {
                // 当日重复申请直接跳过，避免同一合同堆积待审批单
                if (existsTodayApproval(normalizedUserId, contractNo)) {
                    failCount++;
                    failMessages.add(contractNo + ": 已存在当日申请");
                    continue;
                }
                String customerName = findCustomerName(contractNo);
                MapSqlParameterSource params = new MapSqlParameterSource()
                        .addValue("id", UUID.randomUUID().toString().replace("-", ""))
                        .addValue("userId", normalizedUserId)
                        .addValue("userName", userName)
                        .addValue("contractNo", contractNo)
                        .addValue("customerName", customerName)
                        .addValue("approvalStatus", "PENDING")
                        .addValue("applyTime", Timestamp.valueOf(LocalDateTime.now()))
                        .addValue("createTime", Timestamp.valueOf(LocalDateTime.now()))
                        .addValue("updateTime", Timestamp.valueOf(LocalDateTime.now()));
                jdbcTemplate.update("""
                        insert into SM_DESENSITIZATION_APPROVAL
                        (ID, USER_ID, USER_NAME, CONTRACT_NO, CUSTOMER_NAME, APPROVAL_STATUS, APPLY_TIME, CREATE_TIME, UPDATE_TIME)
                        values
                        (:id, :userId, :userName, :contractNo, :customerName, :approvalStatus, :applyTime, :createTime, :updateTime)
                        """, params);
                successCount++;
            } catch (Exception ex) {
                failCount++;
                failMessages.add(contractNo + ": " + ex.getMessage());
            }
        }
        return new CollectionTaskBatchDesensitizationResponse(successCount, failCount, failMessages);
    }

    /**
     * 按岗位汇总可见队列。
     * 专员岗位额外按片区/逾期天数过滤组任务，并排除部分外包律师队列。
     */
    private List<CollectionTaskCategoryDto> queryCategories(String userId, String positionId) {
        boolean csUser = isCsUser(positionId);
        String sql;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("positionId", positionId)
                .addValue("userId", userId);
        if (csUser) {
            // 专员：个人任务（含代管）+ 受片区约束的组任务
            sql = """
                    select cat.task_category_id as taskCategoryId,
                           cat.task_category_name_cn as taskCategoryNameCn,
                           cat.task_category_name_en as taskCategoryNameEn,
                           task.taskcount as taskCount,
                           task.newtask as newTaskCount,
                           task.handled as handledCount,
                           task.type as type
                      from TH_TASK_CATEGORY cat,
                           (
                             select rt.task_category_id,
                                    count(1) as taskcount,
                                    sum(case when rt.status in ('0300','0420') then 1 else 0 end) as newtask,
                                    sum(case when rt.status = '0410' then 1 else 0 end) as handled,
                                    'USER' as type
                               from TH_RU_TASK rt
                               left join BD_CASE_ENTRUSTMENT ce on rt.TASK_ID = ce.TASK_ID
                              where rt.position_id = :positionId
                                and ((rt.USER_ID = :userId and rt.IS_ENTRUSTMENT = 'N') or (ce.NEWUSER_ID = :userId and ce.VALID = 'Y'))
                                and rt.CLOSED_TIME is null
                              group by rt.task_category_id
                             union
                             select trt.task_category_id,
                                    count(trt.task_id) as taskcount,
                                    sum(case when trt.status in ('0300','0420') then 1 else 0 end) as newtask,
                                    sum(case when trt.status = '0410' then 1 else 0 end) as handled,
                                    'GROUP' as type
                               from TH_RU_TASK trt,
                                    CM_CASE_SUM ccs,
                                    CT_REGION cr,
                                    TH_CASE_TYPE tct,
                                    TH_TASK_CATEGORY ttc
                              where trt.USER_ID is null
                                and trt.CLOSED_TIME is null
                                and trt.TASK_CATEGORY_ID not in ('OUTSOC_THR','OUTSOC_TWO','OUTSOC_ONE','OUTSOC_FOR','OUTSOC_FIV','OUT_LAWYER')
                                and trt.POSITION_ID = :positionId
                                and ccs.case_id = trt.case_id
                                and cr.REGION_CODE = ccs.REGION_CDE
                    """ + buildRegionCondition("ccs", "trt", "tct", "ttc") + """
                              group by trt.task_category_id
                           ) task
                     where cat.task_category_id = task.task_category_id
                     order by decode(task.task_category_id,'PRE_OUTSOC',1,'PRE_LITIGA',2,3)
                    """;
        } else {
            // 普通岗位：个人任务 + 本岗位组任务池，不做片区过滤
            sql = """
                    select cat.task_category_id as taskCategoryId,
                           cat.task_category_name_cn as taskCategoryNameCn,
                           cat.task_category_name_en as taskCategoryNameEn,
                           task.taskcount as taskCount,
                           task.newtask as newTaskCount,
                           task.handled as handledCount,
                           task.type as type
                      from TH_TASK_CATEGORY cat,
                           (
                             select rt.task_category_id,
                                    count(1) as taskcount,
                                    sum(case when rt.status in ('0300','0420') then 1 else 0 end) as newtask,
                                    sum(case when rt.status = '0410' then 1 else 0 end) as handled,
                                    'USER' as type
                               from TH_RU_TASK rt
                               left join BD_CASE_ENTRUSTMENT ce on rt.TASK_ID = ce.TASK_ID
                              where rt.position_id = :positionId
                                and ((rt.USER_ID = :userId and rt.IS_ENTRUSTMENT = 'N') or (ce.NEWUSER_ID = :userId and ce.VALID = 'Y'))
                                and rt.CLOSED_TIME is null
                              group by rt.task_category_id
                             union
                             select trt.task_category_id,
                                    count(trt.task_id) as taskcount,
                                    sum(case when trt.status in ('0300','0420') then 1 else 0 end) as newtask,
                                    sum(case when trt.status = '0410' then 1 else 0 end) as handled,
                                    'GROUP' as type
                               from TH_RU_TASK trt
                              where trt.position_id = :positionId
                                and trt.USER_ID is null
                                and trt.CLOSED_TIME is null
                              group by trt.task_category_id
                           ) task
                     where cat.task_category_id = task.task_category_id
                     order by cat.task_category_id
                    """;
        }
        return jdbcTemplate.queryForList(sql, params).stream()
                .map(row -> new CollectionTaskCategoryDto(
                        asString(row.get("TASKCATEGORYID")),
                        asString(row.get("TASKCATEGORYNAMECN")),
                        asString(row.get("TASKCATEGORYNAMEEN")),
                        asLong(row.get("TASKCOUNT")),
                        asLong(row.get("NEWTASKCOUNT")),
                        asLong(row.get("HANDLEDCOUNT")),
                        asString(row.get("TYPE"))))
                .toList();
    }

    /**
     * 组装任务列表查询：权限 where + 动态筛选 + 排序。
     *
     * @param idOnly true 时只查 TASK_ID，供下一条轮询使用
     */
    private QueryParts buildTaskListQuery(String userId, String positionId, CollectionTaskQueryRequest request, boolean idOnly) {
        String taskCategoryId = requireText(request.getTaskCategoryId(), "taskCategoryId 不能为空");
        String type = requireText(request.getType(), "type 不能为空").toUpperCase(Locale.ROOT);
        boolean csUser = isCsUser(positionId);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId)
                .addValue("taskCategoryId", taskCategoryId);
        String base = baseSelectSql(type, csUser, idOnly) + buildConditionClause(request, params) + buildOrderBy(request);
        return new QueryParts(base, "", params);
    }

    /**
     * 任务列表主查询骨架。
     * USER：本人+岗位下未关闭任务；GROUP：岗位组池；专员 GROUP 再叠加片区权限。
     * 外访队列额外计算 rowColor，用于列表行底色告警。
     */
    private String baseSelectSql(String type, boolean csUser, boolean idOnly) {
        String selectColumns = idOnly
                ? " task.TASK_ID as taskId "
                : """
                    task.TASK_ID as taskId,
                    task.TASK_CATEGORY_ID as taskCategoryId,
                    cc.CASE_ID as caseId,
                    contract.EXTERNAL_CONTRACT_NBR as contractNo,
                    to_char(cc.CONTRACT_ID) as contractId,
                    bp.BUSINESS_PARTNER_NME as bpName,
                    cc.STATE_NME as provinceName,
                    cc.CITY_NME as cityName,
                    cr.REGION_NAME as regionName,
                    cc.DEALER_NME as dealerName,
                    cc.OCCUPATION_DSC as occupation,
                    cc.FINANCIAL_PRODUCT_NME as product,
                    cc.ASSET_MODEL_DSC as carStyle,
                    to_char(task.APPOINT_DATE, 'YYYY-MM-DD HH24:MI:SS') as appointTime,
                    to_char(task.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as createTime,
                    cc.LAST_COLLECTION_CODE as lastActionName,
                    to_char(cc.LAST_COLLECTION_TIME, 'YYYY-MM-DD HH24:MI:SS') as lastActionTime,
                    cc.RISK_LEVEL as riskLevel,
                    to_char(cc.SCORE_CARD) as scoreCard,
                    cc.M2_RISK_LEVEL as m2RiskLevel,
                    to_char(cc.M2_SCORE_CARD) as m2ScoreCard,
                    to_char(cc.OVERDUE_DD) as totalOdDays,
                    to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                    decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','核销中','B','待核销审批','未核销') as writeoffStatus,
                    decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车','未收车') as repossStatus,
                    cc.JL_FLAG as jlFlag,
                    contract.ABS_PROJECT as absFlag,
                    litiga.LAW_STEP as lawstep,
                    decode(cc.REPAIR_STATUS,'A','一次修改成功','B','一次修改失败','C','二次修改成功','D','二次修改失败','E','待修改','') as repairStatus,
                    case when exists (
                        select 1 from TH_RU_TASK parallel_task
                         where parallel_task.CASE_ID = task.CASE_ID
                           and parallel_task.CLOSED_TIME is null
                         group by parallel_task.CASE_ID
                        having count(parallel_task.CASE_ID) > 1
                    ) then 'Y' else 'N' end as parallelFlag,
                    (select case when sum(case when poc.status = 'A' then 1 else 0 end) > 0 then 'A' else 'N' end
                       from PM_OUTSOURCE_CASE poc
                      where poc.CASE_ID = cc.CASE_ID) as outsourceFlag,
                    task.USER_ID as userId,
                    case
                      when :taskCategoryId in ('CFV_FIELD','SME_CFV_FI') then
                        case
                          -- R：外访联系码超时且可联码超时；Y：仅外访联系码超时；N：正常
                          when nvl((
                            select round(sysdate - max(bcc.create_datetime), 0)
                              from BD_CUST_COLLECTION bcc
                             where bcc.TASK_ID = task.TASK_ID
                               and bcc.COLLECTION_CODE_NAME in ('FVBC','FVCC','FVGC')
                          ), round(sysdate - task.CREATE_TIME, 0)) > 3
                           and nvl((
                            select round(sysdate - max(bcc2.create_datetime), 0)
                              from BD_CUST_COLLECTION bcc2
                             where bcc2.TASK_ID = task.TASK_ID
                               and bcc2.COLLECTION_CODE_NAME in ('FVCH-NA','FVCW-Y','FVGH-NA','FVGH-N','FVGW-NA','FVO-NA','FVO-N','FVBH-Y','FVBH-N','FVBW-NA','FVBW-N','FVGW-Y','FVGW-N','FVCH-Y','FVCW-NA','FVO-Y','FVBH-NA','FVBW-Y','FVCH-N','FVCW-N','FVGH-Y')
                          ), round(sysdate - task.CREATE_TIME, 0)) > 10 then 'R'
                          when nvl((
                            select round(sysdate - max(bcc.create_datetime), 0)
                              from BD_CUST_COLLECTION bcc
                             where bcc.TASK_ID = task.TASK_ID
                               and bcc.COLLECTION_CODE_NAME in ('FVBC','FVCC','FVGC')
                          ), round(sysdate - task.CREATE_TIME, 0)) > 3 then 'Y'
                          when nvl((
                            select round(sysdate - max(bcc2.create_datetime), 0)
                              from BD_CUST_COLLECTION bcc2
                             where bcc2.TASK_ID = task.TASK_ID
                               and bcc2.COLLECTION_CODE_NAME in ('FVCH-NA','FVCW-Y','FVGH-NA','FVGH-N','FVGW-NA','FVO-NA','FVO-N','FVBH-Y','FVBH-N','FVBW-NA','FVBW-N','FVGW-Y','FVGW-N','FVCH-Y','FVCW-NA','FVO-Y','FVBH-NA','FVBW-Y','FVCH-N','FVCW-N','FVGH-Y')
                          ), round(sysdate - task.CREATE_TIME, 0)) > 10 then 'R'
                          else 'N'
                        end
                      else 'N'
                    end as rowColor,
                    case when task.USER_ID is null then 'GROUP' else 'USER' end as assignType
                """;
        StringBuilder sql = new StringBuilder("""
                select """).append(selectColumns).append("""
                  from TH_RU_TASK task
                  join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                  join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                  join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                  join CT_REGION cr on cr.REGION_CODE = cc.REGION_CDE
                  left join PM_LITIGA_DETAIL litiga on litiga.CASE_ID = cc.CASE_ID
                  left join SM_CUTOVER cutover on cutover.CASE_TYPE_ID = '0001'
                """);
        if ("USER".equals(type)) {
            sql.append("""
                     where task.USER_ID = :userId
                       and task.POSITION_ID = :positionId
                       and task.TASK_CATEGORY_ID = :taskCategoryId
                       and task.CLOSED_TIME is null
                       and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT = 'N')
                    """);
        } else {
            // 组任务：承办人为空；专员还需通过片区配置
            sql.append("""
                     where task.USER_ID is null
                       and task.TASK_CATEGORY_ID = :taskCategoryId
                       and task.CLOSED_TIME is null
                       and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT = 'N')
                    """);
            if (csUser) {
                sql.append(" and task.POSITION_ID = :positionId ");
                sql.append(" and exists (select 1 from TH_CASE_TYPE tct, TH_TASK_CATEGORY ttc where ");
                sql.append(buildRegionCondition("cc", "task", "tct", "ttc").replaceFirst("^\\s+and\\s+", ""));
                sql.append(") ");
            } else {
                sql.append(" and task.POSITION_ID = :positionId ");
            }
        }
        return sql.toString();
    }

    /** 拼接列表动态筛选条件；当事人名称走 BP_MAIN，合同号走外部合同号。 */
    private String buildConditionClause(CollectionTaskQueryRequest request, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder();
        addLike(sql, params, "bp.BUSINESS_PARTNER_NME", "bpName", request.getBpName());
        addLike(sql, params, "contract.EXTERNAL_CONTRACT_NBR", "contractNo", request.getContractNo());
        addEqual(sql, params, "to_char(task.CREATE_TIME, 'YYYY-MM-DD')", "createTime", request.getCreateTime());
        addLike(sql, params, "cc.STATE_NME", "province", request.getProvince());
        addLike(sql, params, "cc.CITY_NME", "city", request.getCity());
        addLike(sql, params, "cc.LAST_COLLECTION_CODE", "actionCode", request.getActionCode());
        addBetweenNumber(sql, params, "cc.OVERDUE_DD", "overdueDD1", request.getOverdueDD1(), "overdueDD2", request.getOverdueDD2(), "0", "999999");
        addBetweenNumber(sql, params, "cc.TOTAL_OD_AMT", "outstandingAmt1", request.getOutstandingAmt1(), "outstandingAmt2", request.getOutstandingAmt2(), "0", "999999999");
        addBetweenNumber(sql, params, "nvl(cc.SCORE_CARD, 0)", "scoreCard1", request.getScoreCard1(), "scoreCard2", request.getScoreCard2(), "0", "1000");
        addEqual(sql, params, "cc.REPOSS_STATUS", "repossStatus", request.getRepossStatus());
        addEqual(sql, params, "cc.JL_FLAG", "jlFlag", request.getJlFlag());
        addEqual(sql, params, "litiga.LAW_STEP", "lawstep", request.getLawstep());
        String m2RiskLevel = blankToNull(request.getM2RiskLevel());
        // M2 风险：Y=有值，N=空，其它不筛选
        if ("Y".equalsIgnoreCase(m2RiskLevel)) {
            sql.append(" and (cc.M2_RISK_LEVEL is not null and trim(cc.M2_RISK_LEVEL) <> '') ");
        } else if ("N".equalsIgnoreCase(m2RiskLevel)) {
            sql.append(" and (cc.M2_RISK_LEVEL is null or trim(cc.M2_RISK_LEVEL) = '') ");
        }
        return sql.toString();
    }

    /**
     * 构建排序：支持双字段排序；未指定时外访队列按创建时间升序，其它降序。
     */
    private String buildOrderBy(CollectionTaskQueryRequest request) {
        List<String> orders = new ArrayList<>();
        addOrder(orders, request == null ? null : request.getFirstOrderField(), request == null ? null : request.getFirstSort());
        addOrder(orders, request == null ? null : request.getSecondOrderField(), request == null ? null : request.getSecondSort());
        if (orders.isEmpty()) {
            String taskCategoryId = request == null ? null : blankToNull(request.getTaskCategoryId());
            // 外访队列优先处理更早创建的任务
            if ("CFV_FIELD".equals(taskCategoryId) || "SME_CFV_FI".equals(taskCategoryId)) {
                orders.add("task.CREATE_TIME asc");
            } else {
                orders.add("task.CREATE_TIME desc");
            }
        }
        return " order by " + String.join(", ", orders);
    }

    private void addOrder(List<String> orders, String field, String direction) {
        String normalizedField = blankToNull(field);
        if (normalizedField == null) {
            return;
        }
        String mappedField = ORDER_FIELD_MAP.get(normalizedField);
        if (mappedField == null) {
            return;
        }
        String sort = "ASC".equalsIgnoreCase(blankToNull(direction)) ? "asc" : "desc";
        orders.add(mappedField + " " + sort);
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    /** Oracle rownum 分页：先截断上界再过滤下界，避免深分页扫全表排序结果。 */
    private List<CollectionTaskListItem> queryTaskPage(String baseSql, String ignoredOrderBy, MapSqlParameterSource params, int page, int size) {
        int startRow = (page - 1) * size;
        int endRow = startRow + size;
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
        return jdbcTemplate.queryForList(sql, pageParams).stream()
                .map(this::toListItem)
                .toList();
    }

    private List<String> queryTaskIds(String baseSql, String ignoredOrderBy, MapSqlParameterSource params) {
        return jdbcTemplate.queryForList(baseSql, params).stream()
                .map(row -> asString(row.get("TASKID")))
                .filter(Objects::nonNull)
                .toList();
    }

    private CollectionTaskListItem toListItem(Map<String, Object> row) {
        return new CollectionTaskListItem(
                asString(row.get("TASKID")),
                asString(row.get("TASKCATEGORYID")),
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("CONTRACTID")),
                asString(row.get("BPNAME")),
                asString(row.get("PROVINCENAME")),
                asString(row.get("CITYNAME")),
                asString(row.get("REGIONNAME")),
                asString(row.get("DEALERNAME")),
                asString(row.get("OCCUPATION")),
                asString(row.get("PRODUCT")),
                asString(row.get("CARSTYLE")),
                asString(row.get("APPOINTTIME")),
                asString(row.get("CREATETIME")),
                asString(row.get("LASTACTIONNAME")),
                asString(row.get("LASTACTIONTIME")),
                asString(row.get("RISKLEVEL")),
                asString(row.get("SCORECARD")),
                asString(row.get("M2RISKLEVEL")),
                asString(row.get("M2SCORECARD")),
                asString(row.get("TOTALODDAYS")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("WRITEOFFSTATUS")),
                asString(row.get("REPOSSSTATUS")),
                asString(row.get("JLFLAG")),
                asString(row.get("ABSFLAG")),
                asString(row.get("LAWSTEP")),
                asString(row.get("OUTSOURCEFLAG")),
                asString(row.get("REPAIRSTATUS")),
                asString(row.get("PARALLELFLAG")),
                asString(row.get("USERID")),
                asString(row.get("ROWCOLOR")),
                asString(row.get("ASSIGNTYPE")));
    }

    /** 加载单条任务办理所需快照；任务不存在时抛业务异常。 */
    private TaskSnapshot loadTaskSnapshot(String taskId) {
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("taskId", taskId);
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select task.TASK_ID as taskId,
                           task.TASK_CATEGORY_ID as taskCategoryId,
                           category.TASK_CATEGORY_NAME_CN as taskCategoryName,
                           category.CASE_TYPE_ID as caseTypeId,
                           cc.CASE_ID as caseId,
                           contract.EXTERNAL_CONTRACT_NBR as contractNo,
                           to_char(cc.CONTRACT_ID) as contractId,
                           bp.BUSINESS_PARTNER_NME as bpName,
                           task.USER_ID as userId,
                           cc.STATE_NME as provinceName,
                           cc.CITY_NME as cityName,
                           cr.REGION_NAME as regionName,
                           cc.DEALER_NME as dealerName,
                           cc.OCCUPATION_DSC as occupation,
                           cc.FINANCIAL_PRODUCT_NME as product,
                           cc.ASSET_MODEL_DSC as carStyle,
                           to_char(task.APPOINT_DATE, 'YYYY-MM-DD HH24:MI:SS') as appointTime,
                           to_char(task.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as createTime,
                           cc.LAST_COLLECTION_CODE as lastActionName,
                           to_char(cc.LAST_COLLECTION_TIME, 'YYYY-MM-DD HH24:MI:SS') as lastActionTime,
                           cc.RISK_LEVEL as riskLevel,
                           to_char(cc.SCORE_CARD) as scoreCard,
                           cc.M2_RISK_LEVEL as m2RiskLevel,
                           to_char(cc.M2_SCORE_CARD) as m2ScoreCard,
                           to_char(cc.OVERDUE_DD) as totalOdDays,
                           to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                           cc.WRITE_OFF_FLAG as writeOffFlagRaw,
                           decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','核销中','B','待核销审批','未核销') as writeoffStatus,
                           decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车','未收车') as repossStatus,
                           cc.JL_FLAG as jlFlag,
                           contract.ABS_PROJECT as absFlag,
                           litiga.LAW_STEP as lawstep,
                           decode(cc.REPAIR_STATUS,'A','一次修改成功','B','一次修改失败','C','二次修改成功','D','二次修改失败','E','待修改','') as repairStatus,
                           case when exists (
                               select 1 from TH_RU_TASK parallel_task
                                where parallel_task.CASE_ID = task.CASE_ID
                                  and parallel_task.CLOSED_TIME is null
                                group by parallel_task.CASE_ID
                               having count(parallel_task.CASE_ID) > 1
                           ) then 'Y' else 'N' end as parallelFlag,
                           nvl(cc.SME_FLAG, '0') as smeFlag
                      from TH_RU_TASK task
                      join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                      join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                      join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                      join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                      join CT_REGION cr on cr.REGION_CODE = cc.REGION_CDE
                      left join PM_LITIGA_DETAIL litiga on litiga.CASE_ID = cc.CASE_ID
                     where task.TASK_ID = :taskId
                    """, params);
            return new TaskSnapshot(
                    asString(row.get("TASKID")),
                    asString(row.get("TASKCATEGORYID")),
                    asString(row.get("TASKCATEGORYNAME")),
                    asString(row.get("CASETYPEID")),
                    asString(row.get("CASEID")),
                    asString(row.get("CONTRACTNO")),
                    asString(row.get("CONTRACTID")),
                    asString(row.get("BPNAME")),
                    asString(row.get("USERID")),
                    asString(row.get("PROVINCENAME")),
                    asString(row.get("CITYNAME")),
                    asString(row.get("REGIONNAME")),
                    asString(row.get("DEALERNAME")),
                    asString(row.get("OCCUPATION")),
                    asString(row.get("PRODUCT")),
                    asString(row.get("CARSTYLE")),
                    asString(row.get("APPOINTTIME")),
                    asString(row.get("CREATETIME")),
                    asString(row.get("LASTACTIONNAME")),
                    asString(row.get("LASTACTIONTIME")),
                    asString(row.get("RISKLEVEL")),
                    asString(row.get("SCORECARD")),
                    asString(row.get("M2RISKLEVEL")),
                    asString(row.get("M2SCORECARD")),
                    asString(row.get("TOTALODDAYS")),
                    asString(row.get("TOTALODAMT")),
                    asString(row.get("WRITEOFFFLAGRAW")),
                    asString(row.get("WRITEOFFSTATUS")),
                    asString(row.get("REPOSSSTATUS")),
                    asString(row.get("JLFLAG")),
                    asString(row.get("ABSFLAG")),
                    asString(row.get("LAWSTEP")),
                    asString(row.get("REPAIRSTATUS")),
                    asString(row.get("PARALLELFLAG")),
                    asString(row.get("SMEFLAG")));
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在");
        }
    }

    /**
     * 解析工作台动态功能按钮。
     * 仅类型为任务按钮（T）、SME 标记匹配且案型/队列/岗位层级命中的配置生效；同操作码后者覆盖前者。
     */
    private List<CollectionTaskOperationDto> resolveOperations(String caseTypeId, String taskCategoryId, String positionId, String smeFlag) {
        List<OperationLink> links = operationLinkRepository.findAll(Sort.by(Sort.Direction.ASC, "buttonOrder", "id"));
        Map<String, OperationDefinition> definitions = operationDefinitionRepository.findAll().stream()
                .collect(Collectors.toMap(OperationDefinition::getOperateCode, Function.identity(), (left, right) -> left));
        String normalizedSme = normalizeSmeFlag(smeFlag);
        LinkedHashMap<String, OperationLink> selected = new LinkedHashMap<>();
        for (OperationLink link : links) {
            if (!"T".equalsIgnoreCase(blankToNull(link.getType()))) {
                continue;
            }
            if (!Objects.equals(normalizeSmeFlag(link.getIsSme()), normalizedSme)) {
                continue;
            }
            if (!matchesHierarchy(caseTypeId, taskCategoryId, positionId, link.getCaseTypeId(), link.getTaskCategoryId(), link.getPosition())) {
                continue;
            }
            // 同 operateCode 后写覆盖前写，保留更靠后（通常更具体）的配置
            selected.put(blankToNull(link.getOperateCode()), link);
        }
        return selected.values().stream()
                .map(link -> {
                    OperationDefinition definition = definitions.get(blankToNull(link.getOperateCode()));
                    return new CollectionTaskOperationDto(
                            blankToNull(link.getOperateCode()),
                            definition == null ? blankToNull(link.getOperateCode()) : blankToNull(definition.getOperateName()),
                            definition == null ? blankToNull(link.getOperateCode()) : blankToNull(definition.getOperateNameEn()),
                            link.getButtonOrder());
                })
                .toList();
    }

    /** 解析工作台动态页签，委托统一页签解析服务按案型/队列/岗位/SME 过滤。 */
    private List<CollectionTaskTabPageDto> resolveTabs(String caseTypeId, String taskCategoryId, String positionId, String smeFlag) {
        List<TabPageDto> tabs = tabPageResolveService.resolveTaskTabs(caseTypeId, taskCategoryId, positionId, normalizeSmeFlag(smeFlag));
        return tabs.stream()
                .map(tab -> new CollectionTaskTabPageDto(
                        blankToNull(tab.tabPageCode()),
                        blankToNull(tab.tabPageName()),
                        blankToNull(tab.tabPageNameEn()),
                        blankToNull(tab.tabPageScript()),
                        blankToNull(tab.tabPageUrl()),
                        tab.tabPageOrder()))
                .toList();
    }

    /**
     * 配置层级匹配：配置侧未填的维度视为通配；已填则必须与当前任务完全一致。
     */
    private boolean matchesHierarchy(
            String caseTypeId,
            String taskCategoryId,
            String positionId,
            String configuredCaseTypeId,
            String configuredTaskCategoryId,
            String configuredPositionId) {
        String caseType = blankToNull(configuredCaseTypeId);
        String taskCategory = blankToNull(configuredTaskCategoryId);
        String position = blankToNull(configuredPositionId);
        // 三维皆空：全局适用
        if (caseType == null && taskCategory == null && position == null) {
            return true;
        }
        if (caseType != null && !Objects.equals(caseType, blankToNull(caseTypeId))) {
            return false;
        }
        if (taskCategory != null && !Objects.equals(taskCategory, blankToNull(taskCategoryId))) {
            return false;
        }
        return position == null || Objects.equals(position, blankToNull(positionId));
    }

    private List<CollectionTaskTransferOptionDto> loadPositionsByTaskCategory(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return List.of();
        }
        List<TaskCategoryPosition> mappings = categoryPositionRepository.findByTaskCategoryIdOrderByPositionId(taskCategoryId);
        Map<String, Position> positions = positionRepository.findAllById(mappings.stream().map(TaskCategoryPosition::getPositionId).toList()).stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        return mappings.stream()
                .map(mapping -> positions.get(mapping.getPositionId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(position -> blankToNull(position.getPositionId())))
                .map(position -> new CollectionTaskTransferOptionDto(
                        blankToNull(position.getPositionId()),
                        blankToNull(position.getPositionName()),
                        blankToNull(position.getPositionNameEn())))
                .toList();
    }

    private List<CollectionTaskTransferOptionDto> loadUsersByPosition(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return List.of();
        }
        List<UserPosition> userPositions = userPositionRepository.findByPositionIdOrderByUserId(positionId);
        Map<String, User> users = userRepository.findAllById(userPositions.stream().map(UserPosition::getUserId).toList()).stream()
                .collect(Collectors.toMap(User::getUserId, Function.identity(), (left, right) -> left));
        return userPositions.stream()
                .map(item -> users.get(item.getUserId()))
                .filter(Objects::nonNull)
                .map(user -> new CollectionTaskTransferOptionDto(
                        blankToNull(user.getUserId()),
                        firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId()),
                        blankToNull(user.getUserNameEn())))
                .toList();
    }

    /** 判断用户当日是否已对该合同提交过脱敏申请。 */
    private boolean existsTodayApproval(String userId, String contractNo) {
        Long count = jdbcTemplate.queryForObject("""
                select count(1)
                  from SM_DESENSITIZATION_APPROVAL
                 where USER_ID = :userId
                   and CONTRACT_NO = :contractNo
                   and APPLY_TIME >= trunc(sysdate)
                   and APPLY_TIME < trunc(sysdate) + 1
                """, new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("contractNo", contractNo), Long.class);
        return count != null && count > 0;
    }

    /** 按合同号反查客户名称，供脱敏申请单展示；查不到返回 null。 */
    private String findCustomerName(String contractNo) {
        try {
            return jdbcTemplate.queryForObject("""
                    select bp.BUSINESS_PARTNER_NME
                      from CONTRACT c
                      join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = c.BUSINESS_PARTNER_ID
                     where c.EXTERNAL_CONTRACT_NBR = :contractNo
                    """, new MapSqlParameterSource().addValue("contractNo", contractNo), String.class);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    /**
     * 是否专员岗位：系统参数中的专员角色是否绑定到当前岗位。
     * 命中后启用片区过滤与车辆导入等专员能力。
     */
    private boolean isCsUser(String positionId) {
        Long count = jdbcTemplate.queryForObject("""
                select count(1)
                  from SM_SYSTEM_PARAM ssp
                  join SM_ROLE_POSITION srp on ssp.PARAM_VALUE = srp.ROLE_ID
                 where ssp.PARAM_NAME in (
                    'CS_OUTSOURCE_ROLE','CS_LITIGA_ROLE','REPOSS_ROLE','CS_INFOREPAIR_ROLE','CS_OUTINFO_ROLE',
                    'SME_OUTSOURCE_ROLE','SME_LITIGA_ROLE','SME_REPOSS_ROLE','SME_INFOREPAIR_ROLE','SME_OUTINFO_ROLE'
                 )
                   and srp.POSITION_ID = :positionId
                """, new MapSqlParameterSource().addValue("positionId", positionId), Long.class);
        return count != null && count > 0;
    }

    /**
     * 专员片区权限片段：区域、逾期天数区间、案型/队列映射及外包诉讼标记需同时满足。
     * {@code INF_REPAIR_OUT} 片区配置映射到案型 {@code INF_REPAIR}。
     */
    private String buildRegionCondition(String caseAlias, String taskAlias, String caseTypeAlias, String taskCategoryAlias) {
        return " and " + taskAlias + ".FOLLOW_UP_PS is null "
                + " and " + caseAlias + ".REGION_CDE in ("
                + " select area.AREA_CODE"
                + "   from CT_CSUSER_AREA area"
                + "  where area.USER_ID = :userId"
                + "    and area.POSITION_ID = :positionId"
                + "    and " + caseAlias + ".OVERDUE_DD >= area.OD_DAYS_START"
                + "    and " + caseAlias + ".OVERDUE_DD <= area.OD_DAYS_END"
                + "    and " + caseTypeAlias + ".CASE_TYPE_ID = " + taskCategoryAlias + ".CASE_TYPE_ID"
                + "    and " + taskCategoryAlias + ".CASE_TYPE_ID = (case when area.TASK_CATEGORY = 'INF_REPAIR_OUT' then 'INF_REPAIR' else area.TASK_CATEGORY end)"
                + "    and " + taskCategoryAlias + ".TASK_CATEGORY_ID = " + taskAlias + ".TASK_CATEGORY_ID"
                + "    and (area.OUTSOURCE_LITIGA_FLAG = 'A' or area.OUTSOURCE_LITIGA_FLAG = " + caseAlias + ".OUTSOURCE_LITIGA_FLAG)"
                + " ) ";
    }

    private void addLike(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" like :").append(paramName).append(" ");
        params.addValue(paramName, "%" + normalized + "%");
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addBetweenNumber(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String startParam,
            String startValue,
            String endParam,
            String endValue,
            String defaultStart,
            String defaultEnd) {
        String start = StringUtils.hasText(startValue) ? startValue.trim() : defaultStart;
        String end = StringUtils.hasText(endValue) ? endValue.trim() : defaultEnd;
        sql.append(" and ").append(column).append(" between :").append(startParam).append(" and :").append(endParam).append(" ");
        params.addValue(startParam, new BigDecimal(start));
        params.addValue(endParam, new BigDecimal(end));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("COLLECTION_TASK_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    /** SME 标记归一：1/Y 视为 SME，其余视为非 SME（0）。 */
    private String normalizeSmeFlag(String value) {
        return "1".equals(blankToNull(value)) || "Y".equalsIgnoreCase(blankToNull(value)) ? "1" : "0";
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private long asLong(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    /** 列表查询组装结果：完整 SQL、排序片段与命名参数。 */
    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }

    /** 任务办理页所需的案件/任务摘要快照。 */
    private record TaskSnapshot(
            String taskId,
            String taskCategoryId,
            String taskCategoryName,
            String caseTypeId,
            String caseId,
            String contractNo,
            String contractId,
            String bpName,
            String userId,
            String provinceName,
            String cityName,
            String regionName,
            String dealerName,
            String occupation,
            String product,
            String carStyle,
            String appointTime,
            String createTime,
            String lastActionName,
            String lastActionTime,
            String riskLevel,
            String scoreCard,
            String m2RiskLevel,
            String m2ScoreCard,
            String totalOdDays,
            String totalOdAmt,
            String writeOffFlagRaw,
            String writeoffStatus,
            String repossStatus,
            String jlFlag,
            String absFlag,
            String lawstep,
            String repairStatus,
            String parallelFlag,
            String smeFlag) {
    }
}
