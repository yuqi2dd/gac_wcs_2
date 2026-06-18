package com.worldline.wcs.web.system.base.dto;

public class LogonHisFilterDto {

    private String userId;
    private String clientIp;
    private String loginTimeStart;
    private String loginTimeEnd;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getLoginTimeStart() {
        return loginTimeStart;
    }

    public void setLoginTimeStart(String loginTimeStart) {
        this.loginTimeStart = loginTimeStart;
    }

    public String getLoginTimeEnd() {
        return loginTimeEnd;
    }

    public void setLoginTimeEnd(String loginTimeEnd) {
        this.loginTimeEnd = loginTimeEnd;
    }
}
