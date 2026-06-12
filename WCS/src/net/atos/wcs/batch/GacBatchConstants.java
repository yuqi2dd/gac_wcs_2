package net.atos.wcs.batch;

import java.util.Properties;

import workbench.utils.PropertiesFileUtil;

public interface GacBatchConstants {
	public static Properties props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
	public static String PROC_HANDLE_SATISFY_CASE 	 		= "HANDLE_SATISFY_CASE";
	public static String PROC_MOVE_SATISFY_TASK 	 		= "MOVE_SATISFY_CASE";
	public static String PROC_HANDLE_OVERDUE_CONTRACT 	 	= "HANDLE_OVERDUE_CONTRACT";
	public static String PROC_HANDLE_COLLECT_CONTRACT 	 	= "HANDLE_COLLECT_CONTRACT";
	public static String PROC_HANDLE_RENTAL_REPORT  	 	= "HANDLE_RENTAL_REPORT";
	public static String PROC_UPDATE_CONTRACT_BASIC_INFO 	= "UPDATE_CONTRACT_BASIC_INFO";
	public static String PROC_UPDATE_CONTRACT_OVERDUE_INFO  = "UPDATE_CONTRACT_OVERDUE_INFO";
	public static String PROC_UPDATE_CONTRACT_AMT_INFO 		= "UPDATE_CONTRACT_AMT_INFO";
	public static String PROC_UPDATE_CASE_INFO 				= "UPDATE_CASE_INFO";
	public static String PROC_UPDATE_CUSTOMER_INFO 				= "HANDLE_CMS_CUSTOMER_INFO";
	public static String PROC_UPDATE_CONTRACT_PAID_INFO 	= "UPDATE_CONTRACT_PAID_INFO";
	public static String PROC_UPDATE_CASESUM_STATUS 		= "UPDATE_CASESUM_STATUS";
	public static String PROC_HANDLE_AGENT_COMMISSION 	 	= "HANDLE_AGENT_COMMISSION";
	
	public static String SQL_BATCH_RESET_CASE_QUERY 		= "BATCH_RESET_CASE_QUERY";
	public static String SQL_BATCH_RESET_CASE_HANDLE 		= "BATCH_RESET_CASE_HANDLE";

	public String BATCH_DAY_END = "defaultJobGroup.TfsDayEndBatch";
	public String BATCH_DAY_OPEN = "defaultJobGroup.TfsDayOpenBatch";

	public String JOB_TASK_BUSN_DATE_SWITCH = "BusinessDateSwitchJobTask";
	public String JOB_TASK_BATCH_DATE_SWITCH ="BatchDateSwitchJobTask";

	//开门批task key
	public String JOB_TASK_PRE_CHECK ="DayOpenPreCheckJobTask";
	public String JOB_TASK_WRITE_OFF_OD ="updateWriteoffOverdueDayJob";
	public String JOB_IMPORT_DATA ="ImportDataJobTask";
	public String JOB_UPDATE_DEALER ="UpdateDealerDataJobTask";//批量更新经销商数据JOB
	public String JOB_PREPARE_COLL="PrepareCollectJobTask";
	public String JOB_CREATE_CASE="CreateCaseJobTask";
	public String JOB_RESET_CASE="ResetCaseJobTask";
	public String JOB_UPDATE_CASE="UpdateCaseJobTask";//更新案件信息JOB
	public String JOB_SUMMARY_CASE="SummaryCaseJobTask";
	
	// 电催报表处理
	public final static String JOB_COLLRECORD_REPORT="CollRecordReportJob";
	// 承诺还款处理
	public final static String JOB_PTP_MONITOR="ptpMonitorJob";
	// CMS核销批处理
	public final static String JOB_CMS_WRITEOFF="CmsWriteoffAutoJob";
	// 利息计算批处理
	public final static String JOB_BEFORE_WRITEOFF_AMT = "BeforeWriteOffAmtJob";
	// 核销前案件还款记录批处理
	public final static String JOB_INTEREST_AUTO = "InterestAutoJob";
	// GL费用事件批处理
	public final static String JOB_CHARGE_AUTO ="ChargeAutoJob";
	// 核销还款入账批处理
	public final static String JOB_REPAY_ENTRY_WRITEOFF ="RepayEntryWriteOffJob";
	// 满意案件处理
	public final static String JOB_SATISFY_CASE ="satisfyCaseJob";
	// 风险分类作业
	public final static String JOB_RISK_CLASSIFY ="RiskClassifyJob";
	// 案件代管回收批处理
	public final static String JOB_ENTRUSTMENT_AUTO ="EntrustmentAutoJob";
	// 任务分配
	public final static String JOB_REASSIGN_CASE ="reassignCase";
	// 外包诉讼标识划分任务
	public final static String JOB_OUTLITFLAG_DIVIDE ="OutLitFlagDivideJob";
	// 任务状态更新
	public final static String JOB_UPDATE_TASK_STATUS ="UpdateTaskStatus";
	// 信息修复处理
	public final static String JOB_SKIPTRACE ="SkipTraceJob";
	// 提醒批处理
	public final static String JOB_TASK_REMIND ="remindbatch";
	// 自动短信批处理
	public final static String JOB_SMS_AUTO_RULE ="SmsAutoRuleJob";
	// 自动信函批处理
	public final static String JOB_LETTER_AUTO_RULE ="LetterAutoRuleJob";
	// GL文件生成批处理
	public final static String JOB_GL_EVERY_DAY_TASK ="GlEveryDayTaskJob";
	
	//诉讼标识回传处理
	public final static String JOB_LB_AUTO_RULE ="CmsLitigationBackAutoJob";
	//外包公司合作关系处理
	public final static String JOB_AGENT_PARTNER_HANDLER ="AgentPartnerHandlerJob";
	//开门批切换任务
	public final static String JOB_BATCH_SWITCH_RULE ="BatchDateSwitchJobTask";
	// 佣金结算任务
	public final static String JOB_COMMISSION = "CommissionJob";

	// 外包自动派案任务
	String JOB_OUT_AUTO_ASSIGN = "OutAutoAssignJob";
	// 外包自动派案月初快照任务
	String JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT = "OutAutoAssignMonthSnapshotJob";
	// 下载影响系统审批材料和放款材料
	public final static String JOB_IMAGE_DOWN_ATTACH = "ImageDownAttachJob";

	//数据库归档
	String JOB_WCS_DB_ARCHIVE = "WcsDbArchiveJob";
	String JOB_WCS_DB_RESTORE = "WcsDbRestoreJob";
	String JOB_WCS_MD_SYNC = "WcsmdDbSyncJob";

	// 信息修复处理
	public final static String JOB_SKIPTRACE_REASSIGN ="SkipTraceReassignJob";
	public String PROCESSING_DTE = "PROCESSING_DTE";
	public String PREV_PROCESSING_DTE = "PREVIOUS_PROCESSING_DTE";

	public String DBLINK_NAME_RETAIL = "CMS_RETAIL";
	public String DBLINK_NAME_INTERFACE  = props.getProperty("WCS_DBLINK_NAME");
	public String DBLINK_NAME_BI  = props.getProperty("BI_DBLINK_NAME");
	public String BATCH_FILE_PATH  = props.getProperty("BATCH_FILE_PATH");
	
	public String DOC_TEMPLATE_PATH  = props.getProperty("DOC_TEMPLATE_PATH");
	
	//关门批task key
	// 日终批次(关门批次)前置检查任务作业
	public final static String JOB_DAYEND_PRECHECK = "DayEndPreCheckJobTask";
	// 外包自动退案
	public final static String JOB_OUTCASE_QUIT = "outCaseQuit";
	// 案件进入外包关闭队列作业(关门批)
	public final static String JOB_OUTCASE_CLOSING = "OutsrcClosingJob";
	// 诉讼案件自动退案
	public final static String JOB_LITIGA_CASE_QUIT = "litigaCaseQuit"; 
	// 信息修复自动退案
	public final static String JOB_OUT_INFO_QUIT = "infoRepairCaseQuit";
	// 电催报表处理(关门批)
	public final static String JOB_COLLRECORD_REPORT_JOBEND = "CollRecordReportJobEnd"; 
	// 转移满意案件
	public final static String JOB_MOVETO_HISTORY = "moveToHistoryJob"; 
	// 佣金结算任务
	public final static String JOB_COMMISSION_STAT = "CommissionStatJob"; 
	// CMS诉讼标识回传（关门）处理作业
	public final static String JOB_CMS_LITIGATION_BACK_AUTO_DAYEND = "CmsLitigationBackAutoDayEndJob"; 
	
	public final static String JOB_USER_CHECKOUT = "UserCheckOutJob";
	// 业务日期切换任务作业(关门批)
	public final static String JOB_BUSINESS_DATE_SWITCH = "BusinessDateSwitchJobTask";
	public String FES_DBLINK_NAME_INTERFACE  = props.getProperty("FES_DBLINK_NAME");
	public String WEBSERVICE_URL  = props.getProperty("WEBSERVICE_URL");
	public String PBOCWEBSERVICE_LICENSE  = props.getProperty("PBOCWEBSERVICE_LICENSE");
	public String NAME_SPACE=props.getProperty("NAME_SPACE");
	public String SERVICE_NAME=props.getProperty("SERVICE_NAME");
	public String BINDING_INTERFACE=props.getProperty("BINDING_INTERFACE");
	public String PBOCWEBSERVICE_URL=props.getProperty("PBOCWEBSERVICE_URL");
	public String PBOC_NAMESPACE=props.getProperty("PBOC_NAMESPACE");
	public String SMS_DB_LINK=props.getProperty("SMS_DB_LINK");
	public String PHONE_NOS=props.getProperty("PHONE_NOS");

	public static final String SKIP_TRACE_DAYS=props.getProperty("SKIP_TRACE_DAYS");
	public static final String MAX_ERRORS=props.getProperty("MAX_ERRORS");
	public static final String LETTER_PATH=props.getProperty("LETTER_PATH");
	public static final String EXCEPITON_ON_BATCH_DAY_OPEN = " 执行开门批次出现异常导致批次中断，请盘查原因!";
	public static final String EXCEPITON_ON_BATCH_DAY_END = " 执行关门批次出现异常导致批次中断，请盘查原因!";
	public static final String IMAGE_ATTACHE_REGISTER_CODE="40010";//车辆登记证
	public static final String IMAGE_ATTACHE_UPDATE_CODE ="200";//贷款信息变更资料
	public static final String IMAGE_ATTACHE_APPLY_CODE ="10I";//申请资料
	public static final String IMAGE_ATTACHE_INVOICE_CODE ="30I010";//见票放款模式材料
	public static final String IMAGE_ATTACHE_CERTIFICATE_CODE ="30I020";//见合格证放款模式
	public static final String IMAGE_ATTACHE_TAX_CODE ="30I030";//见税放款模式
	public static final String IMAGE_ATTACHE_REGISTRATION_CODE ="30I040";//见绿本放款模式
	public String IMAGE_ATTACH_DOWN_URL  = props.getProperty("IMAGE_ATTACH_DOWN_URL");
	public String IMAGE_ATTACH_CODE  = props.getProperty("IMAGE_ATTACH_CODE");
	public String IMAGE_ATTACH_FORMAT  = props.getProperty("IMAGE_ATTACH_FORMAT");
	public String IMAGE_ATTACH_USER_CODE  = props.getProperty("IMAGE_ATTACH_USER_CODE");
	public String IMAGE_ATTACH_USER_NAME  = props.getProperty("IMAGE_ATTACH_USER_NAME");
	public String IMAGE_ATTACH_ORG_CODE  = props.getProperty("IMAGE_ATTACH_ORG_CODE");
	public String IMAGE_ATTACH_ORG_NAME  = props.getProperty("IMAGE_ATTACH_ORG_NAME");
	public String IMAGE_ATTACH_ROLE_CODE  = props.getProperty("IMAGE_ATTACH_ROLE_CODE");
	public String IMAGE_BATCH_INFO_URL = props.getProperty("IMAGE_BATCH_INFO_URL");
	// 桌面程序  或者 shell
	public static final String APP_TYPE_SHELL = "2";

	// 1 or not set: web; 2: desktop app / shell
	public static final String APP_TYPE = props.getProperty("APP_TYPE");
	//收集统计信息相关参数
	public String GATHER_THREAD_NUM = props.getProperty("GATHER_THREAD_NUM");
	public String ESTIMATE_PERCENT = props.getProperty("ESTIMATE_PERCENT");
	public String GATHER_TABLES = props.getProperty("GATHER_TABLES");
	//中间库用户名
	public String WCS_SCHEMA_NAME = props.getProperty("WCS_SCHEMA_NAME");
	//影像下载资料类型代码
	public String IMAGE_TYPES_10I = props.getProperty("IMAGE_TYPES_10I");
	public String IMAGE_TYPES_200 = props.getProperty("IMAGE_TYPES_200");
	public String IMAGE_TYPES_30I010 = props.getProperty("IMAGE_TYPES_30I010");
	public String IMAGE_TYPES_30I020 = props.getProperty("IMAGE_TYPES_30I020");
	public String IMAGE_TYPES_30I030 = props.getProperty("IMAGE_TYPES_30I030");
	public String IMAGE_TYPES_30I040 = props.getProperty("IMAGE_TYPES_30I040");
	public String IMAGE_TYPES_40010 = props.getProperty("IMAGE_TYPES_40010");
	public String DOWN_ATTACH_THREAD_NUM = props.getProperty("DOWN_ATTACH_THREAD_NUM");
	public String PBC_WEBSERVICE_URL  = props.getProperty("PBC_WEBSERVICE_URL");
	public String DOWN_ATTACH_SECRET_KEY  = props.getProperty("DOWN_ATTACH_SECRET_KEY");
	//从中间库导表的线程数
	public String IMPORTDATA_THREAD_NUM = props.getProperty("IMPORTDATA_THREAD_NUM");
	//激活日期在此之前（含当天）的合同，不下载“申请材料”，配置格式：“yyyy-MM-dd”
	public String APPLY_ATTCH_IGNORE_DATE = props.getProperty("APPLY_ATTCH_IGNORE_DATE");
}
