package com.worldline.wcs.web.system.fieldcity.dto;

import com.worldline.wcs.web.system.base.dto.PageInfo;
import java.util.List;

public record FieldCityQueryResponse(
        String mappingType,
        boolean allCityMode,
        FieldCityCityDto selectedCity,
        PageInfo<FieldCityItemDto> page,
        List<FieldCityItemDto> list) {
}
