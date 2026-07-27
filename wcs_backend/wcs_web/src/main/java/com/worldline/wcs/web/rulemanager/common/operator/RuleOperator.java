package com.worldline.wcs.web.rulemanager.common.operator;

import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;

/**
 * 条件运算符：负责单元格展示串与 DRL when 子句生成。
 */
public interface RuleOperator {

    /** 运算符展示符号，如 =、&gt;、Contain。 */
    String getNote();

    /** 是否无需参数（如 Others、True、False）。 */
    boolean isNoParams();

    /** 简单类名，写入编辑态时作为 operatorKey。 */
    String getOperatorKey();

    /** 列表/决策表中的条件展示文案。 */
    String getViewStr(String value);

    /**
     * 生成 Drools when 条件片段。
     *
     * @param simpleClassName 实体简单类名
     * @param conditionDef 条件列定义
     * @param value 单元格原始值
     */
    String[] getDrlStr(String simpleClassName, ConditionDef conditionDef, String value);
}
