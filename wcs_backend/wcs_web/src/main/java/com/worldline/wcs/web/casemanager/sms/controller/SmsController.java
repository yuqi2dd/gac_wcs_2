package com.worldline.wcs.web.casemanager.sms.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.sms.dto.SmsOptionsResponse;
import com.worldline.wcs.web.casemanager.sms.dto.SmsRequest;
import com.worldline.wcs.web.casemanager.sms.service.SmsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「短信」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class SmsController {

    private final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }

    /** 短信弹窗候选项与预览（对齐旧 CCSMS.PreSendSMS / ChangeUser）。 */
    @GetMapping("/{taskId}/sms-options")
    public ApiResponse<SmsOptionsResponse> smsOptions(
            @PathVariable("taskId") String taskId,
            @RequestParam(value = "templateId", required = false) String templateId,
            @RequestParam(value = "receiverKey", required = false) String receiverKey) {
        return ApiResponse.ok(smsService.smsOptions(taskId, templateId, receiverKey));
    }

    /** 人工发送短信（对齐旧 CCSMS.SendSMS）。 */
    @PostMapping("/{taskId}/sms")
    public ApiResponse<Void> sendSms(
            @PathVariable("taskId") String taskId, @RequestBody SmsRequest request) {
        smsService.sendSms(taskId, request);
        return ApiResponse.ok();
    }
}
