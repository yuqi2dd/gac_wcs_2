package com.worldline.wcs.web.rulemanager.maintain.dto;

/** 部署申请请求。 */
public class DeployApplyRequest {

    private String ruleType;
    private String deployMethod;
    private String deployDate;

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getDeployMethod() {
        return deployMethod;
    }

    public void setDeployMethod(String deployMethod) {
        this.deployMethod = deployMethod;
    }

    public String getDeployDate() {
        return deployDate;
    }

    public void setDeployDate(String deployDate) {
        this.deployDate = deployDate;
    }
}
