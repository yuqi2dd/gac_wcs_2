package com.worldline.wcs.web.rulemanager.common;

/** REUI 规则引擎状态与动作常量，对齐旧 REUIConstant。 */
public final class ReuiConstants {

    private ReuiConstants() {}

    public static final String RULE_STATUS_UNMODIFIED = "rule.unmodified";
    public static final String RULE_STATUS_MODIFIED = "rule.modified";
    public static final String RULE_STATUS_DEPLOY_APPLIED = "rule.appliedDeployment";
    public static final String RULE_STATUS_TO_DEPLOY = "rule.toDeploy";
    public static final String RULE_STATUS_CANCEL_DEPLOY_APPLIED = "rule.appliedCancelDeployment";

    public static final String TABLE_STATUS_UNMODIFIED = "rule.unmodified";
    public static final String TABLE_STATUS_MODIFIED = "rule.modified";
    public static final String TABLE_STATUS_ADDED = "rule.added";
    public static final String TABLE_STATUS_DELETED = "rule.deleted";

    public static final String DEPLOY_METHOD_IMMEDIATELY = "0";
    public static final String DEPLOY_METHOD_DELAY = "1";

    public static final String DATE_TIME_FORMAT = "yy-MM-dd HH:mm:ss";
    public static final String NULL_NOTE = "None";
    public static final int START_SEQ = 1;

    public static final String RULE_CHECK_SUCCESS = "Test Successfully!";

    public static final String LEGACY_OPERATOR_PKG = "workbench.functions.reui.operator.";
}
