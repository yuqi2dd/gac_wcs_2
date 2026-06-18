package com.worldline.wcs.web.tabpage.caseinfo;

import java.util.List;

public record CaseInfoDetailResponse(
        CaseInfoSummaryDto summary,
        List<CaseInfoContactDto> contacts,
        List<CaseInfoCustomerDto> customers,
        List<CaseInfoOtherContactDto> otherContacts,
        List<CaseInfoKeyValueDto> overdueInfo,
        List<CaseInfoKeyValueDto> contractInfo,
        CaseInfoStrawBuyerDto strawBuyer,
        List<CaseInfoKeyValueDto> assetInfo,
        List<CaseInfoKeyValueDto> dealerInfo,
        List<CaseInfoKeyValueDto> caseFlags,
        List<CaseInfoAccountDto> paymentAccounts,
        List<CaseInfoParallelTaskDto> parallelTasks,
        List<CaseInfoCollectionScriptDto> collectionScripts,
        CaseInfoVirtualAccountDto virtualAccount,
        CaseInfoPermissionsDto permissions) {

    public record CaseInfoSummaryDto(
            String caseId,
            String taskId,
            String taskCategoryId,
            String contractId,
            String contractNo,
            String proposalNo,
            String borrowerName,
            String idType,
            String idNumber,
            String gender,
            String unitName,
            String productGroup,
            String jointLoanFlag,
            String jointBank,
            String jointFinanceSharePercent,
            String currentRentalId) {
    }

    public record CaseInfoContactDto(
            String roleCode,
            String roleName,
            String customerName,
            String gender,
            String contactKind,
            String contactType,
            String contactValue,
            String areaCode,
            String memo,
            boolean phone) {
    }

    public record CaseInfoCustomerDto(
            String roleCode,
            String roleName,
            String customerName,
            String gender,
            String idType,
            String idNumber,
            String occupation,
            String unitName,
            String loanClassification,
            boolean cbisVisible) {
    }

    public record CaseInfoOtherContactDto(
            String role,
            String name,
            String phoneType,
            String areaCode,
            String phoneNumber) {
    }

    public record CaseInfoKeyValueDto(String label, String value, boolean highlight) {
    }

    public record CaseInfoStrawBuyerDto(
            String strawBuyerFlag,
            String strawBuyerName,
            String idNumber,
            String contactPhone,
            String residentialAddress,
            String workAddress,
            String unitAddress) {
    }

    public record CaseInfoAccountDto(
            String payerName,
            String accountNumber,
            String bankName,
            String branchName,
            String executeDate) {
    }

    public record CaseInfoParallelTaskDto(
            String taskCategory,
            String positionName,
            String userId) {
    }

    public record CaseInfoCollectionScriptDto(
            String templateId,
            String templateName,
            String content) {
    }

    public record CaseInfoVirtualAccountDto(
            String accountNo,
            String accountBankName,
            String status,
            boolean loaded) {
    }

    public record CaseInfoPermissionsDto(
            boolean canSaveTelMemo,
            boolean canQueryVirtualAccount,
            boolean canViewCbis) {
    }
}
