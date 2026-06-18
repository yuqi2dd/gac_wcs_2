package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CUSTOMER")
public class CustomerBasic {

    @Id
    @Column(name = "CUST_ENTITY_ID", length = 20)
    private String custEntityId;

    @Column(name = "CUSTBANK", nullable = false, length = 4)
    private String custbank;

    @Column(name = "CUSTNBR", nullable = false, length = 16)
    private String custnbr;

    @Column(name = "CUSTTYPE", nullable = false, length = 2)
    private String custtype;

    @Column(name = "CUSTIDNBR", nullable = false, length = 18)
    private String custidnbr;

    @Column(name = "CUSTLNAME", nullable = false, length = 45)
    private String custlname;

    @Column(name = "CUSTENAME", nullable = false, length = 30)
    private String custename;

    @Column(name = "CUSTSEX", nullable = false, length = 1)
    private String custsex;

    @Column(name = "CUSTPHONE", nullable = false, length = 15)
    private String custphone;

    @Column(name = "CUSTMPHONE", nullable = false, length = 15)
    private String custmphone;

    public String getCustEntityId() {
        return custEntityId;
    }

    public void setCustEntityId(String custEntityId) {
        this.custEntityId = custEntityId;
    }

    public String getCustbank() {
        return custbank;
    }

    public void setCustbank(String custbank) {
        this.custbank = custbank;
    }

    public String getCustnbr() {
        return custnbr;
    }

    public void setCustnbr(String custnbr) {
        this.custnbr = custnbr;
    }

    public String getCusttype() {
        return custtype;
    }

    public void setCusttype(String custtype) {
        this.custtype = custtype;
    }

    public String getCustidnbr() {
        return custidnbr;
    }

    public void setCustidnbr(String custidnbr) {
        this.custidnbr = custidnbr;
    }

    public String getCustlname() {
        return custlname;
    }

    public void setCustlname(String custlname) {
        this.custlname = custlname;
    }

    public String getCustename() {
        return custename;
    }

    public void setCustename(String custename) {
        this.custename = custename;
    }

    public String getCustsex() {
        return custsex;
    }

    public void setCustsex(String custsex) {
        this.custsex = custsex;
    }

    public String getCustphone() {
        return custphone;
    }

    public void setCustphone(String custphone) {
        this.custphone = custphone;
    }

    public String getCustmphone() {
        return custmphone;
    }

    public void setCustmphone(String custmphone) {
        this.custmphone = custmphone;
    }
}
