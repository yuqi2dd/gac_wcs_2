package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_REMIND_CODE")
public class RemindCode {

    @Id
    @Column(name = "USER_REMIND_CODE")
    private String userRemindCode;

    @Column(name = "DESC_")
    private String desc;

    @Column(name = "ISVALID")
    private String isValid;

    public String getUserRemindCode() {
        return userRemindCode;
    }

    public void setUserRemindCode(String userRemindCode) {
        this.userRemindCode = userRemindCode;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }
}
