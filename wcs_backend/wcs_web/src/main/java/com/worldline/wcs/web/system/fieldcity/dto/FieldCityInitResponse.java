package com.worldline.wcs.web.system.fieldcity.dto;

import java.util.List;

public record FieldCityInitResponse(
        String mappingType,
        String title,
        String titleEn,
        List<FieldCityStateDto> stateList,
        List<FieldCityCityDto> cityList) {
}
