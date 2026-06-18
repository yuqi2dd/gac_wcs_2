package com.worldline.wcs.base.jpa.cmsvalidate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_CMS_CUSTOMER_VALIDATE")
public class CustomerValidate {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "BUSINESS_PARTNER_ID", length = 20)
    private String businessPartnerId;

    @Column(name = "BUSINESS_PARTNER_ROLE_CDE", length = 5)
    private String businessPartnerRoleCde;

    @Column(name = "PHONE_TYPE_CDE", length = 5)
    private String phoneTypeCde;

    @Column(name = "IS_VALIDATE", length = 1)
    private String isValidate;

    @Column(name = "IS_SMS_DEFAULT", length = 1)
    private String isSmsDefault;

    @Column(name = "PHONE_SEQ", length = 5)
    private String phoneSeq;

    @Column(name = "ADDRESS_TYPE_CDE", length = 5)
    private String addressTypeCde;

    @Column(name = "ADDRESS_SEQ", length = 5)
    private String addressSeq;

    @Column(name = "EMAIL_SEQ", length = 5)
    private String emailSeq;

    @Column(name = "EMAIL_TYPE_CDE", length = 5)
    private String emailTypeCde;

    @Column(name = "DEFAUTL_PHONE_NO", length = 50)
    private String defautlPhoneNo;

    @Column(name = "IS_MAILING_DEFAULT", length = 1)
    private String isMailingDefault;

    @Column(name = "DEFAUTL_ADDRESS_DETAIL", length = 255)
    private String defautlAddressDetail;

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

    public String getBusinessPartnerRoleCde() {
        return businessPartnerRoleCde;
    }

    public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
        this.businessPartnerRoleCde = businessPartnerRoleCde;
    }

    public String getPhoneTypeCde() {
        return phoneTypeCde;
    }

    public void setPhoneTypeCde(String phoneTypeCde) {
        this.phoneTypeCde = phoneTypeCde;
    }

    public String getIsValidate() {
        return isValidate;
    }

    public void setIsValidate(String isValidate) {
        this.isValidate = isValidate;
    }

    public String getIsSmsDefault() {
        return isSmsDefault;
    }

    public void setIsSmsDefault(String isSmsDefault) {
        this.isSmsDefault = isSmsDefault;
    }

    public String getPhoneSeq() {
        return phoneSeq;
    }

    public void setPhoneSeq(String phoneSeq) {
        this.phoneSeq = phoneSeq;
    }

    public String getAddressTypeCde() {
        return addressTypeCde;
    }

    public void setAddressTypeCde(String addressTypeCde) {
        this.addressTypeCde = addressTypeCde;
    }

    public String getAddressSeq() {
        return addressSeq;
    }

    public void setAddressSeq(String addressSeq) {
        this.addressSeq = addressSeq;
    }

    public String getEmailSeq() {
        return emailSeq;
    }

    public void setEmailSeq(String emailSeq) {
        this.emailSeq = emailSeq;
    }

    public String getEmailTypeCde() {
        return emailTypeCde;
    }

    public void setEmailTypeCde(String emailTypeCde) {
        this.emailTypeCde = emailTypeCde;
    }

    public String getDefautlPhoneNo() {
        return defautlPhoneNo;
    }

    public void setDefautlPhoneNo(String defautlPhoneNo) {
        this.defautlPhoneNo = defautlPhoneNo;
    }

    public String getIsMailingDefault() {
        return isMailingDefault;
    }

    public void setIsMailingDefault(String isMailingDefault) {
        this.isMailingDefault = isMailingDefault;
    }

    public String getDefautlAddressDetail() {
        return defautlAddressDetail;
    }

    public void setDefautlAddressDetail(String defautlAddressDetail) {
        this.defautlAddressDetail = defautlAddressDetail;
    }
}
