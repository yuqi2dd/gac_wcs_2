package com.worldline.wcs.web.bizparameters.useragent.dto;

/**
 * 新增/更新请求体。更新时 seq 必填，userId 不可改。
 */
public record UserAgentSaveRequest(Integer seq, String userId, String agentId, String phoneNum) {
}
