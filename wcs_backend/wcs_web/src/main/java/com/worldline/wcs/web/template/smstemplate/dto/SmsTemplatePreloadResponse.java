package com.worldline.wcs.web.template.smstemplate.dto;

import java.util.List;

public record SmsTemplatePreloadResponse(
        String contentTypeId,
        String contentTypeName,
        String defaultDisableFlag,
        List<SmsTemplateOptionDto> disableFlagOptions,
        List<SmsTemplateOptionDto> placeholderOptions,
        SmsTemplateDetailDto record) {
}
