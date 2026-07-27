package com.worldline.wcs.web.rulemanager.maintain.dto;

import java.util.ArrayList;
import java.util.List;

/** 编辑行请求。 */
public class EditRowRequest {

    private String ruleType;
    private String tableKey;
    private String rowKey;
    private List<String> operatorKeys = new ArrayList<>();
    private List<String> conditionValues = new ArrayList<>();
    private List<String> resultValues = new ArrayList<>();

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

    public String getRowKey() {
        return rowKey;
    }

    public void setRowKey(String rowKey) {
        this.rowKey = rowKey;
    }

    public List<String> getOperatorKeys() {
        return operatorKeys;
    }

    public void setOperatorKeys(List<String> operatorKeys) {
        this.operatorKeys = operatorKeys;
    }

    public List<String> getConditionValues() {
        return conditionValues;
    }

    public void setConditionValues(List<String> conditionValues) {
        this.conditionValues = conditionValues;
    }

    public List<String> getResultValues() {
        return resultValues;
    }

    public void setResultValues(List<String> resultValues) {
        this.resultValues = resultValues;
    }
}
