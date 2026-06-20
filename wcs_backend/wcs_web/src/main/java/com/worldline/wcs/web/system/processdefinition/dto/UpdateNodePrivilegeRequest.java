package com.worldline.wcs.web.system.processdefinition.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateNodePrivilegeRequest {

    @NotBlank(message = "nodePrivilege 不能为空")
    private String nodePrivilege;

    public String getNodePrivilege() {
        return nodePrivilege;
    }

    public void setNodePrivilege(String nodePrivilege) {
        this.nodePrivilege = nodePrivilege;
    }
}
