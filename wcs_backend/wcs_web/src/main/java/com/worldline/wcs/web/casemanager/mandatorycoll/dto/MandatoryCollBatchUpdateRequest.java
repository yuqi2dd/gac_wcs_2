package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

import java.util.List;

public record MandatoryCollBatchUpdateRequest(List<String> contractNos, String stageTag) {
}
