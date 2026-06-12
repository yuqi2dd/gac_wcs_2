package net.atos.wcs.entity.dataselector;

/**
 * CtDataSelectorColumn entity. @author MyEclipse Persistence Tools
 */

public class DataSelectorColumn implements java.io.Serializable {

	// Fields

	private String columnId;
	private String tableId;
	private String rowId;
	private String columnName;
	private String columnType;
	private String columnOperator;
	private String columnValue;

	// Constructors

	/** default constructor */
	public DataSelectorColumn() {
	}

	/** full constructor */
	public DataSelectorColumn(String columnId, String columnName,
			String columnType, String columnOperator, String columnValue) {
		this.columnId = columnId;
		this.columnName = columnName;
		this.columnType = columnType;
		this.columnOperator = columnOperator;
		this.columnValue = columnValue;
	}

	// Property accessors

	public String getColumnId() {
		return this.columnId;
	}

	public void setColumnId(String columnId) {
		this.columnId = columnId;
	}

	public String getTableId() {
		return tableId;
	}

	public void setTableId(String tableId) {
		this.tableId = tableId;
	}

	public String getRowId() {
		return rowId;
	}

	public void setRowId(String rowId) {
		this.rowId = rowId;
	}

	public String getColumnName() {
		return this.columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public String getColumnType() {
		return this.columnType;
	}

	public void setColumnType(String columnType) {
		this.columnType = columnType;
	}

	public String getColumnOperator() {
		return this.columnOperator;
	}

	public void setColumnOperator(String columnOperator) {
		this.columnOperator = columnOperator;
	}

	public String getColumnValue() {
		return this.columnValue;
	}

	public void setColumnValue(String columnValue) {
		this.columnValue = columnValue;
	}

}