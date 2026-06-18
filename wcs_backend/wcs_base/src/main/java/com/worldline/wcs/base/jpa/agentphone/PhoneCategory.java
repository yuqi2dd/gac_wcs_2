package com.worldline.wcs.base.jpa.agentphone;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sm_phone_category")
public class PhoneCategory {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "PHONE", nullable = false, length = 16)
    private String phoneNo;

    @Column(name = "CATEGORY")
    private String taskCategoryId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }
}
