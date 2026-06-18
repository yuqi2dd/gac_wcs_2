package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.Valid;
import java.util.List;

public class PositionUsersUpdateRequest {
    private List<String> userIds;

    @Valid
    private List<PositionUserAssignmentDto> users;

    public List<String> getUserIds() { return userIds; }
    public void setUserIds(List<String> userIds) { this.userIds = userIds; }
    public List<PositionUserAssignmentDto> getUsers() { return users; }
    public void setUsers(List<PositionUserAssignmentDto> users) { this.users = users; }
}
