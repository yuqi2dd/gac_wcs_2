package com.worldline.wcs.web.system.base.dto;

import java.time.LocalDateTime;

public record LogonHisDto(
        Integer logonEntityId,
        String userId,
        String clientIp,
        LocalDateTime loginTime,
        LocalDateTime logoutTime,
        String logoutType,
        String loginResult) {
}
