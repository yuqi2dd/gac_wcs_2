package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.ModelCreateRequest;
import com.worldline.wcs.base.jpa.system.dto.ModelDto;
import com.worldline.wcs.web.system.base.dto.ModelFilterDto;
import com.worldline.wcs.web.system.base.dto.ModelUpdateRequest;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.service.ModelService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/model")
@Validated
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<ModelDto>> query(@RequestBody SearchCommonVO<ModelFilterDto> req) {
        return ApiResponse.ok(modelService.query(req));
    }

    @GetMapping("/detail/{modelId}")
    public ApiResponse<ModelDto> detail(@PathVariable("modelId") @NotBlank String modelId) {
        return ApiResponse.ok(modelService.getDetail(modelId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody ModelCreateRequest req) {
        modelService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{modelId}")
    public ApiResponse<Void> update(
            @PathVariable("modelId") @NotBlank String modelId,
            @Valid @RequestBody ModelUpdateRequest req) {
        modelService.update(modelId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{modelId}")
    public ApiResponse<Void> delete(@PathVariable("modelId") @NotBlank String modelId) {
        modelService.delete(modelId);
        return ApiResponse.ok();
    }
}
