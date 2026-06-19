package com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/collection-tasks/tabs/collection-history")
public class CollectionHistoryTabController {

    private final CollectionHistoryTabService collectionHistoryTabService;

    public CollectionHistoryTabController(CollectionHistoryTabService collectionHistoryTabService) {
        this.collectionHistoryTabService = collectionHistoryTabService;
    }

    @GetMapping
    public ApiResponse<CollectionHistoryTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "userIdKeyword", required = false) String userIdKeyword,
            @RequestParam(value = "actionCodeKeyword", required = false) String actionCodeKeyword,
            @RequestParam(value = "memoKeyword", required = false) String memoKeyword,
            @RequestParam(value = "collectionDateFrom", required = false) String collectionDateFrom,
            @RequestParam(value = "collectionDateTo", required = false) String collectionDateTo) {
        return ApiResponse.ok(collectionHistoryTabService.detail(
                positionId,
                caseId,
                userIdKeyword,
                actionCodeKeyword,
                memoKeyword,
                collectionDateFrom,
                collectionDateTo));
    }

    @PostMapping("/memo")
    public ApiResponse<CollectionHistoryTabDto.CollectionHistoryMemoDto> saveMemo(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CollectionHistoryMemoSaveRequest request) {
        return ApiResponse.ok(collectionHistoryTabService.saveMemo(userId, request));
    }
}
