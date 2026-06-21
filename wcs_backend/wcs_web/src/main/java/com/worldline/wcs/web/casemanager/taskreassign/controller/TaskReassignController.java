package com.worldline.wcs.web.casemanager.taskreassign.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignAssigneeOption;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchResult;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignCancelRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignQueryRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignRow;
import com.worldline.wcs.web.casemanager.taskreassign.service.TaskReassignService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/task-reassign")
public class TaskReassignController {

    private final TaskReassignService taskReassignService;

    public TaskReassignController(TaskReassignService taskReassignService) {
        this.taskReassignService = taskReassignService;
    }

    @PostMapping("/query")
    public ApiResponse<PageInfo<TaskReassignRow>> query(
            @RequestBody(required = false) SearchCommonVO<TaskReassignQueryRequest> request) {
        return ApiResponse.ok(taskReassignService.query(request));
    }

    @GetMapping("/assignees")
    public ApiResponse<List<TaskReassignAssigneeOption>> assignees(
            @RequestParam(value = "caseType", required = false) String caseType) {
        return ApiResponse.ok(taskReassignService.assignees(caseType));
    }

    @PostMapping("/reassign")
    public ApiResponse<TaskReassignBatchResult> reassign(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody TaskReassignBatchRequest request) {
        return ApiResponse.ok(taskReassignService.reassign(userId, request));
    }

    @PostMapping("/cancel")
    public ApiResponse<TaskReassignBatchResult> cancel(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody TaskReassignCancelRequest request) {
        return ApiResponse.ok(taskReassignService.cancel(userId, request));
    }
}
