package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 催收行动表单初始化选项。
 */
public record CollectionActionOptionsResponse(
        List<CollectionActionOptionDto> collectionCodes,
        List<CollectionActionOptionDto> linkMan,
        List<CollectionActionOptionDto> linkMethod,
        String businessDateTime) {
}
