package com.worldline.wcs.web.bizparameters.csuserarea;

import java.util.List;

record CsUserAreaDto(
        String userId,
        String userNameCn,
        String userNameEn,
        String userNameI18N,
        String areaCode,
        String areaNameCn,
        String areaNameEn,
        String areaNameI18N,
        String taskCategory,
        String taskCategoryLabel,
        String type,
        String typeLabel,
        String positionId,
        String positionNameCn,
        String positionNameEn,
        String positionNameI18N,
        String outsourceLitigaFlag,
        String outsourceLitigaFlagLabel,
        Integer odDaysStart,
        Integer odDaysEnd) {
}

record CsUserAreaOption(
        String value,
        String labelCn,
        String labelEn,
        String labelI18N) {
}

record CsUserAreaQueryResponse(
        List<CsUserAreaDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last,
        List<CsUserAreaOption> userOptions) {
}

record CsUserAreaPreAddResponse(
        List<CsUserAreaOption> positions,
        List<CsUserAreaOption> areas,
        List<CsUserAreaOption> taskCategories,
        List<CsUserAreaOption> types,
        List<CsUserAreaOption> outsourceLitigaFlags) {
}

record CsUserAreaPreUpdateResponse(CsUserAreaDto record) {
}

record CsUserAreaUsersByPositionResponse(List<CsUserAreaOption> users) {
}

record CsUserAreaSaveRequest(
        String userId,
        String areaCode,
        String taskCategory,
        String positionId,
        String type,
        String outsourceLitigaFlag,
        Integer odDaysStart,
        Integer odDaysEnd) {
}

record CsUserAreaUpdateRequest(
        String userId,
        String areaCode,
        String taskCategory,
        String positionId,
        String type,
        String outsourceLitigaFlag,
        Integer odDaysStart,
        Integer odDaysEnd) {
}

record CsUserAreaRemoveRequest(
        String userId,
        String areaCode,
        String taskCategory,
        String positionId,
        String type,
        String outsourceLitigaFlag,
        Integer odDaysStart,
        Integer odDaysEnd) {
}
