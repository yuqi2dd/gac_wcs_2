package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(RolePositionId.class)
@Table(name = "SM_ROLE_POSITION")
public class RolePosition {

    @Id
    @Column(name = "ROLE_ID")
    private String roleId;

    @Id
    @Column(name = "POSITION_ID")
    private String positionId;

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
}
