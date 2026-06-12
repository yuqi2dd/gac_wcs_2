package net.atos.wcs.proc;

public class ProcConstraint {

	public static String PROC_FINISHED = "1";
	public static String PROC_ALIVE = "0";
	public static String PROC_CANCEL = "2";
	public static String APPROVED = "0";
	public static String REJECTED = "1";
	
	// SME 批量审批状态
	public static String SME_BATCT_APPLY = "0";
	public static String SME_BATCT_APPROVED = "1";
	public static String SME_BATCT_REJECTED = "2";

	public static String WAIVEOFF_OVDUE = "WAIVEOFF_OVDUE";//逾期利息减免审批流程
	public static String WAIVEOFF_RENT = "WAIVEOFF_RENT";//月供利息减免审批流程
	public static String WAIVEOFF_FEE = "WAIVEOFF_FEE";//费用减免审批流程
	public static String WAIVEOFF_AFTER = "WAIVEOFF_AFTER";//核销后减免审批流程
	public static String WAIVE_BATCH = "WAIVE_BATCH";//批量减免审批流程

	public static String LITIGA_CLOSE = "LITIGA_CLOSE";//诉讼关闭审批流程
	public static String PROC_STAGE = "STAGE_TRAN";//阶段转换审批
	public static String PARALLEL_COLL = "PARALLEL_COLL";//并行催收审批流程
	public static String PARAL_BAT_COLL = "PARAL_BAT_COLL";//批量并行催收审批流程
	public static String CFV_FEE_APPLY = "CFV_FEE_APPLY";//cfv费用补登申请流程
	public static String WAIVEOFF = "WAIVEOFF";

	public static String OUTSOURCE_DEFER = "OUTSOURCE_DEFER";//外包延案审批流程
	public static String LITIGA_DEFER = "LITIGA_DEFER";//外包延案审批流程
}
