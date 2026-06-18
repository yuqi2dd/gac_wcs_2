package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(RoleModelId.class)
@Table(name = "SM_ROLE_MODEL")
public class RoleModel {

    @Id
    @Column(name = "ROLE_ID")
    private String roleId;

    @Id
    @Column(name = "MODEL_ID")
    private String modelId;

    @Column(name = "AUTH")
    private Integer auth;

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getModelId() { return modelId; }
    public void setModelId(String modelId) { this.modelId = modelId; }
    public Integer getAuth() { return auth; }
    public void setAuth(Integer auth) { this.auth = auth; }
}
