package com.worldline.wcs.web.system.base.dto;

import java.util.List;

public class PositionRolesUpdateRequest {
    private List<String> roleIds;

    public List<String> getRoleIds() { return roleIds; }
    public void setRoleIds(List<String> roleIds) { this.roleIds = roleIds; }
}
