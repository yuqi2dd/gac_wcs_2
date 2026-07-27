package com.worldline.wcs.web.rulemanager.common.operator;

import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 运算符注册表：note / getViewStr 对齐旧 REUI（workbench.functions.reui.operator.*）。
 * 比较符使用真实符号，避免 React 文本节点显示 HTML 实体。
 */
public final class OperatorRegistry {

    public static final String TYPE_NUMBER = "Number";
    public static final String TYPE_STRING = "String";
    public static final String TYPE_DATE = "Date";
    public static final String TYPE_BOOLEAN = "Boolean";
    public static final String TYPE_ENUM = "ENum";

    private static final Map<String, RuleOperator> BY_KEY = new LinkedHashMap<>();
    private static final Map<String, List<String>> KEYS_BY_TYPE = new LinkedHashMap<>();

    static {
        registerType(
                TYPE_NUMBER,
                noteOnly("Others", "无", true),
                plain("NumberEqual", "=", "=="),
                plain("NumberNotEqual", "≠", "!="),
                plain("LessThan", "<", "<"),
                plain("LessThanOrEqual", "≤", "<="),
                plain("MoreThan", ">", ">"),
                plain("MoreThanOrEqual", "≥", ">="));

        registerType(
                TYPE_STRING,
                BY_KEY.get("Others"),
                quoted("StringEqual", "=", "=="),
                quoted("StringNotEqual", "≠", "!="),
                quoted("Contain", "包含", "contains"),
                quoted("NotContain", "不包含", "not contains"),
                quoted("StartWith", "开头是", "str[startsWith]"),
                quoted("NotStartWith", "开头不是", "not str[startsWith]"),
                quoted("EndWith", "结尾是", "str[endsWith]"),
                quoted("NotEndWith", "结尾不是", "not str[endsWith]"),
                quoted("StringIn", "属于", "in"),
                quoted("StringNotIn", "不属于", "not in"),
                quoted("StringMatch", "匹配", "matches"));

        registerType(
                TYPE_DATE,
                BY_KEY.get("Others"),
                quoted("DateEqual", "=", "=="),
                quoted("DateNotEqual", "≠", "!="),
                quoted("Before", "≤", "<="),
                quoted("After", "≥", ">="));

        registerType(
                TYPE_BOOLEAN,
                BY_KEY.get("Others"),
                noteOnly("True", "是", true),
                noteOnly("False", "否", true));

        registerType(
                TYPE_ENUM,
                BY_KEY.get("Others"),
                plain("EnumIn", "包含", "in"),
                plain("EnumNotIn", "不包含", "not in"));
    }

    private OperatorRegistry() {}

    public static RuleOperator resolve(String operatorClassOrKey) {
        if (operatorClassOrKey == null || operatorClassOrKey.isBlank()) {
            return BY_KEY.get("Others");
        }
        String key = operatorClassOrKey;
        int dot = operatorClassOrKey.lastIndexOf('.');
        if (dot >= 0) {
            key = operatorClassOrKey.substring(dot + 1);
        }
        RuleOperator op = BY_KEY.get(key);
        return op != null ? op : BY_KEY.get("Others");
    }

    public static String toLegacyFqcn(RuleOperator operator) {
        return ReuiConstants.LEGACY_OPERATOR_PKG + operator.getOperatorKey();
    }

    public static Map<String, RuleOperator> all() {
        return Map.copyOf(BY_KEY);
    }

    public static List<RuleOperator> listByParamType(String paramType) {
        String type = normalizeParamType(paramType);
        List<String> keys = KEYS_BY_TYPE.get(type);
        if (keys == null) {
            keys = KEYS_BY_TYPE.get(TYPE_NUMBER);
        }
        List<RuleOperator> list = new ArrayList<>();
        for (String key : keys) {
            list.add(BY_KEY.get(key));
        }
        return list;
    }

    /**
     * 推断运算符组：优先属性 dataType / Wrapper 字段目录；不再用 enumKey→ENum
     * （旧 RuleSetDefHelper 已注释该分支，风险等级等为 String 运算符）。
     */
    public static String inferParamType(String attrKey, String dataType) {
        if (dataType != null && !dataType.isBlank()) {
            return normalizeParamType(dataType);
        }
        return RuleParamTypeCatalog.resolve(attrKey);
    }

    /** @deprecated 使用 {@link #inferParamType(String, String)} */
    @Deprecated
    public static String inferParamType(String enumKey) {
        // 兼容旧调用：enumKey 存在时旧系统仍走 String
        if (enumKey != null && !enumKey.isBlank()) {
            return TYPE_STRING;
        }
        return TYPE_NUMBER;
    }

    public static String normalizeParamType(String paramType) {
        if (paramType == null || paramType.isBlank()) {
            return TYPE_NUMBER;
        }
        String t = paramType.trim();
        if (KEYS_BY_TYPE.containsKey(t)) {
            return t;
        }
        if ("Enum".equalsIgnoreCase(t)) {
            return TYPE_ENUM;
        }
        return TYPE_NUMBER;
    }

    /** 参数类型中文（对齐 workbench_strings）。 */
    public static String paramTypeLabel(String paramType) {
        String type = normalizeParamType(paramType);
        return switch (type) {
            case TYPE_NUMBER -> "数值";
            case TYPE_STRING -> "字符";
            case TYPE_DATE -> "日期";
            case TYPE_BOOLEAN -> "布尔";
            case TYPE_ENUM -> "枚举";
            default -> type;
        };
    }

    private static void registerType(String paramType, RuleOperator... operators) {
        List<String> keys = new ArrayList<>();
        for (RuleOperator operator : operators) {
            if (!BY_KEY.containsKey(operator.getOperatorKey())) {
                BY_KEY.put(operator.getOperatorKey(), operator);
            }
            keys.add(operator.getOperatorKey());
        }
        KEYS_BY_TYPE.put(paramType, Collections.unmodifiableList(keys));
    }

    private static RuleOperator noteOnly(String key, String note, boolean noParams) {
        return new AbstractRuleOperator(key, note, noParams) {
            @Override
            public String getViewStr(String value) {
                if ("Others".equals(key)) {
                    return "";
                }
                return note;
            }

            @Override
            public String[] getDrlStr(String simpleClassName, ConditionDef conditionDef, String value) {
                if ("True".equals(key)) {
                    return wrap(simpleClassName, conditionDef, "== true");
                }
                if ("False".equals(key)) {
                    return wrap(simpleClassName, conditionDef, "== false");
                }
                return new String[0];
            }
        };
    }

    private static RuleOperator plain(String key, String note, String drlOp) {
        return new AbstractRuleOperator(key, note, false) {
            @Override
            public String getViewStr(String value) {
                if (value == null) {
                    return "";
                }
                return note + " " + value;
            }

            @Override
            public String[] getDrlStr(String simpleClassName, ConditionDef conditionDef, String value) {
                if (value == null) {
                    return new String[0];
                }
                if ("in".equals(drlOp) || "not in".equals(drlOp)) {
                    return wrap(simpleClassName, conditionDef, drlOp + " (" + value + ")");
                }
                return wrap(simpleClassName, conditionDef, drlOp + " " + value);
            }
        };
    }

    private static RuleOperator quoted(String key, String note, String drlOp) {
        return new AbstractRuleOperator(key, note, false) {
            @Override
            public String getViewStr(String value) {
                if (value == null) {
                    return "";
                }
                return note + " '" + value + "'";
            }

            @Override
            public String[] getDrlStr(String simpleClassName, ConditionDef conditionDef, String value) {
                if (value == null) {
                    return new String[0];
                }
                if ("in".equals(drlOp) || "not in".equals(drlOp)) {
                    return wrap(simpleClassName, conditionDef, drlOp + " (" + value + ")");
                }
                return wrap(simpleClassName, conditionDef, drlOp + " \"" + value + "\"");
            }
        };
    }
}
