package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.categoryposition.CategoryPositionRepository;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferRequest;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
 * 任务处理详情「转发」(TRANS)：候选项装载与关旧建新。
 * 对齐旧 TaskManager.PreTransfer / Transfer / TaskEngineFactory.transferCase。
 */
@Service
public class TransferService {

    /** 转发后关闭状态，对齐旧 TASK_STATUS_CLOSED。 */
    private static final String TASK_STATUS_CLOSED = "0500";
    /** 新建任务状态，对齐旧 TASK_STATUS_NEW。 */
    private static final String TASK_STATUS_NEW = "0300";
    /** 目标队列为预核销时触发核销事件。 */
    private static final String CATEGORY_PRE_WRTOFF = "PRE_WRTOFF";
    /** SME 外包案型唯一性例外。 */
    private static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final TaskCategoryRepository taskCategoryRepository;
    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final UserPositionRepository userPositionRepository;
    private final CategoryPositionRepository categoryPositionRepository;
    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final SystemBusinessDateService businessDateService;

    public TransferService(
            NamedParameterJdbcTemplate jdbcTemplate,
            TaskCategoryRepository taskCategoryRepository,
            PositionRepository positionRepository,
            UserRepository userRepository,
            UserPositionRepository userPositionRepository,
            CategoryPositionRepository categoryPositionRepository,
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            WriteoffsRepository writeoffsRepository,
            SystemBusinessDateService businessDateService) {
        this.jdbcTemplate = jdbcTemplate;
        this.taskCategoryRepository = taskCategoryRepository;
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.userPositionRepository = userPositionRepository;
        this.categoryPositionRepository = categoryPositionRepository;
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.businessDateService = businessDateService;
    }

    /**
     * 组装转发候选：同案型下的目标队列（含 assignMethod）、队列绑定岗位、岗位下用户。
     * 未指定目标队列/岗位时，默认当前任务队列及该队列第一个岗位。
     * lastUpdateTime 带回供提交乐观锁。
     */
    @Transactional(readOnly = true)
    public CollectionTaskTransferOptionsResponse transferOptions(
            String taskId,
            String targetTaskCategoryId,
            String targetPositionId) {
        currentRequestContextService.current();
        TransferTaskSnapshot task = loadTaskSnapshot(requireText(taskId, "taskId 不能为空"));
        String selectedTaskCategoryId = blankToNull(targetTaskCategoryId);
        if (selectedTaskCategoryId == null) {
            selectedTaskCategoryId = task.taskCategoryId();
        }
        // 转发目标队列限制在同一案型内，避免跨阶段误转
        List<CollectionTaskTransferOptionDto> categoryOptions = taskCategoryRepository.findAll(Sort.by("taskCategoryId")).stream()
                .filter(item -> Objects.equals(blankToNull(item.getCaseTypeId()), task.caseTypeId()))
                .map(item -> new CollectionTaskTransferOptionDto(
                        blankToNull(item.getTaskCategoryId()),
                        blankToNull(item.getTaskCategoryNameCn()),
                        blankToNull(item.getTaskCategoryNameEn()),
                        blankToNull(item.getAssignMethod())))
                .toList();
        List<CollectionTaskTransferOptionDto> positionOptions = loadPositionsByTaskCategory(selectedTaskCategoryId);
        String selectedPosition = blankToNull(targetPositionId);
        if (selectedPosition == null && !positionOptions.isEmpty()) {
            selectedPosition = positionOptions.get(0).value();
        }
        // GROUP 队列不返回用户候选，对齐旧 JSP refreshUser 直接 return
        List<CollectionTaskTransferOptionDto> userOptions = loadUsersByPosition(selectedTaskCategoryId, selectedPosition);
        return new CollectionTaskTransferOptionsResponse(
                taskId,
                task.taskCategoryId(),
                selectedTaskCategoryId,
                selectedPosition,
                task.lastUpdateTime(),
                categoryOptions,
                positionOptions,
                userOptions);
    }

    /**
     * 转发任务：对齐旧 TaskEngineFactory.transferCase。
     * 顺序为乐观锁 → 自转/唯一性 → 关闭原任务(STATUS=0500) → 新建任务(STATUS=0300,CREATE_TYPE=M)
     * → 目标队列 PRE_WRTOFF 时写核销。内存 collector 统计延期。
     */
    @Transactional
    public void transfer(CollectionTaskTransferRequest request) {
        String operator = currentRequestContextService.currentUserId();
        currentRequestContextService.currentPositionId();
        String taskId = requireText(request == null ? null : request.getTaskId(), "taskId 不能为空");
        String targetTaskCategoryId = requireText(
                request == null ? null : request.getTargetTaskCategoryId(), "目标任务队列不能为空");
        String targetPositionId = requireText(
                request == null ? null : request.getTargetPositionId(), "目标岗位不能为空");
        String targetUserId = blankToNull(request == null ? null : request.getTargetUserId());
        String clientLastUpdateTime = blankToNull(request == null ? null : request.getLastUpdateTime());

        TransferTaskSnapshot sourceTask = loadTaskSnapshot(taskId);
        if (sourceTask.closed()) {
            throw new WcsException("TASK_CLOSED", "任务已关闭，无法转发");
        }

        TaskCategory targetCategory = taskCategoryRepository.findById(targetTaskCategoryId)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "目标任务队列不存在"));
        String assignMethod = blankToNull(targetCategory.getAssignMethod());

        // TaskStateCheckRule：打开弹窗后的并发修改检测
        if (clientLastUpdateTime == null
                || !Objects.equals(clientLastUpdateTime, sourceTask.lastUpdateTime())) {
            throw new WcsException("TASK_PROCESSED", "任务已被处理，请刷新后重试");
        }

        // StepUniqueTaskRule：同队列自转禁止 + USER 必填 / GROUP 清空用户
        if (Objects.equals(sourceTask.taskCategoryId(), targetTaskCategoryId)) {
            boolean userAssign = "USER".equalsIgnoreCase(assignMethod);
            if (userAssign) {
                if (targetUserId == null) {
                    throw new WcsException("USER_ID_EMPTY", "当前目标队列必须选择处理人");
                }
            } else {
                targetUserId = null;
            }
            if (Objects.equals(blankToNull(sourceTask.positionId()), targetPositionId)) {
                if (userAssign) {
                    if (Objects.equals(blankToNull(sourceTask.userId()), targetUserId)) {
                        throw new WcsException("SELF_TRANSFER_ERROR", "不能转发到相同队列、岗位与用户");
                    }
                } else {
                    throw new WcsException("SELF_TRANSFER_ERROR", "不能转发到相同队列与岗位");
                }
            }
        } else if ("GROUP".equalsIgnoreCase(assignMethod)) {
            targetUserId = null;
        } else if (targetUserId == null && "USER".equalsIgnoreCase(assignMethod)) {
            throw new WcsException("USER_ID_EMPTY", "当前目标队列必须选择处理人");
        }

        assertUniqueOpenTask(sourceTask, targetCategory);

        LocalDateTime bizNow = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        Date bizDate = Date.from(bizNow.atZone(ZoneId.systemDefault()).toInstant());

        // TransferCloseTaskRule：关旧任务，不写 CLOSE_BY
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
                .addValue("taskId", taskId));
        if (closed == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }

        // newTask：最小字段集；CREATE_TYPE 列长 1，手工转发写 M
        RuTask newTask = new RuTask();
        newTask.setTaskId(UUID.randomUUID().toString().replace("-", ""));
        newTask.setCaseId(sourceTask.caseId());
        newTask.setTaskCategoryId(targetCategory.getTaskCategoryId());
        newTask.setTaskCategoryName(firstNonBlank(
                targetCategory.getTaskCategoryNameCn(), targetCategory.getTaskCategoryId()));
        newTask.setPositionId(targetPositionId);
        newTask.setUserId(targetUserId);
        newTask.setCreateTime(bizDate);
        newTask.setLastUpdateTime(bizDate);
        newTask.setStatus(TASK_STATUS_NEW);
        newTask.setCreateType("SYSTEM".equalsIgnoreCase(operator) ? "S" : "M");
        ruTaskRepository.save(newTask);

        // TaskCategoryEvent：仅 PRE_WRTOFF
        if (CATEGORY_PRE_WRTOFF.equals(blankToNull(targetCategory.getTaskCategoryId()))) {
            applyPreWriteOff(sourceTask);
        }
    }

    /**
     * 同案同案型未关闭任务唯一性（对齐旧 StepUniqueTaskRule）。
     * SME=Y 且案型 OUTSR_COLL 且仅一条且已有队列≠目标队列时放行。
     */
    private void assertUniqueOpenTask(TransferTaskSnapshot sourceTask, TaskCategory targetCategory) {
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
                .addValue("caseId", sourceTask.caseId())
                .addValue("taskId", sourceTask.taskId())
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

    /**
     * 目标队列 PRE_WRTOFF：若案件尚未进入核销流程，置 WRITE_OFF_FLAG=W 并写 BD_WRITEOFFS。
     */
    private void applyPreWriteOff(TransferTaskSnapshot sourceTask) {
        CaseSumNew caseSum = caseSumNewRepository.findById(sourceTask.caseId()).orElse(null);
        if (caseSum == null) {
            return;
        }
        String writeOffFlag = blankToNull(caseSum.getWriteOffFlag());
        if (writeOffFlag != null && !"N".equalsIgnoreCase(writeOffFlag)) {
            return;
        }
        caseSum.setWriteOffFlag("W");
        Writeoffs writeoffs = new Writeoffs();
        writeoffs.setWriteoffId(UUID.randomUUID().toString().replace("-", ""));
        writeoffs.setCaseId(sourceTask.caseId());
        writeoffs.setContractno(firstNonBlank(caseSum.getContractNo(), sourceTask.contractNo()));
        writeoffs.setCustomername(firstNonBlank(caseSum.getBusinessPartnerName(), sourceTask.bpName()));
        writeoffs.setWriteOffFlag("W");
        writeoffs.setApplyDate(Date.from(
                businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()));
        if (StringUtils.hasText(sourceTask.contractId())) {
            writeoffs.setContractId(Long.valueOf(sourceTask.contractId().trim()));
        } else if (caseSum.getContractId() != null) {
            writeoffs.setContractId(caseSum.getContractId());
        }
        writeoffsRepository.save(writeoffs);
        caseSumNewRepository.save(caseSum);
    }

    private List<CollectionTaskTransferOptionDto> loadPositionsByTaskCategory(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return List.of();
        }
        List<TaskCategoryPosition> mappings =
                categoryPositionRepository.findByTaskCategoryIdOrderByPositionId(taskCategoryId);
        Map<String, Position> positions = positionRepository.findAllById(
                        mappings.stream().map(TaskCategoryPosition::getPositionId).toList()).stream()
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

    private List<CollectionTaskTransferOptionDto> loadUsersByPosition(String taskCategoryId, String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return List.of();
        }
        if (StringUtils.hasText(taskCategoryId)) {
            TaskCategory category = taskCategoryRepository.findById(taskCategoryId.trim()).orElse(null);
            // GROUP 队列不展示用户，避免误选个人
            if (category != null && "GROUP".equalsIgnoreCase(blankToNull(category.getAssignMethod()))) {
                return List.of();
            }
        }
        List<UserPosition> userPositions = userPositionRepository.findByPositionIdOrderByUserId(positionId);
        Map<String, User> users = userRepository.findAllById(
                        userPositions.stream().map(UserPosition::getUserId).toList()).stream()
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

    private TransferTaskSnapshot loadTaskSnapshot(String taskId) {
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select task.TASK_ID as taskId,
                           task.TASK_CATEGORY_ID as taskCategoryId,
                           category.CASE_TYPE_ID as caseTypeId,
                           cc.CASE_ID as caseId,
                           contract.EXTERNAL_CONTRACT_NBR as contractNo,
                           to_char(cc.CONTRACT_ID) as contractId,
                           bp.BUSINESS_PARTNER_NME as bpName,
                           task.USER_ID as userId,
                           task.POSITION_ID as positionId,
                           to_char(task.LAST_UPDATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as lastUpdateTime,
                           task.CLOSED_TIME as closedTime
                      from TH_RU_TASK task
                      join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                      join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                      join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                      join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                     where task.TASK_ID = :taskId
                    """, new MapSqlParameterSource().addValue("taskId", taskId));
            return new TransferTaskSnapshot(
                    asString(row.get("TASKID")),
                    asString(row.get("TASKCATEGORYID")),
                    asString(row.get("CASETYPEID")),
                    asString(row.get("CASEID")),
                    asString(row.get("CONTRACTNO")),
                    asString(row.get("CONTRACTID")),
                    asString(row.get("BPNAME")),
                    asString(row.get("USERID")),
                    asString(row.get("POSITIONID")),
                    asString(row.get("LASTUPDATETIME")),
                    row.get("CLOSEDTIME") != null);
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在");
        }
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

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    /** 转发所需的任务摘要快照。 */
    private record TransferTaskSnapshot(
            String taskId,
            String taskCategoryId,
            String caseTypeId,
            String caseId,
            String contractNo,
            String contractId,
            String bpName,
            String userId,
            String positionId,
            String lastUpdateTime,
            boolean closed) {
    }
}
