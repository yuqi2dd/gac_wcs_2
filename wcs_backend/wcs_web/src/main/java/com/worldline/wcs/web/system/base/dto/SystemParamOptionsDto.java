package com.worldline.wcs.web.system.base.dto;

import java.util.List;

public class SystemParamOptionsDto {
    private List<SystemParamOptionDto> orgForParam;
    private List<SystemParamOptionDto> taskTypeForParam;
    private List<SystemParamOptionDto> yesOrNo;

    public SystemParamOptionsDto(
            List<SystemParamOptionDto> orgForParam,
            List<SystemParamOptionDto> taskTypeForParam,
            List<SystemParamOptionDto> yesOrNo) {
        this.orgForParam = orgForParam;
        this.taskTypeForParam = taskTypeForParam;
        this.yesOrNo = yesOrNo;
    }

    public List<SystemParamOptionDto> getOrgForParam() { return orgForParam; }
    public void setOrgForParam(List<SystemParamOptionDto> orgForParam) { this.orgForParam = orgForParam; }
    public List<SystemParamOptionDto> getTaskTypeForParam() { return taskTypeForParam; }
    public void setTaskTypeForParam(List<SystemParamOptionDto> taskTypeForParam) { this.taskTypeForParam = taskTypeForParam; }
    public List<SystemParamOptionDto> getYesOrNo() { return yesOrNo; }
    public void setYesOrNo(List<SystemParamOptionDto> yesOrNo) { this.yesOrNo = yesOrNo; }
}
