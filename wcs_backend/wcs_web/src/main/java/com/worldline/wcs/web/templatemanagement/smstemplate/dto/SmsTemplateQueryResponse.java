package com.worldline.wcs.web.templatemanagement.smstemplate.dto;

import java.util.List;

public record SmsTemplateQueryResponse(
        List<SmsTemplateListItem> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
