package com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff;

import java.util.List;

public final class FeeWaiveoffTabRequests {

    private FeeWaiveoffTabRequests() {
    }

    public record ApplyRequest(
            String taskId,
            String caseId,
            String contractId,
            String approverUserId,
            String approverPositionId,
            String reason,
            Boolean confirmAbs,
            List<ApplyItem> items) {
    }

    public record ApplyItem(
            String itemType,
            String chargeCode,
            Integer chargeSeq,
            Integer rentalId,
            Integer overdueSeq,
            String fromDate,
            String toDate,
            String waiveType,
            String baseAmount,
            String waiveAmount) {
    }

    public record CancelRequest(
            String procInstId,
            String caseId,
            String reason) {
    }
}
