package net.atos.wcs.entity.requestStatusCode;
// default package

import java.util.Date;


/**
 * RequestStatusCodeId entity. @author MyEclipse Persistence Tools
 */

public class RequestStatusCode  implements java.io.Serializable {


    // Fields    

     private String requestStatusCde;
     private String requestStatusDsc;
     private String activateInd;
     private String sysInd;
     private String smsStatusCde;
     private String pmsStatusCde;
     private String requestStatusDscLocal;
     private String sourceCode;
     private Date etlDate;


    // Constructors

    /** default constructor */

    public String getRequestStatusCde() {
        return this.requestStatusCde;
    }
    
    public void setRequestStatusCde(String requestStatusCde) {
        this.requestStatusCde = requestStatusCde;
    }

    public String getRequestStatusDsc() {
        return this.requestStatusDsc;
    }
    
    public void setRequestStatusDsc(String requestStatusDsc) {
        this.requestStatusDsc = requestStatusDsc;
    }

    public String getActivateInd() {
        return this.activateInd;
    }
    
    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getSysInd() {
        return this.sysInd;
    }
    
    public void setSysInd(String sysInd) {
        this.sysInd = sysInd;
    }

    public String getSmsStatusCde() {
        return this.smsStatusCde;
    }
    
    public void setSmsStatusCde(String smsStatusCde) {
        this.smsStatusCde = smsStatusCde;
    }

    public String getPmsStatusCde() {
        return this.pmsStatusCde;
    }
    
    public void setPmsStatusCde(String pmsStatusCde) {
        this.pmsStatusCde = pmsStatusCde;
    }

    public String getRequestStatusDscLocal() {
        return this.requestStatusDscLocal;
    }
    
    public void setRequestStatusDscLocal(String requestStatusDscLocal) {
        this.requestStatusDscLocal = requestStatusDscLocal;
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

}