package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(KcssUgarantorOrgId.class)
@Table(name = "WCS_COLLATERAL_ENTERPRISE_DIM")
public class KcssUgarantorOrg {

    @Id
    @Column(name = "DLR_ID")
    private Long dlrId;

    @Id
    @Column(name = "UNIFIED_SOCIAL_CREDIT_CODE", nullable = false, length = 200)
    private String unifiedSocialCreditCode;

    @Column(name = "ENTERPRISE_NAME", length = 200)
    private String enterpriseName;

    @Column(name = "ADDRESS", length = 2000)
    private String address;

    @Column(name = "NAME", length = 200)
    private String name;

    @Column(name = "ID_NO", length = 200)
    private String idNo;

    @Column(name = "CONTACT_PHONE", length = 200)
    private String contactPhone;

    public Long getDlrId() {
        return dlrId;
    }

    public void setDlrId(Long dlrId) {
        this.dlrId = dlrId;
    }

    public String getUnifiedSocialCreditCode() {
        return unifiedSocialCreditCode;
    }

    public void setUnifiedSocialCreditCode(String unifiedSocialCreditCode) {
        this.unifiedSocialCreditCode = unifiedSocialCreditCode;
    }

    public String getEnterpriseName() {
        return enterpriseName;
    }

    public void setEnterpriseName(String enterpriseName) {
        this.enterpriseName = enterpriseName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
}
