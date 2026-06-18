package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_COMMISSION_INFO")
public class AgentCommissionInfo {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "position_Id", length = 32)
    private String positionId;

    @Column(name = "agent_Code")
    private String agentCode;

    @Column(name = "case_Id")
    private String caseId;

    @Column(name = "task_Id")
    private String taskId;

    @Column(name = "plac_Type")
    private String placType;

    @Column(name = "plac_Amount", precision = 18, scale = 2)
    private BigDecimal placAmount;

    @Column(name = "assign_Overdue_DD")
    private Integer assignOverdueDD;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "plac_Date")
    private Date placDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "close_Time")
    private Date closeTime;

    @Column(name = "assign_Person")
    private String assignPerson;

    @Column(name = "contract_No")
    private String contractNo;

    @Column(name = "task_category_id")
    private String taskCategoryId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public BigDecimal getPlacAmount() {
        return placAmount;
    }

    public void setPlacAmount(BigDecimal placAmount) {
        this.placAmount = placAmount;
    }

    public Integer getAssignOverdueDD() {
        return assignOverdueDD;
    }

    public void setAssignOverdueDD(Integer assignOverdueDD) {
        this.assignOverdueDD = assignOverdueDD;
    }

    public Date getPlacDate() {
        return placDate;
    }

    public void setPlacDate(Date placDate) {
        this.placDate = placDate;
    }

    public Date getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(Date closeTime) {
        this.closeTime = closeTime;
    }

    public String getAssignPerson() {
        return assignPerson;
    }

    public void setAssignPerson(String assignPerson) {
        this.assignPerson = assignPerson;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }
}
