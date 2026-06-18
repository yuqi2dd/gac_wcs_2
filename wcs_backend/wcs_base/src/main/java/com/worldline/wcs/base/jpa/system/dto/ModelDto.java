package com.worldline.wcs.base.jpa.system.dto;

public record ModelDto(
        String modelId,
        String modelTypeId,
        String modelTypeName,
        String modelTypeNameEn,
        String modelTypeNameI18N,
        String modelName,
        String modelNameEng,
        String modelUrl,
        String modelKey,
        String icon) {
}
