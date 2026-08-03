package com.worldline.wcs.base.jpa.agentrate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 外包公司基础信息实体，映射表 BD_AGENT_INFOMATION。
 * <p>
 * 同时被外包公司信息管理与外包公司费率等业务复用。
 */
@Entity
@Table(name = "BD_AGENT_INFOMATION")
public class AgentInfo {

    @Id
    @Column(name = "AGENT_ID", nullable = false, length = 10)
    private String agentId;

    @Column(name = "AGENT_NAME", length = 255)
    private String agentName;

    @Column(name = "AGENT_TYPE", length = 50)
    private String agentType;

    @Column(name = "PARTNER_SHIP", length = 50)
    private String partnerShip;

    @Temporal(TemporalType.DATE)
    @Column(name = "partner_Start_Date")
    private Date partnerStartDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "partner_End_Date")
    private Date partnerEndDate;

    @Column(name = "AREA", length = 50)
    private String area;

    @Column(name = "STATE", length = 50)
    private String state;

    @Column(name = "CITY", length = 50)
    private String city;

    @Column(name = "PHONE", length = 50)
    private String phone;

    @Column(name = "CONTACT_PERSON", length = 255)
    private String contactPerson;

    @Column(name = "DIRECTOR", length = 255)
    private String director;

    @Column(name = "DIRECTOR_PHONE", length = 255)
    private String directorPhone;

    @Column(name = "CURRENT_PARTNER", length = 255)
    private String currentPartner;

    @Column(name = "ADVANTAGE_REGIONAL", length = 255)
    private String advantageRegional;

    @Column(name = "SKILLED", length = 255)
    private String skilled;

    @Column(name = "IS_INTRODUCER", length = 255)
    private String isIntroducer;

    @Column(name = "EVALUATE", length = 255)
    private String evaluate;

    @Column(name = "REMARK", length = 255)
    private String remark;

    @Column(name = "SHORT_NAME", length = 8)
    private String shortName;

    @Column(name = "POSITION_ID", length = 50)
    private String positionId;

    @Column(name = "IS_KEY", length = 1)
    private String isKey;

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getAgentType() {
        return agentType;
    }

    public void setAgentType(String agentType) {
        this.agentType = agentType;
    }

    public String getPartnerShip() {
        return partnerShip;
    }

    public void setPartnerShip(String partnerShip) {
        this.partnerShip = partnerShip;
    }

    public Date getPartnerStartDate() {
        return partnerStartDate;
    }

    public void setPartnerStartDate(Date partnerStartDate) {
        this.partnerStartDate = partnerStartDate;
    }

    public Date getPartnerEndDate() {
        return partnerEndDate;
    }

    public void setPartnerEndDate(Date partnerEndDate) {
        this.partnerEndDate = partnerEndDate;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getDirectorPhone() {
        return directorPhone;
    }

    public void setDirectorPhone(String directorPhone) {
        this.directorPhone = directorPhone;
    }

    public String getCurrentPartner() {
        return currentPartner;
    }

    public void setCurrentPartner(String currentPartner) {
        this.currentPartner = currentPartner;
    }

    public String getAdvantageRegional() {
        return advantageRegional;
    }

    public void setAdvantageRegional(String advantageRegional) {
        this.advantageRegional = advantageRegional;
    }

    public String getSkilled() {
        return skilled;
    }

    public void setSkilled(String skilled) {
        this.skilled = skilled;
    }

    public String getIsIntroducer() {
        return isIntroducer;
    }

    public void setIsIntroducer(String isIntroducer) {
        this.isIntroducer = isIntroducer;
    }

    public String getEvaluate() {
        return evaluate;
    }

    public void setEvaluate(String evaluate) {
        this.evaluate = evaluate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getIsKey() {
        return isKey;
    }

    public void setIsKey(String isKey) {
        this.isKey = isKey;
    }
}
