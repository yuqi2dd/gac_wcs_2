package com.worldline.wcs.base.jpa.dataselector;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CT_DATA_SELECTOR_TABLE")
public class DataSelectorTable {

    @Id
    @Column(name = "TABLE_ID", length = 32)
    private String tableId;

    @Column(name = "TABLE_NAME", nullable = false, length = 60)
    private String tableName;

    @Column(name = "TABLE_TYPE", nullable = false, length = 5)
    private String tableType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_TIME", nullable = false)
    private Date modifyTime;

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableType() {
        return tableType;
    }

    public void setTableType(String tableType) {
        this.tableType = tableType;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }
}
