package net.atos.wcs.entity.phoneCollRecord;

import java.util.Date;

/**
 * PhoneCollRecordHis entity. @author MyEclipse Persistence Tools
 */

public class PhoneCollRecordHis implements java.io.Serializable {
	private String id;
	private Date bizDate;
	private String userId;
	private String count;
	private Double remainingprincipal;
	private Double alloutstandingamount;
	private Double totalodamt;
	private String contractnum;
	private Double remainprincipalmonth;
	private Double alloutamtmonth;
	private Double totalodamtmonth;
	private String contractnummonth;
	private Double nextalloutamt;
	private Double nexttotalodamt;
	private String nextcontractnum;
	private String payoffcontractcount;
	private Double payofftotalselamount;
	private Double totalsettledamount;



	/** minimal constructor */
	public PhoneCollRecordHis() {
	
	}

	/** full constructor */
	public PhoneCollRecordHis(String id, Date bizDate, String userId,
			String count, Double remainingprincipal,
			Double alloutstandingamount, Double totalodamt, String contractnum,
			Double remainprincipalmonth, Double alloutamtmonth,
			Double totalodamtmonth, String contractnummonth,
			Double nextalloutamt, Double nexttotalodamt,
			String nextcontractnum, String payoffcontractcount,
			Double payofftotalselamount,Double totalsettledamount) {
		this.id = id;
		this.bizDate = bizDate;
		this.userId = userId;
		this.count = count;
		this.remainingprincipal = remainingprincipal;
		this.alloutstandingamount = alloutstandingamount;
		this.totalodamt = totalodamt;
		this.contractnum = contractnum;
		this.remainprincipalmonth = remainprincipalmonth;
		this.alloutamtmonth = alloutamtmonth;
		this.totalodamtmonth = totalodamtmonth;
		this.contractnummonth = contractnummonth;
		this.nextalloutamt = nextalloutamt;
		this.nexttotalodamt = nexttotalodamt;
		this.nextcontractnum = nextcontractnum;
		this.payoffcontractcount = payoffcontractcount;
		this.payofftotalselamount = payofftotalselamount;
		this.totalsettledamount = totalsettledamount;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Date getBizDate() {
		return this.bizDate;
	}

	public void setBizDate(Date bizDate) {
		this.bizDate = bizDate;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getCount() {
		return this.count;
	}

	public void setCount(String count) {
		this.count = count;
	}

	public Double getRemainingprincipal() {
		return this.remainingprincipal;
	}

	public void setRemainingprincipal(Double remainingprincipal) {
		this.remainingprincipal = remainingprincipal;
	}

	public Double getAlloutstandingamount() {
		return this.alloutstandingamount;
	}

	public void setAlloutstandingamount(Double alloutstandingamount) {
		this.alloutstandingamount = alloutstandingamount;
	}

	public Double getTotalodamt() {
		return this.totalodamt;
	}

	public void setTotalodamt(Double totalodamt) {
		this.totalodamt = totalodamt;
	}

	public String getContractnum() {
		return this.contractnum;
	}

	public void setContractnum(String contractnum) {
		this.contractnum = contractnum;
	}

	public Double getRemainprincipalmonth() {
		return this.remainprincipalmonth;
	}

	public void setRemainprincipalmonth(Double remainprincipalmonth) {
		this.remainprincipalmonth = remainprincipalmonth;
	}

	public Double getAlloutamtmonth() {
		return this.alloutamtmonth;
	}

	public void setAlloutamtmonth(Double alloutamtmonth) {
		this.alloutamtmonth = alloutamtmonth;
	}

	public Double getTotalodamtmonth() {
		return this.totalodamtmonth;
	}

	public void setTotalodamtmonth(Double totalodamtmonth) {
		this.totalodamtmonth = totalodamtmonth;
	}

	public String getContractnummonth() {
		return this.contractnummonth;
	}

	public void setContractnummonth(String contractnummonth) {
		this.contractnummonth = contractnummonth;
	}

	public Double getNextalloutamt() {
		return this.nextalloutamt;
	}

	public void setNextalloutamt(Double nextalloutamt) {
		this.nextalloutamt = nextalloutamt;
	}

	public Double getNexttotalodamt() {
		return this.nexttotalodamt;
	}

	public void setNexttotalodamt(Double nexttotalodamt) {
		this.nexttotalodamt = nexttotalodamt;
	}

	public String getNextcontractnum() {
		return this.nextcontractnum;
	}

	public void setNextcontractnum(String nextcontractnum) {
		this.nextcontractnum = nextcontractnum;
	}

	public String getPayoffcontractcount() {
		return this.payoffcontractcount;
	}

	public void setPayoffcontractcount(String payoffcontractcount) {
		this.payoffcontractcount = payoffcontractcount;
	}

	public Double getPayofftotalselamount() {
		return this.payofftotalselamount;
	}

	public void setPayofftotalselamount(Double payofftotalselamount) {
		this.payofftotalselamount = payofftotalselamount;
	}

	public Double getTotalsettledamount() {
		return totalsettledamount;
	}

	public void setTotalsettledamount(Double totalsettledamount) {
		this.totalsettledamount = totalsettledamount;
	}

	

	
}