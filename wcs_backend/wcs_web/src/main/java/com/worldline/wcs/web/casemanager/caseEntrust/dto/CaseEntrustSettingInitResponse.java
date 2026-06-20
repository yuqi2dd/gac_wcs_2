package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustSettingInitResponse(
        List<CaseEntrustOptionDto> taskCategories,
        List<CaseEntrustOptionDto> regions,
        List<CaseEntrustOptionDto> isEntrustmentOptions,
        List<CaseEntrustOptionDto> restructureFlagOptions,
        List<CaseEntrustOptionDto> ptpBrokenOptions) {
}
