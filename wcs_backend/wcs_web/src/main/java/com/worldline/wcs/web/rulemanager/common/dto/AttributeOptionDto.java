package com.worldline.wcs.web.rulemanager.common.dto;

/** 条件列可选属性（扁平，避免 RuleAttribute↔RuleEntity 循环序列化）。 */
public class AttributeOptionDto {

    private String attr;
    private String note;
    private String enumKey;
    private String entityAlias;
    private String entityNote;
    private String paramType;
    private String paramTypeLabel;
    private String unit;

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

    public String getEnumKey() {
        return enumKey;
    }

    public void setEnumKey(String enumKey) {
        this.enumKey = enumKey;
    }

    public String getEntityAlias() {
        return entityAlias;
    }

    public void setEntityAlias(String entityAlias) {
        this.entityAlias = entityAlias;
    }

    public String getEntityNote() {
        return entityNote;
    }

    public void setEntityNote(String entityNote) {
        this.entityNote = entityNote;
    }

    public String getParamType() {
        return paramType;
    }

    public void setParamType(String paramType) {
        this.paramType = paramType;
    }

    public String getParamTypeLabel() {
        return paramTypeLabel;
    }

    public void setParamTypeLabel(String paramTypeLabel) {
        this.paramTypeLabel = paramTypeLabel;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
