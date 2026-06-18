package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_AGENT_COMMISSION")
public class AgentCommission {

    @Id
    @Column(name = "SEQ", length = 32)
    private String seq;

    @Column(name = "COMPANY_ID", length = 32)
    private String companyId;

@Column(name = "SETTLEMENT_AMT")
    private Double settlementAmt;

    @Column(name = "SETTLEMENT_MONTH", length = 32)
    private String settlementMonth;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DT")
    private Date createDt;

    @Column(name = "CREATE_USER", length = 32)
    private String createUser;

    @Column(name = "ATMT_NAME", length = 64)
    private String atmtName;

    @Column(name = "ATMT_LOCATION", length = 128)
    private String atmtLocation;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public Double getSettlementAmt() {
        return settlementAmt;
    }

    public void setSettlementAmt(Double settlementAmt) {
        this.settlementAmt = settlementAmt;
    }

    public String getSettlementMonth() {
        return settlementMonth;
    }

    public void setSettlementMonth(String settlementMonth) {
        this.settlementMonth = settlementMonth;
    }

    public Date getCreateDt() {
        return createDt;
    }

    public void setCreateDt(Date createDt) {
        this.createDt = createDt;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getAtmtName() {
        return atmtName;
    }

    public void setAtmtName(String atmtName) {
        this.atmtName = atmtName;
    }

    public String getAtmtLocation() {
        return atmtLocation;
    }

    public void setAtmtLocation(String atmtLocation) {
        this.atmtLocation = atmtLocation;
    }
}
