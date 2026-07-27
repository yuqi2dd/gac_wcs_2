package com.worldline.wcs.web.rulemanager.common.dto;

/** 决策表条件列。 */
public class ConditionColumnDto {

    private String key;
    private String seq;
    private String attributeKey;
    private String note;
    private String enumKey;
    private String paramType;
    private String paramTypeLabel;
    private String unit;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getAttributeKey() {
        return attributeKey;
    }

    public void setAttributeKey(String attributeKey) {
        this.attributeKey = attributeKey;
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
