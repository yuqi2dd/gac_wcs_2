package com.worldline.wcs.web.bizparameters.outboundphone.dto;

public record OutboundPhoneRow(
        String sapId,
        String phoneNo,
        String isValid,
        String updateUserId,
        String updateDt) {
}
