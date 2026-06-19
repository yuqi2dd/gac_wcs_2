package com.worldline.wcs.base.jpa.memo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "BD_CASE_MEMO")
public class CaseMemo {

    @Id
    @Column(name = "MEMO_ID")
    private String memoId;

    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "MEMO_CONTENT")
    private String memoContent;

    @Column(name = "CREATE_TIME")
    private LocalDateTime createTime;

    @Column(name = "USER_ID")
    private String userId;

    public String getMemoId() {
        return memoId;
    }

    public void setMemoId(String memoId) {
        this.memoId = memoId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getMemoContent() {
        return memoContent;
    }

    public void setMemoContent(String memoContent) {
        this.memoContent = memoContent;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
