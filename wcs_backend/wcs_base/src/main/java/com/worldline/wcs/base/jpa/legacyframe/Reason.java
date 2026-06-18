package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_REASON")
public class Reason {

    @Id
    @Column(name = "REASON_ID", length = 4)
    private String reasonId;

    @Column(name = "REASON_NAME", nullable = false, length = 60)
    private String reasonName;

    @Column(name = "REASON_NAME_EN", length = 60)
    private String reasonNameEn;

    @Column(name = "REASON_DESCRIPTION", length = 90)
    private String reasonDescription;

    @Column(name = "REASON_DESCRIPTION_EN", length = 90)
    private String reasonDescriptionEn;

    @Column(name = "REASON_CATEGORY", length = 60)
    private String reasonCategory;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getReasonId() {
        return reasonId;
    }

    public void setReasonId(String reasonId) {
        this.reasonId = reasonId;
    }

    public String getReasonName() {
        return reasonName;
    }

    public void setReasonName(String reasonName) {
        this.reasonName = reasonName;
    }

    public String getReasonNameEn() {
        return reasonNameEn;
    }

    public void setReasonNameEn(String reasonNameEn) {
        this.reasonNameEn = reasonNameEn;
    }

    public String getReasonDescription() {
        return reasonDescription;
    }

    public void setReasonDescription(String reasonDescription) {
        this.reasonDescription = reasonDescription;
    }

    public String getReasonDescriptionEn() {
        return reasonDescriptionEn;
    }

    public void setReasonDescriptionEn(String reasonDescriptionEn) {
        this.reasonDescriptionEn = reasonDescriptionEn;
    }

    public String getReasonCategory() {
        return reasonCategory;
    }

    public void setReasonCategory(String reasonCategory) {
        this.reasonCategory = reasonCategory;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
