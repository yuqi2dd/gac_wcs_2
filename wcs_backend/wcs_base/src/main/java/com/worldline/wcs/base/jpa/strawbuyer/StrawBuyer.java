package com.worldline.wcs.base.jpa.strawbuyer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_STRAW_BUYER")
public class StrawBuyer {

    @Id
    @Column(name = "STRAWBUYER_ID", length = 32)
    private String strawbuyerId;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "HAS_STRAWBUYER", length = 1)
    private String hasStrawbuyer;

    @Column(name = "STRAWBUYER_NAME", length = 100)
    private String strawbuyerName;

    @Column(name = "STRAWBUYER_ID_NUMBER", length = 20)
    private String strawbuyerIdNumber;

    @Column(name = "STRAWBUYER_CONTACT_PHONE", length = 20)
    private String strawbuyerContactPhone;

    @Column(name = "STRAWBUYER_RESIDENTIAL_ADDRESS", length = 300)
    private String strawbuyerResidentialAddress;

    @Column(name = "STRAWBUYER_WORK_ADDRESS", length = 300)
    private String strawbuyerWorkAddress;

    @Column(name = "STRAWBUYER_UNIT_ADDRESS", length = 300)
    private String strawbuyerUnitAddress;

    public String getStrawbuyerId() {
        return strawbuyerId;
    }

    public void setStrawbuyerId(String strawbuyerId) {
        this.strawbuyerId = strawbuyerId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getHasStrawbuyer() {
        return hasStrawbuyer;
    }

    public void setHasStrawbuyer(String hasStrawbuyer) {
        this.hasStrawbuyer = hasStrawbuyer;
    }

    public String getStrawbuyerName() {
        return strawbuyerName;
    }

    public void setStrawbuyerName(String strawbuyerName) {
        this.strawbuyerName = strawbuyerName;
    }

    public String getStrawbuyerIdNumber() {
        return strawbuyerIdNumber;
    }

    public void setStrawbuyerIdNumber(String strawbuyerIdNumber) {
        this.strawbuyerIdNumber = strawbuyerIdNumber;
    }

    public String getStrawbuyerContactPhone() {
        return strawbuyerContactPhone;
    }

    public void setStrawbuyerContactPhone(String strawbuyerContactPhone) {
        this.strawbuyerContactPhone = strawbuyerContactPhone;
    }

    public String getStrawbuyerResidentialAddress() {
        return strawbuyerResidentialAddress;
    }

    public void setStrawbuyerResidentialAddress(String strawbuyerResidentialAddress) {
        this.strawbuyerResidentialAddress = strawbuyerResidentialAddress;
    }

    public String getStrawbuyerWorkAddress() {
        return strawbuyerWorkAddress;
    }

    public void setStrawbuyerWorkAddress(String strawbuyerWorkAddress) {
        this.strawbuyerWorkAddress = strawbuyerWorkAddress;
    }

    public String getStrawbuyerUnitAddress() {
        return strawbuyerUnitAddress;
    }

    public void setStrawbuyerUnitAddress(String strawbuyerUnitAddress) {
        this.strawbuyerUnitAddress = strawbuyerUnitAddress;
    }
}
