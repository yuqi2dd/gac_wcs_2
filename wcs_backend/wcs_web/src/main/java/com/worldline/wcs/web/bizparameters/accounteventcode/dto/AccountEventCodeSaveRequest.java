package com.worldline.wcs.web.bizparameters.accounteventcode.dto;

public record AccountEventCodeSaveRequest(
        String eventKey,
        String mainEventType,
        String mainEventDec,
        String subEventType,
        String subEventDec,
        String amountCode,
        String amountDec) {
}
