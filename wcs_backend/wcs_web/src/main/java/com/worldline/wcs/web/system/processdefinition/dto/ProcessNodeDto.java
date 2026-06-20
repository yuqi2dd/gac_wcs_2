package com.worldline.wcs.web.system.processdefinition.dto;

public record ProcessNodeDto(
        String nodeDefKey,
        String nodeDefNameCn,
        String nodeDefNameEn,
        Integer nodeSort,
        String nodeDefDesc,
        String nodePrivilege) {
}
