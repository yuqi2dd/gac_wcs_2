package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(JobTaskInfoId.class)
@Table(name = "BM_JOB_TASK_INFO")
public class JobTaskInfo {

    @Id
    @Column(name = "JOB_FULL_NAME", length = 30)
    private String jobFullName;

    @Id
    @Temporal(TemporalType.DATE)
    @Column(name = "BIZ_DATE")
    private Date bizDate;

    @Id
    @Column(name = "TASK_KEY", length = 30)
    private String taskKey;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "START_TIME")
    private Date startTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "STOP_TIME")
    private Date stopTime;

    @Column(name = "STATUS", length = 20)
    private String status;

    public String getJobFullName() {
        return jobFullName;
    }

    public void setJobFullName(String jobFullName) {
        this.jobFullName = jobFullName;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public String getTaskKey() {
        return taskKey;
    }

    public void setTaskKey(String taskKey) {
        this.taskKey = taskKey;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getStopTime() {
        return stopTime;
    }

    public void setStopTime(Date stopTime) {
        this.stopTime = stopTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
