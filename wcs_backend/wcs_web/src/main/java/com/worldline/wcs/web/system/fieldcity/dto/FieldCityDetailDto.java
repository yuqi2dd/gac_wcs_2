package com.worldline.wcs.web.system.fieldcity.dto;

public record FieldCityDetailDto(
        String mappingType,
        String cityCode,
        String cityName,
        String positionId,
        String positionName,
        int power) {
}
