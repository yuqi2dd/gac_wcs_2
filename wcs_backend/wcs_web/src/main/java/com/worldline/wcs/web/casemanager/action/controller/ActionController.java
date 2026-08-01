package com.worldline.wcs.web.casemanager.action.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.action.dto.ActionOptionsResponse;
import com.worldline.wcs.web.casemanager.action.dto.ActionRequest;
import com.worldline.wcs.web.casemanager.action.dto.ActionResponse;
import com.worldline.wcs.web.casemanager.action.service.ActionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情催收行动接口。
 * 路径仍挂在 collection-tasks 下，供任务详情页调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class ActionController {

    private final ActionService actionService;

    public ActionController(ActionService actionService) {
        this.actionService = actionService;
    }

    /** 催收行动表单选项：行动代码、联系人、联系方式与业务时间。 */
    @GetMapping("/{taskId}/action-options")
    public ApiResponse<ActionOptionsResponse> actionOptions(@PathVariable("taskId") String taskId) {
        return ApiResponse.ok(actionService.actionOptions(taskId));
    }

    /** 保存催收行动记录，并将任务标记为已处理。 */
    @PostMapping("/{taskId}/collection-action")
    public ApiResponse<ActionResponse> saveCollectionAction(
            @PathVariable("taskId") String taskId, @RequestBody ActionRequest request) {
        return ApiResponse.ok(actionService.save(taskId, request));
    }
}
