package com.worldline.wcs.base.jpa.appinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "App_Sensitive_config")
public class AppSensitiveConfig {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "object_Name", length = 50)
    private String objectName;

    @Column(name = "object_Event", length = 50)
    private String objectEvent;

    @Column(name = "MODLE_TYPE", length = 40)
    private String modleType;

    @Column(name = "OPERATE_TYPE", length = 40)
    private String operateType;

    @Column(name = "encrypt", length = 1)
    private String encrypt;

    @Column(name = "oth_record", length = 1)
    private String othRecord;

    @Column(name = "REQUEST", length = 1)
    private String request;

    @Column(name = "status", length = 1)
    private String status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getObjectEvent() {
        return objectEvent;
    }

    public void setObjectEvent(String objectEvent) {
        this.objectEvent = objectEvent;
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

    public String getEncrypt() {
        return encrypt;
    }

    public void setEncrypt(String encrypt) {
        this.encrypt = encrypt;
    }

    public String getOthRecord() {
        return othRecord;
    }

    public void setOthRecord(String othRecord) {
        this.othRecord = othRecord;
    }

    public String getRequest() {
        return request;
    }

    public void setRequest(String request) {
        this.request = request;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
