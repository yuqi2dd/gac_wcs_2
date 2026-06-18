package com.worldline.wcs.web.system.base.dto;

public record QuietLoginRequest(
        String userName,
        String username,
        String password,
        String verificationCode,
        String actionType,
        String language) {

    public String resolvedUserName() {
        return userName != null ? userName : username;
    }
}
