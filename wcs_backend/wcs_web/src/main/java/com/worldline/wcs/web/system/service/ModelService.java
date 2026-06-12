package com.worldline.wcs.web.system.service;

import com.worldline.wcs.web.system.dto.ModelDto;
import com.worldline.wcs.web.system.dto.ModelFilterDto;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.repository.ModelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ModelService {

    private final ModelRepository modelRepository;

    public ModelService(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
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

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
