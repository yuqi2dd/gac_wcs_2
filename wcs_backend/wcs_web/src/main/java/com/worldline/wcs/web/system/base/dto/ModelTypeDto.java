package com.worldline.wcs.web.system.base.dto;

public record ModelTypeDto(
        String modelTypeId,
        String modeltypeName,
        String modeltypeNameEn,
        String modeltypeNameI18N,
        String isvalid,
        String icon,
        Integer sort) {
}
