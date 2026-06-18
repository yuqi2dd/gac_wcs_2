package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.dto.SystemParamCreateRequest;
import com.worldline.wcs.web.system.base.dto.SystemParamDetailDto;
import com.worldline.wcs.web.system.base.dto.SystemParamFilterDto;
import com.worldline.wcs.web.system.base.dto.SystemParamOptionsDto;
import com.worldline.wcs.web.system.base.dto.SystemParamUpdateRequest;
import com.worldline.wcs.web.system.base.service.SystemParamService;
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
@RequestMapping("/system-param")
@Validated
public class SystemParamController {

    private final SystemParamService systemParamService;

    public SystemParamController(SystemParamService systemParamService) {
        this.systemParamService = systemParamService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<SystemParamDetailDto>> query(@RequestBody SearchCommonVO<SystemParamFilterDto> req) {
        return ApiResponse.ok(systemParamService.query(req));
    }

    @GetMapping("/detail/{orgId}/{taskTypeId}/{paramName}")
    public ApiResponse<SystemParamDetailDto> detail(
            @PathVariable("orgId") @NotBlank String orgId,
            @PathVariable("taskTypeId") @NotBlank String taskTypeId,
            @PathVariable("paramName") @NotBlank String paramName) {
        return ApiResponse.ok(systemParamService.getDetail(orgId, taskTypeId, paramName));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@Valid @RequestBody SystemParamCreateRequest req) {
        systemParamService.create(req);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{orgId}/{taskTypeId}/{paramName}")
    public ApiResponse<Void> update(
            @PathVariable("orgId") @NotBlank String orgId,
            @PathVariable("taskTypeId") @NotBlank String taskTypeId,
            @PathVariable("paramName") @NotBlank String paramName,
            @Valid @RequestBody SystemParamUpdateRequest req) {
        systemParamService.update(orgId, taskTypeId, paramName, req);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{orgId}/{taskTypeId}/{paramName}")
    public ApiResponse<Void> delete(
            @PathVariable("orgId") @NotBlank String orgId,
            @PathVariable("taskTypeId") @NotBlank String taskTypeId,
            @PathVariable("paramName") @NotBlank String paramName) {
        systemParamService.delete(orgId, taskTypeId, paramName);
        return ApiResponse.ok();
    }

    @GetMapping("/options")
    public ApiResponse<SystemParamOptionsDto> options() {
        return ApiResponse.ok(systemParamService.options());
    }
}
