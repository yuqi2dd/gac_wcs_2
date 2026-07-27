package com.worldline.wcs.web.rulemanager.maintain.dto;

/** 条件列定义变更请求。 */
public class ConditionDefRequest {

    private String ruleType;
    private String tableKey;
    private String conditionDefKey;
    private String attributeKey;

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getTableKey() {
        return tableKey;
    }

    public void setTableKey(String tableKey) {
        this.tableKey = tableKey;
    }

    public String getConditionDefKey() {
        return conditionDefKey;
    }

    public void setConditionDefKey(String conditionDefKey) {
        this.conditionDefKey = conditionDefKey;
    }

    public String getAttributeKey() {
        return attributeKey;
    }

    public void setAttributeKey(String attributeKey) {
        this.attributeKey = attributeKey;
    }
}
