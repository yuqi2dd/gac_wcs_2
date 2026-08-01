package com.worldline.wcs.web.casemanager.flag.dto;

/**
 * FLAG 保存结果。
 * refreshScope 对齐旧页面 type：saved->detail，taskview->taskList，caseview->caseList。
 */
public record FlagSubmitResponse(String refreshScope) {}
