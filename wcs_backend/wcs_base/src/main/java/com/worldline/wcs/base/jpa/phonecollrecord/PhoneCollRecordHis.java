package com.worldline.wcs.base.jpa.phonecollrecord;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PHONE_COLL_RECORD_HIS")
public class PhoneCollRecordHis {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "BIZ_DATE")
    private Date bizDate;

    @Column(name = "USER_ID", length = 32)
    private String userId;

    @Column(name = "COUNT", length = 20)
    private String count;

@Column(name = "REMAININGPRINCIPAL")
    private Double remainingprincipal;

@Column(name = "ALLOUTSTANDINGAMOUNT")
    private Double alloutstandingamount;

@Column(name = "TOTALODAMT")
    private Double totalodamt;

    @Column(name = "CONTRACTNUM", length = 20)
    private String contractnum;

@Column(name = "REMAINPRINCIPALMONTH")
    private Double remainprincipalmonth;

@Column(name = "ALLOUTAMTMONTH")
    private Double alloutamtmonth;

@Column(name = "TOTALODAMTMONTH")
    private Double totalodamtmonth;

    @Column(name = "CONTRACTNUMMONTH", length = 20)
    private String contractnummonth;

@Column(name = "NEXTALLOUTAMT")
    private Double nextalloutamt;

@Column(name = "NEXTTOTALODAMT")
    private Double nexttotalodamt;

    @Column(name = "NEXTCONTRACTNUM", length = 20)
    private String nextcontractnum;

    @Column(name = "PAYOFFCONTRACTCOUNT", length = 20)
    private String payoffcontractcount;

@Column(name = "PAYOFFTOTALSELAMOUNT")
    private Double payofftotalselamount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public Double getRemainingprincipal() {
        return remainingprincipal;
    }

    public void setRemainingprincipal(Double remainingprincipal) {
        this.remainingprincipal = remainingprincipal;
    }

    public Double getAlloutstandingamount() {
        return alloutstandingamount;
    }

    public void setAlloutstandingamount(Double alloutstandingamount) {
        this.alloutstandingamount = alloutstandingamount;
    }

    public Double getTotalodamt() {
        return totalodamt;
    }

    public void setTotalodamt(Double totalodamt) {
        this.totalodamt = totalodamt;
    }

    public String getContractnum() {
        return contractnum;
    }

    public void setContractnum(String contractnum) {
        this.contractnum = contractnum;
    }

    public Double getRemainprincipalmonth() {
        return remainprincipalmonth;
    }

    public void setRemainprincipalmonth(Double remainprincipalmonth) {
        this.remainprincipalmonth = remainprincipalmonth;
    }

    public Double getAlloutamtmonth() {
        return alloutamtmonth;
    }

    public void setAlloutamtmonth(Double alloutamtmonth) {
        this.alloutamtmonth = alloutamtmonth;
    }

    public Double getTotalodamtmonth() {
        return totalodamtmonth;
    }

    public void setTotalodamtmonth(Double totalodamtmonth) {
        this.totalodamtmonth = totalodamtmonth;
    }

    public String getContractnummonth() {
        return contractnummonth;
    }

    public void setContractnummonth(String contractnummonth) {
        this.contractnummonth = contractnummonth;
    }

    public Double getNextalloutamt() {
        return nextalloutamt;
    }

    public void setNextalloutamt(Double nextalloutamt) {
        this.nextalloutamt = nextalloutamt;
    }

    public Double getNexttotalodamt() {
        return nexttotalodamt;
    }

    public void setNexttotalodamt(Double nexttotalodamt) {
        this.nexttotalodamt = nexttotalodamt;
    }

    public String getNextcontractnum() {
        return nextcontractnum;
    }

    public void setNextcontractnum(String nextcontractnum) {
        this.nextcontractnum = nextcontractnum;
    }

    public String getPayoffcontractcount() {
        return payoffcontractcount;
    }

    public void setPayoffcontractcount(String payoffcontractcount) {
        this.payoffcontractcount = payoffcontractcount;
    }

    public Double getPayofftotalselamount() {
        return payofftotalselamount;
    }

    public void setPayofftotalselamount(Double payofftotalselamount) {
        this.payofftotalselamount = payofftotalselamount;
    }
}
