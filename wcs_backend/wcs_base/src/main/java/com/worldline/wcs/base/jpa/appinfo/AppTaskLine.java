package com.worldline.wcs.base.jpa.appinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "APP_Task_line")
public class AppTaskLine {

    @Id
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "type")
    private String type;

    @Column(name = "plan_Address")
    private String planAddress;

    @Column(name = "memo_Content")
    private String memoContent;

    @Column(name = "curr_State")
    private String currState;

    @Column(name = "plan_Id")
    private String planId;

    @Column(name = "contract_No")
    private String contractNo;

    @Column(name = "task_Id")
    private String taskId;

    @Column(name = "case_Id")
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "create_Date")
    private Date createDate;

    @Column(name = "order_Number")
    private Integer orderNumber;

    @Column(name = "distance")
    private Integer distance;

    @Column(name = "start_Title")
    private String startTitle;

    @Column(name = "start_Longitude")
    private Double startLongitude;

    @Column(name = "start_Latitude")
    private Double startLatitude;

    @Column(name = "end_Title")
    private String endTitle;

    @Column(name = "end_Longitude")
    private Double endLongitude;

    @Column(name = "end_Latitude")
    private Double endLatitude;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPlanAddress() {
        return planAddress;
    }

    public void setPlanAddress(String planAddress) {
        this.planAddress = planAddress;
    }

    public String getMemoContent() {
        return memoContent;
    }

    public void setMemoContent(String memoContent) {
        this.memoContent = memoContent;
    }

    public String getCurrState() {
        return currState;
    }

    public void setCurrState(String currState) {
        this.currState = currState;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Integer getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Integer orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Integer getDistance() {
        return distance;
    }

    public void setDistance(Integer distance) {
        this.distance = distance;
    }

    public String getStartTitle() {
        return startTitle;
    }

    public void setStartTitle(String startTitle) {
        this.startTitle = startTitle;
    }

    public Double getStartLongitude() {
        return startLongitude;
    }

    public void setStartLongitude(Double startLongitude) {
        this.startLongitude = startLongitude;
    }

    public Double getStartLatitude() {
        return startLatitude;
    }

    public void setStartLatitude(Double startLatitude) {
        this.startLatitude = startLatitude;
    }

    public String getEndTitle() {
        return endTitle;
    }

    public void setEndTitle(String endTitle) {
        this.endTitle = endTitle;
    }

    public Double getEndLongitude() {
        return endLongitude;
    }

    public void setEndLongitude(Double endLongitude) {
        this.endLongitude = endLongitude;
    }

    public Double getEndLatitude() {
        return endLatitude;
    }

    public void setEndLatitude(Double endLatitude) {
        this.endLatitude = endLatitude;
    }
}
