package com.worldline.wcs.web.system.base.dto;

public class SystemParamFilterDto {
    private String paramName;
    private String paramValue;
    private String isvalid;

    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
}
