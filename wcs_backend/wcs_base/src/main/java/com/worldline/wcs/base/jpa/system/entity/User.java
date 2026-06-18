package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "SM_USER")
public class User {

    @Id
    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "ORG_ID")
    private String orgId;

    @Column(name = "EMPLOYEE_NUM")
    private String employeeNum;

    @Column(name = "USER_NAME_CN")
    private String userNameCn;

    @Column(name = "USER_NAME_EN")
    private String userNameEn;

    @Column(name = "EMPLOYEE_ID_NUM")
    private String employeeIdNum;

    @Column(name = "SALARY_CLASS")
    private String salaryClass;

    @Column(name = "EMPLOYEE_OUT_NAME")
    private String employeeOutName;

    @Column(name = "PHONE_NUM")
    private String phoneNum;

    @Column(name = "PHONE_EXT_NUM")
    private String phoneExtNum;

    @Column(name = "JOIN_DATE")
    private LocalDate joinDate;

    @Column(name = "DIMISSION_DATE")
    private LocalDate dimissionDate;

    @Column(name = "NATIVE_PLACE")
    private String nativePlace;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "PASSWORD")
    private String password;

    @Column(name = "KPI_RESULT")
    private String kpiResult;

    @Column(name = "ML_ID")
    private String mlId;

    @Column(name = "POSITION")
    private String position;

    @Column(name = "LOGIN_S")
    private Integer loginS;

    @Column(name = "LOGIN_E")
    private Integer loginE;

    @Column(name = "PWD_DTE_S")
    private LocalDate pwdDteS;

    @Column(name = "PWD_DTE_E")
    private LocalDate pwdDteE;

    @Column(name = "HALT_CODE")
    private String haltCode;

    @Column(name = "HALT_REASON")
    private String haltReason;

    @Column(name = "HALT_DATE")
    private LocalDateTime haltDate;

    @Column(name = "LST_LOGIN_TIME")
    private LocalDateTime lstLoginTime;

    @Column(name = "CREATE_DATETIME")
    private LocalDateTime createTime;

    @Column(name = "UPDATE_DATETIME")
    private LocalDateTime updateTime;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }
    public String getEmployeeNum() { return employeeNum; }
    public void setEmployeeNum(String employeeNum) { this.employeeNum = employeeNum; }
    public String getUserNameCn() { return userNameCn; }
    public void setUserNameCn(String userNameCn) { this.userNameCn = userNameCn; }
    public String getUserNameEn() { return userNameEn; }
    public void setUserNameEn(String userNameEn) { this.userNameEn = userNameEn; }
    public String getEmployeeIdNum() { return employeeIdNum; }
    public void setEmployeeIdNum(String employeeIdNum) { this.employeeIdNum = employeeIdNum; }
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
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getKpiResult() { return kpiResult; }
    public void setKpiResult(String kpiResult) { this.kpiResult = kpiResult; }
    public String getMlId() { return mlId; }
    public void setMlId(String mlId) { this.mlId = mlId; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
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
    public LocalDateTime getLstLoginTime() { return lstLoginTime; }
    public void setLstLoginTime(LocalDateTime lstLoginTime) { this.lstLoginTime = lstLoginTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
