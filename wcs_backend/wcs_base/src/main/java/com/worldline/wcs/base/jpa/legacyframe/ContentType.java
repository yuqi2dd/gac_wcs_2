package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CONTENT_TYPE")
public class ContentType {

    @Id
    @Column(name = "CONTENT_TYPE_ID", length = 4)
    private String contentTypeId;

    @Column(name = "CONTENT_TYPE_NAME", length = 60)
    private String contentTypeName;

    @Column(name = "CONTENT_TYPE_NAME_EN", length = 60)
    private String contentTypeNameEn;

    @Column(name = "CONTENT_TYPE_DESCRIPTION", length = 150)
    private String contentTypeDescription;

    @Column(name = "CONTENT_TYPE_DESCRIPTION_EN", length = 150)
    private String contentTypeDescriptionEn;

    @Column(name = "ISXML", nullable = false, length = 1)
    private String isxml;

    public String getContentTypeId() {
        return contentTypeId;
    }

    public void setContentTypeId(String contentTypeId) {
        this.contentTypeId = contentTypeId;
    }

    public String getContentTypeName() {
        return contentTypeName;
    }

    public void setContentTypeName(String contentTypeName) {
        this.contentTypeName = contentTypeName;
    }

    public String getContentTypeNameEn() {
        return contentTypeNameEn;
    }

    public void setContentTypeNameEn(String contentTypeNameEn) {
        this.contentTypeNameEn = contentTypeNameEn;
    }

    public String getContentTypeDescription() {
        return contentTypeDescription;
    }

    public void setContentTypeDescription(String contentTypeDescription) {
        this.contentTypeDescription = contentTypeDescription;
    }

    public String getContentTypeDescriptionEn() {
        return contentTypeDescriptionEn;
    }

    public void setContentTypeDescriptionEn(String contentTypeDescriptionEn) {
        this.contentTypeDescriptionEn = contentTypeDescriptionEn;
    }

    public String getIsxml() {
        return isxml;
    }

    public void setIsxml(String isxml) {
        this.isxml = isxml;
    }
}
