package com.worldline.wcs.web.rulemanager.common.dto;

/** 枚举选项（对齐旧 EnumLoader：id / value）。 */
public class EnumOptionDto {

    private String id;
    private String label;

    public EnumOptionDto() {}

    public EnumOptionDto(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
