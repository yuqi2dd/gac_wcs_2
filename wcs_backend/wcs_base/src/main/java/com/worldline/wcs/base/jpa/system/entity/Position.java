package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_POSITION")
public class Position {

    @Id
    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "PARENT_POSITION_ID")
    private String parentPositionId;

    @Column(name = "ORG_ID")
    private String orgId;

    @Column(name = "POSITION_NAME")
    private String positionName;

    @Column(name = "POSITION_NAME_EN")
    private String positionNameEn;

    @Column(name = "POSITION_DESC")
    private String positionDesc;

    @Column(name = "POSITION_DESC_EN")
    private String positionDescEn;

    @Column(name = "ASSIGN_PATTERN")
    private String assignPattern;

    @Column(name = "PHASE")
    private String phase;

    @Column(name = "REGION")
    private String region;

    @Column(name = "LM_DELEG_ORG_NAME")
    private String lmDelegOrgName;

    @Column(name = "LM_DELEG_ORG_PHONE")
    private String lmDelegOrgPhone;

    @Column(name = "LM_DELEG_ORG_CONTACT")
    private String lmDelegOrgContact;

    @Column(name = "IS_OUTSOURCE")
    private String isOutsource;

    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
    public String getParentPositionId() { return parentPositionId; }
    public void setParentPositionId(String parentPositionId) { this.parentPositionId = parentPositionId; }
    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }
    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getPositionNameEn() { return positionNameEn; }
    public void setPositionNameEn(String positionNameEn) { this.positionNameEn = positionNameEn; }
    public String getPositionDesc() { return positionDesc; }
    public void setPositionDesc(String positionDesc) { this.positionDesc = positionDesc; }
    public String getPositionDescEn() { return positionDescEn; }
    public void setPositionDescEn(String positionDescEn) { this.positionDescEn = positionDescEn; }
    public String getAssignPattern() { return assignPattern; }
    public void setAssignPattern(String assignPattern) { this.assignPattern = assignPattern; }
    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getLmDelegOrgName() { return lmDelegOrgName; }
    public void setLmDelegOrgName(String lmDelegOrgName) { this.lmDelegOrgName = lmDelegOrgName; }
    public String getLmDelegOrgPhone() { return lmDelegOrgPhone; }
    public void setLmDelegOrgPhone(String lmDelegOrgPhone) { this.lmDelegOrgPhone = lmDelegOrgPhone; }
    public String getLmDelegOrgContact() { return lmDelegOrgContact; }
    public void setLmDelegOrgContact(String lmDelegOrgContact) { this.lmDelegOrgContact = lmDelegOrgContact; }
    public String getIsOutsource() { return isOutsource; }
    public void setIsOutsource(String isOutsource) { this.isOutsource = isOutsource; }
}
