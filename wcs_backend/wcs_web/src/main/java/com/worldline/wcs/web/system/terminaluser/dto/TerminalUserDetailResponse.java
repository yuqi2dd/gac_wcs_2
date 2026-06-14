package com.worldline.wcs.web.system.terminaluser.dto;

import java.time.LocalDateTime;

public record TerminalUserDetailResponse(
        String id,
        String userId,
        String terminalId,
        String positionId,
        String isValid,
        String isMonitor,
        String isLeader,
        String createUser,
        LocalDateTime createDatetime,
        String updateUser,
        LocalDateTime updateDatetime) {
}
