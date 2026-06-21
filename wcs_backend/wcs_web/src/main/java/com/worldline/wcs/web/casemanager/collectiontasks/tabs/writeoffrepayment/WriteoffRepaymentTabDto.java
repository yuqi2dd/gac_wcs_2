package com.worldline.wcs.web.casemanager.collectiontasks.tabs.writeoffrepayment;

import java.util.List;

public record WriteoffRepaymentTabDto(
        BasicInfo basicInfo,
        List<RepaymentRecord> repaymentRecords,
        RepaymentTotals repaymentTotals,
        List<InterestHistoryRow> interestHistory) {

    public record BasicInfo(
            String contractNo,
            String applyPrincipal,
            String applyInterest,
            String applyCharge,
            String applyPenalty,
            String totalWriteoffAmt,
            String currentSettlementAmt,
            String cmsWriteoffDate,
            String cmsPackagePrincipal,
            String cmsPackageInterest,
            String cmsPackageCharge,
            String packagePrincipal,
            String packageInterest,
            String packageCharge,
            String wcsInterest,
            String wcsCharge,
            String ncaWriteoffFlag,
            String applyDate,
            String approvedDate,
            String interestRate,
            String writeoffStatus,
            String wcsApproveMemo,
            String cmsWriteoffMemo,
            String litigationFee,
            String afterWriteoffRepossessionFees,
            String maxAmount) {
    }

    public record RepaymentRecord(
            String entryId,
            String repaymentAmt,
            String deductPackagePrincipal,
            String deductPackageInterest,
            String deductWcsInterest,
            String repaymentPerson,
            String entryTime,
            String entryPerson,
            String postedFlag,
            String gobackUser,
            String gobackTime,
            String gobackStatus,
            boolean highlighted) {
    }

    public record RepaymentTotals(
            String totalRepaymentAmt,
            String totalDeductPackagePrincipal,
            String totalDeductPackageInterest,
            String totalDeductWcsInterest) {
    }

    public record InterestHistoryRow(
            String packagePrincipal,
            String packageInterest,
            String packageCharge,
            String wcsInterest,
            String wcsDate) {
    }
}
