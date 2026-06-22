package com.worldline.wcs.web.template.channeltemplateauth.dto;

import java.util.Map;

public record ChannelTemplateAuthOptionDto(
        String value,
        String label,
        Map<String, String> extra) {
}
