package com.worldline.wcs.web.bizparameters.outboundphone.dto;

public record OutboundPhoneQueryFilter(
        String phoneNo,
        String isValid,
        String updateUserId,
        String updateDt) {
}
