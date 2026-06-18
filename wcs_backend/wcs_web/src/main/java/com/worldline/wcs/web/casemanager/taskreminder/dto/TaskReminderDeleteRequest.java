package com.worldline.wcs.web.casemanager.taskreminder.dto;

import java.util.List;

public record TaskReminderDeleteRequest(List<String> remindIds) {
}
