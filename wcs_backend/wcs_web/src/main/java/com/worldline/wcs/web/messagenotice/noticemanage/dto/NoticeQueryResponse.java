package com.worldline.wcs.web.messagenotice.noticemanage.dto;

import java.util.List;

/**
 * 公告列表响应（旧页无分页，返回全量可见列表）。
 */
public record NoticeQueryResponse(List<NoticeListItem> items) {
}
