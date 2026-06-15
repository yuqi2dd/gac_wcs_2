package com.worldline.wcs.web.system.fieldcity.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityCreateRequest;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityDetailDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityInitResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityPreAddResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityQueryResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityUpdateRequest;
import com.worldline.wcs.web.system.fieldcity.service.FieldCityService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实地/征信员工作区域管理接口。
 */
@RestController
@RequestMapping("/field-city")
public class FieldCityController {

    private final FieldCityService fieldCityService;

    public FieldCityController(FieldCityService fieldCityService) {
        this.fieldCityService = fieldCityService;
    }

    @GetMapping("/init")
    public ApiResponse<FieldCityInitResponse> init(@RequestParam("mappingType") String mappingType) {
        return ApiResponse.ok(fieldCityService.init(mappingType));
    }

    @GetMapping("/mappings")
    public ApiResponse<FieldCityQueryResponse> query(
            @RequestParam("mappingType") String mappingType,
            @RequestParam(value = "cityCode", required = false) String cityCode,
            @RequestParam(value = "pageIndex", defaultValue = "1") int pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return ApiResponse.ok(fieldCityService.query(mappingType, cityCode, pageIndex, pageSize));
    }

    @GetMapping("/pre-add")
    public ApiResponse<FieldCityPreAddResponse> preAdd(
            @RequestParam("mappingType") String mappingType,
            @RequestParam("cityCode") String cityCode) {
        return ApiResponse.ok(fieldCityService.preAdd(mappingType, cityCode));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(
            @RequestBody FieldCityCreateRequest req,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        fieldCityService.create(req, userId);
        return ApiResponse.ok();
    }

    @GetMapping("/detail/{cityCode}/{positionId}")
    public ApiResponse<FieldCityDetailDto> detail(
            @RequestParam("mappingType") String mappingType,
            @PathVariable("cityCode") String cityCode,
            @PathVariable("positionId") String positionId) {
        return ApiResponse.ok(fieldCityService.detail(mappingType, cityCode, positionId));
    }

    @PutMapping("/update/{cityCode}/{positionId}")
    public ApiResponse<Void> update(
            @PathVariable("cityCode") String cityCode,
            @PathVariable("positionId") String positionId,
            @RequestBody FieldCityUpdateRequest req,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        fieldCityService.update(cityCode, positionId, req, userId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{cityCode}/{positionId}")
    public ApiResponse<Void> delete(
            @RequestParam("mappingType") String mappingType,
            @PathVariable("cityCode") String cityCode,
            @PathVariable("positionId") String positionId) {
        fieldCityService.delete(mappingType, cityCode, positionId);
        return ApiResponse.ok();
    }
}
