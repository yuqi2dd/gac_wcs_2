package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cmshistory;

import java.util.List;

public record CmsHistoryTabDto(
        String caseId,
        String contractId,
        String contractNo,
        CmsHistorySection<CollectionFollowInfoRow> collectionFollowInfo,
        CmsHistorySection<TransDetailInfoRow> transDetailInfo,
        CmsHistorySection<RepossInfoRow> repossInfo,
        CmsHistorySection<RepossAgentInfoRow> repossAgentInfo,
        CmsHistorySection<FieldHisInfoRow> fieldHisInfo,
        CmsHistorySection<LitHearHistoryRow> litHearHistory,
        CmsHistorySection<LitHearDetailHistoryRow> litHearDetailHistory,
        CmsHistorySection<AgentReceivableRow> agentReceivable,
        CmsHistorySection<AgentRespossRow> agentResposs,
        CmsHistorySection<DisposalVehicleTypeRow> disposalVehicleType,
        CmsHistorySection<DisposalVehicleDetailRow> disposalVehicleDetail,
        CmsHistorySection<LitHisRecordDetailRow> litHisRecordDetail,
        CmsHistorySection<CmsMemoRow> cmsMemoHistory) {

    public record CmsHistorySection<T>(
            boolean visible,
            String missingDependency,
            List<T> rows) {
    }

    public record CollectionFollowInfoRow(
            String executionDate,
            String collectionResult,
            String commitDate,
            String reviewDate,
            String handler,
            String commitAmount,
            String fieldVisitStatus,
            String fieldVisitDate,
            String specialCaseFlag,
            String strawBuyerFlag,
            String strawBuyerName,
            String strawBuyerIdNumber,
            String collectionComment,
            String specialMemo) {
    }

    public record TransDetailInfoRow(
            String creditAmount,
            String rentalId,
            String executionDate,
            String transactionDescription) {
    }

    public record RepossInfoRow(
            String assetId,
            String repossessionPartnerId,
            String repossessionDate,
            String repossessionPlace,
            String estimateValueAmount,
            String estimateRefundAmount,
            String storageFeeAmount) {
    }

    public record RepossAgentInfoRow(
            String customerName,
            String customerRole,
            String assignDate,
            String agentFee) {
    }

    public record FieldHisInfoRow(
            String customerName,
            String customerRole,
            String appointmentDate,
            String priority,
            String memo) {
    }

    public record LitHearHistoryRow(
            String litigationId,
            String hearingDate,
            String nextHearingDate,
            String hearingDescription) {
    }

    public record LitHearDetailHistoryRow(
            String litigationId,
            String bpCourtId,
            String caseNumber,
            String caseFileDate,
            String petitionAmount,
            String caseStatus,
            String claimSentDate) {
    }

    public record AgentReceivableRow(
            String outsourcingDate,
            String contractNumber,
            String customerName,
            String outsourcingType,
            String outsourcingAmount,
            String ocaName,
            String occupation,
            String overdueDays,
            String whichHand,
            String vehicleIdentificationNumber,
            String carColorOrContractNumber,
            String terDate,
            String isSend,
            String sevenDayReportDate,
            String sevenDayReportComment,
            String thirtyDayReportDate,
            String thirtyDayReportComment,
            String fourtyfiveDayReportDate,
            String fourtyfiveDayReportComment,
            String fourtyfiveDayAfterComment,
            String dueDate,
            String amountCollected,
            String paymentCollectedDate,
            String howTimeCollectMoney,
            String commissionRate,
            String commissionPaid,
            String finalOutcome,
            String followStatus,
            String followName) {
    }

    public record AgentRespossRow(
            String outsourcingDate,
            String contractNumber,
            String customerName,
            String outsourcingType,
            String outsourcingAmount,
            String ocaName,
            String occupation,
            String overdueDays,
            String whichHand,
            String vehicleIdentificationNumber,
            String carColorOrContractNumber,
            String terDate,
            String repossessionDate,
            String sevenDayReportDate,
            String sevenDayReportComment,
            String thirtyDayReportDate,
            String thirtyDayReportComment,
            String fourtyfiveDayReportDate,
            String fourtyfiveDayReportComment,
            String fourtyfiveDayAfterComment,
            String amountCollected,
            String paymentCollectedDate,
            String howTimeCollectMoney,
            String commissionRate,
            String commissionPaid,
            String followStatus,
            String followName,
            String payDate,
            String repossessionTime,
            String storageAddress,
            String handOverContact,
            String contactName,
            String keyValue,
            String remark) {
    }

    public record DisposalVehicleTypeRow(
            String orderSeq,
            String customerName,
            String contractId,
            String vehicleNo,
            String carType,
            String assetRegistDate,
            String repossessedDate,
            String currentStatus,
            String executeInfo,
            String salesProgress,
            String expectedCompleted,
            String followInfo) {
    }

    public record DisposalVehicleDetailRow(
            String orderSeq,
            String customerName,
            String contractId,
            String vehicleNo,
            String carType,
            String assetRegistDate,
            String repossessedDate,
            String carPrice,
            String amountFinanced,
            String returnClientDate,
            String estimatePrice,
            String thirdpartyEstimatedPrice,
            String estimatingProblem,
            String quotation1,
            String quotation2,
            String quotation3,
            String receivedAmount,
            String etDate,
            String principalAmount,
            String principalOutstanding,
            String overdueRentals,
            String interestReceivables,
            String etPct,
            String outstandingOverdueInterest,
            String totalAmount,
            String sundryCharges,
            String storageAddress,
            String repossessionAgency,
            String handoverPerson,
            String keyKeeper,
            String overdueReason,
            String nextStep,
            String status,
            String notes,
            String remark) {
    }

    public record LitHisRecordDetailRow(
            String orderSeq,
            String outsourcingDate,
            String contractId,
            String applicationNo,
            String customerName,
            String courtInstitution,
            String outsourcingFirms,
            String firmsFollowStatus,
            String caseStatus,
            String terDate,
            String arbitrationTime,
            String registrationDate,
            String oneCaseNo,
            String firstTimeLitfeesTime,
            String preLitfeesAmount,
            String payCourtCostsTime,
            String payCourtCosts,
            String arbitrationMediationDate,
            String applicationDate,
            String executeCaseNo,
            String executeCourt,
            String remark) {
    }

    public record CmsMemoRow(
            String memoContent,
            String insertedBy,
            String executionDate) {
    }
}
