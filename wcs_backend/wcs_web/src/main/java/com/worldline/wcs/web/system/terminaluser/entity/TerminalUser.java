package com.worldline.wcs.web.system.terminaluser.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "SM_TERMINAL_USER")
public class TerminalUser {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "TERMINAL_ID")
    private String terminalId;

    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "IS_VALID")
    private String isValid;

    @Column(name = "IS_MONITOR")
    private String isMonitor;

    @Column(name = "IS_LEADER")
    private String isLeader;

    @Column(name = "CREATE_USER")
    private String createUser;

    @Column(name = "CREATE_DATETIME")
    private LocalDateTime createDatetime;

    @Column(name = "UPDATE_USER")
    private String updateUser;

    @Column(name = "UPDATE_DATETIME")
    private LocalDateTime updateDatetime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTerminalId() { return terminalId; }
    public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
    public String getIsValid() { return isValid; }
    public void setIsValid(String isValid) { this.isValid = isValid; }
    public String getIsMonitor() { return isMonitor; }
    public void setIsMonitor(String isMonitor) { this.isMonitor = isMonitor; }
    public String getIsLeader() { return isLeader; }
    public void setIsLeader(String isLeader) { this.isLeader = isLeader; }
    public String getCreateUser() { return createUser; }
    public void setCreateUser(String createUser) { this.createUser = createUser; }
    public LocalDateTime getCreateDatetime() { return createDatetime; }
    public void setCreateDatetime(LocalDateTime createDatetime) { this.createDatetime = createDatetime; }
    public String getUpdateUser() { return updateUser; }
    public void setUpdateUser(String updateUser) { this.updateUser = updateUser; }
    public LocalDateTime getUpdateDatetime() { return updateDatetime; }
    public void setUpdateDatetime(LocalDateTime updateDatetime) { this.updateDatetime = updateDatetime; }
}
