package com.worldline.wcs.base.jpa.wcsphone;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_WCS_CUSTOMER_PHONE_INFO")
public class BdWcsCustomerPhoneInfo {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "BUSINESS_PARTNER_NAME")
    private String businessPartnerName;

    @Column(name = "BUSINESS_PARTNER_ROLE_CDE", length = 5)
    private String businessPartnerRoleCde;

    @Column(name = "BUSINESS_PARTNER_ROLE", length = 20)
    private String businessPartnerRole;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "PHONE_TYPE")
    private String phoneType;

    @Column(name = "PHONE_NBR", length = 20)
    private String phoneNbr;

    @Column(name = "PHONE_TYPE_CDE", length = 5)
    private String phoneTypeCde;

    @Column(name = "AREA_CODE")
    private String areaCode;

    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @Column(name = "UPDATE_TIME", length = 25)
    private String updateTime;

    @Column(name = "OTHER_PHONE_NBR", length = 20)
    private String otherPhoneNbr;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "DESCRIPTION")
    private String description;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getBusinessPartnerName() {
        return businessPartnerName;
    }

    public void setBusinessPartnerName(String businessPartnerName) {
        this.businessPartnerName = businessPartnerName;
    }

    public String getBusinessPartnerRoleCde() {
        return businessPartnerRoleCde;
    }

    public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
        this.businessPartnerRoleCde = businessPartnerRoleCde;
    }

    public String getBusinessPartnerRole() {
        return businessPartnerRole;
    }

    public void setBusinessPartnerRole(String businessPartnerRole) {
        this.businessPartnerRole = businessPartnerRole;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getPhoneType() {
        return phoneType;
    }

    public void setPhoneType(String phoneType) {
        this.phoneType = phoneType;
    }

    public String getPhoneNbr() {
        return phoneNbr;
    }

    public void setPhoneNbr(String phoneNbr) {
        this.phoneNbr = phoneNbr;
    }

    public String getPhoneTypeCde() {
        return phoneTypeCde;
    }

    public void setPhoneTypeCde(String phoneTypeCde) {
        this.phoneTypeCde = phoneTypeCde;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getOtherPhoneNbr() {
        return otherPhoneNbr;
    }

    public void setOtherPhoneNbr(String otherPhoneNbr) {
        this.otherPhoneNbr = otherPhoneNbr;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
