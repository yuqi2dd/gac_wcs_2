package com.worldline.wcs.web.system.base.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.LogonHisDto;
import com.worldline.wcs.web.system.base.dto.LogonHisFilterDto;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.base.service.LogonHisService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/logon-his")
public class LogonHisController {

    private final LogonHisService logonHisService;

    public LogonHisController(LogonHisService logonHisService) {
        this.logonHisService = logonHisService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<LogonHisDto>> query(@RequestBody SearchCommonVO<LogonHisFilterDto> req) {
        return ApiResponse.ok(logonHisService.query(req));
    }
}
