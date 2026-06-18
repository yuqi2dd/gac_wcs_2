package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;

public class UserPasswordUpdateRequest {

    private String id;

    @NotBlank
    private String oldPassword;

    @NotBlank
    private String newPassword;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
