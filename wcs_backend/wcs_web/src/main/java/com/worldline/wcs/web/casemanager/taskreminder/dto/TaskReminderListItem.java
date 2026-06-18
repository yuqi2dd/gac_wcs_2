package com.worldline.wcs.web.casemanager.taskreminder.dto;

public record TaskReminderListItem(
        String remindId,
        String contractNo,
        String businessPartnerName,
        String overdueDd,
        String totalOdAmt,
        String taskCategoryName,
        String taskPositionName,
        String createDate,
        String status) {
}
