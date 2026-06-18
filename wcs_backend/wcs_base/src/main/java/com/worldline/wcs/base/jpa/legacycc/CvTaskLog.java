package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CV_TASK_LOG")
public class CvTaskLog {

    @Id
    @Column(name = "TASK_LOG_SEQ", length = 20)
    private String taskLogSeq;

    @Column(name = "TASK_CACHE_KEY", nullable = false, length = 50)
    private String taskCacheKey;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TASK_LOG_TIME", nullable = false)
    private Date taskLogTime;

    @Column(name = "TASK_LOG_LINE", nullable = false, length = 500)
    private String taskLogLine;

    public String getTaskLogSeq() {
        return taskLogSeq;
    }

    public void setTaskLogSeq(String taskLogSeq) {
        this.taskLogSeq = taskLogSeq;
    }

    public String getTaskCacheKey() {
        return taskCacheKey;
    }

    public void setTaskCacheKey(String taskCacheKey) {
        this.taskCacheKey = taskCacheKey;
    }

    public Date getTaskLogTime() {
        return taskLogTime;
    }

    public void setTaskLogTime(Date taskLogTime) {
        this.taskLogTime = taskLogTime;
    }

    public String getTaskLogLine() {
        return taskLogLine;
    }

    public void setTaskLogLine(String taskLogLine) {
        this.taskLogLine = taskLogLine;
    }
}
