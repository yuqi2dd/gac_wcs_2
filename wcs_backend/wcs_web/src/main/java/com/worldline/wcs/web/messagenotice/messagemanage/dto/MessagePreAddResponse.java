package com.worldline.wcs.web.messagenotice.messagemanage.dto;

import java.util.List;

/**
 * 发消息前可选岗位与用户候选。
 */
public record MessagePreAddResponse(
        List<MessageSelectOption> positions,
        List<MessageSelectOption> users) {
}
