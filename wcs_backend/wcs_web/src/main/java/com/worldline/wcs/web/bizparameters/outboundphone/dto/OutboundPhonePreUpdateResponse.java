package com.worldline.wcs.web.bizparameters.outboundphone.dto;

import java.util.List;

public record OutboundPhonePreUpdateResponse(
        List<OutboundPhoneOption> validOptions,
        OutboundPhoneDetail outboundPhone) {
}
