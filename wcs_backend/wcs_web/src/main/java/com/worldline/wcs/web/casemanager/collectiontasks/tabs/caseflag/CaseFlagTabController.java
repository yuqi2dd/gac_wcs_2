package com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseflag;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/case-flag")
public class CaseFlagTabController {

    private final CaseFlagTabService caseFlagTabService;

    public CaseFlagTabController(CaseFlagTabService caseFlagTabService) {
        this.caseFlagTabService = caseFlagTabService;
    }

    @GetMapping
    public ApiResponse<CaseFlagTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        return ApiResponse.ok(caseFlagTabService.detail(caseId, taskId, taskCategoryId, positionId));
    }
}
