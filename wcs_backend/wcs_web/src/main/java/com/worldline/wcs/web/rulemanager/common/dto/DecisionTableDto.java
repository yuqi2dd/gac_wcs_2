package com.worldline.wcs.web.rulemanager.common.dto;

import java.util.ArrayList;
import java.util.List;

/** 决策表网格。 */
public class DecisionTableDto {

    private String ruleType;
    private String tableKey;
    private String tableName;
    private String tableNote;
    private String status;
    /** 规则集状态（编辑行后前端同步详情区用）。 */
    private String ruleSetStatus;
    private List<ConditionColumnDto> conditionColumns = new ArrayList<>();
    private List<ResultColumnDto> resultColumns = new ArrayList<>();
    private List<DecisionTableRowDto> rows = new ArrayList<>();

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

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableNote() {
        return tableNote;
    }

    public void setTableNote(String tableNote) {
        this.tableNote = tableNote;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRuleSetStatus() {
        return ruleSetStatus;
    }

    public void setRuleSetStatus(String ruleSetStatus) {
        this.ruleSetStatus = ruleSetStatus;
    }

    public List<ConditionColumnDto> getConditionColumns() {
        return conditionColumns;
    }

    public void setConditionColumns(List<ConditionColumnDto> conditionColumns) {
        this.conditionColumns = conditionColumns;
    }

    public List<ResultColumnDto> getResultColumns() {
        return resultColumns;
    }

    public void setResultColumns(List<ResultColumnDto> resultColumns) {
        this.resultColumns = resultColumns;
    }

    public List<DecisionTableRowDto> getRows() {
        return rows;
    }

    public void setRows(List<DecisionTableRowDto> rows) {
        this.rows = rows;
    }
}
