package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cmshistory;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/cms-history")
public class CmsHistoryTabController {

    private final CmsHistoryTabService cmsHistoryTabService;

    public CmsHistoryTabController(CmsHistoryTabService cmsHistoryTabService) {
        this.cmsHistoryTabService = cmsHistoryTabService;
    }

    @GetMapping
    public ApiResponse<CmsHistoryTabDto> detail(
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "contractId", required = false) String contractId,
            @RequestParam(value = "contractNo", required = false) String contractNo) {
        return ApiResponse.ok(cmsHistoryTabService.detail(caseId, contractId, contractNo));
    }
}
