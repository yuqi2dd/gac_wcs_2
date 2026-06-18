package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.ModelTypeCreateRequest;
import com.worldline.wcs.web.system.base.dto.ModelTypeDto;
import com.worldline.wcs.web.system.base.dto.ModelTypeFilterDto;
import com.worldline.wcs.web.system.base.dto.ModelTypeUpdateRequest;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.service.ModelTypeService;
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
@RequestMapping("/model-type")
@Validated
public class ModelTypeController {

    private final ModelTypeService modelTypeService;

    public ModelTypeController(ModelTypeService modelTypeService) {
        this.modelTypeService = modelTypeService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<ModelTypeDto>> query(@RequestBody SearchCommonVO<ModelTypeFilterDto> req) {
        return ApiResponse.ok(modelTypeService.query(req));
    }

    @GetMapping("/detail/{modelTypeId}")
    public ApiResponse<ModelTypeDto> detail(@PathVariable("modelTypeId") @NotBlank String modelTypeId) {
        return ApiResponse.ok(modelTypeService.getDetail(modelTypeId));
    }

    @GetMapping("/options")
    public ApiResponse<java.util.List<ModelTypeDto>> options() {
        return ApiResponse.ok(modelTypeService.getOptions());
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody ModelTypeCreateRequest req) {
        modelTypeService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{modelTypeId}")
    public ApiResponse<Void> update(
            @PathVariable("modelTypeId") @NotBlank String modelTypeId,
            @Valid @RequestBody ModelTypeUpdateRequest req) {
        modelTypeService.update(modelTypeId, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{modelTypeId}")
    public ApiResponse<Void> delete(@PathVariable("modelTypeId") @NotBlank String modelTypeId) {
        modelTypeService.delete(modelTypeId);
        return ApiResponse.ok();
    }
}
