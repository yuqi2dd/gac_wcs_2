package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CONTENT_ENTITY")
public class ContentEntity {

    @Id
    @Column(name = "CONTENT_ID")
    private Integer contentId;

    @Column(name = "ENTITY_ID", nullable = false, length = 20)
    private String entityId;

    @Column(name = "ENTITY_TYPE", nullable = false, length = 50)
    private String entityType;

    public Integer getContentId() {
        return contentId;
    }

    public void setContentId(Integer contentId) {
        this.contentId = contentId;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
}
