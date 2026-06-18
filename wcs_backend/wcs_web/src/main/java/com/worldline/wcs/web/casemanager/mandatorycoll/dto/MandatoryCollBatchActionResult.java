package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

import java.util.List;

public record MandatoryCollBatchActionResult(
        int successCount,
        int skippedCount,
        List<String> skippedContractNos) {
}
