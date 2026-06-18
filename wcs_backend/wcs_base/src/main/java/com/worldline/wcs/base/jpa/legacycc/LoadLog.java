package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_LOAD_LOG")
public class LoadLog {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Temporal(TemporalType.DATE)
    @Column(name = "SYS_LOG_DATE", nullable = false)
    private Date sysLogDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "BIZ_LOG_DATE", nullable = false)
    private Date bizLogDate;

    @Column(name = "MESSAGE_CATEGORY", length = 50)
    private String messageCategory;

    @Column(name = "MESSAGE_TEXT", length = 2000)
    private String messageText;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getSysLogDate() {
        return sysLogDate;
    }

    public void setSysLogDate(Date sysLogDate) {
        this.sysLogDate = sysLogDate;
    }

    public Date getBizLogDate() {
        return bizLogDate;
    }

    public void setBizLogDate(Date bizLogDate) {
        this.bizLogDate = bizLogDate;
    }

    public String getMessageCategory() {
        return messageCategory;
    }

    public void setMessageCategory(String messageCategory) {
        this.messageCategory = messageCategory;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }
}
