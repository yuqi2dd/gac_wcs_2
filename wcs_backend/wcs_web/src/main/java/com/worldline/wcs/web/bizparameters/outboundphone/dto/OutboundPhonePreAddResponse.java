package com.worldline.wcs.web.bizparameters.outboundphone.dto;

import java.util.List;

public record OutboundPhonePreAddResponse(
        List<OutboundPhoneOption> validOptions) {
}
