package com.worldline.wcs.web.template.channeltemplateauth.dto;

import java.util.List;

public record ChannelTemplateAuthPreloadResponse(
        List<ChannelTemplateAuthOptionDto> taskCategoryOptions,
        List<ChannelTemplateAuthOptionDto> contentTypeOptions,
        List<ChannelTemplateAuthOptionDto> contentTemplateOptions,
        ChannelTemplateAuthDetailDto record) {
}
