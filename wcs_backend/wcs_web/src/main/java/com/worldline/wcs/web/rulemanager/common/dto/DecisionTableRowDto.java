package com.worldline.wcs.web.rulemanager.common.dto;

import java.util.ArrayList;
import java.util.List;

/** 决策表行视图。 */
public class DecisionTableRowDto {

    private String key;
    private String seq;
    private String statusCode;
    private List<String> conditionValues = new ArrayList<>();
    private List<String> conditionDisplays = new ArrayList<>();
    private List<String> operatorKeys = new ArrayList<>();
    private List<String> resultValues = new ArrayList<>();
    private List<String> resultDisplays = new ArrayList<>();

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public List<String> getConditionValues() {
        return conditionValues;
    }

    public void setConditionValues(List<String> conditionValues) {
        this.conditionValues = conditionValues;
    }

    public List<String> getConditionDisplays() {
        return conditionDisplays;
    }

    public void setConditionDisplays(List<String> conditionDisplays) {
        this.conditionDisplays = conditionDisplays;
    }

    public List<String> getOperatorKeys() {
        return operatorKeys;
    }

    public void setOperatorKeys(List<String> operatorKeys) {
        this.operatorKeys = operatorKeys;
    }

    public List<String> getResultValues() {
        return resultValues;
    }

    public void setResultValues(List<String> resultValues) {
        this.resultValues = resultValues;
    }

    public List<String> getResultDisplays() {
        return resultDisplays;
    }

    public void setResultDisplays(List<String> resultDisplays) {
        this.resultDisplays = resultDisplays;
    }
}
