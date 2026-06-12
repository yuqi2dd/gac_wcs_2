package com.worldline.wcs.web.bizparameters.casetype.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeDto;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeQueryFilter;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeQueryResponse;
import com.worldline.wcs.web.bizparameters.casetype.dto.CaseTypeSaveRequest;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCaseType;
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
 * 案件类型配置服务，负责 TH_CASE_TYPE 的基础查询和维护。
 */
@Service
public class CaseTypeService {

    private final TaskCaseTypeRepository taskCaseTypeRepository;
    private final TaskCategoryRepository taskCategoryRepository;

    public CaseTypeService(TaskCaseTypeRepository taskCaseTypeRepository, TaskCategoryRepository taskCategoryRepository) {
        this.taskCaseTypeRepository = taskCaseTypeRepository;
        this.taskCategoryRepository = taskCategoryRepository;
    }

    @Transactional(readOnly = true)
    public CaseTypeQueryResponse query(Integer page, Integer size, CaseTypeQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<TaskCaseType> result = taskCaseTypeRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<CaseTypeDto> items = result.getContent().stream()
                .map(this::toDto)
                .toList();
        long totalCount = result.getTotalElements();
        int pages = result.getTotalPages();
        return new CaseTypeQueryResponse(items, totalCount, pageNo, pageSize, pages, pageNo <= 1, pages == 0 || pageNo >= pages);
    }

    @Transactional(readOnly = true)
    public Void preAdd() {
        return null;
    }

    @Transactional
    public void create(CaseTypeSaveRequest req) {
        String caseTypeId = requireText(req == null ? null : req.getCaseTypeId(), "caseTypeId is required");
        if (taskCaseTypeRepository.existsById(caseTypeId)) {
            throw new WcsException("CASE_TYPE_EXISTS", "Case type already exists: " + caseTypeId);
        }

        TaskCaseType caseType = new TaskCaseType();
        caseType.setCaseTypeId(caseTypeId);
        applyFields(caseType, req);
        taskCaseTypeRepository.save(caseType);
    }

    @Transactional(readOnly = true)
    public CaseTypePreUpdateResponse preUpdate(String caseTypeId) {
        return new CaseTypePreUpdateResponse(toDto(findCaseType(caseTypeId)));
    }

    @Transactional
    public void update(CaseTypeSaveRequest req) {
        String caseTypeId = requireText(req == null ? null : req.getCaseTypeId(), "caseTypeId is required");
        TaskCaseType caseType = findCaseType(caseTypeId);
        applyFields(caseType, req);
        taskCaseTypeRepository.save(caseType);
    }

    @Transactional(readOnly = true)
    public CaseTypeDto detail(String caseTypeId) {
        return toDto(findCaseType(caseTypeId));
    }

    @Transactional
    public void delete(String caseTypeId) {
        TaskCaseType caseType = findCaseType(caseTypeId);
        long boundCount = taskCategoryRepository.countByCaseTypeIdTrimmed(caseType.getCaseTypeId());
        if (boundCount > 0) {
            throw new WcsException("CASE_TYPE_HAS_TASK_CATEGORY", "Case type has task categories, cannot delete: " + caseType.getCaseTypeId());
        }
        taskCaseTypeRepository.delete(caseType);
    }

    private void applyFields(TaskCaseType caseType, CaseTypeSaveRequest req) {
        caseType.setCaseTypeNameCn(requireText(req.getCaseTypeNameCn(), "caseTypeNameCn is required"));
        caseType.setCaseTypeNameEn(blankToNull(req.getCaseTypeNameEn()));
    }

    private TaskCaseType findCaseType(String caseTypeId) {
        String normalized = requireText(caseTypeId, "caseTypeId is required");
        return taskCaseTypeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("CASE_TYPE_NOT_FOUND", "Case type not found: " + normalized));
    }

    private Specification<TaskCaseType> buildSpec(CaseTypeQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(cb.asc(root.get("caseTypeId")));
            }
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("caseTypeId"), filter.caseTypeId());
            predicate = addLikePredicate(predicate, cb, root.get("caseTypeNameCn"), filter.caseTypeNameCn());
            predicate = addLikePredicate(predicate, cb, root.get("caseTypeNameEn"), filter.caseTypeNameEn());
            if (StringUtils.hasText(filter.queryField()) && StringUtils.hasText(filter.queryValue())) {
                String property = legacyQueryProperty(filter.queryField());
                predicate = addLikePredicate(predicate, cb, root.get(property), filter.queryValue());
            }
            return predicate;
        };
    }

    private String legacyQueryProperty(String queryField) {
        return switch (queryField.trim()) {
            case "caseTypeId" -> "caseTypeId";
            case "caseTypeNameCn" -> "caseTypeNameCn";
            case "caseTypeNameEn" -> "caseTypeNameEn";
            default -> throw new WcsException("CASE_TYPE_INVALID_QUERY_FIELD", "Invalid query field: " + queryField);
        };
    }

    private Predicate addLikePredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%"));
    }

    private CaseTypeDto toDto(TaskCaseType caseType) {
        return new CaseTypeDto(
                blankToNull(caseType.getCaseTypeId()),
                blankToNull(caseType.getCaseTypeNameCn()),
                blankToNull(caseType.getCaseTypeNameEn()));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CASE_TYPE_INVALID_REQUEST", message);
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
