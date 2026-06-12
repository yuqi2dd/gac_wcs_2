package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * BpEmail entity. @author MyEclipse Persistence Tools
 */
public class GacBpEmail implements java.io.Serializable {

    // Fields
    private long businessPartnerId;
    private long emailSeq;
    private String emailAdd;
    private Date executionDte;
    private String insertedBy;
    private String sourceCode;
    private Date etlDate;

    // Constructors

    /** default constructor */
    public GacBpEmail() {
    }

    /** minimal constructor */
    public GacBpEmail(long businessPartnerId, long emailSeq) {
        this.businessPartnerId = businessPartnerId;
        this.emailSeq = emailSeq;
    }

    /** full constructor */
    public GacBpEmail(long businessPartnerId, long emailSeq, String emailAdd, Date executionDte, 
                      String insertedBy, String sourceCode, Date etlDate) {
        this.businessPartnerId = businessPartnerId;
        this.emailSeq = emailSeq;
        this.emailAdd = emailAdd;
        this.executionDte = executionDte;
        this.insertedBy = insertedBy;
        this.sourceCode = sourceCode;
        this.etlDate = etlDate;
    }

    // Property accessors

    public long getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public long getEmailSeq() {
        return this.emailSeq;
    }

    public void setEmailSeq(long emailSeq) {
        this.emailSeq = emailSeq;
    }

    public String getEmailAdd() {
        return this.emailAdd;
    }

    public void setEmailAdd(String emailAdd) {
        this.emailAdd = emailAdd;
    }

    public Date getExecutionDte() {
        return this.executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return this.insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getSourceCode() {
        return this.sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return this.etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpEmail)) return false;
        GacBpEmail castOther = (GacBpEmail) other;
        
        return (this.getBusinessPartnerId() == castOther.getBusinessPartnerId()) &&
               (this.getEmailSeq() == castOther.getEmailSeq());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBusinessPartnerId();
        result = 37 * result + (int) this.getEmailSeq();
        return result;
    }

    @Override
    public String toString() {
        return "GacBpEmail{" +
                "businessPartnerId=" + businessPartnerId +
                ", emailSeq=" + emailSeq +
                ", emailAdd='" + emailAdd + '\'' +
                ", executionDte=" + executionDte +
                ", insertedBy='" + insertedBy + '\'' +
                ", sourceCode='" + sourceCode + '\'' +
                ", etlDate=" + etlDate +
                '}';
    }
}
