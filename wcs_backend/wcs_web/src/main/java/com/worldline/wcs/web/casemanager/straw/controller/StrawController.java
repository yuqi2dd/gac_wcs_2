package com.worldline.wcs.web.casemanager.straw.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.straw.dto.StrawOptionsResponse;
import com.worldline.wcs.web.casemanager.straw.dto.StrawRequest;
import com.worldline.wcs.web.casemanager.straw.dto.StrawSubmitResponse;
import com.worldline.wcs.web.casemanager.straw.service.StrawService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「代购信息」接口。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class StrawController {

    private final StrawService strawService;

    public StrawController(StrawService strawService) {
        this.strawService = strawService;
    }

    /** 装载代购信息弹窗（对齐旧 StrawBuyerInfo.PreUpdate）。 */
    @GetMapping("/{taskId}/straw-options")
    public ApiResponse<StrawOptionsResponse> strawOptions(@PathVariable("taskId") String taskId) {
        return ApiResponse.ok(strawService.strawOptions(taskId));
    }

    /** 保存代购信息（对齐旧 StrawBuyerInfo.Update）。 */
    @PostMapping("/{taskId}/straw")
    public ApiResponse<StrawSubmitResponse> saveStraw(
            @PathVariable("taskId") String taskId, @RequestBody StrawRequest request) {
        return ApiResponse.ok(strawService.saveStraw(taskId, request));
    }
}
