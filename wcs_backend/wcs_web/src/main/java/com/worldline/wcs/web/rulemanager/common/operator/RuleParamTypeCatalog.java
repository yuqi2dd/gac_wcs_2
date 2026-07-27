package com.worldline.wcs.web.rulemanager.common.operator;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 对齐旧 RuleSetDefHelper.getParamType：按 Wrapper getter 返回类型决定运算符组。
 * 旧代码已注释 enumKey→ENum，故 riskLevel/outStatus 等带枚举字段仍用 String 运算符。
 */
public final class RuleParamTypeCatalog {

    private static final Map<String, String> BY_FIELD = new HashMap<>();

    static {
        string(
                "riskLevel",
                "m2RiskLevel",
                "outStatus",
                "firstInputFlag",
                "lastHand",
                "fraudCode",
                "occupationCde",
                "lostContactFlag",
                "signJurisdictionFlag",
                "strawbuyerFlag",
                "repossHistory",
                "outHistory",
                "r1OdFlag",
                "odE1Flag",
                "financialProductNme",
                "financialProductId",
                "stateCde",
                "cityCde",
                "regionCde",
                "falseApplicationMaterials",
                "strawBuying",
                "suspectedOfFraudulentOrganization",
                "forgedGreenBooks",
                "fakeSignatureOrOneCarTwoLoans",
                "manualRiskFlag",
                "repossStatus",
                "fieldTypeFlag",
                "absFlag",
                "reasonCode",
                "specialCode",
                "lowRiskFlag",
                "manWriteoffColl",
                "repairStatus",
                "overdueInterestInd",
                "smeFlag",
                "mortageFlag",
                "isPreOutsrc",
                "isOutsrc",
                "hasM2RiskLevel",
                "isCfvDiverted",
                "jlFlag",
                "outsourceLitigaFlag",
                "outsourceLitigaType",
                "taskType",
                "taskCategoryId",
                "placType",
                "isWhiteList",
                "fieldPriority",
                "riskLevelCheck",
                "m2RiskLevelCheck",
                "hxSign",
                "dxSign",
                "caseId",
                "isSatisfied");

        number(
                "overdueDD",
                "repossDays",
                "outClosedDate",
                "residueTotalAmt",
                "totalOdAmt",
                "scoreCard",
                "m2ScoreCard",
                "placDate",
                "dueDate",
                "repossDate",
                "taskEnterDay",
                "od1DueDays");

        date("currentDate", "updateDate", "repossInDate");
    }

    private RuleParamTypeCatalog() {}

    /**
     * @param attrKey 如 caseSumNew.riskLevel
     * @return Number / String / Date / Boolean
     */
    public static String resolve(String attrKey) {
        if (attrKey == null || attrKey.isBlank()) {
            return OperatorRegistry.TYPE_STRING;
        }
        String field = attrKey;
        int dot = attrKey.lastIndexOf('.');
        if (dot >= 0 && dot < attrKey.length() - 1) {
            field = attrKey.substring(dot + 1);
        }
        String type = BY_FIELD.get(field.toLowerCase(Locale.ROOT));
        if (type != null) {
            return type;
        }
        String lower = field.toLowerCase(Locale.ROOT);
        if (lower.endsWith("dd")
                || lower.endsWith("days")
                || lower.endsWith("amt")
                || lower.contains("score")
                || lower.endsWith("closeddate")) {
            return OperatorRegistry.TYPE_NUMBER;
        }
        // 默认字符：与旧系统 String getter 覆盖面一致
        return OperatorRegistry.TYPE_STRING;
    }

    private static void string(String... fields) {
        for (String f : fields) {
            BY_FIELD.put(f.toLowerCase(Locale.ROOT), OperatorRegistry.TYPE_STRING);
        }
    }

    private static void number(String... fields) {
        for (String f : fields) {
            BY_FIELD.put(f.toLowerCase(Locale.ROOT), OperatorRegistry.TYPE_NUMBER);
        }
    }

    private static void date(String... fields) {
        for (String f : fields) {
            BY_FIELD.put(f.toLowerCase(Locale.ROOT), OperatorRegistry.TYPE_DATE);
        }
    }
}
