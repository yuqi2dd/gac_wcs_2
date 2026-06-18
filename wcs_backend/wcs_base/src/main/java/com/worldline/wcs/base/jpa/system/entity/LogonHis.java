package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "SM_LOGON_HIS")
public class LogonHis {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "smLogonHisSeq")
    @SequenceGenerator(name = "smLogonHisSeq", sequenceName = "INT_SEQUENCE", allocationSize = 1)
    @Column(name = "LOGON_ENTITY_ID")
    private Integer logonEntityId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "LOGIN_TIME")
    private LocalDateTime loginTime;

    @Column(name = "CLIENT_IP")
    private String clientIp;

    @Column(name = "LOGOUT_TIME")
    private LocalDateTime logoutTime;

    @Column(name = "LOGOUT_TYPE")
    private String logoutType;

    @Column(name = "SESSION_ID")
    private String sessionId;

    @Column(name = "SSO_IP")
    private String ssoIp;

    public Integer getLogonEntityId() { return logonEntityId; }
    public void setLogonEntityId(Integer logonEntityId) { this.logonEntityId = logonEntityId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public LocalDateTime getLoginTime() { return loginTime; }
    public void setLoginTime(LocalDateTime loginTime) { this.loginTime = loginTime; }
    public String getClientIp() { return clientIp; }
    public void setClientIp(String clientIp) { this.clientIp = clientIp; }
    public LocalDateTime getLogoutTime() { return logoutTime; }
    public void setLogoutTime(LocalDateTime logoutTime) { this.logoutTime = logoutTime; }
    public String getLogoutType() { return logoutType; }
    public void setLogoutType(String logoutType) { this.logoutType = logoutType; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getSsoIp() { return ssoIp; }
    public void setSsoIp(String ssoIp) { this.ssoIp = ssoIp; }
}
