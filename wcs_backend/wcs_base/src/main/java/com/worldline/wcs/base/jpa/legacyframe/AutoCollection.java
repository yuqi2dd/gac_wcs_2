package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_AUTO_COLLECTION")
public class AutoCollection {

    @Id
    @Column(name = "SEQ", length = 20)
    private String seq;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CASE_TYPE_ID", nullable = false, length = 4)
    private String caseTypeId;

    @Column(name = "TASK_ID", nullable = false, length = 20)
    private String taskId;

    @Column(name = "TASK_TYPE_ID", nullable = false, length = 10)
    private String taskTypeId;

    @Column(name = "CONTENT_TEMPLATE_ID", nullable = false, length = 8)
    private String contentTemplateId;

    @Column(name = "CONTENT_TYPE_ID", nullable = false, length = 4)
    private String contentTypeId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PREVIOUS_RUNTIME")
    private Date previousRuntime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NEXT_RUNTIME")
    private Date nextRuntime;

    @Column(name = "FREQUENCY")
    private Integer frequency;

    @Column(name = "CHANNEL_TYPE", nullable = false, length = 6)
    private String channelType;

    @Column(name = "STATUS", nullable = false, length = 1)
    private String status;

    @Column(name = "IS_FILTER", nullable = false, length = 1)
    private String isFilter;

    @Column(name = "IS_DELETE_AFTER_FIRE", nullable = true, length = 1)
    private String isDeleteAfterFire;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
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

    public Date getPreviousRuntime() {
        return previousRuntime;
    }

    public void setPreviousRuntime(Date previousRuntime) {
        this.previousRuntime = previousRuntime;
    }

    public Date getNextRuntime() {
        return nextRuntime;
    }

    public void setNextRuntime(Date nextRuntime) {
        this.nextRuntime = nextRuntime;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIsFilter() {
        return isFilter;
    }

    public void setIsFilter(String isFilter) {
        this.isFilter = isFilter;
    }

    public String getIsDeleteAfterFire() {
        return isDeleteAfterFire;
    }

    public void setIsDeleteAfterFire(String isDeleteAfterFire) {
        this.isDeleteAfterFire = isDeleteAfterFire;
    }
}
