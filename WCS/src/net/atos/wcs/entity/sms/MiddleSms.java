package net.atos.wcs.entity.sms;

import java.sql.Timestamp;

/**
 * DbMiddleSms entity. @author MyEclipse Persistence Tools
 */

public class MiddleSms implements java.io.Serializable {

	// Fields

	private Long id;
	private String sendNo;
	private String sendContent;
	private Timestamp insertTime;
	private String flag;
	private String dbChannelRecordId;

	// Constructors

	/** default constructor */
	public MiddleSms() {
	}

	/** minimal constructor */
	public MiddleSms(Long id) {
		this.id = id;
	}

	/** full constructor */
	public MiddleSms(Long id, String sendNo, String sendContent,
			Timestamp insertTime, String flag, String dbChannelRecordId) {
		this.id = id;
		this.sendNo = sendNo;
		this.sendContent = sendContent;
		this.insertTime = insertTime;
		this.flag = flag;
		this.dbChannelRecordId = dbChannelRecordId;
	}

	// Property accessors

	public Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSendNo() {
		return sendNo;
	}

	public void setSendNo(String sendNo) {
		this.sendNo = sendNo;
	}

	public String getSendContent() {
		return this.sendContent;
	}

	public void setSendContent(String sendContent) {
		this.sendContent = sendContent;
	}

	public Timestamp getInsertTime() {
		return this.insertTime;
	}

	public void setInsertTime(Timestamp insertTime) {
		this.insertTime = insertTime;
	}

	public String getFlag() {
		return this.flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public String getDbChannelRecordId() {
		return this.dbChannelRecordId;
	}

	public void setDbChannelRecordId(String dbChannelRecordId) {
		this.dbChannelRecordId = dbChannelRecordId;
	}

}