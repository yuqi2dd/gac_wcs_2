package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_PROLONG")
public class AgentProlong {

    @Id
    @Column(name = "SEQ")
    private Integer seq;

    @Column(name = "FILE_ID", length = 80)
    private String fileId;

    @Column(name = "DAYS")
    private Integer days;

    @Column(name = "OPERATOR", length = 10)
    private String operator;

    @Column(name = "OP_TYPE", length = 1)
    private String opType;

    @Temporal(TemporalType.DATE)
    @Column(name = "OP_TIME")
    private Date opTime;

    @Column(name = "AGENT_CASE_ID", nullable = false)
    private Integer agentCase;

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getOpType() {
        return opType;
    }

    public void setOpType(String opType) {
        this.opType = opType;
    }

    public Date getOpTime() {
        return opTime;
    }

    public void setOpTime(Date opTime) {
        this.opTime = opTime;
    }

    public Integer getAgentCase() {
        return agentCase;
    }

    public void setAgentCase(Integer agentCase) {
        this.agentCase = agentCase;
    }
}
