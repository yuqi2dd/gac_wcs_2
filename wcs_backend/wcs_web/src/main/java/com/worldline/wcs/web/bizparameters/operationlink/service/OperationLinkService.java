package com.worldline.wcs.web.bizparameters.operationlink.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkAddRequest;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkCheckAddResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkPreAddResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkQueryFilter;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkQueryResponse;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkRow;
import com.worldline.wcs.web.bizparameters.operationlink.dto.OperationLinkSelectOption;
import com.worldline.wcs.web.bizparameters.operationlink.entity.OperationDefinition;
import com.worldline.wcs.web.bizparameters.operationlink.entity.OperationLink;
import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPosition;
import com.worldline.wcs.web.bizparameters.operationlink.repository.OperationDefinitionRepository;
import com.worldline.wcs.web.bizparameters.operationlink.repository.OperationLinkRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCaseType;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCaseTypeRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCategoryRepository;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.repository.PositionRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 功能按钮配置服务，使用 JPA Repository 维护 CT_CASE_OPERATE_LINK 并组装列表展示数据。
 */
@Service
public class OperationLinkService {

    private static final String CASE_TYPE = "C";
    private static final String TASK_TYPE = "T";
    private static final String RETAIL = "0";
    private static final String SME = "1";

    private final OperationLinkRepository operationLinkRepository;
    private final OperationDefinitionRepository operationDefinitionRepository;
    private final TaskCaseTypeRepository taskCaseTypeRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final PositionRepository positionRepository;

    public OperationLinkService(
            OperationLinkRepository operationLinkRepository,
            OperationDefinitionRepository operationDefinitionRepository,
            TaskCaseTypeRepository taskCaseTypeRepository,
            TaskCategoryRepository taskCategoryRepository,
            PositionRepository positionRepository) {
        this.operationLinkRepository = operationLinkRepository;
        this.operationDefinitionRepository = operationDefinitionRepository;
        this.taskCaseTypeRepository = taskCaseTypeRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.positionRepository = positionRepository;
    }

    /**
     * 分页查询功能按钮配置，并补充按钮、阶段、任务队列、岗位名称。
     */
    @Transactional(readOnly = true)
    public OperationLinkQueryResponse query(Integer page, Integer size, OperationLinkQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<OperationLink> result = operationLinkRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<OperationLinkRow> items = toRows(result.getContent());
        int pages = result.getTotalPages();
        return new OperationLinkQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                pages,
                pageNo <= 1,
                pages == 0 || pageNo >= pages,
                loadOperations(),
                loadCaseTypes(),
                loadTaskCategories(),
                loadPositions());
    }

    @Transactional(readOnly = true)
    public OperationLinkPreAddResponse preAdd() {
        return new OperationLinkPreAddResponse(loadOperations(), loadCaseTypes(), loadTaskCategories(), loadPositions());
    }

    /**
     * 新增功能按钮配置；案件类型配置不保存阶段和任务队列条件。
     */
    @Transactional
    public void create(OperationLinkAddRequest req) {
        String type = normalizeType(req == null ? null : req.getType());
        String isSme = normalizeIsSme(req == null ? null : req.getIsSme());
        String operateCode = requireText(req == null ? null : req.getOperateCode(), "operateCode is required");
        String caseTypeId = TASK_TYPE.equals(type) ? blankToNull(req.getCaseTypeId()) : null;
        String taskCategoryId = TASK_TYPE.equals(type) ? blankToNull(req.getTaskCategoryId()) : null;
        String position = blankToNull(req.getPosition());

        validateReferences(operateCode, caseTypeId, taskCategoryId, position);
        if (StringUtils.hasText(checkAdd(type, isSme, caseTypeId, taskCategoryId, operateCode, position).ajaxString())) {
            throw new WcsException("OPERATION_LINK_EXISTS", "功能按钮配置已存在");
        }

        OperationLink link = new OperationLink();
        link.setId(UUID.randomUUID().toString().replace("-", ""));
        link.setType(type);
        link.setIsSme(isSme);
        link.setOperateCode(operateCode);
        link.setCaseTypeId(caseTypeId);
        link.setTaskCategoryId(taskCategoryId);
        link.setPosition(position);
        link.setButtonOrder(req.getButtonOrder());
        operationLinkRepository.save(link);
    }

    @Transactional
    public void delete(String id) {
        String normalized = requireText(id, "id is required");
        OperationLink link = operationLinkRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("OPERATION_LINK_NOT_FOUND", "功能按钮配置不存在"));
        operationLinkRepository.delete(link);
    }

    @Transactional(readOnly = true)
    public OperationLinkCheckAddResponse checkAdd(String type, String isSme, String caseTypeId, String taskCategoryId, String operateCode, String position) {
        String normalizedType = normalizeType(type);
        String normalizedIsSme = normalizeIsSme(isSme);
        String normalizedOperateCode = requireText(operateCode, "operateCode is required");
        String normalizedCaseTypeId = TASK_TYPE.equals(normalizedType) ? blankToNull(caseTypeId) : null;
        String normalizedTaskCategoryId = TASK_TYPE.equals(normalizedType) ? blankToNull(taskCategoryId) : null;
        String normalizedPosition = blankToNull(position);
        long count = operationLinkRepository.countSameConfiguration(
                normalizedType,
                normalizedIsSme,
                normalizedOperateCode,
                normalizedCaseTypeId,
                normalizedTaskCategoryId,
                normalizedPosition);
        return new OperationLinkCheckAddResponse(count > 0 ? "B" : null);
    }

    private Specification<OperationLink> buildSpec(OperationLinkQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(
                        cb.asc(root.get("type")),
                        cb.asc(root.get("buttonOrder")),
                        cb.asc(root.get("id")));
            }
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            String type = normalizeOptionalType(filter.type());
            predicate = addEqualPredicate(predicate, cb, root.get("type"), type);
            predicate = addEqualPredicate(predicate, cb, root.get("isSme"), filter.isSme());
            predicate = addEqualPredicate(predicate, cb, root.get("caseTypeId"), filter.caseTypeId());
            predicate = addEqualPredicate(predicate, cb, root.get("taskCategoryId"), filter.taskCategoryId());
            predicate = addEqualPredicate(predicate, cb, root.get("operateCode"), filter.operateCode());
            predicate = addPositionPredicate(predicate, cb, query, root, filter.position());
            return predicate;
        };
    }

    private Predicate addEqualPredicate(Predicate predicate, jakarta.persistence.criteria.CriteriaBuilder cb, jakarta.persistence.criteria.Path<String> path, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return predicate;
        }
        return cb.and(predicate, cb.equal(path, normalized));
    }

    /**
     * 岗位查询沿用旧系统逻辑：命中直接岗位、岗位下任务队列、岗位下任务队列所属阶段，以及全局配置。
     */
    private Predicate addPositionPredicate(
            Predicate predicate,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            Root<OperationLink> root,
            String position) {
        String normalized = blankToNull(position);
        if (normalized == null) {
            return predicate;
        }

        Subquery<String> taskCategories = query.subquery(String.class);
        Root<TaskCategoryPosition> taskCategoryPosition = taskCategories.from(TaskCategoryPosition.class);
        taskCategories.select(taskCategoryPosition.get("taskCategoryId"))
                .where(cb.equal(taskCategoryPosition.get("positionId"), normalized));

        Subquery<String> caseTypes = query.subquery(String.class);
        Root<TaskCategory> taskCategory = caseTypes.from(TaskCategory.class);
        Subquery<String> taskCategoriesForCaseType = query.subquery(String.class);
        Root<TaskCategoryPosition> caseTypePosition = taskCategoriesForCaseType.from(TaskCategoryPosition.class);
        taskCategoriesForCaseType.select(caseTypePosition.get("taskCategoryId"))
                .where(cb.equal(caseTypePosition.get("positionId"), normalized));
        caseTypes.select(taskCategory.get("caseTypeId"))
                .where(taskCategory.get("taskCategoryId").in(taskCategoriesForCaseType));

        Predicate directPosition = cb.equal(root.get("position"), normalized);
        Predicate taskCategoryInherited = cb.and(
                cb.isNull(root.get("position")),
                root.get("taskCategoryId").in(taskCategories));
        Predicate caseTypeInherited = cb.and(
                cb.isNull(root.get("position")),
                cb.isNull(root.get("taskCategoryId")),
                root.get("caseTypeId").in(caseTypes));
        Predicate globalConfig = cb.and(
                cb.isNull(root.get("position")),
                cb.isNull(root.get("taskCategoryId")),
                cb.isNull(root.get("caseTypeId")));

        return cb.and(predicate, cb.or(directPosition, taskCategoryInherited, caseTypeInherited, globalConfig));
    }

    private List<OperationLinkRow> toRows(List<OperationLink> links) {
        Map<String, OperationDefinition> operations = mapById(
                operationDefinitionRepository.findAllById(ids(links, OperationLink::getOperateCode)),
                OperationDefinition::getOperateCode);
        Map<String, TaskCaseType> caseTypes = mapById(
                taskCaseTypeRepository.findAllById(ids(links, OperationLink::getCaseTypeId)),
                TaskCaseType::getCaseTypeId);
        Map<String, TaskCategory> taskCategories = mapById(
                taskCategoryRepository.findAllById(ids(links, OperationLink::getTaskCategoryId)),
                TaskCategory::getTaskCategoryId);
        Map<String, Position> positions = mapById(
                positionRepository.findAllById(ids(links, OperationLink::getPosition)),
                Position::getPositionId);

        return links.stream()
                .map(link -> toRow(link, operations, caseTypes, taskCategories, positions))
                .toList();
    }

    private OperationLinkRow toRow(
            OperationLink link,
            Map<String, OperationDefinition> operations,
            Map<String, TaskCaseType> caseTypes,
            Map<String, TaskCategory> taskCategories,
            Map<String, Position> positions) {
        OperationDefinition operation = operations.get(blankToNull(link.getOperateCode()));
        TaskCaseType caseType = caseTypes.get(blankToNull(link.getCaseTypeId()));
        TaskCategory taskCategory = taskCategories.get(blankToNull(link.getTaskCategoryId()));
        Position position = positions.get(blankToNull(link.getPosition()));
        return new OperationLinkRow(
                blankToNull(link.getId()),
                blankToNull(link.getType()),
                CASE_TYPE.equals(link.getType()) ? "案件类型" : "任务类型",
                CASE_TYPE.equals(link.getType()) ? "Case Type" : "Task Type",
                normalizeIsSme(link.getIsSme()),
                SME.equals(normalizeIsSme(link.getIsSme())) ? "SME" : "零售",
                SME.equals(normalizeIsSme(link.getIsSme())) ? "SME" : "Retail",
                blankToNull(link.getOperateCode()),
                operation == null ? null : blankToNull(operation.getOperateName()),
                operation == null ? null : blankToNull(operation.getOperateNameEn()),
                blankToNull(link.getCaseTypeId()),
                caseType == null ? null : blankToNull(caseType.getCaseTypeNameCn()),
                caseType == null ? null : blankToNull(caseType.getCaseTypeNameEn()),
                blankToNull(link.getTaskCategoryId()),
                taskCategory == null ? null : blankToNull(taskCategory.getTaskCategoryNameCn()),
                taskCategory == null ? null : blankToNull(taskCategory.getTaskCategoryNameEn()),
                blankToNull(link.getPosition()),
                position == null ? null : blankToNull(position.getPositionName()),
                position == null ? null : blankToNull(position.getPositionNameEn()),
                link.getButtonOrder());
    }

    private List<OperationLinkSelectOption> loadOperations() {
        return operationDefinitionRepository.findAll(Sort.by("operateCode")).stream()
                .map(item -> new OperationLinkSelectOption(
                        blankToNull(item.getOperateCode()),
                        blankToNull(item.getOperateName()),
                        blankToNull(item.getOperateNameEn())))
                .toList();
    }

    private List<OperationLinkSelectOption> loadCaseTypes() {
        return taskCaseTypeRepository.findAll(Sort.by("caseTypeId")).stream()
                .map(item -> new OperationLinkSelectOption(
                        blankToNull(item.getCaseTypeId()),
                        blankToNull(item.getCaseTypeNameCn()),
                        blankToNull(item.getCaseTypeNameEn())))
                .toList();
    }

    private List<OperationLinkSelectOption> loadTaskCategories() {
        return taskCategoryRepository.findAll(Sort.by("taskCategoryId")).stream()
                .map(item -> new OperationLinkSelectOption(
                        blankToNull(item.getTaskCategoryId()),
                        blankToNull(item.getTaskCategoryNameCn()),
                        blankToNull(item.getTaskCategoryNameEn())))
                .toList();
    }

    private List<OperationLinkSelectOption> loadPositions() {
        return positionRepository.findAll(Sort.by("positionId")).stream()
                .map(item -> new OperationLinkSelectOption(
                        blankToNull(item.getPositionId()),
                        blankToNull(item.getPositionName()),
                        blankToNull(item.getPositionNameEn())))
                .toList();
    }

    private void validateReferences(String operateCode, String caseTypeId, String taskCategoryId, String position) {
        if (!operationDefinitionRepository.existsById(operateCode)) {
            throw new WcsException("OPERATION_NOT_FOUND", "功能按钮不存在");
        }
        if (caseTypeId != null && !taskCaseTypeRepository.existsById(caseTypeId)) {
            throw new WcsException("CASE_TYPE_NOT_FOUND", "Case type not found: " + caseTypeId);
        }
        if (taskCategoryId != null && !taskCategoryRepository.existsById(taskCategoryId)) {
            throw new WcsException("TASK_CATEGORY_NOT_FOUND", "Task category not found: " + taskCategoryId);
        }
        if (position != null && !positionRepository.existsById(position)) {
            throw new WcsException("POSITION_NOT_FOUND", "Position not found: " + position);
        }
    }

    private String normalizeType(String type) {
        String normalized = requireText(type, "type is required").toUpperCase(Locale.ROOT);
        if (!CASE_TYPE.equals(normalized) && !TASK_TYPE.equals(normalized)) {
            throw new WcsException("OPERATION_LINK_INVALID_TYPE", "Invalid type: " + type);
        }
        return normalized;
    }

    private String normalizeOptionalType(String type) {
        if (!StringUtils.hasText(type)) {
            return null;
        }
        return normalizeType(type);
    }

    private String normalizeIsSme(String isSme) {
        if (!StringUtils.hasText(isSme)) {
            return RETAIL;
        }
        String normalized = isSme.trim().toUpperCase(Locale.ROOT);
        if ("Y".equals(normalized)) {
            return SME;
        }
        if ("N".equals(normalized)) {
            return RETAIL;
        }
        if (!RETAIL.equals(normalized) && !SME.equals(normalized)) {
            throw new WcsException("OPERATION_LINK_INVALID_IS_SME", "Invalid isSme: " + isSme);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("OPERATION_LINK_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private <T> List<String> ids(List<OperationLink> links, Function<OperationLink, String> mapper) {
        return links.stream()
                .map(mapper)
                .map(this::blankToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private <T> Map<String, T> mapById(Collection<T> items, Function<T, String> mapper) {
        return items.stream()
                .collect(Collectors.toMap(item -> blankToNull(mapper.apply(item)), Function.identity(), (left, right) -> left));
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }
}
