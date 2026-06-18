package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CONTENT_TEMPLATE")
public class ContentTemplate {

    @Id
    @Column(name = "CONTENT_TEMPLATE_ID", length = 8)
    private String contentTemplateId;

    @Column(name = "CONTENT_TEMPLATE_NAME", nullable = false, length = 60)
    private String contentTemplateName;

    @Column(name = "CONTENT_TEMPLATE_NAME_EN", length = 60)
    private String contentTemplateNameEn;

    @Column(name = "CONTENT_TEMPLATE_DOCUMENT")
    private String contentTemplateDocument;

    @Column(name = "CONTENT_TEMPLATE_DOCUMENT_EN")
    private String contentTemplateDocumentEn;

    @Column(name = "BIZ_TYPE", length = 5)
    private String bizType;

    @Column(name = "DISABLE_FLAG", length = 1)
    private String disableFlag;

    @Column(name = "CONTENT_TYPE_ID", nullable = false, length = 4)
    private String contentType;

    public String getContentTemplateId() {
        return contentTemplateId;
    }

    public void setContentTemplateId(String contentTemplateId) {
        this.contentTemplateId = contentTemplateId;
    }

    public String getContentTemplateName() {
        return contentTemplateName;
    }

    public void setContentTemplateName(String contentTemplateName) {
        this.contentTemplateName = contentTemplateName;
    }

    public String getContentTemplateNameEn() {
        return contentTemplateNameEn;
    }

    public void setContentTemplateNameEn(String contentTemplateNameEn) {
        this.contentTemplateNameEn = contentTemplateNameEn;
    }

    public String getContentTemplateDocument() {
        return contentTemplateDocument;
    }

    public void setContentTemplateDocument(String contentTemplateDocument) {
        this.contentTemplateDocument = contentTemplateDocument;
    }

    public String getContentTemplateDocumentEn() {
        return contentTemplateDocumentEn;
    }

    public void setContentTemplateDocumentEn(String contentTemplateDocumentEn) {
        this.contentTemplateDocumentEn = contentTemplateDocumentEn;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public String getDisableFlag() {
        return disableFlag;
    }

    public void setDisableFlag(String disableFlag) {
        this.disableFlag = disableFlag;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
