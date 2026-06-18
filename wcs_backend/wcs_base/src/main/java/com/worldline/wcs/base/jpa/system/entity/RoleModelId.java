package com.worldline.wcs.base.jpa.system.entity;

import java.io.Serializable;
import java.util.Objects;

public class RoleModelId implements Serializable {

    private String roleId;
    private String modelId;

    public RoleModelId() {
    }

    public RoleModelId(String roleId, String modelId) {
        this.roleId = roleId;
        this.modelId = modelId;
    }

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getModelId() { return modelId; }
    public void setModelId(String modelId) { this.modelId = modelId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RoleModelId that)) {
            return false;
        }
        return Objects.equals(roleId, that.roleId) && Objects.equals(modelId, that.modelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roleId, modelId);
    }
}
