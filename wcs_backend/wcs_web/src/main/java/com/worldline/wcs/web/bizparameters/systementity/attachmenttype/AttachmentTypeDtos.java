package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import java.util.List;

record AttachmentTypeDto(
        String typId,
        String typName,
        String typDesc,
        String isvalid) {
}

record AttachmentTypeQueryResponse(
        List<AttachmentTypeDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record AttachmentTypePreUpdateResponse(AttachmentTypeDto record) {
}

record AttachmentTypeSaveRequest(
        String typId,
        String typName,
        String typDesc,
        String isvalid) {
}

record AttachmentTypeRemoveRequest(List<String> typId) {
}
