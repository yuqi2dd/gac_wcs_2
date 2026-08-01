package com.worldline.wcs.web.casemanager.letter.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.letter.dto.LetterOptionsResponse;
import com.worldline.wcs.web.casemanager.letter.dto.LetterRequest;
import com.worldline.wcs.web.casemanager.letter.dto.LetterSendResponse;
import com.worldline.wcs.web.casemanager.letter.service.LetterService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务详情功能操作「信函」接口。
 * 路径仍挂在 collection-tasks 下，供任务详情抽屉调用。
 */
@RestController
@RequestMapping("/case-manager/collection-tasks")
public class LetterController {

    private final LetterService letterService;

    public LetterController(LetterService letterService) {
        this.letterService = letterService;
    }

    /** 信函弹窗候选项（对齐旧 CCLetter.PreSendLetter）。 */
    @GetMapping("/{taskId}/letter-options")
    public ApiResponse<LetterOptionsResponse> letterOptions(@PathVariable("taskId") String taskId) {
        return ApiResponse.ok(letterService.letterOptions(taskId));
    }

    /** 人工发送信函：生成 docx 落盘（对齐旧 CCLetter.SendLetter / exportLetterDoc）。 */
    @PostMapping("/{taskId}/letter")
    public ApiResponse<LetterSendResponse> sendLetter(
            @PathVariable("taskId") String taskId, @RequestBody LetterRequest request) {
        return ApiResponse.ok(letterService.sendLetter(taskId, request));
    }

    /** 下载已生成的信函文件（相对路径须位于 letter output-path 下）。 */
    @GetMapping("/{taskId}/letter/download")
    public ResponseEntity<Resource> downloadLetter(
            @PathVariable("taskId") String taskId, @RequestParam("file") String file) {
        return letterService.downloadLetter(taskId, file);
    }
}
