package com.worldline.wcs.web.rulemanager.common.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/** 规则集实例内容：多张决策表。 */
public class RuleSetContent {

    private Map<String, RuleTable> tables = new LinkedHashMap<>();

    public Map<String, RuleTable> getTables() {
        return tables;
    }

    public void setTables(Map<String, RuleTable> tables) {
        this.tables = tables;
    }
}
