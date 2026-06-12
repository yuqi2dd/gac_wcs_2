package net.atos.wcs.entity.sms;

import java.util.Date;

/**
 * DbMiddleSmsRecord entity. @author MyEclipse Persistence Tools
 */

public class MiddleSmsRecord implements java.io.Serializable {

	// Fields
	private Long dbMiddleSmsId;
	private Date sendTime;

	// Constructors

	/** default constructor */
	public MiddleSmsRecord() {
	}

	/** minimal constructor */
	public MiddleSmsRecord(Long dbMiddleSmsId) {
		this.dbMiddleSmsId = dbMiddleSmsId;
	}

	/** full constructor */
	public MiddleSmsRecord(Long dbMiddleSmsId, Date sendTime) {
		this.dbMiddleSmsId = dbMiddleSmsId;
		this.sendTime = sendTime;
	}

	// Property accessors

	public Long getDbMiddleSmsId() {
		return this.dbMiddleSmsId;
	}

	public void setDbMiddleSmsId(Long dbMiddleSmsId) {
		this.dbMiddleSmsId = dbMiddleSmsId;
	}

	public Date getSendTime() {
		return this.sendTime;
	}

	public void setSendTime(Date sendTime) {
		this.sendTime = sendTime;
	}

}