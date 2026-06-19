package com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan;

import java.util.List;

public record RepaymentPlanTabDto(
        List<RepaymentPlanRow> rows) {

    public record RepaymentPlanRow(
            String rentalId,
            String paymentDate,
            String principalSettledAmt,
            String interestSettledAmt,
            String monthlyInterestAmt,
            String compoundInterestAmt,
            String rentalAmt,
            String settleAmt,
            String principalOutstandingAmt,
            String actualPaymentDate,
            String overdueDays) {
    }
}
