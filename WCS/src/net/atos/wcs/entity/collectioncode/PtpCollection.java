package net.atos.wcs.entity.collectioncode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BdPtpCollection entity. @author MyEclipse Persistence Tools
 */

public class PtpCollection implements java.io.Serializable {

	// Fields

	private String collectionId;
	private String collectionCodeName;
	private String collectionResult;
	private Date commitDate;
	private BigDecimal commitAmount;
	private BigDecimal paymentAmount;

	public PtpCollection() {
	}

	public String getCollectionId() {
		return this.collectionId;
	}

	public void setCollectionId(String collectionId) {
		this.collectionId = collectionId;
	}

	public String getCollectionCodeName() {
		return this.collectionCodeName;
	}

	public void setCollectionCodeName(String collectionCodeName) {
		this.collectionCodeName = collectionCodeName;
	}

	public String getCollectionResult() {
		return this.collectionResult;
	}

	public void setCollectionResult(String collectionResult) {
		this.collectionResult = collectionResult;
	}

	public Date getCommitDate() {
		return this.commitDate;
	}

	public void setCommitDate(Date commitDate) {
		this.commitDate = commitDate;
	}

	public BigDecimal getCommitAmount() {
		return this.commitAmount;
	}

	public void setCommitAmount(BigDecimal commitAmount) {
		this.commitAmount = commitAmount;
	}

	public BigDecimal getPaymentAmount() {
		return this.paymentAmount;
	}

	public void setPaymentAmount(BigDecimal paymentAmount) {
		this.paymentAmount = paymentAmount;
	}

}