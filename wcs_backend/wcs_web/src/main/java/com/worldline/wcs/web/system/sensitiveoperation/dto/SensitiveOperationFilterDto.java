package com.worldline.wcs.web.system.sensitiveoperation.dto;

public class SensitiveOperationFilterDto {
    private String modelType;
    private String operateType;
    private String operator;
    private String operateTimeFrom;
    private String operateTimeTo;

    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
    public String getOperateType() { return operateType; }
    public void setOperateType(String operateType) { this.operateType = operateType; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getOperateTimeFrom() { return operateTimeFrom; }
    public void setOperateTimeFrom(String operateTimeFrom) { this.operateTimeFrom = operateTimeFrom; }
    public String getOperateTimeTo() { return operateTimeTo; }
    public void setOperateTimeTo(String operateTimeTo) { this.operateTimeTo = operateTimeTo; }
}
