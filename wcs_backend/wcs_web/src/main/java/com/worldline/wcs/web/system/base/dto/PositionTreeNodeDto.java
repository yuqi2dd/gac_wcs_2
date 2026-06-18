package com.worldline.wcs.web.system.base.dto;

public record PositionTreeNodeDto(
        String id,
        String parentId,
        String name,
        String nameEn,
        String desc,
        String isOutsource) {
}
