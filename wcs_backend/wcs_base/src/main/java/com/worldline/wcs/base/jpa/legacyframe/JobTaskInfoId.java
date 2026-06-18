package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class JobTaskInfoId implements Serializable {

    private String jobFullName;
    private Date bizDate;
    private String taskKey;

    public JobTaskInfoId() {
    }
    public String getJobFullName() {        return jobFullName;    }    public void setJobFullName(String jobFullName) {        this.jobFullName = jobFullName;    }    public Date getBizDate() {        return bizDate;    }    public void setBizDate(Date bizDate) {        this.bizDate = bizDate;    }    public String getTaskKey() {        return taskKey;    }    public void setTaskKey(String taskKey) {        this.taskKey = taskKey;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JobTaskInfoId that)) {
            return false;
        }
        return Objects.equals(jobFullName, that.jobFullName) && Objects.equals(bizDate, that.bizDate) && Objects.equals(taskKey, that.taskKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jobFullName, bizDate, taskKey);
    }
}
