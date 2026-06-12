package net.atos.wcs.entity.log;

import java.sql.Timestamp;

/**
 * GacDataTaskLog entity. @author MyEclipse Persistence Tools
 */

public class GacDataTaskLog implements java.io.Serializable {

	// Fields

	private GacDataTaskLogId id;
	private Timestamp startTime;
	private Timestamp stopTime;
	private String comments;

	// Constructors

	/** default constructor */
	public GacDataTaskLog() {
	}

	/** minimal constructor */
	public GacDataTaskLog(GacDataTaskLogId id) {
		this.id = id;
	}

	/** full constructor */
	public GacDataTaskLog(GacDataTaskLogId id, Timestamp startTime,
			Timestamp stopTime, String comments) {
		this.id = id;
		this.startTime = startTime;
		this.stopTime = stopTime;
		this.comments = comments;
	}

	// Property accessors

	public GacDataTaskLogId getId() {
		return this.id;
	}

	public void setId(GacDataTaskLogId id) {
		this.id = id;
	}

	public Timestamp getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Timestamp startTime) {
		this.startTime = startTime;
	}

	public Timestamp getStopTime() {
		return this.stopTime;
	}

	public void setStopTime(Timestamp stopTime) {
		this.stopTime = stopTime;
	}

	public String getComments() {
		return this.comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

}