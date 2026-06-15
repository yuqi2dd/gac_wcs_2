package com.worldline.wcs.web.bizparameters.outboundphone.dto;

import java.util.List;

public record OutboundPhoneQueryResponse(
        List<OutboundPhoneRow> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
