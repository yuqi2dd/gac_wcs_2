package com.worldline.wcs.web.system.processdefinition.dto;

import java.util.List;

public record ProcessDefinitionDto(
        String procDefKey,
        String procDefNameCn,
        String procDefNameEn,
        String procDefDesc,
        String approveUrl,
        List<ProcessNodeDto> nodes) {
}
