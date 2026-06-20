package com.worldline.wcs.web.templatemanagement.scriptmanagement.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.templatemanagement.scriptmanagement.service.ScriptManagementService;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/template-management/script-management")
public class ScriptManagementController {

    private final ScriptManagementService scriptManagementService;

    public ScriptManagementController(ScriptManagementService scriptManagementService) {
        this.scriptManagementService = scriptManagementService;
    }

    @GetMapping("/query")
    public ApiResponse<SmsTemplateQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "contentTemplateId", required = false) String contentTemplateId,
            @RequestParam(value = "contentTemplateName", required = false) String contentTemplateName) {
        return ApiResponse.ok(scriptManagementService.query(
                page,
                size,
                new SmsTemplateQueryFilter(contentTemplateId, contentTemplateName)));
    }

    @GetMapping("/preadd")
    public ApiResponse<SmsTemplatePreloadResponse> preAdd() {
        return ApiResponse.ok(scriptManagementService.preAdd());
    }

    @GetMapping("/preupdate")
    public ApiResponse<SmsTemplatePreloadResponse> preUpdate(@RequestParam("id") String id) {
        return ApiResponse.ok(scriptManagementService.preUpdate(id));
    }

    @GetMapping("/viewdetail")
    public ApiResponse<SmsTemplateDetailDto> viewDetail(@RequestParam("id") String id) {
        return ApiResponse.ok(scriptManagementService.detail(id));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody SmsTemplateSaveRequest request) {
        scriptManagementService.create(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody SmsTemplateSaveRequest request) {
        scriptManagementService.update(request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/remove/{id}")
    public ApiResponse<Void> remove(@PathVariable("id") String id) {
        scriptManagementService.delete(id);
        return ApiResponse.ok();
    }
}
