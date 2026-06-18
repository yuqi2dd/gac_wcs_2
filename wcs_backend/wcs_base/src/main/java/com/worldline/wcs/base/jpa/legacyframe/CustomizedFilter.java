package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TM_CUSTOMIZED_FILTER")
public class CustomizedFilter {

    @Id
    @Column(name = "BLKLISTID", length = 10)
    private String blklistId;

    @Column(name = "CUSTBANK", length = 4)
    private String custbank;

    @Column(name = "CUSTNBR", length = 16)
    private String custnbr;

    @Column(name = "CUSTLNAME", nullable = false, length = 45)
    private String custlname;

    @Column(name = "CUSTENAME", length = 30)
    private String custename;

    @Column(name = "CUSTIDNBR", nullable = false, length = 18)
    private String custidnbr;

    @Column(name = "CUSTMPHONE", length = 15)
    private String custmphone;

    @Column(name = "FILTER_TYPE", length = 1)
    private String filterType;

    @Column(name = "MEMO", length = 60)
    private String memo;

    public String getBlklistId() {
        return blklistId;
    }

    public void setBlklistId(String blklistId) {
        this.blklistId = blklistId;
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

    public String getCustidnbr() {
        return custidnbr;
    }

    public void setCustidnbr(String custidnbr) {
        this.custidnbr = custidnbr;
    }

    public String getCustmphone() {
        return custmphone;
    }

    public void setCustmphone(String custmphone) {
        this.custmphone = custmphone;
    }

    public String getFilterType() {
        return filterType;
    }

    public void setFilterType(String filterType) {
        this.filterType = filterType;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
