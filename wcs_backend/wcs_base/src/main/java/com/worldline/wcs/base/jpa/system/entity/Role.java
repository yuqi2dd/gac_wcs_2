package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_ROLE")
public class Role {

    @Id
    @Column(name = "ROLE_ID")
    private String roleId;

    @Column(name = "ROLE_NAME")
    private String roleName;

    @Column(name = "ROLE_DESC")
    private String roleDesc;

    @Column(name = "ROLE_NAME_EN")
    private String roleNameEn;

    @Column(name = "ROLE_DESC_EN")
    private String roleDescEn;

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getRoleDesc() { return roleDesc; }
    public void setRoleDesc(String roleDesc) { this.roleDesc = roleDesc; }
    public String getRoleNameEn() { return roleNameEn; }
    public void setRoleNameEn(String roleNameEn) { this.roleNameEn = roleNameEn; }
    public String getRoleDescEn() { return roleDescEn; }
    public void setRoleDescEn(String roleDescEn) { this.roleDescEn = roleDescEn; }
}
