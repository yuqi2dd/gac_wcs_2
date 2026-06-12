package net.atos.wcs.entity.gl;

import java.util.Date;

/**
 * BdGlHeadId entity. @author MyEclipse Persistence Tools
 */

public class GlHead implements java.io.Serializable {

	// Fields

	private String id;
	private String recordType;
	private String filecode;
	private Date transactionDate;
	private Date systemDate;
	private String systemTime;
	private Integer totalLinesCount;
	private Date fileExportDate;

	// Constructors

	/** default constructor */
	public GlHead() {
	}

	/** minimal constructor */
	public GlHead(String id, Date transactionDate, Date fileExportDate) {
		this.id = id;
		this.transactionDate = transactionDate;
		this.fileExportDate = fileExportDate;
	}

	/** full constructor */
	public GlHead(String id, String recordType, String filecode,
			Date transactionDate, Date systemDate, String systemTime,
			Integer totalLinesCount, Date fileExportDate) {
		this.id = id;
		this.recordType = recordType;
		this.filecode = filecode;
		this.transactionDate = transactionDate;
		this.systemDate = systemDate;
		this.systemTime = systemTime;
		this.totalLinesCount = totalLinesCount;
		this.fileExportDate = fileExportDate;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getRecordType() {
		return this.recordType;
	}

	public void setRecordType(String recordType) {
		this.recordType = recordType;
	}

	public String getFilecode() {
		return this.filecode;
	}

	public void setFilecode(String filecode) {
		this.filecode = filecode;
	}

	public Date getTransactionDate() {
		return this.transactionDate;
	}

	public void setTransactionDate(Date transactionDate) {
		this.transactionDate = transactionDate;
	}

	public Date getSystemDate() {
		return this.systemDate;
	}

	public void setSystemDate(Date systemDate) {
		this.systemDate = systemDate;
	}

	public String getSystemTime() {
		return this.systemTime;
	}

	public void setSystemTime(String systemTime) {
		this.systemTime = systemTime;
	}

	public Integer getTotalLinesCount() {
		return this.totalLinesCount;
	}

	public void setTotalLinesCount(Integer totalLinesCount) {
		this.totalLinesCount = totalLinesCount;
	}

	public Date getFileExportDate() {
		return this.fileExportDate;
	}

	public void setFileExportDate(Date fileExportDate) {
		this.fileExportDate = fileExportDate;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof GlHead))
			return false;
		GlHead castOther = (GlHead) other;

		return ((this.getId() == castOther.getId()) || (this.getId() != null
				&& castOther.getId() != null && this.getId().equals(
				castOther.getId())))
				&& ((this.getRecordType() == castOther.getRecordType()) || (this
						.getRecordType() != null
						&& castOther.getRecordType() != null && this
						.getRecordType().equals(castOther.getRecordType())))
				&& ((this.getFilecode() == castOther.getFilecode()) || (this
						.getFilecode() != null
						&& castOther.getFilecode() != null && this
						.getFilecode().equals(castOther.getFilecode())))
				&& ((this.getTransactionDate() == castOther
						.getTransactionDate()) || (this.getTransactionDate() != null
						&& castOther.getTransactionDate() != null && this
						.getTransactionDate().equals(
								castOther.getTransactionDate())))
				&& ((this.getSystemDate() == castOther.getSystemDate()) || (this
						.getSystemDate() != null
						&& castOther.getSystemDate() != null && this
						.getSystemDate().equals(castOther.getSystemDate())))
				&& ((this.getSystemTime() == castOther.getSystemTime()) || (this
						.getSystemTime() != null
						&& castOther.getSystemTime() != null && this
						.getSystemTime().equals(castOther.getSystemTime())))
				&& ((this.getTotalLinesCount() == castOther
						.getTotalLinesCount()) || (this.getTotalLinesCount() != null
						&& castOther.getTotalLinesCount() != null && this
						.getTotalLinesCount().equals(
								castOther.getTotalLinesCount())))
				&& ((this.getFileExportDate() == castOther.getFileExportDate()) || (this
						.getFileExportDate() != null
						&& castOther.getFileExportDate() != null && this
						.getFileExportDate().equals(
								castOther.getFileExportDate())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result + (getId() == null ? 0 : this.getId().hashCode());
		result = 37
				* result
				+ (getRecordType() == null ? 0 : this.getRecordType()
						.hashCode());
		result = 37 * result
				+ (getFilecode() == null ? 0 : this.getFilecode().hashCode());
		result = 37
				* result
				+ (getTransactionDate() == null ? 0 : this.getTransactionDate()
						.hashCode());
		result = 37
				* result
				+ (getSystemDate() == null ? 0 : this.getSystemDate()
						.hashCode());
		result = 37
				* result
				+ (getSystemTime() == null ? 0 : this.getSystemTime()
						.hashCode());
		result = 37
				* result
				+ (getTotalLinesCount() == null ? 0 : this.getTotalLinesCount()
						.hashCode());
		result = 37
				* result
				+ (getFileExportDate() == null ? 0 : this.getFileExportDate()
						.hashCode());
		return result;
	}

}