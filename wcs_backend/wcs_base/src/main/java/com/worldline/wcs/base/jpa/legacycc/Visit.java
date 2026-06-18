package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_VISIT")
public class Visit {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "CASEID", length = 20)
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VPDTE")
    private Date vpdte;

    @Column(name = "STAGE", length = 1)
    private String stage;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VDTE")
    private Date vdte;

    @Column(name = "VUSERID")
    private String vuserid;

    @Column(name = "VADDRTYP", length = 1)
    private String vaddrtyp;

    @Column(name = "VCUSTTYP", length = 1)
    private String vcusttyp;

    @Column(name = "VRESULT", length = 1)
    private String vresult;

    @Column(name = "PHOTOFLAG", length = 1)
    private String photoflag;

    @Column(name = "RECORDFLAG", length = 1)
    private String recordflag;

    @Column(name = "VCONTENT", length = 200)
    private String vcontent;

    @Column(name = "DESCRIPTION", length = 200)
    private String description;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATEDDTE", nullable = false)
    private Date createddte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LASTMODIFIEDDTE", nullable = false)
    private Date lastmodifieddte;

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

    public Date getVpdte() {
        return vpdte;
    }

    public void setVpdte(Date vpdte) {
        this.vpdte = vpdte;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Date getVdte() {
        return vdte;
    }

    public void setVdte(Date vdte) {
        this.vdte = vdte;
    }

    public String getVuserid() {
        return vuserid;
    }

    public void setVuserid(String vuserid) {
        this.vuserid = vuserid;
    }

    public String getVaddrtyp() {
        return vaddrtyp;
    }

    public void setVaddrtyp(String vaddrtyp) {
        this.vaddrtyp = vaddrtyp;
    }

    public String getVcusttyp() {
        return vcusttyp;
    }

    public void setVcusttyp(String vcusttyp) {
        this.vcusttyp = vcusttyp;
    }

    public String getVresult() {
        return vresult;
    }

    public void setVresult(String vresult) {
        this.vresult = vresult;
    }

    public String getPhotoflag() {
        return photoflag;
    }

    public void setPhotoflag(String photoflag) {
        this.photoflag = photoflag;
    }

    public String getRecordflag() {
        return recordflag;
    }

    public void setRecordflag(String recordflag) {
        this.recordflag = recordflag;
    }

    public String getVcontent() {
        return vcontent;
    }

    public void setVcontent(String vcontent) {
        this.vcontent = vcontent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreateddte() {
        return createddte;
    }

    public void setCreateddte(Date createddte) {
        this.createddte = createddte;
    }

    public Date getLastmodifieddte() {
        return lastmodifieddte;
    }

    public void setLastmodifieddte(Date lastmodifieddte) {
        this.lastmodifieddte = lastmodifieddte;
    }
}
