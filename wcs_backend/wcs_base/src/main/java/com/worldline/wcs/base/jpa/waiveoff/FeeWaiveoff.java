package com.worldline.wcs.base.jpa.waiveoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_FEE_WAIVEOFF")
public class FeeWaiveoff {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 32)
    private String contractId;

    @Column(name = "CHARGE_CODE", length = 10)
    private String chargeCode;

    @Column(name = "WAIVE_TYPE", length = 10)
    private String waiveType;

@Column(name = "WAIVE_AMT")
    private Double waiveAmt;

@Column(name = "WAIVE_PERCENT")
    private Double waivePercent;

    @Column(name = "PROC_INST_ID", length = 32)
    private String procInstId;

    @Column(name = "PROPOSER", length = 32)
    private String proposer;

    @Column(name = "WRITEOFF_STATUS", length = 1)
    private String writeoffStatus;

    @Column(name = "WAIVE_REASON", length = 500)
    private String waiveReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ODI_FROMDTE")
    private Date odiFromdte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ODI_TODTE")
    private Date odiTodte;

    @Column(name = "CHARGE_SEQ")
    private Integer chargeSeq;

    @Column(name = "WAIVE_RENTAL")
    private Integer waiveRental;

    @Column(name = "IS_APPROVE", length = 1)
    private String isApprove;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DT")
    private Date createDt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVE_DT")
    private Date approveDt;

    @Column(name = "IS_SYN", length = 1)
    private String isSyn;

    @Column(name = "REQUEST_NO")
    private Integer requestNo;

    @Column(name = "TASK_ID", length = 32)
    private String taskId;

    @Column(name = "APPROVE_STAGE", length = 1)
    private String approveStage;

    @Column(name = "PROPOSER_POS_ID", length = 10)
    private String proposerPosId;

@Column(name = "AMT_WHEN_WAIVE")
    private Double amtWhenWaive;

@Column(name = "SGGST_WAIVE_PERCENT")
    private Double sggstWaivePercent;

    @Column(name = "syn_msg", length = 512)
    private String synMsg;

    @Column(name = "cancel_status", length = 1)
    private String cancelStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "syn_success_dt")
    private Date synSuccessDt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getChargeCode() {
        return chargeCode;
    }

    public void setChargeCode(String chargeCode) {
        this.chargeCode = chargeCode;
    }

    public String getWaiveType() {
        return waiveType;
    }

    public void setWaiveType(String waiveType) {
        this.waiveType = waiveType;
    }

    public Double getWaiveAmt() {
        return waiveAmt;
    }

    public void setWaiveAmt(Double waiveAmt) {
        this.waiveAmt = waiveAmt;
    }

    public Double getWaivePercent() {
        return waivePercent;
    }

    public void setWaivePercent(Double waivePercent) {
        this.waivePercent = waivePercent;
    }

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getProposer() {
        return proposer;
    }

    public void setProposer(String proposer) {
        this.proposer = proposer;
    }

    public String getWriteoffStatus() {
        return writeoffStatus;
    }

    public void setWriteoffStatus(String writeoffStatus) {
        this.writeoffStatus = writeoffStatus;
    }

    public String getWaiveReason() {
        return waiveReason;
    }

    public void setWaiveReason(String waiveReason) {
        this.waiveReason = waiveReason;
    }

    public Date getOdiFromdte() {
        return odiFromdte;
    }

    public void setOdiFromdte(Date odiFromdte) {
        this.odiFromdte = odiFromdte;
    }

    public Date getOdiTodte() {
        return odiTodte;
    }

    public void setOdiTodte(Date odiTodte) {
        this.odiTodte = odiTodte;
    }

    public Integer getChargeSeq() {
        return chargeSeq;
    }

    public void setChargeSeq(Integer chargeSeq) {
        this.chargeSeq = chargeSeq;
    }

    public Integer getWaiveRental() {
        return waiveRental;
    }

    public void setWaiveRental(Integer waiveRental) {
        this.waiveRental = waiveRental;
    }

    public String getIsApprove() {
        return isApprove;
    }

    public void setIsApprove(String isApprove) {
        this.isApprove = isApprove;
    }

    public Date getCreateDt() {
        return createDt;
    }

    public void setCreateDt(Date createDt) {
        this.createDt = createDt;
    }

    public Date getApproveDt() {
        return approveDt;
    }

    public void setApproveDt(Date approveDt) {
        this.approveDt = approveDt;
    }

    public String getIsSyn() {
        return isSyn;
    }

    public void setIsSyn(String isSyn) {
        this.isSyn = isSyn;
    }

    public Integer getRequestNo() {
        return requestNo;
    }

    public void setRequestNo(Integer requestNo) {
        this.requestNo = requestNo;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getApproveStage() {
        return approveStage;
    }

    public void setApproveStage(String approveStage) {
        this.approveStage = approveStage;
    }

    public String getProposerPosId() {
        return proposerPosId;
    }

    public void setProposerPosId(String proposerPosId) {
        this.proposerPosId = proposerPosId;
    }

    public Double getAmtWhenWaive() {
        return amtWhenWaive;
    }

    public void setAmtWhenWaive(Double amtWhenWaive) {
        this.amtWhenWaive = amtWhenWaive;
    }

    public Double getSggstWaivePercent() {
        return sggstWaivePercent;
    }

    public void setSggstWaivePercent(Double sggstWaivePercent) {
        this.sggstWaivePercent = sggstWaivePercent;
    }

    public String getSynMsg() {
        return synMsg;
    }

    public void setSynMsg(String synMsg) {
        this.synMsg = synMsg;
    }

    public String getCancelStatus() {
        return cancelStatus;
    }

    public void setCancelStatus(String cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public Date getSynSuccessDt() {
        return synSuccessDt;
    }

    public void setSynSuccessDt(Date synSuccessDt) {
        this.synSuccessDt = synSuccessDt;
    }
}
