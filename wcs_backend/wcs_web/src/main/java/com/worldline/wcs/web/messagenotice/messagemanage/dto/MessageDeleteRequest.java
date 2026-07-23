package com.worldline.wcs.web.messagenotice.messagemanage.dto;

import java.util.List;

/**
 * 删除收件记录请求（支持批量 mrIds）。
 */
public record MessageDeleteRequest(List<Integer> mrIds, Integer messageId, Integer receiveId) {
}
