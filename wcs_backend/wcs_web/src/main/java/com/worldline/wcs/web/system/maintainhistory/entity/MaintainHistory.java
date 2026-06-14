package com.worldline.wcs.web.system.maintainhistory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_MAINTAIN_HIS")
public class MaintainHistory {

    @Id
    @Column(name = "LOG_ID", length = 32, nullable = false)
    private String logId;

    @Column(name = "MODLE_TYPE", length = 50)
    private String modleType;

    @Column(name = "OPERATE_TYPE", length = 20)
    private String operateType;

    @Column(name = "OPERATOR", length = 50)
    private String operator;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OPERATE_TIME")
    private Date operateTime;

    @Column(name = "CONTENT")
    private String content;

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getModleType() {
        return modleType;
    }

    public void setModleType(String modleType) {
        this.modleType = modleType;
    }

    public String getOperateType() {
        return operateType;
    }

    public void setOperateType(String operateType) {
        this.operateType = operateType;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
