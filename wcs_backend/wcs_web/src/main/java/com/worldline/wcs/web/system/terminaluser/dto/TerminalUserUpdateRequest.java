package com.worldline.wcs.web.system.terminaluser.dto;

public class TerminalUserUpdateRequest {
    private String id;
    private String userId;
    private String terminalId;
    private String positionId;
    private String isValid;
    private String isMonitor;
    private String isLeader;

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
}
