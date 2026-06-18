package com.worldline.wcs.web.system.base.dto;

public record PositionDetailDto(
        String positionId,
        String positionName,
        String positionNameEn,
        String positionDesc,
        String parentPositionId,
        String isOutsource) {
}
