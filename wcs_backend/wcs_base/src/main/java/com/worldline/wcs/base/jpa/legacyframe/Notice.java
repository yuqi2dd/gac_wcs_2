package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_NOTICE")
public class Notice {

    @Id
    @Column(name = "NOTICE_ID")
    private Integer noticeId;

    @Column(name = "TITLE", nullable = false, length = 90)
    private String title;

    @Column(name = "BODY", length = 1000)
    private String body;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATETIME", nullable = false)
    private Date createDatetime;

    @Column(name = "CREATE_USER", nullable = false)
    private String createUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_DATETIME")
    private Date modifyDatetime;

    @Column(name = "MODIFY_USER")
    private String modifyUser;

    @Temporal(TemporalType.DATE)
    @Column(name = "INVALID_DATE", nullable = false)
    private Date invalidDate;

    public Integer getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(Integer noticeId) {
        this.noticeId = noticeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Date getCreateDatetime() {
        return createDatetime;
    }

    public void setCreateDatetime(Date createDatetime) {
        this.createDatetime = createDatetime;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Date modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Date getInvalidDate() {
        return invalidDate;
    }

    public void setInvalidDate(Date invalidDate) {
        this.invalidDate = invalidDate;
    }
}
