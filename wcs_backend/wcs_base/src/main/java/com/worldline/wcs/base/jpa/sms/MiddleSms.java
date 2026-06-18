package com.worldline.wcs.base.jpa.sms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_MIDDLE_SMS")
public class MiddleSms {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "SEND_NO", length = 20)
    private String sendNo;

    @Column(name = "SEND_CONTENT", length = 150)
    private String sendContent;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "INSERT_TIME")
    private Date insertTime;

    @Column(name = "FLAG", length = 1)
    private String flag;

    @Column(name = "DB_CHANNEL_RECORD_ID", length = 32)
    private String dbChannelRecordId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSendNo() {
        return sendNo;
    }

    public void setSendNo(String sendNo) {
        this.sendNo = sendNo;
    }

    public String getSendContent() {
        return sendContent;
    }

    public void setSendContent(String sendContent) {
        this.sendContent = sendContent;
    }

    public Date getInsertTime() {
        return insertTime;
    }

    public void setInsertTime(Date insertTime) {
        this.insertTime = insertTime;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getDbChannelRecordId() {
        return dbChannelRecordId;
    }

    public void setDbChannelRecordId(String dbChannelRecordId) {
        this.dbChannelRecordId = dbChannelRecordId;
    }
}
