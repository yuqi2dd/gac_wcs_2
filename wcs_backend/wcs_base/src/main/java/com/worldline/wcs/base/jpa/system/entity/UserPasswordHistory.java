package com.worldline.wcs.base.jpa.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "SM_USER_PASSWORD")
public class UserPasswordHistory {

    @Id
    @Column(name = "RECORD_ID")
    private String recordId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "PASS_WORD")
    private String passWord;

    @Column(name = "CREATE_TIME")
    private LocalDateTime createTime;

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPassWord() { return passWord; }
    public void setPassWord(String passWord) { this.passWord = passWord; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
