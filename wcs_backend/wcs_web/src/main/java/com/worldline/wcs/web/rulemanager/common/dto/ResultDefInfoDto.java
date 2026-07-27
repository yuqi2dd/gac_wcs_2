package com.worldline.wcs.web.rulemanager.common.dto;

/** 规则集详情中的结果定义行（旧 editRule「条件列」区：规则结果/脚本/单位）。 */
public class ResultDefInfoDto {

    private String key;
    private String seq;
    private String note;
    private String script;
    private String unit;
    private String enumKey;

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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getScript() {
        return script;
    }

    public void setScript(String script) {
        this.script = script;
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
}
