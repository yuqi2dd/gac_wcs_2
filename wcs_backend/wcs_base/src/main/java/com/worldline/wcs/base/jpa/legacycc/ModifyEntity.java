package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_MODIFY_ENTITY")
public class ModifyEntity {

    @Id
    @Column(name = "MODIFY_NO", length = 14)
    private String modifyNo;

    @Column(name = "APPLY_SYS_ID", length = 14)
    private String applySysId;

    @Column(name = "ENTITY_NAME", length = 20)
    private String entityName;

    @Column(name = "COLUMN_NAME", length = 20)
    private String columnName;

    @Column(name = "COLUMN_VALUE")
    private String columnValue;

    @Column(name = "MODIFIER_ID")
    private String modifierId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_TIME")
    private Date modifyTime;

    @Column(name = "NOTE", length = 30)
    private String note;

    @Column(name = "EDIT_NO", nullable = false, length = 14)
    private String editEntity;

    public String getModifyNo() {
        return modifyNo;
    }

    public void setModifyNo(String modifyNo) {
        this.modifyNo = modifyNo;
    }

    public String getApplySysId() {
        return applySysId;
    }

    public void setApplySysId(String applySysId) {
        this.applySysId = applySysId;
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

    public String getColumnValue() {
        return columnValue;
    }

    public void setColumnValue(String columnValue) {
        this.columnValue = columnValue;
    }

    public String getModifierId() {
        return modifierId;
    }

    public void setModifierId(String modifierId) {
        this.modifierId = modifierId;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getEditEntity() {
        return editEntity;
    }

    public void setEditEntity(String editEntity) {
        this.editEntity = editEntity;
    }
}
