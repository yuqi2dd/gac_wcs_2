package com.worldline.wcs.base.jpa.sms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_MIDDLE_SMS_RECORD")
public class MiddleSmsRecord {

    @Id
    @Column(name = "DB_MIDDLE_SMS_ID")
    private Long dbMiddleSmsId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SEND_TIME")
    private Date sendTime;

    public Long getDbMiddleSmsId() {
        return dbMiddleSmsId;
    }

    public void setDbMiddleSmsId(Long dbMiddleSmsId) {
        this.dbMiddleSmsId = dbMiddleSmsId;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }
}
