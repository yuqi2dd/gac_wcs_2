package com.worldline.wcs.web.bizparameters.outboundphone.dto;

public record OutboundPhoneSaveRequest(
        String sapId,
        String phoneNo,
        String isValid) {
}
