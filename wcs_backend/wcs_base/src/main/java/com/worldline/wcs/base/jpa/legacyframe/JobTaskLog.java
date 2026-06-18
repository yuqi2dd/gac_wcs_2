package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BM_JOB_TASK_LOG")
public class JobTaskLog {

    @Id
    @Column(name = "SEQ")
    private Integer seq;

    @Column(name = "JOB_FULL_NAME", length = 50)
    private String jobFullName;

    @Column(name = "TASK_KEY", length = 50)
    private String taskKey;

    @Temporal(TemporalType.DATE)
    @Column(name = "BIZ_DATE")
    private Date bizDate;

    @Column(name = "MESSAGE", length = 500)
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LOG_TIME")
    private Date logTime;

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }

    public String getJobFullName() {
        return jobFullName;
    }

    public void setJobFullName(String jobFullName) {
        this.jobFullName = jobFullName;
    }

    public String getTaskKey() {
        return taskKey;
    }

    public void setTaskKey(String taskKey) {
        this.taskKey = taskKey;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getLogTime() {
        return logTime;
    }

    public void setLogTime(Date logTime) {
        this.logTime = logTime;
    }
}
