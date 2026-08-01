package com.worldline.wcs.web.casemanager.action.dto;

import java.util.List;

/**
 * 催收行动表单初始化选项。
 */
public record ActionOptionsResponse(
        List<ActionOptionDto> collectionCodes,
        List<ActionOptionDto> linkMan,
        List<ActionOptionDto> linkMethod,
        String businessDateTime) {
}
