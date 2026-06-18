package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_DATA_NEW")
public class AgentDataNew {

    @Id
    @Column(name = "SEQ", length = 16)
    private String seq;

    @Column(name = "OPER_CODE", length = 20)
    private String operCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "OPER_DATE")
    private Date operDate;

    @Column(name = "UNIQ_SEQ_NUM", length = 20)
    private String uniqSeqNum;

    @Column(name = "UNIQ_SEQ_NUM2", length = 20)
    private String uniqSeqNum2;

    @Column(name = "CARD_HOLDER_NAME", length = 20)
    private String cardHolderName;

    @Column(name = "CARD_NUM", length = 20)
    private String cardNum;

    @Column(name = "ID_NUM", length = 20)
    private String idNum;

    @Column(name = "ACCT_NBR", length = 20)
    private String acctNbr;

    @Column(name = "CURRENCY", length = 3)
    private String currency;

    @Column(name = "TASK_AMT_1", precision = 15)
    private BigDecimal taskAmt1;

    @Column(name = "TASK_AMT_2", precision = 15)
    private BigDecimal taskAmt2;

    @Column(name = "TASK_AMT_3", precision = 15)
    private BigDecimal taskAmt3;

    @Temporal(TemporalType.DATE)
    @Column(name = "LAST_DLQ_DATE")
    private Date lastDLQDate;

    @Column(name = "AGENT_NO", length = 20)
    private String agentNo;

    @Column(name = "BANK", length = 20)
    private String bank;

    @Column(name = "MEMO", length = 20)
    private String memo;

    @Column(name = "YZQX", length = 20)
    private String yzqx;

    @Column(name = "case_id", length = 20)
    private String caseId;

    @Column(name = "acct_entity_id", length = 20)
    private String acctEntityId;

    @Column(name = "task_Id", length = 20)
    private String taskId;

    @Column(name = "casSat", length = 1)
    private String casSat;

    @Column(name = "actSat", length = 1)
    private String actSat;

    @Column(name = "type", length = 2)
    private String type;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getOperCode() {
        return operCode;
    }

    public void setOperCode(String operCode) {
        this.operCode = operCode;
    }

    public Date getOperDate() {
        return operDate;
    }

    public void setOperDate(Date operDate) {
        this.operDate = operDate;
    }

    public String getUniqSeqNum() {
        return uniqSeqNum;
    }

    public void setUniqSeqNum(String uniqSeqNum) {
        this.uniqSeqNum = uniqSeqNum;
    }

    public String getUniqSeqNum2() {
        return uniqSeqNum2;
    }

    public void setUniqSeqNum2(String uniqSeqNum2) {
        this.uniqSeqNum2 = uniqSeqNum2;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public String getCardNum() {
        return cardNum;
    }

    public void setCardNum(String cardNum) {
        this.cardNum = cardNum;
    }

    public String getIdNum() {
        return idNum;
    }

    public void setIdNum(String idNum) {
        this.idNum = idNum;
    }

    public String getAcctNbr() {
        return acctNbr;
    }

    public void setAcctNbr(String acctNbr) {
        this.acctNbr = acctNbr;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getTaskAmt1() {
        return taskAmt1;
    }

    public void setTaskAmt1(BigDecimal taskAmt1) {
        this.taskAmt1 = taskAmt1;
    }

    public BigDecimal getTaskAmt2() {
        return taskAmt2;
    }

    public void setTaskAmt2(BigDecimal taskAmt2) {
        this.taskAmt2 = taskAmt2;
    }

    public BigDecimal getTaskAmt3() {
        return taskAmt3;
    }

    public void setTaskAmt3(BigDecimal taskAmt3) {
        this.taskAmt3 = taskAmt3;
    }

    public Date getLastDLQDate() {
        return lastDLQDate;
    }

    public void setLastDLQDate(Date lastDLQDate) {
        this.lastDLQDate = lastDLQDate;
    }

    public String getAgentNo() {
        return agentNo;
    }

    public void setAgentNo(String agentNo) {
        this.agentNo = agentNo;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getYzqx() {
        return yzqx;
    }

    public void setYzqx(String yzqx) {
        this.yzqx = yzqx;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getAcctEntityId() {
        return acctEntityId;
    }

    public void setAcctEntityId(String acctEntityId) {
        this.acctEntityId = acctEntityId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getCasSat() {
        return casSat;
    }

    public void setCasSat(String casSat) {
        this.casSat = casSat;
    }

    public String getActSat() {
        return actSat;
    }

    public void setActSat(String actSat) {
        this.actSat = actSat;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
