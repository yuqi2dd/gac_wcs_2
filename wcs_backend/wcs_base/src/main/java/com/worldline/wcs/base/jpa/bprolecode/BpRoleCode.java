package com.worldline.wcs.base.jpa.bprolecode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BP_ROLE_CODE")
public class BpRoleCode {

    @Id
    @Column(name = "ROLE_CDE", length = 5)
    private String roleCde;

    @Column(name = "ROLE_DSC", length = 50)
    private String roleDsc;

    @Column(name = "SYS_IND", length = 1)
    private String sysInd;

    @Column(name = "ACTIVATE_IND", length = 1)
    private String activateInd;

    @Column(name = "BP_ROLE_STS", length = 1)
    private String bpRoleSts;

    @Column(name = "CAP_IND", length = 1)
    private String capInd;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getRoleCde() {
        return roleCde;
    }

    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public String getRoleDsc() {
        return roleDsc;
    }

    public void setRoleDsc(String roleDsc) {
        this.roleDsc = roleDsc;
    }

    public String getSysInd() {
        return sysInd;
    }

    public void setSysInd(String sysInd) {
        this.sysInd = sysInd;
    }

    public String getActivateInd() {
        return activateInd;
    }

    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getBpRoleSts() {
        return bpRoleSts;
    }

    public void setBpRoleSts(String bpRoleSts) {
        this.bpRoleSts = bpRoleSts;
    }

    public String getCapInd() {
        return capInd;
    }

    public void setCapInd(String capInd) {
        this.capInd = capInd;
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
