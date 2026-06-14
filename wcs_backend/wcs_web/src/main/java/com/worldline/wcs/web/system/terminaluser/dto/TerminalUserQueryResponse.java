package com.worldline.wcs.web.system.terminaluser.dto;

import java.util.List;

public record TerminalUserQueryResponse(
        List<TerminalUserRow> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
