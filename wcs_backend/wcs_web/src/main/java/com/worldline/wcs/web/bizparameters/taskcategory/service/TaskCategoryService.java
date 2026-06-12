package com.worldline.wcs.web.bizparameters.taskcategory.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCaseTypeDto;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryDetailResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryDto;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryPreAddResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryQueryFilter;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategoryQueryResponse;
import com.worldline.wcs.web.bizparameters.taskcategory.dto.TaskCategorySaveRequest;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCaseType;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCaseTypeRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCategoryRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务类型配置服务，负责任务类型查询、维护和案件类型下拉数据组装。
 */
@Service
public class TaskCategoryService {

    private static final List<String> YES_NO_VALUES = List.of("Y", "N");
    private static final List<String> ASSIGN_METHOD_VALUES = List.of("USER", "GROUP");
    private static final List<String> ASSIGN_STRATEGY_VALUES = List.of("COUNTAMOUNTBALANCE", "ROUNDROBIN");

    private final TaskCategoryRepository taskCategoryRepository;
    private final TaskCaseTypeRepository taskCaseTypeRepository;

    public TaskCategoryService(
            TaskCategoryRepository taskCategoryRepository,
            TaskCaseTypeRepository taskCaseTypeRepository) {
        this.taskCategoryRepository = taskCategoryRepository;
        this.taskCaseTypeRepository = taskCaseTypeRepository;
    }

    /**
     * 分页查询任务类型，支持按白名单字段做模糊查询。
     */
    @Transactional(readOnly = true)
    public TaskCategoryQueryResponse query(Integer page, Integer size, TaskCategoryQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<TaskCategory> result = taskCategoryRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<TaskCategoryDto> items = result.getContent().stream()
                .map(this::toDto)
                .toList();
        long totalCount = result.getTotalElements();
        int pages = result.getTotalPages();
        return new TaskCategoryQueryResponse(items, totalCount, pageNo, pageSize, pages, pageNo <= 1, pages == 0 || pageNo >= pages);
    }

    /**
     * 获取新增任务类型需要的案件类型下拉数据。
     */
    @Transactional(readOnly = true)
    public TaskCategoryPreAddResponse preAdd() {
        return new TaskCategoryPreAddResponse(caseTypes());
    }

    /**
     * 新增任务类型。
     */
    @Transactional
    public void create(TaskCategorySaveRequest req) {
        String taskCategoryId = requireText(req == null ? null : req.getTaskCategoryId(), "taskCategoryId is required");
        if (taskCategoryRepository.existsById(taskCategoryId)) {
            throw new WcsException("TASK_CATEGORY_EXISTS", "Task category already exists: " + taskCategoryId);
        }

        TaskCategory taskCategory = new TaskCategory();
        taskCategory.setTaskCategoryId(taskCategoryId);
        applyFields(taskCategory, req, true);
        taskCategoryRepository.save(taskCategory);
    }

    /**
     * 获取编辑任务类型需要的当前数据和案件类型下拉数据。
     */
    @Transactional(readOnly = true)
    public TaskCategoryPreUpdateResponse preUpdate(String taskCategoryId) {
        return new TaskCategoryPreUpdateResponse(caseTypes(), toDto(findTaskCategory(taskCategoryId)));
    }

    /**
     * 更新任务类型基础信息。
     */
    @Transactional
    public void update(TaskCategorySaveRequest req) {
        String taskCategoryId = requireText(req == null ? null : req.getTaskCategoryId(), "taskCategoryId is required");
        TaskCategory taskCategory = findTaskCategory(taskCategoryId);
        applyFields(taskCategory, req, false);
        taskCategoryRepository.save(taskCategory);
    }

    /**
     * 查询任务类型详情，并补充案件类型信息。
     */
    @Transactional(readOnly = true)
    public TaskCategoryDetailResponse detail(String taskCategoryId) {
        TaskCategory taskCategory = findTaskCategory(taskCategoryId);
        TaskCaseTypeDto caseType = null;
        if (StringUtils.hasText(taskCategory.getCaseTypeId())) {
            caseType = taskCaseTypeRepository.findById(taskCategory.getCaseTypeId()).map(this::toDto).orElse(null);
        }
        return new TaskCategoryDetailResponse(toDto(taskCategory), caseType);
    }

    /**
     * 删除任务类型；存在岗位权重映射时不允许删除。
     */
    @Transactional
    public void delete(String taskCategoryId) {
        TaskCategory taskCategory = findTaskCategory(taskCategoryId);
        long boundCount = taskCategoryRepository.countPositionMappingsByTaskCategoryIdTrimmed(taskCategory.getTaskCategoryId());
        if (boundCount > 0) {
            throw new WcsException("TASK_CATEGORY_HAS_POSITION", "Task category has position mappings, cannot delete: " + taskCategory.getTaskCategoryId());
        }
        taskCategoryRepository.delete(taskCategory);
    }

    private void applyFields(TaskCategory taskCategory, TaskCategorySaveRequest req, boolean creating) {
        String caseTypeId = requireText(req.getCaseTypeId(), "caseTypeId is required");
        if (!taskCaseTypeRepository.existsById(caseTypeId)) {
            throw new WcsException("CASE_TYPE_NOT_FOUND", "Case type not found: " + caseTypeId);
        }
        taskCategory.setCaseTypeId(caseTypeId);
        taskCategory.setTaskCategoryNameCn(requireText(req.getTaskCategoryNameCn(), "taskCategoryNameCn is required"));
        taskCategory.setTaskCategoryNameEn(blankToNull(req.getTaskCategoryNameEn()));
        taskCategory.setHangupFlag(validateOptionalValue(req.getHangupFlag(), YES_NO_VALUES, "hangupFlag"));
        taskCategory.setAssignMethod(validateOptionalValue(req.getAssignMethod(), ASSIGN_METHOD_VALUES, "assignMethod"));
        taskCategory.setAssignStrategy(validateOptionalValue(req.getAssignStrategy(), ASSIGN_STRATEGY_VALUES, "assignStrategy"));
        taskCategory.setHand(blankToNull(req.getHand()));
        taskCategory.setIsSysCategory(validateOptionalValue(req.getIsSysCategory(), YES_NO_VALUES, "isSysCategory"));
        if (creating && !StringUtils.hasText(taskCategory.getHangupFlag())) {
            taskCategory.setHangupFlag("N");
        }
        if (creating && !StringUtils.hasText(taskCategory.getAssignMethod())) {
            taskCategory.setAssignMethod("USER");
        }
        if (creating && !StringUtils.hasText(taskCategory.getAssignStrategy())) {
            taskCategory.setAssignStrategy("ROUNDROBIN");
        }
        if (creating && !StringUtils.hasText(taskCategory.getIsSysCategory())) {
            taskCategory.setIsSysCategory("N");
        }
    }

    private TaskCategory findTaskCategory(String taskCategoryId) {
        String normalized = requireText(taskCategoryId, "taskCategoryId is required");
        return taskCategoryRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "Task category not found: " + normalized));
    }

    private List<TaskCaseTypeDto> caseTypes() {
        return taskCaseTypeRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    private Specification<TaskCategory> buildSpec(TaskCategoryQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(cb.asc(root.get("taskCategoryId")));
            }
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("taskCategoryId"), filter.taskCategoryId());
            predicate = addEqualsPredicate(predicate, cb, root.get("caseTypeId"), filter.caseTypeId());
            predicate = addLikePredicate(predicate, cb, root.get("taskCategoryNameCn"), filter.taskCategoryNameCn());
            predicate = addLikePredicate(predicate, cb, root.get("taskCategoryNameEn"), filter.taskCategoryNameEn());
            predicate = addEqualsPredicate(predicate, cb, root.get("hangupFlag"), normalizeUpper(filter.hangupFlag()));
            predicate = addEqualsPredicate(predicate, cb, root.get("isSysCategory"), normalizeUpper(filter.isSysCategory()));
            if (StringUtils.hasText(filter.queryField()) && StringUtils.hasText(filter.queryValue())) {
                String property = legacyQueryProperty(filter.queryField());
                predicate = addLikePredicate(predicate, cb, root.get(property), filter.queryValue());
            }
            return predicate;
        };
    }

    private String legacyQueryProperty(String queryField) {
        return switch (queryField.trim()) {
            case "taskCategoryId" -> "taskCategoryId";
            case "caseTypeId" -> "caseTypeId";
            case "taskCategoryNameCn" -> "taskCategoryNameCn";
            case "taskCategoryNameEn" -> "taskCategoryNameEn";
            case "hangupFlag" -> "hangupFlag";
            case "assignMethod" -> "assignMethod";
            case "assignStrategy" -> "assignStrategy";
            case "hand" -> "hand";
            case "isSysCategory" -> "isSysCategory";
            default -> throw new WcsException("TASK_CATEGORY_INVALID_QUERY_FIELD", "Invalid query field: " + queryField);
        };
    }

    private Predicate addLikePredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%"));
    }

    private Predicate addEqualsPredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.equal(path, value.trim()));
    }

    private String normalizeUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase() : null;
    }

    private String validateOptionalValue(String value, List<String> allowedValues, String fieldName) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!allowedValues.contains(upper)) {
            throw new WcsException("TASK_CATEGORY_INVALID_VALUE", fieldName + " is invalid: " + normalized);
        }
        return upper;
    }

    private TaskCategoryDto toDto(TaskCategory taskCategory) {
        return new TaskCategoryDto(
                blankToNull(taskCategory.getTaskCategoryId()),
                blankToNull(taskCategory.getCaseTypeId()),
                blankToNull(taskCategory.getTaskCategoryNameCn()),
                blankToNull(taskCategory.getTaskCategoryNameEn()),
                blankToNull(taskCategory.getHangupFlag()),
                blankToNull(taskCategory.getAssignMethod()),
                blankToNull(taskCategory.getAssignStrategy()),
                blankToNull(taskCategory.getHand()),
                blankToNull(taskCategory.getIsSysCategory()));
    }

    private TaskCaseTypeDto toDto(TaskCaseType caseType) {
        return new TaskCaseTypeDto(
                blankToNull(caseType.getCaseTypeId()),
                blankToNull(caseType.getCaseTypeNameCn()),
                blankToNull(caseType.getCaseTypeNameEn()));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("TASK_CATEGORY_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }
}
