package com.worldline.wcs.web.tabpage.caseinfo;

public record CaseInfoTelMemoRequest(
        String contractId,
        String telNbr,
        String memo) {
}
