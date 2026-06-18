package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TMP_TASK_AUTH")
public class TmpTaskTypeAuth {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "TASK_CATEGORY_ID", nullable = false)
    private String taskCategoryId;

    @Column(name = "TEMPLATE_ID", nullable = false)
    private String contentTemplateId;

    @Column(name = "CONTENT_TYPE_ID")
    private String contentTypeId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getContentTemplateId() {
        return contentTemplateId;
    }

    public void setContentTemplateId(String contentTemplateId) {
        this.contentTemplateId = contentTemplateId;
    }

    public String getContentTypeId() {
        return contentTypeId;
    }

    public void setContentTypeId(String contentTypeId) {
        this.contentTypeId = contentTypeId;
    }

}
