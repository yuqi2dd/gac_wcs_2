package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RoleCreateRequest {
    @NotBlank
    @Size(max = 20)
    private String roleId;

    @Size(max = 60)
    private String roleName;

    @Size(max = 60)
    private String roleNameEn;

    @Size(max = 120)
    private String roleDesc;

    @Size(max = 120)
    private String roleDescEn;

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getRoleNameEn() { return roleNameEn; }
    public void setRoleNameEn(String roleNameEn) { this.roleNameEn = roleNameEn; }
    public String getRoleDesc() { return roleDesc; }
    public void setRoleDesc(String roleDesc) { this.roleDesc = roleDesc; }
    public String getRoleDescEn() { return roleDescEn; }
    public void setRoleDescEn(String roleDescEn) { this.roleDescEn = roleDescEn; }
}
