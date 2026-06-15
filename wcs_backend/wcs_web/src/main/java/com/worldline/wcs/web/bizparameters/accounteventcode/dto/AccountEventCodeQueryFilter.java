package com.worldline.wcs.web.bizparameters.accounteventcode.dto;

public record AccountEventCodeQueryFilter(
        String eventKey,
        String mainEventType,
        String mainEventDec,
        String subEventType,
        String subEventDec,
        String amountCode,
        String amountDec,
        String updateUserId,
        String updateDt) {
}
