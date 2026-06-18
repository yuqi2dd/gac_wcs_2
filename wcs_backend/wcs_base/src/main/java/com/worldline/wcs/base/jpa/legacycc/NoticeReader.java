package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SM_NOTICE_READER")
public class NoticeReader {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "NOTICE_ID", nullable = false)
    private Integer notice;

    @Column(name = "ROLE_ID", nullable = false)
    private String role;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getNotice() {
        return notice;
    }

    public void setNotice(Integer notice) {
        this.notice = notice;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
