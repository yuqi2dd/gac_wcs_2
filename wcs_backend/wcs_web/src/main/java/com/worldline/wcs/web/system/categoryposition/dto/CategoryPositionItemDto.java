package com.worldline.wcs.web.system.categoryposition.dto;

public record CategoryPositionItemDto(
        String taskCategoryId,
        String taskCategoryName,
        String positionId,
        String positionName,
        int power) {
}
