package com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo;

import java.util.List;

public record CaseInfoTabDto(
        HeaderInfo header,
        List<ContactGroup> contactGroups,
        List<CustomerInfo> customers,
        List<OtherPhone> otherPhones,
        List<LabelValue> overdueInfo,
        List<LabelValue> strawBuyerInfo,
        List<LabelValue> contractInfo,
        List<LabelValue> assetInfo,
        List<BankAccount> bankAccounts,
        List<ParallelTask> parallelTasks,
        List<ScriptTemplate> scripts,
        List<DisabledAction> disabledActions) {

    public record HeaderInfo(
            String caseId,
            String contractId,
            String contractNo,
            String applicationNo,
            String productName,
            String jlFlag,
            String jointBank,
            String jointPercent,
            String vpsShow,
            String outsourceFlag,
            String canViewCbis) {
    }

    public record ContactGroup(
            String role,
            String customerName,
            String gender,
            List<ContactItem> contacts) {
    }

    public record ContactItem(
            String contactType,
            String contactCode,
            String value,
            String areaCode,
            String kind,
            String memo,
            String sensitiveType) {
    }

    public record CustomerInfo(
            String customerName,
            String idType,
            String idNo,
            String occupation,
            String unit,
            String fiveLevel,
            String cbisIdType,
            String canViewCbis) {
    }

    public record OtherPhone(
            String role,
            String name,
            String phoneType,
            String areaNo,
            String phoneNo) {
    }

    public record LabelValue(
            String label,
            String value,
            String sensitiveType) {
    }

    public record BankAccount(
            String customerName,
            String accountNo,
            String executeDate,
            String bankName,
            String branchName) {
    }

    public record ParallelTask(
            String taskCategoryName,
            String positionName,
            String userId) {
    }

    public record ScriptTemplate(
            String templateName,
            String content) {
    }

    public record DisabledAction(
            String action,
            String label,
            String reason) {
    }
}
