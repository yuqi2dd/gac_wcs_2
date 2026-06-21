package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cfvinfo;

import com.worldline.wcs.base.model.ApiResponse;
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

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/cfv-info")
public class CfvInfoTabController {

    private final CfvInfoTabService cfvInfoTabService;

    public CfvInfoTabController(CfvInfoTabService cfvInfoTabService) {
        this.cfvInfoTabService = cfvInfoTabService;
    }

    @GetMapping
    public ApiResponse<CfvInfoTabDto> detail(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        return ApiResponse.ok(cfvInfoTabService.detail(userId, positionId, caseId, taskId, taskCategoryId));
    }

    @PutMapping
    public ApiResponse<CfvInfoTabDto> save(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestBody CfvInfoSaveRequest request) {
        return ApiResponse.ok(cfvInfoTabService.save(userId, positionId, taskId, taskCategoryId, request));
    }

    @PostMapping("/records")
    public ApiResponse<CfvInfoTabDto.CfvInfoRecordDto> createRecord(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CfvInfoRecordSaveRequest request) {
        return ApiResponse.ok(cfvInfoTabService.createRecord(userId, request));
    }

    @PutMapping("/records/{cfvRecordId}")
    public ApiResponse<CfvInfoTabDto.CfvInfoRecordDto> updateRecord(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("cfvRecordId") String cfvRecordId,
            @RequestBody CfvInfoRecordSaveRequest request) {
        return ApiResponse.ok(cfvInfoTabService.updateRecord(userId, cfvRecordId, request));
    }

    @DeleteMapping("/records/{cfvRecordId}")
    public ApiResponse<Void> deleteRecord(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("cfvRecordId") String cfvRecordId,
            @RequestParam("caseId") String caseId) {
        cfvInfoTabService.deleteRecord(userId, caseId, cfvRecordId);
        return ApiResponse.ok(null);
    }
}
