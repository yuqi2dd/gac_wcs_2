package com.worldline.wcs.base.jpa.dataselector;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_DATA_SELECTOR_COLUMN")
public class DataSelectorColumn {

    @Id
    @Column(name = "COLUMN_ID", length = 32)
    private String columnId;

    @Column(name = "TABLE_ID")
    private String tableId;

    @Column(name = "ROW_ID")
    private String rowId;

    @Column(name = "COLUMN_NAME", nullable = false, length = 60)
    private String columnName;

    @Column(name = "COLUMN_TYPE", nullable = false, length = 10)
    private String columnType;

    @Column(name = "COLUMN_OPERATOR", nullable = false, length = 10)
    private String columnOperator;

    @Column(name = "COLUMN_VALUE", nullable = false, length = 200)
    private String columnValue;

    public String getColumnId() {
        return columnId;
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
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnType() {
        return columnType;
    }

    public void setColumnType(String columnType) {
        this.columnType = columnType;
    }

    public String getColumnOperator() {
        return columnOperator;
    }

    public void setColumnOperator(String columnOperator) {
        this.columnOperator = columnOperator;
    }

    public String getColumnValue() {
        return columnValue;
    }

    public void setColumnValue(String columnValue) {
        this.columnValue = columnValue;
    }
}
