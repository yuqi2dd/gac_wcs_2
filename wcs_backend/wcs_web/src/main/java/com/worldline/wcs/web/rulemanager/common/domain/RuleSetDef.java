package com.worldline.wcs.web.rulemanager.common.domain;

import java.util.ArrayList;
import java.util.List;

/** 规则集静态定义：package + entities + resultDefs。 */
public class RuleSetDef {

    private String pkg;
    private List<RuleEntity> entities = new ArrayList<>();
    private List<ResultDef> resultDefs = new ArrayList<>();

    public String getPkg() {
        return pkg;
    }

    public void setPkg(String pkg) {
        this.pkg = pkg;
    }

    public List<RuleEntity> getEntities() {
        return entities;
    }

    public void setEntities(List<RuleEntity> entities) {
        this.entities = entities;
    }

    public List<ResultDef> getResultDefs() {
        return resultDefs;
    }

    public void setResultDefs(List<ResultDef> resultDefs) {
        this.resultDefs = resultDefs;
    }
}
