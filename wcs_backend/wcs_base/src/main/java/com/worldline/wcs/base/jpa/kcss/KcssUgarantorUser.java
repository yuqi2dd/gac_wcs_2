package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(KcssUgarantorUserId.class)
@Table(name = "WCS_COLLATERAL_PERSONAL_DIM")
public class KcssUgarantorUser {

    @Id
    @Column(name = "DLR_ID")
    private Long dlrId;

    @Id
    @Column(name = "ID_NO", length = 200)
    private String idNo;

    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Column(name = "BIRTHDAY", length = 10)
    private String birthday;

    @Column(name = "ADDRESS", length = 2000)
    private String address;

    @Column(name = "PHONE", length = 32)
    private String phone;

    public Long getDlrId() {
        return dlrId;
    }

    public void setDlrId(Long dlrId) {
        this.dlrId = dlrId;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
