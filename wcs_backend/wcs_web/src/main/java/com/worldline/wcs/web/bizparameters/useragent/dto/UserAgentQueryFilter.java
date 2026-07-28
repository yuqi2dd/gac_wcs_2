package com.worldline.wcs.web.bizparameters.useragent.dto;

/**
 * 催收员坐席映射列表查询条件。
 */
public record UserAgentQueryFilter(String userId, String agentId, String phoneNum) {
}
