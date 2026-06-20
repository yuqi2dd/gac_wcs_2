package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustCancelRequest(
        List<String> taskIds) {
}
