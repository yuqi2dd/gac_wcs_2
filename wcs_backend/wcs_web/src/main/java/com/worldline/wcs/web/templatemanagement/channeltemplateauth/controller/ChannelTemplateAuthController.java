package com.worldline.wcs.web.templatemanagement.channeltemplateauth.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthDetailDto;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthPreloadResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthQueryResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthSaveRequest;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.service.ChannelTemplateAuthService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/template-management/channel-template-auth")
public class ChannelTemplateAuthController {

    private final ChannelTemplateAuthService channelTemplateAuthService;

    public ChannelTemplateAuthController(ChannelTemplateAuthService channelTemplateAuthService) {
        this.channelTemplateAuthService = channelTemplateAuthService;
    }

    @GetMapping("/query")
    public ApiResponse<ChannelTemplateAuthQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(channelTemplateAuthService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<ChannelTemplateAuthPreloadResponse> preAdd() {
        return ApiResponse.ok(channelTemplateAuthService.preAdd());
    }

    @GetMapping("/preupdate")
    public ApiResponse<ChannelTemplateAuthPreloadResponse> preUpdate(@RequestParam("id") String id) {
        return ApiResponse.ok(channelTemplateAuthService.preUpdate(id));
    }

    @GetMapping("/viewdetail")
    public ApiResponse<ChannelTemplateAuthDetailDto> viewDetail(@RequestParam("id") String id) {
        return ApiResponse.ok(channelTemplateAuthService.detail(id));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody ChannelTemplateAuthSaveRequest request) {
        channelTemplateAuthService.create(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody ChannelTemplateAuthSaveRequest request) {
        channelTemplateAuthService.update(request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/remove/{id}")
    public ApiResponse<Void> remove(@PathVariable("id") String id) {
        channelTemplateAuthService.delete(id);
        return ApiResponse.ok();
    }
}
