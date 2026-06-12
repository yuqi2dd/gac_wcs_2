package com.worldline.wcs.web.bizparameters.taskcategory.dto;

import java.util.List;

public record TaskCategoryQueryResponse(
        List<TaskCategoryDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
