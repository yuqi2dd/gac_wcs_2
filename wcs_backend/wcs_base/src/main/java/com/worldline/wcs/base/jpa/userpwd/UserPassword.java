package com.worldline.wcs.base.jpa.userpwd;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_USER_PASSWORD")
public class UserPassword {

    @Id
    @Column(name = "RECORD_ID", length = 64)
    private String recordId;

    @Column(name = "USER_ID", length = 510)
    private String userId;

    @Column(name = "PASS_WORD", length = 100)
    private String passWord;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_Time")
    private Date createTime;

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassWord() {
        return passWord;
    }

    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
