package net.atos.wcs.entity.dataselector;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

/**
 * CtDataSelectorTable entity. @author MyEclipse Persistence Tools
 */

public class DataSelectorTable implements java.io.Serializable {

	// Fields

	private String tableId;
	private String tableName;
	private String tableType;
	private Timestamp modifyTime;
	private Set rowList = new HashSet();

	// Constructors

	/** default constructor */
	public DataSelectorTable() {
	}

	/** minimal constructor */
	public DataSelectorTable(String tableId, String tableName,
			String tableType, Timestamp modifyTime) {
		this.tableId = tableId;
		this.tableName = tableName;
		this.tableType = tableType;
		this.modifyTime = modifyTime;
	}
	// Property accessors

	public String getTableId() {
		return this.tableId;
	}

	public void setTableId(String tableId) {
		this.tableId = tableId;
	}

	public String getTableName() {
		return this.tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public String getTableType() {
		return this.tableType;
	}

	public void setTableType(String tableType) {
		this.tableType = tableType;
	}

	public Timestamp getModifyTime() {
		return this.modifyTime;
	}

	public void setModifyTime(Timestamp modifyTime) {
		this.modifyTime = modifyTime;
	}

	public Set getRowList() {
		return rowList;
	}
	
	public void setRowList(Set rowList) {
		this.rowList = rowList;
	}
}