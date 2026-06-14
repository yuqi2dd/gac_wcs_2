package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.dto.ModelCreateRequest;
import com.worldline.wcs.web.system.dto.ModelDto;
import com.worldline.wcs.web.system.dto.ModelFilterDto;
import com.worldline.wcs.web.system.dto.ModelUpdateRequest;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.entity.Model;
import com.worldline.wcs.web.system.entity.ModelType;
import com.worldline.wcs.web.system.repository.ModelRepository;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import com.worldline.wcs.web.system.repository.RoleModelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ModelService {

    private final ModelRepository modelRepository;
    private final ModelTypeRepository modelTypeRepository;
    private final RoleModelRepository roleModelRepository;

    public ModelService(
            ModelRepository modelRepository,
            ModelTypeRepository modelTypeRepository,
            RoleModelRepository roleModelRepository) {
        this.modelRepository = modelRepository;
        this.modelTypeRepository = modelTypeRepository;
        this.roleModelRepository = roleModelRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<ModelDto> query(SearchCommonVO<ModelFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        ModelFilterDto filters = req == null ? null : req.getFilters();
        String modelId = filters == null ? null : trimToNull(filters.getModelId());
        String modelName = filters == null ? null : trimToNull(filters.getModelName());

        Page<ModelDto> page = modelRepository.query(modelId, modelName, PageRequest.of(pageIndex - 1, pageSize));
        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent());
    }

    @Transactional(readOnly = true)
    public ModelDto getDetail(String modelId) {
        String normalizedId = requireText(modelId, "modelId is required");
        return modelRepository.findDtoByModelId(normalizedId)
                .or(() -> modelRepository.findByIdIgnoreCase(normalizedId)
                        .flatMap(model -> modelRepository.findDtoByModelId(model.getModelId())))
                .orElseThrow(() -> new WcsException("MODEL_NOT_FOUND", "Model not found: " + normalizedId));
    }

    @Transactional
    public void create(ModelCreateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_INVALID_REQUEST", "request body is required");
        }
        String modelId = requireText(req.getModelId(), "modelId is required");
        if (modelRepository.existsById(modelId) || modelRepository.findByIdIgnoreCase(modelId).isPresent()) {
            throw new WcsException("MODEL_EXISTS", "Model already exists: " + modelId);
        }

        ModelType modelType = requireModelType(req.getModelTypeId());

        Model model = new Model();
        model.setModelId(modelId);
        model.setModelTypeId(modelType.getModelTypeId());
        model.setModelName(requireText(req.getModelName(), "modelName is required"));
        model.setModelNameEng(trimToNull(req.getModelNameEng()));
        model.setModelUrl(trimToNull(req.getModelUrl()));
        model.setModelKey(trimToNull(req.getModelKey()));
        model.setIcon(trimToNull(req.getIcon()));
        modelRepository.save(model);
    }

    @Transactional
    public void update(String modelId, ModelUpdateRequest req) {
        if (req == null) {
            throw new WcsException("MODEL_INVALID_REQUEST", "request body is required");
        }
        Model model = findModel(modelId)
                .orElseThrow(() -> new WcsException("MODEL_NOT_FOUND", "Model not found: " + modelId));

        if (req.getModelTypeId() != null) {
            ModelType modelType = requireModelType(req.getModelTypeId());
            model.setModelTypeId(modelType.getModelTypeId());
        }
        if (req.getModelName() != null) {
            model.setModelName(requireText(req.getModelName(), "modelName cannot be blank"));
        }
        if (req.getModelNameEng() != null) {
            model.setModelNameEng(trimToNull(req.getModelNameEng()));
        }
        if (req.getModelUrl() != null) {
            model.setModelUrl(trimToNull(req.getModelUrl()));
        }
        if (req.getIcon() != null) {
            model.setIcon(trimToNull(req.getIcon()));
        }
        modelRepository.save(model);
    }

    @Transactional
    public void delete(String modelId) {
        Model model = findModel(modelId)
                .orElseThrow(() -> new WcsException("MODEL_NOT_FOUND", "Model not found: " + modelId));
        String persistedId = requireText(model.getModelId(), "modelId is required");
        if (roleModelRepository.countByModelId(persistedId) > 0) {
            throw new WcsException("MODEL_REFERENCED", "Model is referenced by roles, cannot delete: " + persistedId);
        }
        modelRepository.delete(model);
    }

    private java.util.Optional<Model> findModel(String modelId) {
        String normalizedId = requireText(modelId, "modelId is required");
        java.util.Optional<Model> exact = modelRepository.findById(normalizedId);
        if (exact.isPresent()) {
            return exact;
        }
        return modelRepository.findByIdIgnoreCase(normalizedId);
    }

    private ModelType requireModelType(String modelTypeId) {
        String normalizedId = requireText(modelTypeId, "modelTypeId is required");
        return modelTypeRepository.findById(normalizedId)
                .or(() -> modelTypeRepository.findByIdIgnoreCase(normalizedId))
                .orElseThrow(() -> new WcsException("MODEL_TYPE_NOT_FOUND", "Model type not found: " + normalizedId));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("MODEL_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
