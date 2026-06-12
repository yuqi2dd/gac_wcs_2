package net.atos.wcs.entity.buyerprice;

import java.util.Date;

/**
 * BuyerPrice entity. @author MyEclipse Persistence Tools
 */

public class BuyerPrice implements java.io.Serializable {

	// Fields

	private String buyerPriceId;
	private String caseId;
	private String buyerName;
	private Double buyerPrice;
	private Date buyerPriceDate;
	private String buyerPhone;
	private String buyerPriceMode;
	private Date addTime;
	private String operator;
	private String contractNo;
	
	// Constructors

	/** default constructor */
	public BuyerPrice() {
	}

	/** minimal constructor */
	public BuyerPrice(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public BuyerPrice(String caseId, String buyerName, Double buyerPrice,
			Date buyerPriceDate, String buyerPhone, String buyerPriceMode,
			Date addTime, String operator) {
		this.caseId = caseId;
		this.buyerName = buyerName;
		this.buyerPrice = buyerPrice;
		this.buyerPriceDate = buyerPriceDate;
		this.buyerPhone = buyerPhone;
		this.buyerPriceMode = buyerPriceMode;
		this.addTime = addTime;
		this.operator = operator;
	}

	// Property accessors

	public String getBuyerPriceId() {
		return this.buyerPriceId;
	}

	public void setBuyerPriceId(String buyerPriceId) {
		this.buyerPriceId = buyerPriceId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getBuyerName() {
		return this.buyerName;
	}

	public void setBuyerName(String buyerName) {
		this.buyerName = buyerName;
	}

	public Double getBuyerPrice() {
		return this.buyerPrice;
	}

	public void setBuyerPrice(Double buyerPrice) {
		this.buyerPrice = buyerPrice;
	}

	public Date getBuyerPriceDate() {
		return this.buyerPriceDate;
	}

	public void setBuyerPriceDate(Date buyerPriceDate) {
		this.buyerPriceDate = buyerPriceDate;
	}

	public String getBuyerPhone() {
		return this.buyerPhone;
	}

	public void setBuyerPhone(String buyerPhone) {
		this.buyerPhone = buyerPhone;
	}

	public String getBuyerPriceMode() {
		return this.buyerPriceMode;
	}

	public void setBuyerPriceMode(String buyerPriceMode) {
		this.buyerPriceMode = buyerPriceMode;
	}

	public Date getAddTime() {
		return this.addTime;
	}

	public void setAddTime(Date addTime) {
		this.addTime = addTime;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

}