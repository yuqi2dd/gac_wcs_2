package com.worldline.wcs.web.casemanager.collectiontasks.dto;

public record CollectionTaskTabPageDto(
        String tabPageCode,
        String tabPageName,
        String tabPageNameEn,
        String tabPageScript,
        String tabPageUrl,
        Integer pageOrder) {
}
