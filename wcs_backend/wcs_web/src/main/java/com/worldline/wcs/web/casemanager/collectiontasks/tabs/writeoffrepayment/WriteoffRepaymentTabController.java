package com.worldline.wcs.web.casemanager.collectiontasks.tabs.writeoffrepayment;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/writeoff-repayment")
/**
 * 提供“核销后还款”页签的只读查询接口。
 */
public class WriteoffRepaymentTabController {

    private final WriteoffRepaymentTabService writeoffRepaymentTabService;

    public WriteoffRepaymentTabController(WriteoffRepaymentTabService writeoffRepaymentTabService) {
        this.writeoffRepaymentTabService = writeoffRepaymentTabService;
    }

    @GetMapping
    /**
     * 按案件返回页签渲染所需的聚合数据。
     */
    public ApiResponse<WriteoffRepaymentTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "taskId", required = false) String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId) {
        return ApiResponse.ok(writeoffRepaymentTabService.detail(caseId, taskId, taskCategoryId, positionId));
    }
}
