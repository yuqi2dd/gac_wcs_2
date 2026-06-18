package com.worldline.wcs.base.jpa.phonecollperf;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PHONE_COLL_PERFORMANCE_HIS")
public class PhoneCollPerformanceHis {

    @Id
    @Column(name = "RECORD_ID", length = 32)
    private String recordId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "BIZ_DATE")
    private Date bizDate;

    @Column(name = "USER_ID", length = 32)
    private String userId;

    @Column(name = "QUEUE_COUNT", length = 20)
    private String queueCount;

    @Column(name = "OVERDUE_COUNT", length = 20)
    private String overdueCount;

@Column(name = "OVERDUE_AMT")
    private Double overdueAmt;

    @Column(name = "NEW_COUNT_DAY", length = 20)
    private String newCountDay;

@Column(name = "NEW_AMT_DAY")
    private Double newAmtDay;

    @Column(name = "FIRST_INPUT_COUNT", length = 20)
    private String firstInputCount;

@Column(name = "FIRST_INPUT_AMT")
    private Double firstInputAmt;

    @Column(name = "HANDLE_COUNT", length = 20)
    private String handleCount;

@Column(name = "HANDLE_AMT")
    private Double handleAmt;

    @Column(name = "RECOVER_COUNT", length = 20)
    private String recoverCount;

@Column(name = "RECOVER_AMT")
    private Double recoverAmt;

    @Column(name = "PART_COUNT", length = 20)
    private String partCount;

    @Column(name = "EARLY_COUNT", length = 20)
    private String earlyCount;

    @Column(name = "RESTRUCTURE_COUNT", length = 20)
    private String restructureCount;

    @Column(name = "PTP_COUNT", length = 20)
    private String ptpCount;

    @Column(name = "NO_PTP_COUNT", length = 20)
    private String noPtpCount;

    @Column(name = "PTP_COUNT_DAY", length = 20)
    private String ptpCountDay;

    @Column(name = "Create_Ptp_count_Day", length = 20)
    private String CreatePtpCountDay;

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getQueueCount() {
        return queueCount;
    }

    public void setQueueCount(String queueCount) {
        this.queueCount = queueCount;
    }

    public String getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(String overdueCount) {
        this.overdueCount = overdueCount;
    }

    public Double getOverdueAmt() {
        return overdueAmt;
    }

    public void setOverdueAmt(Double overdueAmt) {
        this.overdueAmt = overdueAmt;
    }

    public String getNewCountDay() {
        return newCountDay;
    }

    public void setNewCountDay(String newCountDay) {
        this.newCountDay = newCountDay;
    }

    public Double getNewAmtDay() {
        return newAmtDay;
    }

    public void setNewAmtDay(Double newAmtDay) {
        this.newAmtDay = newAmtDay;
    }

    public String getFirstInputCount() {
        return firstInputCount;
    }

    public void setFirstInputCount(String firstInputCount) {
        this.firstInputCount = firstInputCount;
    }

    public Double getFirstInputAmt() {
        return firstInputAmt;
    }

    public void setFirstInputAmt(Double firstInputAmt) {
        this.firstInputAmt = firstInputAmt;
    }

    public String getHandleCount() {
        return handleCount;
    }

    public void setHandleCount(String handleCount) {
        this.handleCount = handleCount;
    }

    public Double getHandleAmt() {
        return handleAmt;
    }

    public void setHandleAmt(Double handleAmt) {
        this.handleAmt = handleAmt;
    }

    public String getRecoverCount() {
        return recoverCount;
    }

    public void setRecoverCount(String recoverCount) {
        this.recoverCount = recoverCount;
    }

    public Double getRecoverAmt() {
        return recoverAmt;
    }

    public void setRecoverAmt(Double recoverAmt) {
        this.recoverAmt = recoverAmt;
    }

    public String getPartCount() {
        return partCount;
    }

    public void setPartCount(String partCount) {
        this.partCount = partCount;
    }

    public String getEarlyCount() {
        return earlyCount;
    }

    public void setEarlyCount(String earlyCount) {
        this.earlyCount = earlyCount;
    }

    public String getRestructureCount() {
        return restructureCount;
    }

    public void setRestructureCount(String restructureCount) {
        this.restructureCount = restructureCount;
    }

    public String getPtpCount() {
        return ptpCount;
    }

    public void setPtpCount(String ptpCount) {
        this.ptpCount = ptpCount;
    }

    public String getNoPtpCount() {
        return noPtpCount;
    }

    public void setNoPtpCount(String noPtpCount) {
        this.noPtpCount = noPtpCount;
    }

    public String getPtpCountDay() {
        return ptpCountDay;
    }

    public void setPtpCountDay(String ptpCountDay) {
        this.ptpCountDay = ptpCountDay;
    }

    public String getCreatePtpCountDay() {
        return CreatePtpCountDay;
    }

    public void setCreatePtpCountDay(String CreatePtpCountDay) {
        this.CreatePtpCountDay = CreatePtpCountDay;
    }
}
