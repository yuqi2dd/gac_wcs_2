package com.worldline.wcs.web.rulemanager.common.domain;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import java.util.LinkedHashMap;
import java.util.Map;

/** 运行时规则集聚合：定义 + 元数据 + 决策表内容。 */
public class RuleSet {

    private RuleSetDef def;
    private RuleSetTypeInfo ruleSetTypeInfo;
    private RuleSetInfo ruleSetInfo;
    private String status;
    private Map<String, RuleEntity> entityMap = new LinkedHashMap<>();
    private Map<String, RuleAttribute> attributeMap = new LinkedHashMap<>();
    private Map<String, ResultDef> resultDefMap = new LinkedHashMap<>();
    private RuleSetContent ruleSetContent = new RuleSetContent();

    public String getPkg() {
        return def != null ? def.getPkg() : null;
    }

    public Map<String, RuleTable> getTableMap() {
        return ruleSetContent.getTables();
    }

    public RuleSetDef getDef() {
        return def;
    }

    public void setDef(RuleSetDef def) {
        this.def = def;
    }

    public RuleSetTypeInfo getRuleSetTypeInfo() {
        return ruleSetTypeInfo;
    }

    public void setRuleSetTypeInfo(RuleSetTypeInfo ruleSetTypeInfo) {
        this.ruleSetTypeInfo = ruleSetTypeInfo;
    }

    public RuleSetInfo getRuleSetInfo() {
        return ruleSetInfo;
    }

    public void setRuleSetInfo(RuleSetInfo ruleSetInfo) {
        this.ruleSetInfo = ruleSetInfo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, RuleEntity> getEntityMap() {
        return entityMap;
    }

    public void setEntityMap(Map<String, RuleEntity> entityMap) {
        this.entityMap = entityMap;
    }

    public Map<String, RuleAttribute> getAttributeMap() {
        return attributeMap;
    }

    public void setAttributeMap(Map<String, RuleAttribute> attributeMap) {
        this.attributeMap = attributeMap;
    }

    public Map<String, ResultDef> getResultDefMap() {
        return resultDefMap;
    }

    public void setResultDefMap(Map<String, ResultDef> resultDefMap) {
        this.resultDefMap = resultDefMap;
    }

    public RuleSetContent getRuleSetContent() {
        return ruleSetContent;
    }

    public void setRuleSetContent(RuleSetContent ruleSetContent) {
        this.ruleSetContent = ruleSetContent;
    }
}
