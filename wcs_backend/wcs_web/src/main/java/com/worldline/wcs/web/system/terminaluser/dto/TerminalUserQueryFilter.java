package com.worldline.wcs.web.system.terminaluser.dto;

public record TerminalUserQueryFilter(
        String userId,
        String terminalId,
        String positionId,
        String isValid) {
}
