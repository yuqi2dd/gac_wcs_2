package net.atos.wcs.entity.dataselector;

import java.util.Date;

/**
 * CtDataSelectorRow entity. @author MyEclipse Persistence Tools
 */

public class DataSelectorRow implements java.io.Serializable {

	// Fields

	private String rowId;
	private DataSelectorTable dataSelectorTable;
	private String rowResult;
	private String rowResultName;
	private String obType;
	private String whereSql;
	private Date modifyTime;
	private Date createTime;

	// Constructors

	/** default constructor */
	public DataSelectorRow() {
	}

	/** minimal constructor */
	public DataSelectorRow(String rowId,
			DataSelectorTable dataSelectorTable, String rowResult,String rowResultName,
			String obType, String whereSql, Date modifyTime,
			Date createTime) {
		this.rowId = rowId;
		this.dataSelectorTable = dataSelectorTable;
		this.rowResult = rowResult;
		this.rowResultName = rowResultName;
		this.obType = obType;
		this.whereSql = whereSql;
		this.modifyTime = modifyTime;
		this.createTime = createTime;
	}

	// Property accessors

	public String getRowId() {
		return this.rowId;
	}

	public void setRowId(String rowId) {
		this.rowId = rowId;
	}

	public DataSelectorTable getDataSelectorTable() {
		return dataSelectorTable;
	}

	public void setDataSelectorTable(DataSelectorTable dataSelectorTable) {
		this.dataSelectorTable = dataSelectorTable;
	}

	public String getRowResult() {
		return this.rowResult;
	}

	public void setRowResult(String rowResult) {
		this.rowResult = rowResult;
	}

	public String getObType() {
		return this.obType;
	}

	public void setObType(String obType) {
		this.obType = obType;
	}

	public String getWhereSql() {
		return this.whereSql;
	}

	public void setWhereSql(String whereSql) {
		this.whereSql = whereSql;
	}

	public Date getModifyTime() {
		return this.modifyTime;
	}

	public void setModifyTime(Date modifyTime) {
		this.modifyTime = modifyTime;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getRowResultName() {
		return rowResultName;
	}

	public void setRowResultName(String rowResultName) {
		this.rowResultName = rowResultName;
	}

}