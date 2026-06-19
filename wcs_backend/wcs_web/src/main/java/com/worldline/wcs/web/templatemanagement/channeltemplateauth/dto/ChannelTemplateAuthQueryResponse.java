package com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto;

import java.util.List;

public record ChannelTemplateAuthQueryResponse(
        List<ChannelTemplateAuthListItem> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
