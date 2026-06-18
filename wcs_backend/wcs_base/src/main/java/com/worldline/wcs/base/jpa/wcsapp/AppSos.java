package com.worldline.wcs.base.jpa.wcsapp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_APP_SOS")
public class AppSos {

    @Id
    @Column(name = "SQUID", length = 32)
    private String squid;

    @Column(name = "SOS_USERID")
    private String sosUserid;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SOS_TIME")
    private Date sosTime;

    @Column(name = "SOS_LOC")
    private String sosLoc;

    @Column(name = "SOS_LNG")
    private Double sosLng;

    @Column(name = "SOS_LAT")
    private Double sosLat;

    @Column(name = "STATUS")
    private String status;

    @Temporal(TemporalType.DATE)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "MESSAGE_ID")
    private Integer messageId;

    public String getSquid() {
        return squid;
    }

    public void setSquid(String squid) {
        this.squid = squid;
    }

    public String getSosUserid() {
        return sosUserid;
    }

    public void setSosUserid(String sosUserid) {
        this.sosUserid = sosUserid;
    }

    public Date getSosTime() {
        return sosTime;
    }

    public void setSosTime(Date sosTime) {
        this.sosTime = sosTime;
    }

    public String getSosLoc() {
        return sosLoc;
    }

    public void setSosLoc(String sosLoc) {
        this.sosLoc = sosLoc;
    }

    public Double getSosLng() {
        return sosLng;
    }

    public void setSosLng(Double sosLng) {
        this.sosLng = sosLng;
    }

    public Double getSosLat() {
        return sosLat;
    }

    public void setSosLat(Double sosLat) {
        this.sosLat = sosLat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }
}
