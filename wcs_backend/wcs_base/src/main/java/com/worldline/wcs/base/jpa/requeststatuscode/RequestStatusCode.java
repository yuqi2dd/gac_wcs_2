package com.worldline.wcs.base.jpa.requeststatuscode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "REQUEST_STATUS_CODE")
public class RequestStatusCode {

    @Id
    @Column(name = "REQUEST_STATUS_CDE", length = 5)
    private String requestStatusCde;

    @Column(name = "REQUEST_STATUS_DSC", length = 50)
    private String requestStatusDsc;

    @Column(name = "ACTIVATE_IND", length = 1)
    private String activateInd;

    @Column(name = "SYS_IND", length = 1)
    private String sysInd;

    @Column(name = "SMS_STATUS_CDE", length = 5)
    private String smsStatusCde;

    @Column(name = "PMS_STATUS_CDE", length = 5)
    private String pmsStatusCde;

    @Column(name = "REQUEST_STATUS_DSC_LOCAL", length = 50)
    private String requestStatusDscLocal;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getRequestStatusCde() {
        return requestStatusCde;
    }

    public void setRequestStatusCde(String requestStatusCde) {
        this.requestStatusCde = requestStatusCde;
    }

    public String getRequestStatusDsc() {
        return requestStatusDsc;
    }

    public void setRequestStatusDsc(String requestStatusDsc) {
        this.requestStatusDsc = requestStatusDsc;
    }

    public String getActivateInd() {
        return activateInd;
    }

    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getSysInd() {
        return sysInd;
    }

    public void setSysInd(String sysInd) {
        this.sysInd = sysInd;
    }

    public String getSmsStatusCde() {
        return smsStatusCde;
    }

    public void setSmsStatusCde(String smsStatusCde) {
        this.smsStatusCde = smsStatusCde;
    }

    public String getPmsStatusCde() {
        return pmsStatusCde;
    }

    public void setPmsStatusCde(String pmsStatusCde) {
        this.pmsStatusCde = pmsStatusCde;
    }

    public String getRequestStatusDscLocal() {
        return requestStatusDscLocal;
    }

    public void setRequestStatusDscLocal(String requestStatusDscLocal) {
        this.requestStatusDscLocal = requestStatusDscLocal;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
