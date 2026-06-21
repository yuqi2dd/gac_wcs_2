package com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/view-litigation-info")
public class ViewLitigationInfoTabController {

    private final ViewLitigationInfoTabService viewLitigationInfoTabService;

    public ViewLitigationInfoTabController(ViewLitigationInfoTabService viewLitigationInfoTabService) {
        this.viewLitigationInfoTabService = viewLitigationInfoTabService;
    }

    @GetMapping
    public ApiResponse<ViewLitigationInfoTabDto> detail(@RequestParam("caseId") String caseId) {
        return ApiResponse.ok(viewLitigationInfoTabService.detail(caseId));
    }
}
