package com.worldline.wcs.web.bizparameters.useragent.dto;

/**
 * 催收员坐席映射列表/详情返回对象。
 */
public record UserAgentDto(
        Integer seq,
        String userId,
        String agentId,
        String phoneNum,
        String modifyUser,
        String modifyDatetime) {
}
