package com.worldline.wcs.base.jpa.wcsaddress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_WCS_CUSTOMER_ADDRESS_INFO")
public class BdWcsCustomerAddressInfo {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "BUSINESS_PARTNER_ID", length = 20)
    private String businessPartnerId;

    @Column(name = "BUSINESS_PARTNER_NAME")
    private String businessPartnerName;

    @Column(name = "BUSINESS_PARTNER_ROLE", length = 20)
    private String businessPartnerRole;

    @Column(name = "BUSINESS_PARTNER_ROLE_CDE", length = 5)
    private String businessPartnerRoleCde;

    @Column(name = "ADDRESS_TYPE", length = 50)
    private String addressType;

    @Column(name = "ADDRESS_DETAIL")
    private String addressDetail;

    @Column(name = "MSG_SOURCE", length = 3)
    private String msgSource;

    @Column(name = "POST_CDE", length = 20)
    private String postCde;

    @Column(name = "ADDRESS_TYPE_CDE", length = 5)
    private String addressTypeCde;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "STATE_DSC")
    private String stateDsc;

    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Column(name = "CITY_DSC")
    private String cityDsc;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @Column(name = "UPDATE_TIME", length = 25)
    private String updateTime;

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

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(String businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getBusinessPartnerName() {
        return businessPartnerName;
    }

    public void setBusinessPartnerName(String businessPartnerName) {
        this.businessPartnerName = businessPartnerName;
    }

    public String getBusinessPartnerRole() {
        return businessPartnerRole;
    }

    public void setBusinessPartnerRole(String businessPartnerRole) {
        this.businessPartnerRole = businessPartnerRole;
    }

    public String getBusinessPartnerRoleCde() {
        return businessPartnerRoleCde;
    }

    public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
        this.businessPartnerRoleCde = businessPartnerRoleCde;
    }

    public String getAddressType() {
        return addressType;
    }

    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }

    public String getAddressDetail() {
        return addressDetail;
    }

    public void setAddressDetail(String addressDetail) {
        this.addressDetail = addressDetail;
    }

    public String getMsgSource() {
        return msgSource;
    }

    public void setMsgSource(String msgSource) {
        this.msgSource = msgSource;
    }

    public String getPostCde() {
        return postCde;
    }

    public void setPostCde(String postCde) {
        this.postCde = postCde;
    }

    public String getAddressTypeCde() {
        return addressTypeCde;
    }

    public void setAddressTypeCde(String addressTypeCde) {
        this.addressTypeCde = addressTypeCde;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }

    public String getStateDsc() {
        return stateDsc;
    }

    public void setStateDsc(String stateDsc) {
        this.stateDsc = stateDsc;
    }

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getCityDsc() {
        return cityDsc;
    }

    public void setCityDsc(String cityDsc) {
        this.cityDsc = cityDsc;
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
