package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.LinkedHashMap;
import java.util.Map;

/** 内存中的决策表。 */
public class RuleTable {

    private String key;
    private String name;
    private String seq;
    private String status;
    private RuleSet ruleSet;
    private Map<String, ConditionDef> conditionDefMap = new LinkedHashMap<>();
    private Map<String, RuleRow> rowMap = new LinkedHashMap<>();

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @JsonIgnore
    public RuleSet getRuleSet() {
        return ruleSet;
    }

    public void setRuleSet(RuleSet ruleSet) {
        this.ruleSet = ruleSet;
    }

    public Map<String, ConditionDef> getConditionDefMap() {
        return conditionDefMap;
    }

    public void setConditionDefMap(Map<String, ConditionDef> conditionDefMap) {
        this.conditionDefMap = conditionDefMap;
    }

    public Map<String, RuleRow> getRowMap() {
        return rowMap;
    }

    public void setRowMap(Map<String, RuleRow> rowMap) {
        this.rowMap = rowMap;
    }
}
