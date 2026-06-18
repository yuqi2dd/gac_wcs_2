package com.worldline.wcs.base.jpa.outboundphone.dto;

public record OutboundPhoneCategoryMappingRow(
        String id,
        String taskCategoryId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        String phoneNo) {
}
