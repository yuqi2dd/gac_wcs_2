package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.dto.ModelTypeCreateRequest;
import com.worldline.wcs.web.system.dto.ModelTypeDto;
import com.worldline.wcs.web.system.dto.ModelTypeFilterDto;
import com.worldline.wcs.web.system.dto.ModelTypeUpdateRequest;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.entity.ModelType;
import com.worldline.wcs.web.system.repository.ModelRepository;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ModelTypeService {

    private static final List<String> YES_NO_VALUES = Arrays.asList("Y", "N");

    private final ModelTypeRepository modelTypeRepository;
    private final ModelRepository modelRepository;

    public ModelTypeService(ModelTypeRepository modelTypeRepository, ModelRepository modelRepository) {
        this.modelTypeRepository = modelTypeRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<ModelTypeDto> query(SearchCommonVO<ModelTypeFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        ModelTypeFilterDto filters = req == null ? null : req.getFilters();
        String modelTypeId = filters == null ? null : trimToNull(filters.getModelTypeId());
        String modeltypeName = filters == null ? null : trimToNull(filters.getModeltypeName());

        Page<ModelType> page = modelTypeRepository.findAll(
                buildSpec(modelTypeId, modeltypeName),
                PageRequest.of(pageIndex - 1, pageSize));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    @Transactional(readOnly = true)
    public ModelTypeDto getDetail(String modelTypeId) {
        return findModelType(modelTypeId)
                .map(this::toDto)
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + modelTypeId));
    }

    @Transactional(readOnly = true)
    public List<ModelTypeDto> getOptions() {
        return modelTypeRepository.findAllForOptions().stream().map(this::toDto).toList();
    }

    @Transactional
    public void create(ModelTypeCreateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", "request body is required");
        }
        String modelTypeId = requireText(req.getModelTypeId(), "modelTypeId is required");
        if (modelTypeRepository.existsById(modelTypeId)) {
            throw new WcsException("MODEL_TYPE_EXISTS", "Model type already exists: " + modelTypeId);
        }

        ModelType modelType = new ModelType();
        modelType.setModelTypeId(modelTypeId);
        modelType.setModeltypeName(requireText(req.getModeltypeName(), "modeltypeName is required"));
        modelType.setModeltypeNameEn(trimToNull(req.getModeltypeNameEn()));
        modelType.setIsvalid(validateYesNo(req.getIsvalid()));
        modelType.setIcon(trimToNull(req.getIcon()));
        modelType.setSort(req.getSort());
        modelTypeRepository.save(modelType);
    }

    @Transactional
    public void update(String modelTypeId, ModelTypeUpdateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", "request body is required");
        }
        ModelType modelType = findModelType(modelTypeId)
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + modelTypeId));

        if (req.getModeltypeName() != null) {
            modelType.setModeltypeName(requireText(req.getModeltypeName(), "modeltypeName cannot be blank"));
        }
        if (req.getModeltypeNameEn() != null) {
            modelType.setModeltypeNameEn(trimToNull(req.getModeltypeNameEn()));
        }
        if (req.getIsvalid() != null) {
            modelType.setIsvalid(validateYesNo(req.getIsvalid()));
        }
        if (req.getIcon() != null) {
            modelType.setIcon(trimToNull(req.getIcon()));
        }
        if (req.getSort() != null) {
            modelType.setSort(req.getSort());
        }
        modelTypeRepository.save(modelType);
    }

    @Transactional
    public void delete(String modelTypeId) {
        String normalizedId = requireText(modelTypeId, "modelTypeId is required");
        ModelType modelType = findModelType(normalizedId)
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + normalizedId));
        String persistedId = requireText(modelType.getModelTypeId(), "modelTypeId is required");

        if (modelRepository.countByModelTypeIdIgnoreCase(persistedId) > 0) {
            throw new WcsException("MODEL_TYPE_REFERENCED", "Model type is referenced by models, cannot delete: " + persistedId);
        }
        modelTypeRepository.deleteById(persistedId);
    }

    private java.util.Optional<ModelType> findModelType(String modelTypeId) {
        String normalizedId = requireText(modelTypeId, "modelTypeId is required");
        java.util.Optional<ModelType> exact = modelTypeRepository.findById(normalizedId);
        if (exact.isPresent()) {
            return exact;
        }
        java.util.Optional<ModelType> compatible = modelTypeRepository.findByIdIgnoreCase(normalizedId);
        if (compatible.isPresent()) {
            return compatible;
        }
        if (modelRepository.countByModelTypeIdIgnoreCase(normalizedId) > 0) {
            throw new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + normalizedId);
        }
        return java.util.Optional.empty();
    }

    private ModelTypeDto toDto(ModelType modelType) {
        String modeltypeName = trimToNull(modelType.getModeltypeName());
        String modeltypeNameEn = trimToNull(modelType.getModeltypeNameEn());
        return new ModelTypeDto(
                trimToNull(modelType.getModelTypeId()),
                modeltypeName,
                modeltypeNameEn,
                firstNonBlank(modeltypeName, modeltypeNameEn),
                trimToNull(modelType.getIsvalid()),
                trimToNull(modelType.getIcon()),
                modelType.getSort());
    }

    private Specification<ModelType> buildSpec(String modelTypeId, String modeltypeName) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(cb.asc(root.get("sort")), cb.asc(root.get("modelTypeId")));
            }
            var predicate = cb.conjunction();
            if (StringUtils.hasText(modelTypeId)) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("modelTypeId")), "%" + modelTypeId.toLowerCase() + "%"));
            }
            if (StringUtils.hasText(modeltypeName)) {
                String value = "%" + modeltypeName.toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("modeltypeName")), value),
                        cb.like(cb.lower(root.get("modeltypeNameEn")), value)));
            }
            return predicate;
        };
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }

    private String validateYesNo(String value) {
        String normalized = requireText(value, "isvalid is required").toUpperCase();
        if (!YES_NO_VALUES.contains(normalized)) {
            throw new WcsException("MODEL_TYPE_INVALID_VALUE", "isvalid is invalid: " + value);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("MODEL_TYPE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }
}
