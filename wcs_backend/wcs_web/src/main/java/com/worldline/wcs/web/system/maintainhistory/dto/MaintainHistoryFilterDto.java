package com.worldline.wcs.web.system.maintainhistory.dto;

public class MaintainHistoryFilterDto {
    private String modleType;
    private String operateType;
    private String operator;

    public String getModleType() {
        return modleType;
    }

    public void setModleType(String modleType) {
        this.modleType = modleType;
    }

    public String getOperateType() {
        return operateType;
    }

    public void setOperateType(String operateType) {
        this.operateType = operateType;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}
