package com.worldline.wcs.web.casemanager.collectiontasks.tabs.approveprogress;

public record ApproveProgressRowDto(
        String borrowerName,
        String contractNo,
        String nodeName,
        String applyMan,
        String createDate,
        String title,
        String status,
        String currentUser,
        String lastApproveDate,
        String instResult) {
}
