package com.worldline.wcs.web.bizparameters.accounteventcode.dto;

import java.util.List;

public record AccountEventCodeQueryResponse(
        List<AccountEventCodeDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
