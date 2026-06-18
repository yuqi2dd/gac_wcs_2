package com.worldline.wcs.web.casemanager.parallelrecords.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordQueryRequest;
import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordRow;
import com.worldline.wcs.web.casemanager.parallelrecords.service.ParallelRecordService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/parallel-records")
public class ParallelRecordController {

    private final ParallelRecordService parallelRecordService;

    public ParallelRecordController(ParallelRecordService parallelRecordService) {
        this.parallelRecordService = parallelRecordService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<ParallelRecordRow>> query(
            @RequestBody(required = false) SearchCommonVO<ParallelRecordQueryRequest> request) {
        return ApiResponse.ok(parallelRecordService.query(request));
    }
}
