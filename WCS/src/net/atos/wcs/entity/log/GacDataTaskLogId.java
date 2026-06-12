package net.atos.wcs.entity.log;

import java.util.Date;

/**
 * GacDataTaskLogId entity. @author MyEclipse Persistence Tools
 */

public class GacDataTaskLogId implements java.io.Serializable {

	// Fields

	private String taskName;
	private Date taskDate;

	// Constructors

	/** default constructor */
	public GacDataTaskLogId() {
	}

	/** full constructor */
	public GacDataTaskLogId(String taskName, Date taskDate) {
		this.taskName = taskName;
		this.taskDate = taskDate;
	}

	// Property accessors

	public String getTaskName() {
		return this.taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public Date getTaskDate() {
		return this.taskDate;
	}

	public void setTaskDate(Date taskDate) {
		this.taskDate = taskDate;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof GacDataTaskLogId))
			return false;
		GacDataTaskLogId castOther = (GacDataTaskLogId) other;

		return ((this.getTaskName() == castOther.getTaskName()) || (this
				.getTaskName() != null && castOther.getTaskName() != null && this
				.getTaskName().equals(castOther.getTaskName())))
				&& ((this.getTaskDate() == castOther.getTaskDate()) || (this
						.getTaskDate() != null
						&& castOther.getTaskDate() != null && this
						.getTaskDate().equals(castOther.getTaskDate())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getTaskName() == null ? 0 : this.getTaskName().hashCode());
		result = 37 * result
				+ (getTaskDate() == null ? 0 : this.getTaskDate().hashCode());
		return result;
	}

}