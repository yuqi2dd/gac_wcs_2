package com.worldline.wcs.web.system.base.dto;

public record UserRoleDto(
        String roleId,
        String roleName,
        String roleDesc,
        String roleNameEn,
        String roleDescEn) {
}
