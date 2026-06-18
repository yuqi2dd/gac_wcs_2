package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_EDIT_ENTITY")
public class EditEntity {

    @Id
    @Column(name = "EDIT_NO", length = 14)
    private String editNo;

    @Column(name = "ENTITY_NAME", length = 20)
    private String entityName;

    @Column(name = "COLUMN_NAME", length = 20)
    private String columnName;

    @Column(name = "PREVIOUS_VALUE")
    private String previousValue;

    @Column(name = "COLUMN_VALUE")
    private String columnValue;

    @Column(name = "FINAL_VALUE")
    private String finalValue;

    @Column(name = "APPLY_SYS_ID", nullable = false, length = 14)
    private String billApply;

    public String getEditNo() {
        return editNo;
    }

    public void setEditNo(String editNo) {
        this.editNo = editNo;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getPreviousValue() {
        return previousValue;
    }

    public void setPreviousValue(String previousValue) {
        this.previousValue = previousValue;
    }

    public String getColumnValue() {
        return columnValue;
    }

    public void setColumnValue(String columnValue) {
        this.columnValue = columnValue;
    }

    public String getFinalValue() {
        return finalValue;
    }

    public void setFinalValue(String finalValue) {
        this.finalValue = finalValue;
    }

    public String getBillApply() {
        return billApply;
    }

    public void setBillApply(String billApply) {
        this.billApply = billApply;
    }
}
