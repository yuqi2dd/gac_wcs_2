package com.worldline.wcs.web.bizparameters.outboundphone.dto;

public record OutboundPhoneDetail(
        String sapId,
        String phoneNo,
        String isValid,
        String updateUserId,
        String updateDt) {
}
