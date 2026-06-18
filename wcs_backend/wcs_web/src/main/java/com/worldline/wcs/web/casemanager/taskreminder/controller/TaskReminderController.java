package com.worldline.wcs.web.casemanager.taskreminder.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDeleteRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDetailDto;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderOpenRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderQueryResponse;
import com.worldline.wcs.web.casemanager.taskreminder.service.TaskReminderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/task-reminder")
public class TaskReminderController {

    private final TaskReminderService taskReminderService;

    public TaskReminderController(TaskReminderService taskReminderService) {
        this.taskReminderService = taskReminderService;
    }

    @GetMapping("/query")
    public ApiResponse<TaskReminderQueryResponse> query(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ApiResponse.ok(taskReminderService.query(userId, positionId, page, size));
    }

    @PostMapping("/open")
    public ApiResponse<TaskReminderDetailDto> open(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody TaskReminderOpenRequest request) {
        return ApiResponse.ok(taskReminderService.open(userId, positionId, request));
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody TaskReminderDeleteRequest request) {
        taskReminderService.delete(userId, positionId, request);
        return ApiResponse.ok();
    }
}
