package com.worldline.wcs.web.system.categoryposition.dto;

import java.util.List;

public record CategoryPositionPreAddResponse(
        String taskCategoryId,
        String taskCategoryName,
        List<CategoryPositionCandidateDto> candidates) {
}
