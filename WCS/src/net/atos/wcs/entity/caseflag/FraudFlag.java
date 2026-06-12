package net.atos.wcs.entity.caseflag;

import java.util.Date;

/**
 * FraudFlag entity. @author MyEclipse Persistence Tools
 */

public class FraudFlag implements java.io.Serializable {

	// Fields

	private String fraudId;
	private String fraudName;
	private String description;
	private String updateUserId;
	private Date updateDt;
	private String orderId;

	// Constructors

	/** default constructor */
	public FraudFlag() {
	}

	/** minimal constructor */
	public FraudFlag(String fraudId, String fraudName) {
		this.fraudId = fraudId;
		this.fraudName = fraudName;
	}

	/** full constructor */
	public FraudFlag(String fraudId, String fraudName,
			String description, String updateUserId, Date updateDt) {
		this.fraudId = fraudId;
		this.fraudName = fraudName;
		this.description = description;
		this.updateUserId = updateUserId;
		this.updateDt = updateDt;
	}

	// Property accessors

	public String getFraudId() {
		return this.fraudId;
	}

	public void setFraudId(String fraudId) {
		this.fraudId = fraudId;
	}

	public String getFraudName() {
		return this.fraudName;
	}

	public void setFraudName(String fraudName) {
		this.fraudName = fraudName;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUpdateUserId() {
		return this.updateUserId;
	}

	public void setUpdateUserId(String updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDt() {
		return this.updateDt;
	}

	public void setUpdateDt(Date updateDt) {
		this.updateDt = updateDt;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
}