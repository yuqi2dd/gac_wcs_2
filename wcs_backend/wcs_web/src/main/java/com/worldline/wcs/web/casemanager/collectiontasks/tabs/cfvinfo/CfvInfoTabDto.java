package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cfvinfo;

import java.util.List;
import java.util.Map;

public record CfvInfoTabDto(
        boolean readonly,
        String warningMessage,
        CfvInfoSummaryDto summary,
        CfvInfoFormDto form,
        Map<String, List<CfvInfoOptionItemDto>> options,
        List<CfvInfoRecordDto> records) {

    public record CfvInfoSummaryDto(
            String cfvUserName,
            String borrowerName,
            String contractNo,
            boolean hasCoApplicant,
            boolean hasGuarantor,
            String allocationDate) {
    }

    public record CfvInfoFormDto(
            Double odAmountWhenAlloc,
            Integer odDaysWhenAlloc,
            String custMobileVerifyRslt,
            String custHmPhoneVerifyRslt,
            String custWkPhoneVerifyRslt,
            String coAplcMobileVerifyRslt,
            String coAplcHmPhoneVerifyRslt,
            String coAplcWkPhoneVerifyRslt,
            String guarantorMobileVerifyRslt,
            String guarantorHmPhoneVerifyRslt,
            String guarantorWkPhoneVerifyRslt,
            String parentMobileVerifyRslt,
            String parentHmPhoneVerifyRslt,
            String parentWkPhoneVerifyRslt,
            String otherMobilesVerifyRslt,
            String otherHmPhoneVerifyRslt,
            String otherWkPhoneVerifyRslt,
            String addtnlStatusOnGmap,
            String custAddrConfirmedOnPhone,
            String custAddrConfirmedOnCfv,
            String custLivesInTheAddr,
            String metCustAtTheAddr,
            String custLivedInTheAddr,
            String aplcWkAddrConfirmedOnCfv,
            String coAplcWkAddrCfmOnCfv,
            String aplcParentHmAddrCollected,
            String aplcParentWkAddrCollected,
            String coAplcParentHmAddrClct,
            String coAplcParentWkAddrClct,
            String guarantorHmAddrConfirmed,
            String guarantorWkAddrConfirmed,
            String guarantorContacted,
            String otherContactsHmAddrClct,
            String otherContactsWkAddrClct,
            String addrOtherInfo,
            String maritalStatus,
            Short peopleInFamily,
            String customerSituation,
            Double aplcSalary,
            Double coAplcSalary,
            String housingStatus,
            Double monthlyOutgo4OtherLoan,
            Double monthlyAvaiIncome,
            Double monthlyOutgo4Gsafc,
            String custType4PhPtp,
            String custPtpOnPhone,
            String custType4CfvPtp,
            String custPtpOnCfv,
            String custRefusedToPay,
            String ptpDueDate,
            Double ptpAmount,
            String carAtHmAddr,
            String carAtWkAddr,
            String carIsInHandOfDebtor,
            String carSituation,
            Integer days3rdPartyCtrlCar,
            String cfvLocatedCar,
            String cfvCfmStickGps,
            String cfvConfirmedCarLctn,
            String cfvConfirmedCarKcode,
            String timeLocatedCar,
            String custCarEvaluation,
            String cfvCarEvaluation,
            String custReasonOfNotPay,
            String cfvReasonOfNotPay,
            String detailOfNotPay,
            String signedAgrChgJrdtn,
            String fraudFlag,
            String fraudType,
            List<String> fraudObjects,
            String borrowerWkUnitFake,
            String fakeAddrInAplcnForm,
            String confidenceLevel,
            String emergencyLevel) {
    }

    public record CfvInfoOptionItemDto(
            String value,
            String label) {
    }

    public record CfvInfoRecordDto(
            String cfvRecordId,
            String contactedBfVisit,
            String contactedBfVisitLabel,
            String visitDate,
            String visitType,
            String visitTypeLabel,
            Double odAmountWhenVisit,
            String nextAction,
            String nextActionLabel,
            String detailOfNextAction,
            String nextReviewDate) {
    }
}
