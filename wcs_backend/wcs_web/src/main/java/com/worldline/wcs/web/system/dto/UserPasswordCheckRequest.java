package com.worldline.wcs.web.system.dto;

import jakarta.validation.constraints.NotBlank;

public class UserPasswordCheckRequest {
    @NotBlank
    private String password;

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
