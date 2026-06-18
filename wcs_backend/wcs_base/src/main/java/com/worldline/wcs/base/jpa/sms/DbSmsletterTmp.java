package com.worldline.wcs.base.jpa.sms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_SMSLETTER_TMP")
public class DbSmsletterTmp {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "CONTENT_TEMPLATE_ID", length = 16)
    private String contentTemplateId;

    @Column(name = "CONTENT_TEMPLATE_DOCUMENT", length = 2048)
    private String contentTemplateDocument;

    @Column(name = "TMPTYPE", length = 5)
    private String tmptype;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATETIME")
    private Date updatetime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getContentTemplateId() {
        return contentTemplateId;
    }

    public void setContentTemplateId(String contentTemplateId) {
        this.contentTemplateId = contentTemplateId;
    }

    public String getContentTemplateDocument() {
        return contentTemplateDocument;
    }

    public void setContentTemplateDocument(String contentTemplateDocument) {
        this.contentTemplateDocument = contentTemplateDocument;
    }

    public String getTmptype() {
        return tmptype;
    }

    public void setTmptype(String tmptype) {
        this.tmptype = tmptype;
    }

    public Date getUpdatetime() {
        return updatetime;
    }

    public void setUpdatetime(Date updatetime) {
        this.updatetime = updatetime;
    }
}
