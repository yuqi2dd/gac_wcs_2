package com.worldline.wcs.web.system.base.dto;

public record HomePositionDto(
        String positionId,
        String org,
        String parentPosition,
        String positionName,
        String positionNameEn,
        String positionDesc,
        String positionDescEn,
        String phase,
        String region,
        String isOutsource,
        String assignPattern,
        String lmDelegOrgName,
        String lmDelegOrgPhone,
        String lmDelegOrgContact,
        String positionNameI18N,
        String positionDescI18N) {
}
