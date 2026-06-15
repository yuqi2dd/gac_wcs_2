package com.worldline.wcs.web.bizparameters.collectioncode;

import java.util.List;

record CollectionCodeDto(
        String collectionCodeId,
        String collectionCodeName,
        String collectionCodeNameI18N,
        String collectionCodeComment,
        String collectionCodeCommentI18N,
        String isEffectable,
        String isPtpAmount,
        Integer appointmentDay,
        String blPhoneColl,
        String blFieldColl,
        String blOutsrColl,
        String blLitigColl,
        String blPreWrtoff,
        String blOtherBowl,
        String blRepossCol,
        String blInfRepair,
        String modifyUser,
        String modifyDatetime) {
}

record CollectionCodeQueryResponse(
        List<CollectionCodeDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record CollectionCodePreUpdateResponse(CollectionCodeDto record) {
}

record CollectionCodeSaveRequest(
        String collectionCodeId,
        String collectionCodeName,
        String collectionCodeComment,
        String isEffectable,
        String isPtpAmount,
        Integer appointmentDay,
        String blPhoneColl,
        String blFieldColl,
        String blOutsrColl,
        String blLitigColl,
        String blPreWrtoff,
        String blOtherBowl,
        String blRepossCol,
        String blInfRepair) {
}

record CollectionCodeRemoveRequest(List<String> collectionCodeId) {
}

