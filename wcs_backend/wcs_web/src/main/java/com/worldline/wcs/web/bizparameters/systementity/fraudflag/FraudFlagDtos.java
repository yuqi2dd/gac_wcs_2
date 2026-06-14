package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import java.util.List;

record FraudFlagDto(
        String fraudId,
        String fraudName,
        String description,
        String updateUserId,
        String updateDt) {
}

record FraudFlagQueryResponse(
        List<FraudFlagDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record FraudFlagPreUpdateResponse(FraudFlagDto record) {
}

record FraudFlagSaveRequest(
        String fraudId,
        String fraudName,
        String description) {
}

record FraudFlagRemoveRequest(List<String> fraudId) {
}
