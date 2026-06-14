package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import java.util.List;

record CityRegionDto(
        String regionCode,
        String regionName,
        String regionDescription,
        String regionNameEn,
        String regionDescriptionEn,
        String isvalid) {
}

record CityRegionQueryResponse(
        List<CityRegionDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record CityRegionPreUpdateResponse(CityRegionDto record) {
}

record CityRegionSaveRequest(
        String regionCode,
        String regionName,
        String regionDescription,
        String regionNameEn,
        String regionDescriptionEn,
        String isvalid) {
}

record CityRegionRemoveRequest(List<String> regionCode) {
}
