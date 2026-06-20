package com.worldline.wcs.web.casemanager.caseEntrust.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustHandlerQueryRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustHandlerQueryResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.service.CaseEntrustHandlerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/case-entrust-handling")
public class CaseEntrustHandlerController {

    private final CaseEntrustHandlerService caseEntrustHandlerService;

    public CaseEntrustHandlerController(CaseEntrustHandlerService caseEntrustHandlerService) {
        this.caseEntrustHandlerService = caseEntrustHandlerService;
    }

    @PostMapping("/query")
    public ApiResponse<CaseEntrustHandlerQueryResponse> query(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody(required = false) CaseEntrustHandlerQueryRequest request) {
        return ApiResponse.ok(caseEntrustHandlerService.query(userId, positionId, request));
    }

    @GetMapping("/next-task")
    public ApiResponse<CollectionTaskNextTaskResponse> nextTask(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("currentTaskId") String currentTaskId) {
        return ApiResponse.ok(caseEntrustHandlerService.nextTask(userId, positionId, currentTaskId));
    }
}
