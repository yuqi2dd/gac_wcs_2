package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(CustomerFieldId.class)
@Table(name = "CM_CUSTOMER_FIELD")
public class CustomerField {

    @Id
    @Column(name = "CUSTNBR", nullable = false, length = 16)
    private String custnbr;

    @Id
    @Column(name = "BANKNBR", nullable = false, length = 4)
    private String banknbr;

    @Column(name = "ACTION_USER", nullable = false)
    private String actionUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_DATETIME", nullable = false)
    private Date modifyDatetime;

    @Column(name = "Customer_COMMENT", nullable = false, length = 2000)
    private String customerComment;

    public String getCustnbr() {
        return custnbr;
    }

    public void setCustnbr(String custnbr) {
        this.custnbr = custnbr;
    }

    public String getBanknbr() {
        return banknbr;
    }

    public void setBanknbr(String banknbr) {
        this.banknbr = banknbr;
    }

    public String getActionUser() {
        return actionUser;
    }

    public void setActionUser(String actionUser) {
        this.actionUser = actionUser;
    }

    public Date getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Date modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }

    public String getCustomerComment() {
        return customerComment;
    }

    public void setCustomerComment(String customerComment) {
        this.customerComment = customerComment;
    }
}
