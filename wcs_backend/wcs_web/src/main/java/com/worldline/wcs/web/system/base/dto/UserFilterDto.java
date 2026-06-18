package com.worldline.wcs.web.system.base.dto;

public class UserFilterDto {
    private String userId;
    private String employeeNum;
    private String userNameCn;
    private String phoneNum;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getEmployeeNum() { return employeeNum; }
    public void setEmployeeNum(String employeeNum) { this.employeeNum = employeeNum; }
    public String getUserNameCn() { return userNameCn; }
    public void setUserNameCn(String userNameCn) { this.userNameCn = userNameCn; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }
}
