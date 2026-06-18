package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_ORG")
public class Org {

    @Id
    @Column(name = "ORG_ID", length = 10)
    private String orgId;

    @Column(name = "ORG_NAME", nullable = false, length = 60)
    private String orgName;

    @Column(name = "ORG_NAME_EN", length = 60)
    private String orgNameEn;

    @Column(name = "ORG_DESC", length = 90)
    private String orgDesc;

    @Column(name = "ORG_DESC_EN", length = 90)
    private String orgDescEn;

    @Column(name = "PARENT_ORG_ID", nullable = false, length = 10)
    private String parentOrgId;

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getOrgNameEn() {
        return orgNameEn;
    }

    public void setOrgNameEn(String orgNameEn) {
        this.orgNameEn = orgNameEn;
    }

    public String getOrgDesc() {
        return orgDesc;
    }

    public void setOrgDesc(String orgDesc) {
        this.orgDesc = orgDesc;
    }

    public String getOrgDescEn() {
        return orgDescEn;
    }

    public void setOrgDescEn(String orgDescEn) {
        this.orgDescEn = orgDescEn;
    }

    public String getParentOrgId() {
        return parentOrgId;
    }

    public void setParentOrgId(String parentOrgId) {
        this.parentOrgId = parentOrgId;
    }
}
