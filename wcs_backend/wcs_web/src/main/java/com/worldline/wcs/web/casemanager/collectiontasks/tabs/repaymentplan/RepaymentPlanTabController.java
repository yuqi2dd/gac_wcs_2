package com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/collection-tasks/tabs/repayment-plan")
public class RepaymentPlanTabController {

    private final RepaymentPlanTabService repaymentPlanTabService;

    public RepaymentPlanTabController(RepaymentPlanTabService repaymentPlanTabService) {
        this.repaymentPlanTabService = repaymentPlanTabService;
    }

    @GetMapping
    public ApiResponse<RepaymentPlanTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        return ApiResponse.ok(repaymentPlanTabService.detail(caseId, taskId, taskCategoryId, positionId));
    }
}
