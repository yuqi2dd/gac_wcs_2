package com.worldline.wcs.web.rulemanager.common.dto;

import java.util.ArrayList;
import java.util.List;

/** 规则集详情（信息区 + 决策表清单）。 */
public class RuleSetDetailDto {

    private String ruleType;
    private String ruleKey;
    private String ruleSetName;
    private String description;
    private String version;
    private String status;
    private String deployMethod;
    private String deployTime;
    private String preDeployTime;
    private String modifyUser;
    private String modifyTime;
    private String approveUser;
    private String approveTime;
    /** 规则定义属性清单（实体/属性/类型/单位）。 */
    private List<AttributeOptionDto> attributes = new ArrayList<>();
    /** 结果定义清单（规则结果/脚本/单位）。 */
    private List<ResultDefInfoDto> resultDefs = new ArrayList<>();
    private List<RuleSetTableItemDto> tables = new ArrayList<>();

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getRuleKey() {
        return ruleKey;
    }

    public void setRuleKey(String ruleKey) {
        this.ruleKey = ruleKey;
    }

    public String getRuleSetName() {
        return ruleSetName;
    }

    public void setRuleSetName(String ruleSetName) {
        this.ruleSetName = ruleSetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDeployMethod() {
        return deployMethod;
    }

    public void setDeployMethod(String deployMethod) {
        this.deployMethod = deployMethod;
    }

    public String getDeployTime() {
        return deployTime;
    }

    public void setDeployTime(String deployTime) {
        this.deployTime = deployTime;
    }

    public String getPreDeployTime() {
        return preDeployTime;
    }

    public void setPreDeployTime(String preDeployTime) {
        this.preDeployTime = preDeployTime;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public String getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(String modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getApproveUser() {
        return approveUser;
    }

    public void setApproveUser(String approveUser) {
        this.approveUser = approveUser;
    }

    public String getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(String approveTime) {
        this.approveTime = approveTime;
    }

    public List<AttributeOptionDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<AttributeOptionDto> attributes) {
        this.attributes = attributes;
    }

    public List<ResultDefInfoDto> getResultDefs() {
        return resultDefs;
    }

    public void setResultDefs(List<ResultDefInfoDto> resultDefs) {
        this.resultDefs = resultDefs;
    }

    public List<RuleSetTableItemDto> getTables() {
        return tables;
    }

    public void setTables(List<RuleSetTableItemDto> tables) {
        this.tables = tables;
    }
}
