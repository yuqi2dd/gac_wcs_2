package com.worldline.wcs.web.casemanager.attachment.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.attachment.dto.AttachOptionsResponse;
import com.worldline.wcs.web.casemanager.attachment.dto.AttachmentRowDto;
import com.worldline.wcs.web.casemanager.attachment.service.AttachmentService;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 任务详情功能操作「附件 / 附件查看」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    /**
     * 附件弹窗候选项与列表（对齐旧 Attachment.PreUpload / Attachment）。
     */
    @GetMapping("/{taskId}/attach-options")
    public ApiResponse<AttachOptionsResponse> attachOptions(
            @PathVariable("taskId") String taskId) {
        return ApiResponse.ok(attachmentService.attachOptions(taskId));
    }

    /**
     * 上传任务案件附件（对齐旧 Attachment.Upload）。
     */
    @PostMapping(value = "/{taskId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<AttachmentRowDto> uploadAttachment(
            @PathVariable("taskId") String taskId,
            @RequestParam("atmtType") String atmtType,
            @RequestParam(value = "realName", required = false) String realName,
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(attachmentService.upload(taskId, atmtType, realName, file));
    }

    /**
     * 下载任务案件附件（对齐旧 Attachment.Download；兼容新旧 FILE_LOCATION）。
     */
    @GetMapping("/{taskId}/attachments/{atmtId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable("taskId") String taskId, @PathVariable("atmtId") String atmtId) {
        return attachmentService.download(taskId, atmtId);
    }

    /**
     * 删除任务案件附件（对齐旧 Attachment.Delete）。
     */
    @DeleteMapping("/{taskId}/attachments/{atmtId}")
    public ApiResponse<Void> deleteAttachment(
            @PathVariable("taskId") String taskId, @PathVariable("atmtId") String atmtId) {
        attachmentService.delete(taskId, atmtId);
        return ApiResponse.ok();
    }
}
