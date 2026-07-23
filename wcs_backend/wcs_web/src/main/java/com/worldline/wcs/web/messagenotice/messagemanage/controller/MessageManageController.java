package com.worldline.wcs.web.messagenotice.messagemanage.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageDetailDto;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessagePreAddResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageQueryResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageReplyDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageReplyRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSendDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSendRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.UnreadCountResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.service.MessageManageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息管理与顶栏未读数 API；当前用户从请求上下文获取。
 */
@RestController
@RequestMapping("/message-notice")
public class MessageManageController {

    private final MessageManageService messageManageService;

    public MessageManageController(MessageManageService messageManageService) {
        this.messageManageService = messageManageService;
    }

    /** 顶栏未读消息数量（60s 轮询）。 */
    @GetMapping("/unread-count")
    public ApiResponse<UnreadCountResponse> unreadCount() {
        return ApiResponse.ok(messageManageService.unreadCount());
    }

    @GetMapping("/message-manage/receive/query")
    public ApiResponse<MessageQueryResponse> queryReceive(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ApiResponse.ok(messageManageService.queryReceive(page, size));
    }

    @GetMapping("/message-manage/send/query")
    public ApiResponse<MessageQueryResponse> querySend(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ApiResponse.ok(messageManageService.querySend(page, size));
    }

    @GetMapping("/message-manage/send/pre-add")
    public ApiResponse<MessagePreAddResponse> preAdd() {
        return ApiResponse.ok(messageManageService.preAdd());
    }

    @PostMapping("/message-manage/send")
    public ApiResponse<Void> send(@RequestBody MessageSendRequest request) {
        messageManageService.send(request);
        return ApiResponse.ok();
    }

    @GetMapping("/message-manage/detail")
    public ApiResponse<MessageDetailDto> detail(
            @RequestParam("messageId") Integer messageId,
            @RequestParam(value = "receiId", required = false) Integer receiId) {
        return ApiResponse.ok(messageManageService.detail(messageId, receiId));
    }

    @PostMapping("/message-manage/reply")
    public ApiResponse<MessageDetailDto> reply(@RequestBody MessageReplyRequest request) {
        return ApiResponse.ok(messageManageService.reply(request));
    }

    /** 删除回复，对齐旧 RemoveReply（回复人或发件人可删）。 */
    @PostMapping("/message-manage/reply/delete")
    public ApiResponse<MessageDetailDto> deleteReply(@RequestBody MessageReplyDeleteRequest request) {
        return ApiResponse.ok(messageManageService.deleteReply(request));
    }

    @PostMapping("/message-manage/receive/delete")
    public ApiResponse<Void> deleteReceive(@RequestBody MessageDeleteRequest request) {
        messageManageService.deleteReceive(request);
        return ApiResponse.ok();
    }

    @PostMapping("/message-manage/send/delete")
    public ApiResponse<Void> deleteSend(@RequestBody MessageSendDeleteRequest request) {
        messageManageService.deleteSend(request);
        return ApiResponse.ok();
    }
}
