package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

import java.util.List;

public record MandatoryCollSubmitRequest(List<String> contractNos, String stageTag) {
}
