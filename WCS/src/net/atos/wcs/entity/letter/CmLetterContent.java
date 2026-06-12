package net.atos.wcs.entity.letter;

import java.util.Date;

/**
 * CmLetterContentId entity. @author MyEclipse Persistence Tools
 */

public class CmLetterContent implements java.io.Serializable {

	// Fields

	private String seq;
	private String caseId;
	private String contractNo;
	private String postalCode;
	private String country;
	private String province;
	private String city;
	private String address;
	private String receiverName;
	private String receiverTitle;
	private String borrowerName;
	private String borrowerTitle;
	private Date odDueDate;
	private Double totalOdAmt;
	private Date lastDeductDay;
	private Date dateline;
	private String internalBarcode;
	private Date createDate;
	private String userId;

	// Constructors

	/** default constructor */
	public CmLetterContent() {
	}

	/** minimal constructor */
	public CmLetterContent(String seq, String caseId, String postalCode,
			String address, String receiverName, Date dateline, Date createDate) {
		this.seq = seq;
		this.caseId = caseId;
		this.postalCode = postalCode;
		this.address = address;
		this.receiverName = receiverName;
		this.dateline = dateline;
		this.createDate = createDate;
	}

	/** full constructor */
	public CmLetterContent(String seq, String caseId, String contractNo,
			String postalCode, String country, String province, String city,
			String address, String receiverName, String receiverTitle,
			String borrowerName, String borrowerTitle, Date odDueDate,
			Double totalOdAmt, Date lastDeductDay, Date dateline,
			String internalBarcode, Date createDate) {
		this.seq = seq;
		this.caseId = caseId;
		this.contractNo = contractNo;
		this.postalCode = postalCode;
		this.country = country;
		this.province = province;
		this.city = city;
		this.address = address;
		this.receiverName = receiverName;
		this.receiverTitle = receiverTitle;
		this.borrowerName = borrowerName;
		this.borrowerTitle = borrowerTitle;
		this.odDueDate = odDueDate;
		this.totalOdAmt = totalOdAmt;
		this.lastDeductDay = lastDeductDay;
		this.dateline = dateline;
		this.internalBarcode = internalBarcode;
		this.createDate = createDate;
	}

	// Property accessors

	public String getSeq() {
		return this.seq;
	}

	public void setSeq(String seq) {
		this.seq = seq;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getPostalCode() {
		return this.postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public String getCountry() {
		return this.country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getProvince() {
		return this.province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return this.city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getReceiverName() {
		return this.receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceiverTitle() {
		return this.receiverTitle;
	}

	public void setReceiverTitle(String receiverTitle) {
		this.receiverTitle = receiverTitle;
	}

	public String getBorrowerName() {
		return this.borrowerName;
	}

	public void setBorrowerName(String borrowerName) {
		this.borrowerName = borrowerName;
	}

	public String getBorrowerTitle() {
		return this.borrowerTitle;
	}

	public void setBorrowerTitle(String borrowerTitle) {
		this.borrowerTitle = borrowerTitle;
	}

	public Date getOdDueDate() {
		return this.odDueDate;
	}

	public void setOdDueDate(Date odDueDate) {
		this.odDueDate = odDueDate;
	}

	public Double getTotalOdAmt() {
		return this.totalOdAmt;
	}

	public void setTotalOdAmt(Double totalOdAmt) {
		this.totalOdAmt = totalOdAmt;
	}

	public Date getLastDeductDay() {
		return this.lastDeductDay;
	}

	public void setLastDeductDay(Date lastDeductDay) {
		this.lastDeductDay = lastDeductDay;
	}

	public Date getDateline() {
		return this.dateline;
	}

	public void setDateline(Date dateline) {
		this.dateline = dateline;
	}

	public String getInternalBarcode() {
		return this.internalBarcode;
	}

	public void setInternalBarcode(String internalBarcode) {
		this.internalBarcode = internalBarcode;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
}