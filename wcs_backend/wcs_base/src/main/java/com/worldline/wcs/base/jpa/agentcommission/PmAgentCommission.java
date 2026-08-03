package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 外包佣金结算实体，对应表 {@code PM_AGENT_COMMISSION}。
 * <p>
 * 保存外包公司按月结算的佣金与回款金额，供只读查询页面展示。
 */
@Entity
@Table(name = "PM_AGENT_COMMISSION")
public class PmAgentCommission {

    @Id
    @Column(name = "SEQ", length = 32)
    private String seq;

    @Column(name = "AGENT_ID", length = 10)
    private String agentId;

    @Column(name = "COMMISSION_MONTH", length = 32)
    private String commissionMonth;

@Column(name = "COMMISSION")
    private Double commission;

@Column(name = "COLLECTION_AMT")
    private Double collectionAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "STAT_DT")
    private Date statDt;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getCommissionMonth() {
        return commissionMonth;
    }

    public void setCommissionMonth(String commissionMonth) {
        this.commissionMonth = commissionMonth;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }

    public Double getCollectionAmt() {
        return collectionAmt;
    }

    public void setCollectionAmt(Double collectionAmt) {
        this.collectionAmt = collectionAmt;
    }

    public Date getStatDt() {
        return statDt;
    }

    public void setStatDt(Date statDt) {
        this.statDt = statDt;
    }
}
