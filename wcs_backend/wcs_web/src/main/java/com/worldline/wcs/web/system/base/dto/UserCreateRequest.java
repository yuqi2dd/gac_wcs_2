package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class UserCreateRequest {
    @NotBlank
    private String userId;
    @NotBlank
    private String password;
    private String employeeNum;
    private String employeeIdNum;
    private String userNameCn;
    private String userNameEn;
    private String salaryClass;
    private String employeeOutName;
    private String phoneNum;
    private String phoneExtNum;
    private LocalDate joinDate;
    private LocalDate dimissionDate;
    private String nativePlace;
    private String kpiResult;
    private String mlId;
    private Integer loginS;
    private Integer loginE;
    private LocalDate pwdDteS;
    private LocalDate pwdDteE;
    private String haltCode;
    private String haltReason;
    private LocalDateTime haltDate;
    private String memo;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmployeeNum() { return employeeNum; }
    public void setEmployeeNum(String employeeNum) { this.employeeNum = employeeNum; }
    public String getEmployeeIdNum() { return employeeIdNum; }
    public void setEmployeeIdNum(String employeeIdNum) { this.employeeIdNum = employeeIdNum; }
    public String getUserNameCn() { return userNameCn; }
    public void setUserNameCn(String userNameCn) { this.userNameCn = userNameCn; }
    public String getUserNameEn() { return userNameEn; }
    public void setUserNameEn(String userNameEn) { this.userNameEn = userNameEn; }
    public String getSalaryClass() { return salaryClass; }
    public void setSalaryClass(String salaryClass) { this.salaryClass = salaryClass; }
    public String getEmployeeOutName() { return employeeOutName; }
    public void setEmployeeOutName(String employeeOutName) { this.employeeOutName = employeeOutName; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }
    public String getPhoneExtNum() { return phoneExtNum; }
    public void setPhoneExtNum(String phoneExtNum) { this.phoneExtNum = phoneExtNum; }
    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    public LocalDate getDimissionDate() { return dimissionDate; }
    public void setDimissionDate(LocalDate dimissionDate) { this.dimissionDate = dimissionDate; }
    public String getNativePlace() { return nativePlace; }
    public void setNativePlace(String nativePlace) { this.nativePlace = nativePlace; }
    public String getKpiResult() { return kpiResult; }
    public void setKpiResult(String kpiResult) { this.kpiResult = kpiResult; }
    public String getMlId() { return mlId; }
    public void setMlId(String mlId) { this.mlId = mlId; }
    public Integer getLoginS() { return loginS; }
    public void setLoginS(Integer loginS) { this.loginS = loginS; }
    public Integer getLoginE() { return loginE; }
    public void setLoginE(Integer loginE) { this.loginE = loginE; }
    public LocalDate getPwdDteS() { return pwdDteS; }
    public void setPwdDteS(LocalDate pwdDteS) { this.pwdDteS = pwdDteS; }
    public LocalDate getPwdDteE() { return pwdDteE; }
    public void setPwdDteE(LocalDate pwdDteE) { this.pwdDteE = pwdDteE; }
    public String getHaltCode() { return haltCode; }
    public void setHaltCode(String haltCode) { this.haltCode = haltCode; }
    public String getHaltReason() { return haltReason; }
    public void setHaltReason(String haltReason) { this.haltReason = haltReason; }
    public LocalDateTime getHaltDate() { return haltDate; }
    public void setHaltDate(LocalDateTime haltDate) { this.haltDate = haltDate; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
}
