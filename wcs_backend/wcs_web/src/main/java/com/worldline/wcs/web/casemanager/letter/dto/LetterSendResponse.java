package com.worldline.wcs.web.casemanager.letter.dto;

/**
 * 信函发送结果：落盘相对路径供下载。
 * relativePath 相对于 wcs.letter.output-path。
 */
public record LetterSendResponse(String fileName, String relativePath) {}
