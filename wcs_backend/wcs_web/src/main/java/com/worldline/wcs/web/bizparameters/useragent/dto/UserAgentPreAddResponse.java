package com.worldline.wcs.web.bizparameters.useragent.dto;

import java.util.List;

/**
 * 新增前置数据：尚未映射坐席的用户列表。
 */
public record UserAgentPreAddResponse(List<UserAgentOption> users) {
}
