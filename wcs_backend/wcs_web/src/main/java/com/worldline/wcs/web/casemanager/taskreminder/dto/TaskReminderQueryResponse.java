package com.worldline.wcs.web.casemanager.taskreminder.dto;

import java.util.List;

public record TaskReminderQueryResponse(
        List<TaskReminderListItem> items,
        long total,
        int page,
        int size) {
}
