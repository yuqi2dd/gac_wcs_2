package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.worldline.wcs.web.rulemanager.common.operator.RuleOperator;

/** 行内条件单元格。 */
public class ConditionCell {

    private ConditionDef conditionDef;
    private RuleOperator operator;
    private String value;

    public String getKey() {
        return conditionDef != null ? conditionDef.getKey() : null;
    }

    /** 条件定义含属性对象图，禁止随单元格进 JSON。 */
    @JsonIgnore
    public ConditionDef getConditionDef() {
        return conditionDef;
    }

    public void setConditionDef(ConditionDef conditionDef) {
        this.conditionDef = conditionDef;
    }

    /** 运算符实现类不需要出现在 API JSON 中。 */
    @JsonIgnore
    public RuleOperator getOperator() {
        return operator;
    }

    public void setOperator(RuleOperator operator) {
        this.operator = operator;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
