package com.worldline.wcs.web.bizparameters.portfoliofreq;

import java.util.List;

record PortfolioFreqDto(
        String caseTypeId,
        String caseTypeNameCn,
        String caseTypeNameEn,
        String caseTypeNameI18N,
        Integer pflFreq,
        String updateBy,
        String updateUserNameCn,
        String updateUserNameEn,
        String updateUserNameI18N,
        String updateTime) {
}

record PortfolioFreqQueryResponse(
        List<PortfolioFreqDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record PortfolioFreqUpdateRequest(String caseTypeId, Integer pflFreq) {
}
