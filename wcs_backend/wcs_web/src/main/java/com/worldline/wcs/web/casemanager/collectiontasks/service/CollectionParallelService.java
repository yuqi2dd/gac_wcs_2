package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.jpa.categoryposition.CategoryPositionRepository;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.memo.CaseMemo;
import com.worldline.wcs.base.jpa.memo.CaseMemoRepository;
import com.worldline.wcs.base.jpa.parallelrecords.ParallelRecords;
import com.worldline.wcs.base.jpa.parallelrecords.ParallelRecordsRepository;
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
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionParallelOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionParallelOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionParallelRequest;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「并行催收」(ASSIST)：候选项装载与直接建并行任务。
 * 对齐旧 TaskManager.PreParallel / RefreshParallelData / ParallelTask；
 * 建任务与 PARALLEL_RECORDS 口径对齐已迁的批量并行。
 */
@Service
public class CollectionParallelService {

    private static final String STAGE_PHONE = "PHONE_COLL";
    private static final String STAGE_FIELD = "FIELD_COLL";
    private static final String STAGE_LITIGATION = "LITIG_COLL";
    private static final String STAGE_OUTSOURCE = "OUTSR_COLL";
    private static final String STAGE_REPAIR = "INF_REPAIR";

    private static final String CATEGORY_PRE_OUTSOURCE = "PRE_OUTSOC";
    private static final String CATEGORY_PRE_LITIGATION = "PRE_LITIGA";
    private static final String CATEGORY_FIELD = "CFV_FIELD";
    private static final String CATEGORY_CONTROLLER = "CTRL_FIELD";
    private static final String CATEGORY_SKIP_TRACE = "SKIP_TRACE";
    private static final String CATEGORY_SME_PHONE = "PC_SME_COL";
    private static final String CATEGORY_SME_FIELD = "SME_CFV_FI";
    private static final String CATEGORY_SME_OUTSOURCE = "PRE_SMEOUT";
    private static final String CATEGORY_SME_REPAIR = "SKIP_SME";

    private static final int MEMO_MAX_LENGTH = 800;

    private static final List<CollectionParallelOptionDto> ALL_STAGES = List.of(
            new CollectionParallelOptionDto(STAGE_PHONE, "电催阶段", "Phone Collection"),
            new CollectionParallelOptionDto(STAGE_FIELD, "实地阶段", "Field Collection"),
            new CollectionParallelOptionDto(STAGE_OUTSOURCE, "外包阶段", "Outsource Collection"),
            new CollectionParallelOptionDto(STAGE_LITIGATION, "诉讼阶段", "Litigation Collection"),
            new CollectionParallelOptionDto(STAGE_REPAIR, "信息修复阶段", "Information Repair"));

    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RuTaskRepository ruTaskRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final CategoryPositionRepository categoryPositionRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final CaseMemoRepository caseMemoRepository;
    private final ParallelRecordsRepository parallelRecordsRepository;

    public CollectionParallelService(
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            RuTaskRepository ruTaskRepository,
            TaskCategoryRepository taskCategoryRepository,
            CategoryPositionRepository categoryPositionRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            CaseMemoRepository caseMemoRepository,
            ParallelRecordsRepository parallelRecordsRepository) {
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.ruTaskRepository = ruTaskRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.categoryPositionRepository = categoryPositionRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.caseMemoRepository = caseMemoRepository;
        this.parallelRecordsRepository = parallelRecordsRepository;
    }

    /**
     * 装载并行催收弹窗：当前阶段文案、可选目标阶段（过滤已占用）、队列/岗位/处理人级联。
     */
    @Transactional(readOnly = true)
    public CollectionParallelOptionsResponse parallelOptions(
            String taskId,
            String stage,
            String targetTaskCategoryId,
            String targetPositionId) {
        currentRequestContextService.current();
        TaskSnapshot task = loadTaskSnapshot(requireText(taskId, "taskId 不能为空"));
        CaseStageInfo stageInfo = loadCaseStageInfo(task.caseId());

        List<CollectionParallelOptionDto> availableStages = ALL_STAGES.stream()
                .filter(item -> !stageInfo.occupiedCaseTypeIds().contains(item.value()))
                .toList();
        if (availableStages.isEmpty()) {
            throw new WcsException("COLLECTION_PARALLEL_NO_STAGE", "当前案件已覆盖全部可并行阶段，无法再发起并行催收");
        }

        final String requestedStage = blankToNull(stage);
        String selectedStage = requestedStage == null
                || availableStages.stream().noneMatch(item -> Objects.equals(item.value(), requestedStage))
                ? availableStages.get(0).value()
                : requestedStage;

        List<CollectionParallelOptionDto> categories =
                loadParallelCategoryOptions(selectedStage, stageInfo.smeFlag());
        final String requestedTaskCategoryId = blankToNull(targetTaskCategoryId);
        String selectedTaskCategoryId = requestedTaskCategoryId == null
                || categories.stream().noneMatch(item -> Objects.equals(item.value(), requestedTaskCategoryId))
                ? (categories.isEmpty() ? null : categories.get(0).value())
                : requestedTaskCategoryId;

        List<CollectionParallelOptionDto> positions = loadPositionOptions(selectedTaskCategoryId);
        final String requestedPositionId = blankToNull(targetPositionId);
        String selectedPositionId = requestedPositionId == null
                || positions.stream().noneMatch(item -> Objects.equals(item.value(), requestedPositionId))
                ? (positions.isEmpty() ? null : positions.get(0).value())
                : requestedPositionId;

        List<CollectionParallelOptionDto> users = loadUserOptions(selectedTaskCategoryId, selectedPositionId);
        return new CollectionParallelOptionsResponse(
                task.taskId(),
                task.caseId(),
                stageInfo.currentStagesText(),
                task.userId(),
                availableStages,
                selectedStage,
                categories,
                selectedTaskCategoryId,
                positions,
                selectedPositionId,
                users);
    }

    /**
     * 发起并行催收：校验同阶段未关闭任务后新建 TH_RU_TASK，并写备注与 PARALLEL_RECORDS。
     */
    @Transactional
    public void parallel(String taskId, CollectionParallelRequest request) {
        String operator = currentRequestContextService.currentUserId();
        TaskSnapshot sourceTask = loadTaskSnapshot(requireText(taskId, "taskId 不能为空"));
        if (request == null) {
            throw new WcsException("COLLECTION_PARALLEL_EMPTY", "并行催收参数不能为空");
        }

        String targetTaskCategoryId = requireText(request.getTargetTaskCategoryId(), "目标任务队列不能为空");
        String targetPositionId = requireText(request.getTargetPositionId(), "目标岗位不能为空");
        String memo = blankToNull(request.getMemo());
        if (memo != null && memo.length() > MEMO_MAX_LENGTH) {
            throw new WcsException("COLLECTION_PARALLEL_MEMO_TOO_LONG", "备注最大长度为800字符");
        }

        TaskCategory targetCategory = taskCategoryRepository.findById(targetTaskCategoryId)
                .orElseThrow(() -> new WcsException("COLLECTION_PARALLEL_CATEGORY_NOT_FOUND", "目标任务队列不存在"));

        CaseStageInfo stageInfo = loadCaseStageInfo(sourceTask.caseId());
        String targetCaseTypeId = blankToNull(targetCategory.getCaseTypeId());
        if (targetCaseTypeId != null && stageInfo.occupiedCaseTypeIds().contains(targetCaseTypeId)) {
            throw new WcsException("COLLECTION_PARALLEL_STAGE_EXISTS", "案件已存在相同阶段的未关闭任务");
        }

        String targetUserId = blankToNull(request.getTargetUserId());
        if (!"GROUP".equalsIgnoreCase(blankToNull(targetCategory.getAssignMethod())) && targetUserId == null) {
            throw new WcsException("COLLECTION_PARALLEL_USER_REQUIRED", "当前目标队列必须选择处理人");
        }
        if ("GROUP".equalsIgnoreCase(blankToNull(targetCategory.getAssignMethod()))) {
            targetUserId = null;
        }

        createParallelTask(sourceTask, targetCategory, targetPositionId, targetUserId, operator);
        saveParallelMemo(sourceTask.caseId(), memo, operator);
        saveParallelRecord(sourceTask, targetCategory, targetPositionId, targetUserId, operator, memo);
    }

    /**
     * 按目标阶段与 SME 标识装载队列，对齐旧 RefreshParallelData。
     */
    private List<CollectionParallelOptionDto> loadParallelCategoryOptions(String stage, boolean smeCase) {
        return switch (blankToNull(stage)) {
            case STAGE_PHONE -> {
                if (smeCase) {
                    yield loadCategoriesByIds(List.of(CATEGORY_SME_PHONE));
                }
                yield taskCategoryRepository.findAll().stream()
                        .filter(item -> Objects.equals(STAGE_PHONE, blankToNull(item.getCaseTypeId())))
                        .sorted(Comparator.comparing(item ->
                                firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryId())))
                        .map(this::toCategoryOption)
                        .toList();
            }
            case STAGE_FIELD -> smeCase
                    ? loadCategoriesByIds(List.of(CATEGORY_SME_FIELD))
                    : loadCategoriesByIds(List.of(CATEGORY_FIELD, CATEGORY_CONTROLLER));
            case STAGE_LITIGATION -> loadCategoriesByIds(List.of(CATEGORY_PRE_LITIGATION));
            case STAGE_OUTSOURCE -> smeCase
                    ? loadCategoriesByIds(List.of(CATEGORY_SME_OUTSOURCE))
                    : loadCategoriesByIds(List.of(CATEGORY_PRE_OUTSOURCE));
            case STAGE_REPAIR -> smeCase
                    ? loadCategoriesByIds(List.of(CATEGORY_SME_REPAIR))
                    : loadCategoriesByIds(List.of(CATEGORY_SKIP_TRACE));
            default -> List.of();
        };
    }

    private List<CollectionParallelOptionDto> loadCategoriesByIds(List<String> categoryIds) {
        Map<String, TaskCategory> byId = taskCategoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(TaskCategory::getTaskCategoryId, Function.identity(), (left, right) -> left));
        List<CollectionParallelOptionDto> result = new ArrayList<>();
        for (String categoryId : categoryIds) {
            TaskCategory category = byId.get(categoryId);
            if (category != null) {
                result.add(toCategoryOption(category));
            }
        }
        return result;
    }

    private CollectionParallelOptionDto toCategoryOption(TaskCategory item) {
        return new CollectionParallelOptionDto(
                blankToNull(item.getTaskCategoryId()),
                firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryId()),
                blankToNull(item.getTaskCategoryNameEn()),
                blankToNull(item.getAssignMethod()));
    }

    private List<CollectionParallelOptionDto> loadPositionOptions(String taskCategoryId) {
        String normalizedTaskCategoryId = blankToNull(taskCategoryId);
        if (normalizedTaskCategoryId == null) {
            return List.of();
        }
        List<TaskCategoryPosition> mappings =
                categoryPositionRepository.findByTaskCategoryIdOrderByPositionId(normalizedTaskCategoryId);
        Map<String, Position> positions = positionRepository.findAllById(mappings.stream()
                        .map(TaskCategoryPosition::getPositionId)
                        .toList()).stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        return mappings.stream()
                .map(mapping -> positions.get(mapping.getPositionId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(item -> blankToNull(item.getPositionId())))
                .map(item -> new CollectionParallelOptionDto(
                        blankToNull(item.getPositionId()),
                        firstNonBlank(item.getPositionName(), item.getPositionId()),
                        blankToNull(item.getPositionNameEn())))
                .toList();
    }

    private List<CollectionParallelOptionDto> loadUserOptions(String taskCategoryId, String positionId) {
        String normalizedTaskCategoryId = blankToNull(taskCategoryId);
        String normalizedPositionId = blankToNull(positionId);
        if (normalizedTaskCategoryId == null || normalizedPositionId == null) {
            return List.of();
        }
        TaskCategory category = taskCategoryRepository.findById(normalizedTaskCategoryId).orElse(null);
        if (category == null || "GROUP".equalsIgnoreCase(blankToNull(category.getAssignMethod()))) {
            return List.of();
        }
        List<UserPosition> userPositions = userPositionRepository.findByPositionIdOrderByUserId(normalizedPositionId);
        Map<String, User> users = userRepository.findAllById(userPositions.stream().map(UserPosition::getUserId).toList())
                .stream()
                .collect(Collectors.toMap(User::getUserId, Function.identity(), (left, right) -> left));
        return userPositions.stream()
                .map(item -> users.get(item.getUserId()))
                .filter(Objects::nonNull)
                .map(item -> new CollectionParallelOptionDto(
                        blankToNull(item.getUserId()),
                        firstNonBlank(item.getUserNameCn(), item.getUserNameEn(), item.getUserId()),
                        blankToNull(item.getUserNameEn())))
                .toList();
    }

    private void createParallelTask(
            TaskSnapshot sourceTask,
            TaskCategory targetCategory,
            String targetPositionId,
            String targetUserId,
            String operator) {
        RuTask task = new RuTask();
        Date now = new Date();
        task.setTaskId(UUID.randomUUID().toString().replace("-", ""));
        task.setCaseId(sourceTask.caseId());
        task.setTaskCategoryId(targetCategory.getTaskCategoryId());
        task.setTaskCategoryName(firstNonBlank(targetCategory.getTaskCategoryNameCn(), targetCategory.getTaskCategoryId()));
        task.setTaskCategoryIdFrom(sourceTask.taskCategoryId());
        task.setTaskCategoryNameFrom(sourceTask.taskCategoryName());
        task.setCreateTime(now);
        task.setLastUpdateTime(now);
        // CREATE_TYPE 列长 1：S=系统 / M=手工
        task.setCreateType("M");
        task.setPositionId(targetPositionId);
        task.setUserId(targetUserId);
        task.setIsentrustment("N");
        task.setStatus("0300");
        task.setAppointDate(now);
        task.setFollowUpPs(targetUserId);
        task.setHandler(operator);
        ruTaskRepository.save(task);
    }

    private void saveParallelMemo(String caseId, String memo, String operator) {
        if (!StringUtils.hasText(memo)) {
            return;
        }
        CaseMemo caseMemo = new CaseMemo();
        caseMemo.setMemoId(UUID.randomUUID().toString().replace("-", ""));
        caseMemo.setCaseId(caseId);
        caseMemo.setMemoContent(memo.trim());
        caseMemo.setCreateTime(LocalDateTime.now());
        caseMemo.setUserId(operator);
        caseMemoRepository.save(caseMemo);
    }

    /** 写入并行操作记录（对齐旧 saveParallelRecords，走 JPA）。 */
    private void saveParallelRecord(
            TaskSnapshot sourceTask,
            TaskCategory targetCategory,
            String targetPositionId,
            String targetUserId,
            String operator,
            String memo) {
        ParallelRecords record = new ParallelRecords();
        record.setCaseId(sourceTask.caseId());
        record.setOldCasetype(sourceTask.caseTypeId());
        record.setNewCasetype(blankToNull(targetCategory.getCaseTypeId()));
        record.setNewCategoryId(blankToNull(targetCategory.getTaskCategoryId()));
        record.setNewPositionId(targetPositionId);
        record.setNewUserId(targetUserId);
        record.setParallelUser(operator);
        record.setParallelTime(new Date());
        record.setMemo(memo);
        parallelRecordsRepository.save(record);
    }

    /**
     * 查询同案未关闭任务所处阶段文案与已占用 caseTypeId，并读取 SME 标识。
     */
    private CaseStageInfo loadCaseStageInfo(String caseId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select tct.CASE_TYPE_ID as caseTypeId,
                       tct.CASE_TYPE_NAME_CN as caseTypeNameCn,
                       trt.TASK_CATEGORY_NAME as taskCategoryName
                  from TH_CASE_TYPE tct
                  join TH_TASK_CATEGORY ttc on ttc.CASE_TYPE_ID = tct.CASE_TYPE_ID
                  join TH_RU_TASK trt on trt.TASK_CATEGORY_ID = ttc.TASK_CATEGORY_ID
                 where trt.CLOSED_TIME is null
                   and trt.CASE_ID = :caseId
                """, new MapSqlParameterSource().addValue("caseId", caseId));

        StringBuilder stagesText = new StringBuilder();
        Set<String> occupied = new HashSet<>();
        for (Map<String, Object> row : rows) {
            String caseTypeId = asString(row.get("CASETYPEID"));
            if (caseTypeId != null) {
                occupied.add(caseTypeId);
            }
            String caseTypeName = firstNonBlank(asString(row.get("CASETYPENAMECN")), caseTypeId);
            String taskCategoryName = firstNonBlank(asString(row.get("TASKCATEGORYNAME")), "");
            if (stagesText.length() > 0) {
                stagesText.append('；');
            }
            stagesText.append(caseTypeName).append('/').append(taskCategoryName);
        }

        String smeFlag;
        try {
            smeFlag = jdbcTemplate.queryForObject("""
                    select SME_FLAG from CM_CASE_SUM where CASE_ID = :caseId
                    """, new MapSqlParameterSource().addValue("caseId", caseId), String.class);
        } catch (EmptyResultDataAccessException ex) {
            smeFlag = null;
        }
        boolean smeCase = "Y".equalsIgnoreCase(blankToNull(smeFlag));
        return new CaseStageInfo(stagesText.toString(), occupied, smeCase);
    }

    private TaskSnapshot loadTaskSnapshot(String taskId) {
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select task.TASK_ID as taskId,
                           task.CASE_ID as caseId,
                           category.CASE_TYPE_ID as caseTypeId,
                           task.TASK_CATEGORY_ID as taskCategoryId,
                           category.TASK_CATEGORY_NAME_CN as taskCategoryName,
                           task.USER_ID as userId
                      from TH_RU_TASK task
                      join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                     where task.TASK_ID = :taskId
                    """, new MapSqlParameterSource().addValue("taskId", taskId));
            return new TaskSnapshot(
                    asString(row.get("TASKID")),
                    asString(row.get("CASEID")),
                    asString(row.get("CASETYPEID")),
                    asString(row.get("TASKCATEGORYID")),
                    asString(row.get("TASKCATEGORYNAME")),
                    asString(row.get("USERID")));
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("COLLECTION_PARALLEL_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("COLLECTION_PARALLEL_REQUIRED", message);
        }
        return normalized;
    }

    private String blankToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            String normalized = blankToNull(value);
            if (normalized != null) {
                return normalized;
            }
        }
        return null;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    private record TaskSnapshot(
            String taskId,
            String caseId,
            String caseTypeId,
            String taskCategoryId,
            String taskCategoryName,
            String userId) {
    }

    private record CaseStageInfo(
            String currentStagesText,
            Set<String> occupiedCaseTypeIds,
            boolean smeFlag) {
    }
}
