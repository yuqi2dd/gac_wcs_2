package com.worldline.wcs.web.system.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.dto.ModelDto;
import com.worldline.wcs.web.system.dto.ModelFilterDto;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.service.ModelService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 妯″潡鏌ヨ鎺ュ彛锛屾彁渚涚郴缁熸ā鍧楀垎椤垫绱㈣兘鍔涖€? */
@RestController
@RequestMapping("/model")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<ModelDto>> query(@RequestBody SearchCommonVO<ModelFilterDto> req) {
        return ApiResponse.ok(modelService.query(req));
    }
}
