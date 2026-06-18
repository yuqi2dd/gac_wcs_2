package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "WCS_DEALER_DIM")
public class KcssDealer {

    @Id
    @Column(name = "DLR_ID")
    private Long dlrId;

    @Column(name = "DLR_NAME", length = 2000)
    private String dlrName;

    @Column(name = "UNIFIED_SOCIAL_CREDIT_CODE", length = 200)
    private String unifiedSocialCreditCode;

    @Column(name = "REGISTERED_ADDRESS", length = 2000)
    private String registeredAddress;

    @Column(name = "CONTACT_PHONE", length = 64)
    private String contactPhone;

    @Column(name = "CORPORATE_REPRESENTATIVE", length = 500)
    private String corporateRepresentative;

    @Column(name = "ID_NO", length = 200)
    private String idNo;

    @Column(name = "COR_CONTACT_PHONE", length = 64)
    private String corContactPhone;

    @Column(name = "NAME", length = 200)
    private String name;

    @Column(name = "GROUP_CODE", length = 64)
    private String groupCode;

    @Column(name = "DLR_CODE", length = 64)
    private String dlrCode;

    @Column(name = "DIST_NAME", length = 400)
    private String distName;

    @Column(name = "SURETY_BALANCE")
    private Double suretyBalance;

    public Long getDlrId() {
        return dlrId;
    }

    public void setDlrId(Long dlrId) {
        this.dlrId = dlrId;
    }

    public String getDlrName() {
        return dlrName;
    }

    public void setDlrName(String dlrName) {
        this.dlrName = dlrName;
    }

    public String getUnifiedSocialCreditCode() {
        return unifiedSocialCreditCode;
    }

    public void setUnifiedSocialCreditCode(String unifiedSocialCreditCode) {
        this.unifiedSocialCreditCode = unifiedSocialCreditCode;
    }

    public String getRegisteredAddress() {
        return registeredAddress;
    }

    public void setRegisteredAddress(String registeredAddress) {
        this.registeredAddress = registeredAddress;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getCorporateRepresentative() {
        return corporateRepresentative;
    }

    public void setCorporateRepresentative(String corporateRepresentative) {
        this.corporateRepresentative = corporateRepresentative;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getCorContactPhone() {
        return corContactPhone;
    }

    public void setCorContactPhone(String corContactPhone) {
        this.corContactPhone = corContactPhone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public String getDlrCode() {
        return dlrCode;
    }

    public void setDlrCode(String dlrCode) {
        this.dlrCode = dlrCode;
    }

    public String getDistName() {
        return distName;
    }

    public void setDistName(String distName) {
        this.distName = distName;
    }

    public Double getSuretyBalance() {
        return suretyBalance;
    }

    public void setSuretyBalance(Double suretyBalance) {
        this.suretyBalance = suretyBalance;
    }
}
