package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** 规则定义中的条件属性。 */
public class RuleAttribute {

    private String attr;
    private String note;
    private String description;
    private String unit;
    private String enumKey;
    private String dataType;
    private RuleEntity entity;

    public String getAttr() {
        return attr;
    }

    public void setAttr(String attr) {
        this.attr = attr;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getEnumKey() {
        return enumKey;
    }

    public void setEnumKey(String enumKey) {
        this.enumKey = enumKey;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    /** 所属实体反向引用，禁止进入 JSON，避免与 RuleEntity.attributes 循环。 */
    @JsonIgnore
    public RuleEntity getEntity() {
        return entity;
    }

    public void setEntity(RuleEntity entity) {
        this.entity = entity;
    }
}
