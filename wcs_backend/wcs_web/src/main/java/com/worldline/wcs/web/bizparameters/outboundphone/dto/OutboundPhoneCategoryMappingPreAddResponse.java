package com.worldline.wcs.web.bizparameters.outboundphone.dto;

import java.util.List;

public record OutboundPhoneCategoryMappingPreAddResponse(
        List<OutboundPhoneOption> phoneOptions,
        List<OutboundPhoneCategoryOption> taskCategoryOptions) {
}
