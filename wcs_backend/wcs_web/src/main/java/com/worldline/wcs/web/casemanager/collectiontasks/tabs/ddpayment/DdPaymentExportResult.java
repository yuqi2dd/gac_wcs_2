package com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment;

public record DdPaymentExportResult(
        String fileName,
        byte[] content) {
}
