package com.worldline.wcs.web.bizparameters.casetype.dto;

import java.util.List;

public record CaseTypeQueryResponse(
        List<CaseTypeDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
