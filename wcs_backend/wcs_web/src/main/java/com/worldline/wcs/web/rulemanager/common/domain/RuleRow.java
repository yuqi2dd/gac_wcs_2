package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.LinkedHashMap;
import java.util.Map;

/** 决策表中的一行。 */
public class RuleRow {

    private String key;
    private String seq;
    private String statusCode;
    private RuleTable table;
    private Map<String, ConditionCell> conditionCellMap = new LinkedHashMap<>();
    private Map<String, ResultCell> resultCellMap = new LinkedHashMap<>();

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

    @JsonIgnore
    public RuleTable getTable() {
        return table;
    }

    public void setTable(RuleTable table) {
        this.table = table;
    }

    public Map<String, ConditionCell> getConditionCellMap() {
        return conditionCellMap;
    }

    public void setConditionCellMap(Map<String, ConditionCell> conditionCellMap) {
        this.conditionCellMap = conditionCellMap;
    }

    public Map<String, ResultCell> getResultCellMap() {
        return resultCellMap;
    }

    public void setResultCellMap(Map<String, ResultCell> resultCellMap) {
        this.resultCellMap = resultCellMap;
    }
}
