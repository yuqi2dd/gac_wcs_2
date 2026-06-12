package net.atos.wcs.task;

import java.util.Properties;

import workbench.utils.PropertiesFileUtil;

public class TaskConstant {
	public static Properties props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
	
	public static final String CASE_TYPE_OUTSRC = "OUTSR_COLL"; // 外包阶段
	public static final String CASE_TYPE_FIELD = "FIELD_COLL";	// 实地阶段
	public static final String CASE_TYPE_LITIG = "LITIG_COLL";	// 诉讼阶段
	public static final String CASE_TYPE_WRITE = "PRE-WRTOFF";	// 核销阶段
	public static final String CASE_TYPE_PHONE = "PHONE_COLL";	// 电话阶段
	public static final String CASE_TYPE_OTHER = "OTHER-BOWL";	// 不匹配
	public static final String CASE_TYPE_REPAIR = "INF_REPAIR";  //信息修复阶段
	public static final String CASE_TYPE_REPOSS = "REPOSS_COL"; //车辆处置
	
	public static final String PRE_OUTSOURCE_CATEGORY = "PRE_OUTSOC";
	public static final String PRE_LITIGAT_CATEGORY = "PRE_LITIGA";
	public static final String PRE_WRITEOFF_CATEGORY = "PRE_WRTOFF";
	public static final String CFV_FIELD_CATEGORY = "CFV_FIELD";
	public static final String CFV_F_M2_CATEGORY = "CFV_F_M2";
	public static final String SME_FIELD_CATEGORY = "SME_FIELD";
	public static final String CFV_CONTROLLER_CATEGORY = "CTRL_FIELD";
	public static final String NO_MATCH_CATEGORY = "NO_MATCHED";
	public static final String OUTSRC_CLS_CATEGORY = "OUTSRC_CLS";  // 外包关闭队列id
	public static final String CAR_PROCESS_CATEGORY_LO = "REPOSS_LO";//车辆处置队列30天前队列
	public static final String CAR_PROCESS_CATEGORY_HI = "REPOSS_HI";//车辆处置队列30天后队列
	public static final String SKIP_TRACE_CATEGORY = "SKIP_TRACE";//信息修复队列
	public static final String INF_REPAIR_PRE_OUT_CATEGORY = "PRE_OUTINF";//待外包信息修复队列
	public static final String OUT_INF_REPAIR_CATEGORY = "OUTINF_REP";//外包信息修复队列
	public static final String INFO_REVI_CATEGORY = "INFO_REVI";//信息修复复核队列
	public static final String INFO_STOCK_CATEGORY = "INF_STOCK";//信息存量队列
	
	public static final String TASK_SME_PHONE_CATEGORY = "PC_SME_COL"; // SME电话催收队列
	public static final String CFV_SME_FIELD_CATEGORY = "SME_CFV_FI"; // SME实地催收队列
	public static final String OUT_PRE_SME_CATEGORY = "PRE_SMEOUT";// SME待外包队列
	public static final String PRE_SME_LITIGAT_CATEGORY = "PRE_SMELIT";//SME待诉讼队列
	
	public static final String PRE_SME_INF_CATEGORY = "PRE_SMEINF";//SME待外包信息修复
	public static final String SME_OUT_REPAIR_CATEGORY = "SMEOUT_REP";//SME外包信息修复队列
	
	public static final String PRE_SME_WRTOFF_CATEGORY = "PRE_SMEOFF";//SME待核销队列
	
	public static final String LITIGA_INTERNAL_CATEGORY = "LIT_INTRNL";
	public static final String LITIGA_CLOSE_CATEGORY = "LIT_CLOSED";
	
	public static final String OUTSME_CLS_CATEGORY = "OUTSME_CLS";//SME外包关闭
	public static final String LIT_SMECLO_CATEGORY = "LIT_SMECLO";//SME诉讼关闭
	public static final String SME_REPOSS_CATEGORY = "SME_REPOSS";//SME收车
	public static final String SKIP_SME_CATEGORY = "SKIP_SME";//SME信息修复
	
	public static final String TASK_STATUS_NEW = "0300";
	public static final String TASK_STATUS_HANDLED = "0410"; //当天已处理
	public static final String TASK_STATUS_UNHANDLED = "0420"; //曾经处理过，但当天未处理
	public static final String TASK_STATUS_CLOSED = "0500"; 
	
	public static final String TASK_TYPE_SYSTEM = "S";
	public static final String TASK_TYPE_USER = "M";
}
