package com.worldline.wcs.web.rulemanager.dataselector;

import java.util.List;

/**
 * 数据筛选条件列元数据定义。
 * <p>对应旧 {@code DataSelector.xml}，短信/信函规则共用同一套条件列。
 */
public final class DataSelectorConditionDefs {

    public static final String TABLE_SMS = "TAB_001";
    public static final String TABLE_LETTER = "TAB_002";
    public static final String TYPE_SMS = "1003";
    public static final String TYPE_LETTER = "1002";

    /** 单条规则最多允许填写的非空条件列数（与旧 UpdateCondition.jsp 一致）。 */
    public static final int MAX_CONDITION_COLUMNS = 7;

    private DataSelectorConditionDefs() {}

    /**
     * 返回条件列定义列表（顺序与旧 XML 一致，影响列表表头与表单字段顺序）。
     */
    public static List<ConditionDef> all() {
        return List.of(
                new ConditionDef(
                        "RISK_LEVEL",
                        "RISK_LEVEL",
                        "风险级别",
                        "String",
                        true,
                        "10",
                        List.of("=")),
                new ConditionDef(
                        "OVERDUE_DD1",
                        "OVERDUE_DD1",
                        "逾期天数",
                        "Integer",
                        true,
                        "4",
                        List.of("=", ">=", "<=")),
                new ConditionDef(
                        "OVERDUE_DD2",
                        "OVERDUE_DD2",
                        "逾期天数",
                        "Integer",
                        true,
                        "4",
                        List.of("=", ">=", "<=")),
                new ConditionDef(
                        "LOW_RISK_FLAG",
                        "LOW_RISK_FLAG",
                        "免电催标识",
                        "String",
                        false,
                        "1",
                        List.of("", "=", "!=")));
    }

    /**
     * 按条件名查找定义；找不到返回 null。
     */
    public static ConditionDef findByName(String name) {
        if (name == null) {
            return null;
        }
        for (ConditionDef def : all()) {
            if (def.name().equals(name)) {
                return def;
            }
        }
        return null;
    }

    /**
     * 单列条件元数据。
     *
     * @param name 表单字段名（与旧 txt_/op_ 前缀后的 name 一致）
     * @param columnName 持久化到 CT_DATA_SELECTOR_COLUMN.COLUMN_NAME 的列名
     * @param label 中文展示名
     * @param type 值类型：String / Integer 等，驱动 WHERE 拼接
     * @param required 是否必填
     * @param singleLength 单段值最大长度（逗号分隔时按段校验）
     * @param operators 可选运算符（含空串表示“不选运算符”）
     */
    public record ConditionDef(
            String name,
            String columnName,
            String label,
            String type,
            boolean required,
            String singleLength,
            List<String> operators) {}
}
