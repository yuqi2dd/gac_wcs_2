package com.worldline.wcs.web.system.sensitiveoperation.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.sensitiveoperation.dto.SensitiveOperationDto;
import com.worldline.wcs.web.system.sensitiveoperation.dto.SensitiveOperationFilterDto;
import com.worldline.wcs.web.system.sensitiveoperation.service.SensitiveOperationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sensitive-operation")
public class SensitiveOperationController {

    private final SensitiveOperationService sensitiveOperationService;

    public SensitiveOperationController(SensitiveOperationService sensitiveOperationService) {
        this.sensitiveOperationService = sensitiveOperationService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<SensitiveOperationDto>> query(@RequestBody SearchCommonVO<SensitiveOperationFilterDto> req) {
        return ApiResponse.ok(sensitiveOperationService.query(req));
    }
}
