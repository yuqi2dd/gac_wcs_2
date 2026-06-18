package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CONTENT")
public class Content {

    @Id
    @Column(name = "CONTENT_ID")
    private Integer contentId;

    @Column(name = "CONTENT_DOCUMENT")
    private String contentDocument;

    @Column(name = "CONTENT_TYPE_ID", nullable = false, length = 4)
    private String contentType;

    public Integer getContentId() {
        return contentId;
    }

    public void setContentId(Integer contentId) {
        this.contentId = contentId;
    }

    public String getContentDocument() {
        return contentDocument;
    }

    public void setContentDocument(String contentDocument) {
        this.contentDocument = contentDocument;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
