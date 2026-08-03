package com.worldline.wcs.web.outsource.assignbatch;

/**
 * 批量外包派案常量：状态码、案型/队列 ID、外包类型。
 */
public final class AssignBatchConstants {

    private AssignBatchConstants() {
    }

    /** 预派案状态。 */
    public static final String STATUS_PRE = "P";
    /** 已派案（跟进中）状态。 */
    public static final String STATUS_ASSIGNING = "A";
    /** 取消预派案状态。 */
    public static final String STATUS_CANCEL = "C";

    public static final String PLAC_TYPE_O = "O";
    public static final String PLAC_TYPE_C = "C";
    public static final String PLAC_TYPE_A = "A";

    public static final String CASE_TYPE_OUTSRC = "OUTSR_COLL";
    public static final String CASE_TYPE_LITIG = "LITIG_COLL";
    public static final String PRE_OUTSOURCE_CATEGORY = "PRE_OUTSOC";
    public static final String PRE_LITIGAT_CATEGORY = "PRE_LITIGA";
    public static final String LITIGA_INTERNAL_CATEGORY = "LIT_INTRNL";

    /** 菜单 MODEL_ID，用于批量页越权校验。 */
    public static final String MENU_MODEL_ID = "2011122217";

    public static final String TASK_STATUS_NEW = "0300";
    public static final String TASK_STATUS_CLOSED = "0500";

    public static final String OUT_TYPE_ENUM = "outTypeList";
    public static final String PARTNER_SHIP_NORMAL = "合作中正常派案";
}
