package com.worldline.wcs.web.casemanager.caseEntrust.dto;

public record CaseEntrustSettingQueryRequest(
        Integer page,
        Integer size,
        String taskCategoryId,
        String phoneNbr,
        String vehicleRegistrationNbr,
        String businessPartnerId,
        String bpName,
        String contractNo,
        String dueDateFrom,
        String dueDateTo,
        String paymentStatus,
        String etStatus,
        String restructureFlag,
        String ptpBroken,
        String rentalTermsMin,
        String rentalTermsMax,
        String rentalUnPaidMin,
        String rentalUnPaidMax,
        String regionCode,
        String od1DueDaysMin,
        String od1DueDaysMax,
        String stateNme,
        String isEntrustment,
        String mandataryUser) {
}
