package com.worldline.wcs.base.jpa.system.entity;

import java.io.Serializable;
import java.util.Objects;

public class RolePositionId implements Serializable {

    private String roleId;
    private String positionId;

    public RolePositionId() {
    }

    public RolePositionId(String roleId, String positionId) {
        this.roleId = roleId;
        this.positionId = positionId;
    }

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RolePositionId that)) {
            return false;
        }
        return Objects.equals(roleId, that.roleId) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roleId, positionId);
    }
}
