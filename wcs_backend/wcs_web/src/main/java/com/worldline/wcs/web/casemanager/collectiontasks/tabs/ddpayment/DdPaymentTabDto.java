package com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment;

import java.util.List;

public record DdPaymentTabDto(
        String deductionResult,
        boolean exportable,
        List<DdPaymentRow> rows) {

    public record DdPaymentRow(
            String valueDate,
            String paymentAmount,
            String payerName,
            String bankCode,
            String payerAccountNo,
            String deductionResult,
            String bankMemo,
            String receiptStatus) {
    }
}
