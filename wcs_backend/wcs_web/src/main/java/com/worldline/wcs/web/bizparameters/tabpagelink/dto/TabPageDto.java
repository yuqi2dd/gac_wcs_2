package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

public record TabPageDto(
        String tabPageCode,
        String tabPageName,
        String tabPageNameEn,
        String tabPageScript,
        String tabPageUrl,
        Integer tabPageOrder) {
}
