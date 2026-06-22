package com.worldline.wcs.web.tabpage.ddpayment;

public record DdPaymentExportResult(
        String fileName,
        byte[] content) {
}
