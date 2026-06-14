package com.worldline.wcs.web.system.maintainhistory.dto;

public record MaintainHistoryDto(
        String logId,
        String modleType,
        String operateType,
        String operator,
        String operateTime,
        String content) {
}
