package com.worldline.wcs.web.system.maintainhistory.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.maintainhistory.dto.MaintainHistoryDto;
import com.worldline.wcs.web.system.maintainhistory.dto.MaintainHistoryFilterDto;
import com.worldline.wcs.web.system.maintainhistory.service.MaintainHistoryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/maintain-history")
public class MaintainHistoryController {

    private final MaintainHistoryService maintainHistoryService;

    public MaintainHistoryController(MaintainHistoryService maintainHistoryService) {
        this.maintainHistoryService = maintainHistoryService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<MaintainHistoryDto>> query(@RequestBody SearchCommonVO<MaintainHistoryFilterDto> req) {
        return ApiResponse.ok(maintainHistoryService.query(req));
    }
}
