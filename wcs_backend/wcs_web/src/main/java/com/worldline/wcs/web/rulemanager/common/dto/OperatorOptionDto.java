package com.worldline.wcs.web.rulemanager.common.dto;

/** 条件运算符下拉选项（对齐旧 REUI SelectBox）。 */
public class OperatorOptionDto {

    private String key;
    private String note;
    private boolean noParams;
    private String paramType;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isNoParams() {
        return noParams;
    }

    public void setNoParams(boolean noParams) {
        this.noParams = noParams;
    }

    public String getParamType() {
        return paramType;
    }

    public void setParamType(String paramType) {
        this.paramType = paramType;
    }
}
