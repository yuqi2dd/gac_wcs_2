package com.worldline.wcs.web.system.sensitiveoperation.dto;

public record SensitiveOperationDto(
        String id,
        String modelType,
        String operateType,
        String operator,
        String operateTime,
        String content) {
}
