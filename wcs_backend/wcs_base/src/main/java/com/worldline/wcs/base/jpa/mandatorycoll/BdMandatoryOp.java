package com.worldline.wcs.base.jpa.mandatorycoll;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_MANDATORY_OP")
public class BdMandatoryOp {

    @Id
    @Column(name = "SEQ", length = 64)
    private String seq;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "OP_TYPE", length = 10)
    private String opType;

    @Column(name = "TAG_CODE", length = 20)
    private String tagCode;

    @Column(name = "OP_USER", length = 30)
    private String opUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OP_TIME")
    private Date opTime;

    @Column(name = "UNION_CERTIFICATE", length = 1024)
    private String unionCertificate;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getOpType() {
        return opType;
    }

    public void setOpType(String opType) {
        this.opType = opType;
    }

    public String getTagCode() {
        return tagCode;
    }

    public void setTagCode(String tagCode) {
        this.tagCode = tagCode;
    }

    public String getOpUser() {
        return opUser;
    }

    public void setOpUser(String opUser) {
        this.opUser = opUser;
    }

    public Date getOpTime() {
        return opTime;
    }

    public void setOpTime(Date opTime) {
        this.opTime = opTime;
    }

    public String getUnionCertificate() {
        return unionCertificate;
    }

    public void setUnionCertificate(String unionCertificate) {
        this.unionCertificate = unionCertificate;
    }
}
