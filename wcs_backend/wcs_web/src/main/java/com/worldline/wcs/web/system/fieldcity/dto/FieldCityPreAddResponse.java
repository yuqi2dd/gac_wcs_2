package com.worldline.wcs.web.system.fieldcity.dto;

import java.util.List;

public record FieldCityPreAddResponse(
        String mappingType,
        FieldCityCityDto city,
        List<FieldCityPositionOptionDto> candidates) {
}
