package com.worldline.wcs.web.system.base.dto;

public class SystemParamDetailDto {
    private String orgId;
    private String taskTypeId;
    private String paramName;
    private String paramValue;
    private String paramDesc;
    private String paramDescEn;
    private String paramDescI18N;
    private String isvalid;
    private String updateDate;

    public SystemParamDetailDto(
            String orgId,
            String taskTypeId,
            String paramName,
            String paramValue,
            String paramDesc,
            String paramDescEn,
            String paramDescI18N,
            String isvalid,
            String updateDate) {
        this.orgId = orgId;
        this.taskTypeId = taskTypeId;
        this.paramName = paramName;
        this.paramValue = paramValue;
        this.paramDesc = paramDesc;
        this.paramDescEn = paramDescEn;
        this.paramDescI18N = paramDescI18N;
        this.isvalid = isvalid;
        this.updateDate = updateDate;
    }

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
    public String getParamDescI18N() { return paramDescI18N; }
    public void setParamDescI18N(String paramDescI18N) { this.paramDescI18N = paramDescI18N; }
    public String getIsvalid() { return isvalid; }
    public void setIsvalid(String isvalid) { this.isvalid = isvalid; }
    public String getUpdateDate() { return updateDate; }
    public void setUpdateDate(String updateDate) { this.updateDate = updateDate; }
}
