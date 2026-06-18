package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BM_JOB_TASK_CONTROL")
public class JobTaskControl {

    @Id
    @Column(name = "JOB_FULL_NAME", length = 20)
    private String jobFullName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SCHEDULE_TIME")
    private Date scheduleTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_SCH_TIME")
    private Date lastScheduleTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NEXT_SCH_TIME")
    private Date nextScheduleTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "STATUS_TIME")
    private Date statusTime;

    @Column(name = "STATUS", length = 10)
    private String status;

    @Column(name = "MODE_", length = 10)
    private String mode;

    @Column(name = "INTERVAL_TIME")
    private Integer intervalTime;

    @Column(name = "DAY_START_TIME")
    private String dayStartTime;

    @Column(name = "DAY_END_TIME")
    private String dayEndTime;

    public String getJobFullName() {
        return jobFullName;
    }

    public void setJobFullName(String jobFullName) {
        this.jobFullName = jobFullName;
    }

    public Date getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(Date scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public Date getLastScheduleTime() {
        return lastScheduleTime;
    }

    public void setLastScheduleTime(Date lastScheduleTime) {
        this.lastScheduleTime = lastScheduleTime;
    }

    public Date getNextScheduleTime() {
        return nextScheduleTime;
    }

    public void setNextScheduleTime(Date nextScheduleTime) {
        this.nextScheduleTime = nextScheduleTime;
    }

    public Date getStatusTime() {
        return statusTime;
    }

    public void setStatusTime(Date statusTime) {
        this.statusTime = statusTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public Integer getIntervalTime() {
        return intervalTime;
    }

    public void setIntervalTime(Integer intervalTime) {
        this.intervalTime = intervalTime;
    }

    public String getDayStartTime() {
        return dayStartTime;
    }

    public void setDayStartTime(String dayStartTime) {
        this.dayStartTime = dayStartTime;
    }

    public String getDayEndTime() {
        return dayEndTime;
    }

    public void setDayEndTime(String dayEndTime) {
        this.dayEndTime = dayEndTime;
    }
}
