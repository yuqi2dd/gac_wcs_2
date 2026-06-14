package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import java.util.List;

record ClientGroupCodeDto(
        String clientGroupId,
        String clientGroupName,
        String description,
        String updateUserId,
        String updateDt) {
}

record ClientGroupCodeQueryResponse(
        List<ClientGroupCodeDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record ClientGroupCodePreUpdateResponse(ClientGroupCodeDto record) {
}

record ClientGroupCodeSaveRequest(
        String clientGroupId,
        String clientGroupName,
        String description) {
}

record ClientGroupCodeRemoveRequest(List<String> clientGroupId) {
}
