package com.worldline.wcs.web.system.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SystemParamCreateRequest {
    @NotBlank
    @Size(max = 10)
    private String orgId;

    @NotBlank
    @Size(max = 10)
    private String taskTypeId;

    @NotBlank
    @Size(max = 20)
    private String paramName;

    @NotBlank
    @Size(max = 300)
    private String paramValue;

    @Size(max = 200)
    private String paramDesc;

    @Size(max = 200)
    private String paramDescEn;

    @NotBlank
    @Size(max = 1)
    private String isvalid;

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }
    public String getTaskTypeId() { return taskTypeId; }
    public void setTaskTypeId(String taskTypeId) { this.taskTypeId = taskTypeId; }
    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getParamDesc() { return paramDesc; }
    public void setParamDesc(String paramDesc) { this.paramDesc = paramDesc; }
    public String getParamDescEn() { return paramDescEn; }
    public void setParamDescEn(String paramDescEn) { this.paramDescEn = paramDescEn; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
}
