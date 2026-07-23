package com.worldline.wcs.web.messagenotice.noticemanage.dto;

import java.util.List;

/**
 * 发布公告前：角色列表与默认失效日。
 */
public record NoticePreAddResponse(List<NoticeRoleOption> roles, String invalidDate) {
}
