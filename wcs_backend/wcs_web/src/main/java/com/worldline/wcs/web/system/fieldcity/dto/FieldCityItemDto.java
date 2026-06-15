package com.worldline.wcs.web.system.fieldcity.dto;

public record FieldCityItemDto(
        String cityCode,
        String cityName,
        String positionId,
        String positionName,
        int power) {
}
