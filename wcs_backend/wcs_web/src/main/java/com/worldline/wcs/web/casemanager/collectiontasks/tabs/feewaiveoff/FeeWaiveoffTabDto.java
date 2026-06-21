package com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff;

import java.util.List;

public record FeeWaiveoffTabDto(
        String taskId,
        String caseId,
        String contractId,
        String contractNo,
        String borrowerName,
        boolean writeoffCase,
        boolean absCase,
        boolean editable,
        List<ApproverOption> approverOptions,
        List<String> pendingHandles,
        List<String> sameDaySyncedHandles,
        List<ChargeRow> chargeReceivable,
        List<OverdueRow> rentalOverdue,
        List<RentalInterestRow> repaymentPlan,
        List<WriteoffRow> writeoffAmounts,
        List<HistoryGroup> historyGroups) {

    public record ApproverOption(
            String userId,
            String userName,
            String positionId,
            String positionName) {
    }

    public record ChargeRow(
            String itemKey,
            String chargeCode,
            String chargeTypeName,
            Integer chargeSeq,
            String chargeAmt,
            String waivedAmt,
            String settleAmt,
            String adjustedAmt,
            String availableAmt,
            boolean disabled,
            String disabledReason) {
    }

    public record OverdueRow(
            String itemKey,
            Integer rentalId,
            Integer overdueSeq,
            String overdueAmt,
            String fromDate,
            String toDate,
            String waivedAmt,
            String availableAmt,
            boolean disabled,
            String disabledReason) {
    }

    public record RentalInterestRow(
            String itemKey,
            Integer rentalId,
            String interestAmt,
            String availableAmt,
            boolean disabled,
            String disabledReason) {
    }

    public record WriteoffRow(
            String itemKey,
            String waiveType,
            String label,
            String availableAmt,
            boolean disabled,
            String disabledReason) {
    }

    public record HistoryGroup(
            String procInstId,
            String proposer,
            String totalWaiveAmt,
            String approvedWaiveAmt,
            String createTime,
            String status,
            boolean canCancel,
            List<HistoryItem> items) {
    }

    public record HistoryItem(
            String waiveoffId,
            String waiveType,
            String waiveTypeLabel,
            String waiveAmt,
            String waivePercent,
            String proposer,
            String createDate,
            String waiveRental,
            String chargeCode,
            String approveStatus,
            String syncStatus,
            String syncMessage,
            boolean canResync,
            boolean canViewCancel,
            String gobackUser,
            String gobackTime) {
    }
}
