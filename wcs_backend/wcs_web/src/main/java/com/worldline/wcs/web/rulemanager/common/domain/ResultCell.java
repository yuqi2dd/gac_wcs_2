package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** 行内结果单元格。 */
public class ResultCell {

    private ResultDef resultDef;
    private String value;

    public String getKey() {
        return resultDef != null ? resultDef.getKey() : null;
    }

    @JsonIgnore
    public ResultDef getResultDef() {
        return resultDef;
    }

    public void setResultDef(ResultDef resultDef) {
        this.resultDef = resultDef;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
