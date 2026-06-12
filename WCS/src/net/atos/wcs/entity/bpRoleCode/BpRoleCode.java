package net.atos.wcs.entity.bpRoleCode;
// default package

import java.util.Date;


/**
 * BpRoleCodeId entity. @author MyEclipse Persistence Tools
 */

public class BpRoleCode  implements java.io.Serializable {


    // Fields    

     private String roleCde;
     private String roleDsc;
     private String sysInd;
     private String activateInd;
     private String bpRoleSts;
     private String capInd;
     private String sourceCode;
     private Date etlDate;

    public String getRoleCde() {
        return this.roleCde;
    }
    
    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public String getRoleDsc() {
        return this.roleDsc;
    }
    
    public void setRoleDsc(String roleDsc) {
        this.roleDsc = roleDsc;
    }

    public String getSysInd() {
        return this.sysInd;
    }
    
    public void setSysInd(String sysInd) {
        this.sysInd = sysInd;
    }

    public String getActivateInd() {
        return this.activateInd;
    }
    
    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getBpRoleSts() {
        return this.bpRoleSts;
    }
    
    public void setBpRoleSts(String bpRoleSts) {
        this.bpRoleSts = bpRoleSts;
    }

    public String getCapInd() {
        return this.capInd;
    }
    
    public void setCapInd(String capInd) {
        this.capInd = capInd;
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