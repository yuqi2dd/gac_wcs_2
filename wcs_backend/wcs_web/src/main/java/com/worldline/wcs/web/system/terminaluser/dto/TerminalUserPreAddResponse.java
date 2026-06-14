package com.worldline.wcs.web.system.terminaluser.dto;

import java.util.List;

public record TerminalUserPreAddResponse(
        List<TerminalUserOption> validOptions,
        List<TerminalUserOption> monitorOptions,
        List<TerminalUserOption> leaderOptions) {
}
