package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.Size;

public class SystemParamUpdateRequest {
    @Size(max = 300)
    private String paramValue;

    @Size(max = 200)
    private String paramDesc;

    @Size(max = 200)
    private String paramDescEn;

    @Size(max = 1)
    private String isvalid;

    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getParamDesc() { return paramDesc; }
    public void setParamDesc(String paramDesc) { this.paramDesc = paramDesc; }
    public String getParamDescEn() { return paramDescEn; }
    public void setParamDescEn(String paramDescEn) { this.paramDescEn = paramDescEn; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
}
