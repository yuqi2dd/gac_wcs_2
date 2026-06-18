package com.worldline.wcs.base.jpa.dataselector;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CT_DATA_SELECTOR_ROW")
public class DataSelectorRow {

    @Id
    @Column(name = "ROW_ID", length = 32)
    private String rowId;

    @Column(name = "ROW_RESULT", nullable = false, length = 10)
    private String rowResult;

    @Column(name = "ROW_RESULTNAME", length = 10)
    private String rowResultName;

    @Column(name = "OB_TYPE", length = 5)
    private String obType;

    @Column(name = "WHERE_SQL", nullable = false)
    private String whereSql;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_TIME", nullable = false)
    private Date modifyTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "TABLE_ID", nullable = false, length = 32)
    private String dataSelectorTable;

    public String getRowId() {
        return rowId;
    }

    public void setRowId(String rowId) {
        this.rowId = rowId;
    }

    public String getRowResult() {
        return rowResult;
    }

    public void setRowResult(String rowResult) {
        this.rowResult = rowResult;
    }

    public String getRowResultName() {
        return rowResultName;
    }

    public void setRowResultName(String rowResultName) {
        this.rowResultName = rowResultName;
    }

    public String getObType() {
        return obType;
    }

    public void setObType(String obType) {
        this.obType = obType;
    }

    public String getWhereSql() {
        return whereSql;
    }

    public void setWhereSql(String whereSql) {
        this.whereSql = whereSql;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getDataSelectorTable() {
        return dataSelectorTable;
    }

    public void setDataSelectorTable(String dataSelectorTable) {
        this.dataSelectorTable = dataSelectorTable;
    }
}
