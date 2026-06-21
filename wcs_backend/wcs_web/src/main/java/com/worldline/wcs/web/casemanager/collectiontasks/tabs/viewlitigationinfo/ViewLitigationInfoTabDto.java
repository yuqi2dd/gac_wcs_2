package com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo;

import java.util.List;

public record ViewLitigationInfoTabDto(
        BasicInfo basicInfo,
        ClaimInfo claimInfo,
        FirstTrialInfo firstTrialInfo,
        SecondTrialInfo secondTrialInfo,
        RetrialInfo retrialInfo,
        AwardInfo awardInfo,
        PropertyPreservationInfo propertyPreservationInfo,
        ExecutionInfo executionInfo,
        PaymentInfo paymentInfo,
        OperatorInfo operatorInfo,
        List<FeeRow> fees,
        List<EstimateRow> estimates,
        List<CourtRow> courts) {

    public record BasicInfo(
            String customerName,
            String contractNo,
            String lawsuitSn,
            String customerIdNo,
            String coborrowerName,
            String lawStep,
            String internalContractNbr,
            String coborrowerIdNo,
            String guaranteeName,
            String guaranteeIdNo,
            String provinceName,
            String regionName,
            String vehicleRegNbr,
            String agentStartDate,
            String outsourcingEvent,
            String propertyTypeDescription,
            String hasContractOrig,
            String hasContractCopy,
            String hasTransferVoucher,
            String hasVehicleCertOrig,
            String hasVehicleCertCopy) {
    }

    public record ClaimInfo(
            String advocateTime,
            String advocateResultTime,
            String collDocTime,
            String fee2MyAccountTime,
            String fee2SystemTime,
            String advocateResult) {
    }

    public record FirstTrialInfo(
            String appointArbitration,
            String caseNbrFst,
            String docs2CourtTime,
            String arbitrationMoney,
            String arbitrationPrincipal,
            String arbitrationInterest,
            String arbitrationPenalty,
            String arbitrationFee,
            String caseDataTime,
            String caseAcceptedTime,
            String courtOpentimeFst,
            String courtOpenAddressFst,
            String courtOpentimeFst2,
            String courtOpenAddressFst2,
            String judgmentTime,
            String adjustTime,
            String otherArbitrationTime,
            String judgmentResult,
            String adjustResult,
            String otherArbitrationResult,
            String adjustFinalPaymentTime,
            String adjustFirstPaymentTime,
            String fileEffectTime,
            String fileSignedTime,
            String arbitrationResultFst) {
    }

    public record SecondTrialInfo(
            String caseNbrSec,
            String appellor,
            String appellatePetitionSubmitedTime,
            String appellatePetitionReceivedTime,
            String courtOpentimeSec,
            String courtOpenAddressSec,
            String courtOpentimeSec2,
            String courtOpenAddressSec2,
            String fileEffectTimeSec,
            String fileSignedTimeSec,
            String arbitrationResultSec) {
    }

    public record RetrialInfo(
            String caseNbrRetrial,
            String retrialAppellor,
            String retrialAppellatePetitionSubmitedTime,
            String feeReturnedAfterJudgment,
            String feeReturnedDoc2CourtTime,
            String fee2AccountTime,
            String courtOpentimeRetrial,
            String courtOpenAddressRetrial,
            String courtOpentimeRetrial2,
            String courtOpenAddressRetrial2,
            String fileEffectTimeRetrial,
            String fileSignedTimeRetrial,
            String arbitrationResultRetrial) {
    }

    public record AwardInfo(
            String abamMyNoteFee,
            String abamMyEvaluateFee,
            String abamMyJudgementFee,
            String abamMyAPF,
            String abamMyHoldFee,
            String abamMyOtherFee,
            String abamMyExecuteFee,
            String abamMyWinFee) {
    }

    public record PropertyPreservationInfo(
            String applyPropertyProtectTime,
            String propertyProtectType,
            String takePropertyProtectTime,
            String applyPropertyProtectStatus,
            String propertyProtectCarUnderControl,
            String propertyProtectStartTime,
            String propertyProtectEndTime) {
    }

    public record ExecutionInfo(
            String executeCaseNbr,
            String executeMoney2AccountTime,
            String executeArbitrationForceTime,
            String executeJudgementTime,
            String executeAdjustPaymentTime,
            String executePayment2BorrowerAccountTime,
            String executeAdjustContent,
            String executeResult) {
    }

    public record PaymentInfo(
            String paymentTime,
            String paymentAmount,
            String paymentReturnDays) {
    }

    public record OperatorInfo(
            String operatorLawyerName,
            String operatorLawyerTel,
            String operatorLawyerAssistantName,
            String operatorLawyerAssistantTel,
            String operatorSpecialistName,
            String operatorSpecialistTel,
            String operatorNote) {
    }

    public record FeeRow(
            String feeType,
            String feeAmount,
            String feeDate,
            String paymentUser,
            String invoiceReimbursementStatus,
            String enterUserId) {
    }

    public record EstimateRow(
            String orgName,
            String agencyProperty,
            String orgAddress,
            String linkman,
            String phone,
            String estimateTime,
            String estimateAmount,
            String enterUserId,
            String enterTime) {
    }

    public record CourtRow(
            String courtName,
            String courtType,
            String justice,
            String phone,
            String courtAddress,
            String city,
            String district,
            String enterUserId,
            String enterTime) {
    }
}
