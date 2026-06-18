package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_AUTO_CHNL_STRY")
public class AutoChannelStrategy {

    @Id
    @Column(name = "SEQ")
    private Integer seq;

    @Column(name = "TASK_TYPE_ID", nullable = false, length = 10)
    private String taskTypeId;

    @Column(name = "CONTENT_TEMPLATE_ID", nullable = false, length = 8)
    private String contentTemplateId;

    @Column(name = "CHANNEL_TYPE", nullable = false)
    private String channelType;

    @Column(name = "FREQUENCY", nullable = false)
    private Integer frequency;

    @Column(name = "DAYS_ARRAY")
    private String daysArray;

    @Temporal(TemporalType.DATE)
    @Column(name = "PREVIOUS_RUNTIME")
    private Date previousRuntime;

    @Temporal(TemporalType.DATE)
    @Column(name = "NEXT_RUNTIME")
    private Date nextRuntime;

    @Column(name = "STATUS", nullable = false, length = 1)
    private String status;

    @Column(name = "IS_NEED_FILTER", nullable = false, length = 1)
    private String isNeedFilter;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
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

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public String getDaysArray() {
        return daysArray;
    }

    public void setDaysArray(String daysArray) {
        this.daysArray = daysArray;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIsNeedFilter() {
        return isNeedFilter;
    }

    public void setIsNeedFilter(String isNeedFilter) {
        this.isNeedFilter = isNeedFilter;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
