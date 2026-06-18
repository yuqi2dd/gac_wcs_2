package com.worldline.wcs.web.system.base.dto;

import java.util.List;
import java.util.Map;

public record HomeDataDto(
        HomePositionDto position,
        List<HomePositionDto> positions,
        Map<String, MenuItemDto> menuMap,
        String businessDate) {
}
