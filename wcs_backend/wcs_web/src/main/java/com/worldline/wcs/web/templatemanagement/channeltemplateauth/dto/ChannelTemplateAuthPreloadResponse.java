package com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto;

import java.util.List;

public record ChannelTemplateAuthPreloadResponse(
        List<ChannelTemplateAuthOptionDto> taskCategoryOptions,
        List<ChannelTemplateAuthOptionDto> contentTypeOptions,
        List<ChannelTemplateAuthOptionDto> contentTemplateOptions,
        ChannelTemplateAuthDetailDto record) {
}
