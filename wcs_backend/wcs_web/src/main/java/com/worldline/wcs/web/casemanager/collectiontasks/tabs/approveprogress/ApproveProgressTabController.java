package com.worldline.wcs.web.casemanager.collectiontasks.tabs.approveprogress;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/approve-progress")
public class ApproveProgressTabController {

    private final ApproveProgressTabService approveProgressTabService;

    public ApproveProgressTabController(ApproveProgressTabService approveProgressTabService) {
        this.approveProgressTabService = approveProgressTabService;
    }

    @GetMapping
    public ApiResponse<ApproveProgressTabDto> detail(
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(approveProgressTabService.detail(caseId, page, size));
    }
}
