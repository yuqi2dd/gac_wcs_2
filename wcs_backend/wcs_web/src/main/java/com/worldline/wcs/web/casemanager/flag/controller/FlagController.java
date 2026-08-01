package com.worldline.wcs.web.casemanager.flag.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.flag.dto.FlagOptionsResponse;
import com.worldline.wcs.web.casemanager.flag.dto.FlagRequest;
import com.worldline.wcs.web.casemanager.flag.dto.FlagSubmitResponse;
import com.worldline.wcs.web.casemanager.flag.service.FlagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「标识维护」接口。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class FlagController {

    private final FlagService flagService;

    public FlagController(FlagService flagService) {
        this.flagService = flagService;
    }

    /** 装载标识维护弹窗候选项与当前值（对齐旧 FlagMaintain.PreSetFlag）。 */
    @GetMapping("/{taskId}/flag-options")
    public ApiResponse<FlagOptionsResponse> flagOptions(@PathVariable("taskId") String taskId) {
        return ApiResponse.ok(flagService.flagOptions(taskId));
    }

    /** 保存标识维护（对齐旧 FlagMaintain.SetFlag）。 */
    @PostMapping("/{taskId}/flag")
    public ApiResponse<FlagSubmitResponse> saveFlag(
            @PathVariable("taskId") String taskId, @RequestBody FlagRequest request) {
        return ApiResponse.ok(flagService.saveFlag(taskId, request));
    }
}
