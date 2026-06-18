package com.worldline.wcs.web.tabpage.collectionhistory;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/tab-page/collection-history")
public class CollectionHistoryController {

    private final CollectionHistoryService collectionHistoryService;

    public CollectionHistoryController(CollectionHistoryService collectionHistoryService) {
        this.collectionHistoryService = collectionHistoryService;
    }

    @GetMapping("/detail")
    public ApiResponse<CollectionHistoryDetailResponse> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "contractNo", required = false) String contractNo,
            @RequestParam(value = "isCaseView", required = false) String isCaseView,
            @RequestParam(value = "userid", required = false) String userid,
            @RequestParam(value = "actionCode", required = false) String actionCode,
            @RequestParam(value = "memo", required = false) String memo,
            @RequestParam(value = "collectionDate1", required = false) String collectionDate1,
            @RequestParam(value = "collectionDate2", required = false) String collectionDate2) {
        return ApiResponse.ok(collectionHistoryService.detail(
                positionId,
                caseId,
                taskId,
                taskCategoryId,
                contractNo,
                isCaseView,
                userid,
                actionCode,
                memo,
                collectionDate1,
                collectionDate2));
    }

    @PostMapping("/memo")
    public ApiResponse<Void> saveMemo(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CollectionHistoryMemoRequest request) {
        collectionHistoryService.saveMemo(userId, request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/memo")
    public ApiResponse<Void> deleteMemo(
            @RequestParam("caseId") String caseId) {
        collectionHistoryService.deleteMemo(caseId);
        return ApiResponse.ok();
    }
}
