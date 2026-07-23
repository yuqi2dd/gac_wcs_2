package com.worldline.wcs.web.messagenotice.noticemanage.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeDeleteRequest;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeDetailDto;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticePreAddResponse;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeQueryResponse;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeSaveRequest;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeUpdateRequest;
import com.worldline.wcs.web.messagenotice.noticemanage.service.NoticeManageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公告管理 API；当前用户从请求上下文获取。
 */
@RestController
@RequestMapping("/message-notice/notice-manage")
public class NoticeManageController {

    private final NoticeManageService noticeManageService;

    public NoticeManageController(NoticeManageService noticeManageService) {
        this.noticeManageService = noticeManageService;
    }

    @GetMapping("/query")
    public ApiResponse<NoticeQueryResponse> query() {
        return ApiResponse.ok(noticeManageService.query());
    }

    @GetMapping("/pre-add")
    public ApiResponse<NoticePreAddResponse> preAdd() {
        return ApiResponse.ok(noticeManageService.preAdd());
    }

    @PostMapping("/save")
    public ApiResponse<Void> save(@RequestBody NoticeSaveRequest request) {
        noticeManageService.save(request);
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<NoticeDetailDto> detail(@RequestParam("noticeId") Integer noticeId) {
        return ApiResponse.ok(noticeManageService.detail(noticeId));
    }

    @GetMapping("/pre-update")
    public ApiResponse<NoticeDetailDto> preUpdate(@RequestParam("noticeId") Integer noticeId) {
        return ApiResponse.ok(noticeManageService.preUpdate(noticeId));
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody NoticeUpdateRequest request) {
        noticeManageService.update(request);
        return ApiResponse.ok();
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody NoticeDeleteRequest request) {
        noticeManageService.delete(request);
        return ApiResponse.ok();
    }
}
