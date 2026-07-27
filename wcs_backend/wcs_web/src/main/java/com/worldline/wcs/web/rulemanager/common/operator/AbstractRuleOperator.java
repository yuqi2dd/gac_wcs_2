package com.worldline.wcs.web.rulemanager.common.operator;

import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;

/** 运算符公共包装：按 alias.field 拼 Drools 约束。 */
public abstract class AbstractRuleOperator implements RuleOperator {

    private final String note;
    private final boolean noParams;
    private final String operatorKey;

    protected AbstractRuleOperator(String operatorKey, String note, boolean noParams) {
        this.operatorKey = operatorKey;
        this.note = note;
        this.noParams = noParams;
    }

    @Override
    public String getNote() {
        return note;
    }

    @Override
    public boolean isNoParams() {
        return noParams;
    }

    @Override
    public String getOperatorKey() {
        return operatorKey;
    }

    protected String[] wrap(String simpleClassName, ConditionDef conditionDef, String condition) {
        String attr = conditionDef.getAttribute().getAttr();
        int dot = attr.indexOf('.');
        String alias = attr.substring(0, dot);
        String field = attr.substring(dot + 1);
        return new String[] {alias + ":" + simpleClassName + "( " + field + " " + condition + " )"};
    }
}
