package workbench.apps.cc.entity.constants;

import workbench.entities.constants.CaseConstants;

/**
 * 
 * All constants defined here,
 * 
 */

public interface CCaseConstants extends CaseConstants {

	String CC_WF_NAME = "cc_wf";

	String VAR_PS_TASK_TYPE = "taskType";

	String VAR_PS_TASK_CATEGORY = "taskCategory";

	String VAR_TASK = "Task";
	
	String PREFIX_ACCOUNT ="accounts.";

	String VAR_TASK_CATEGORY = "taskCategory";

	String VAR_PROGRESS_AWARE = "ProgressAware";

	String VAR_CASE = "Case";
	
	String VAR_ACCOUNT = "Account";
	
	String VAR_CUSTOMER="Customer";
	
	String VAR_LETTER="Letter";

	String VAR_RULE = "RuleManager";

	String VAR_DISTRIBUTION_METHOD = "distributionMethod";

	String META_TASK_CATEGORY_ID = "task.category.id";

	String META_CASE_STATUS_ID = "case.status.id";

	String META_TASK_STATUS_ID = "task.status.id";

	String META_ACTION_TYPE_ID = "action.type.id";

	String DISPATCH_TYPE_SYSTEM = "SYSTEM";

	String DISPATCH_TYPE_SPECIAL = "SPECIAL";

	// CT_STATUS
	String STATUS_ID_CASE_OPEN = "0010";

	String STATUS_ID_CASE_LAW = "0051";

	String STATUS_ID_CASE_AGENT = "0052";

	String STATUS_ID_CASE_VIP = "0053";

	String STATUS_ID_CASE_EMPLOYEE = "0030";

	String STATUS_ID_CASE_BANK = "0040";

	String STATUS_ID_CASE_HX = "0054";

	String STATUS_ID_CASE_GENERAL = "0020";

	String STATUS_ID_CASE_AUTO = "0060";

	String STATUS_ID_CASE_SPECIAL = "0070";

	String STATUS_ID_CASE_APPROVE = "0072";

	String STATUS_ID_CASE_INSTAL = "0076";

	String STATUS_ID_CASE_CLOSE = "0090";
	
	

//	String STATUS_ID_CASE_HANG = "0077";

//	String STATUS_ID_CASE_ASSIGNMENT = "0021";

	String STATUS_ID_TASK_OPEN = "0100";

	String STATUS_ID_TASK_CLOSE = "0900";

	String STATUS_ID_TASK_UNASSIGN = "0200";

	String STATUS_ID_TASK_ASSIGN = "0210";

	String STATUS_ID_TASK_OPER_APPROVE = "0280";

	String STATUS_ID_TASK_PENDING = "0300";

	String STATUS_ID_TASK_PROCESSING = "0400";

	String STATUS_ID_TASK_MONITORING = "0410";

	String STATUS_ID_TASK_SATISFY = "0420";

	String STATUS_ID_TASK_SYS_FORWARD = "0500";

	String STATUS_ID_TASK_HAND_FORWARD = "0600";


//	String[] ACTIVE_TASK_STATUS_LIST = new String[] { STATUS_ID_TASK_OPEN,
//			STATUS_ID_TASK_PENDING, STATUS_ID_TASK_PROCESSING,
//			STATUS_ID_TASK_ASSIGNED, STATUS_ID_TASK_UNASSIGN,
//			STATUS_ID_TASK_MONITORING };

//	String[] CLOSED_TASK_STATUS_LIST = new String[] { STATUS_ID_TASK_CLOSE,
//			STATUS_ID_TASK_HAND_FORWARD, STATUS_ID_TASK_SYS_FORWARD,
//			STATUS_ID_TASK_SATISFY };
//
//	// for General Task processing
//	String[] ACTIVE_TASK_STATUS_GEN = new String[] { STATUS_ID_TASK_PENDING,
//			STATUS_ID_TASK_PROCESSING, STATUS_ID_TASK_MONITORING };

	String CUSTOM_ACTION_TYPE_PTP = "PTP";

	// CT_ACTION_TYPE
	
	String ACTION_TYPE_ID_CC_CUSTOMIZE = "00000001";
	
	String ACTION_TYPE_ID_NOTE = "00000002";
	
	String ACTION_TYPE_ID_APPLY = "00000004";
	
	String ACTION_TYPE_ID_REQUEST_REASSIGN = "00000005";
	
	String ACTION_TYPE_ID_LETTER = "00000006";
	
	String ACTION_TYPE_ID_SMS = "00000007";

	String ACTION_TYPE_ID_MAIL ="00000008";

	String ACTION_TYPE_ID_REQUEST_TRANSMIT = "00000009";
	
	String ACTION_TYPE_ID_CASE_EXPORT = "00000010";
	
	String ACTION_TYPE_ID_BATCH_REASSGIN ="00000011";

	//String ACTION_TYPE_ID_SUSPEND = "SUSPEND";

	//String ACTION_TYPE_ID_ONLINE_QUERY = "ONLINE_QUERY";


	String ACTION_TYPE_ID_APPROVE = "00000015";

	String ACTION_TYPE_ID_REJECT =  "00000016";
	
	String ACTION_TYPE_ID_WRITE_FLAG ="00000017";
	
	String ACTION_TYPE_ID_CUSTINFO_CHANGE ="00000018";
	
	String ACTION_TYPE_ID_TRIGGER_TRANSMIT = "00000019";
	
	String ACTION_TYPE_ID_CUSTOMIZEFIELD = "00000020";
	
	String ACTION_TYPE_ID_FORCE_CASE ="00000021";
	
	String ACTION_TYPE_ID_WITHDRAW_AGENT = "00000022";

	String ACTION_TYPE_ID_PROLONG_AGENT = "00000023";
	
	String ACTION_TYPE_ID_CONFIRM_AGENT = "00000024";





	//String ACTION_TYPE_ID_LOCKCARD = "LOCKCARD";




	//String ACTION_TYPE_ID_HANDASSIGN = "HANDASSIGN";

	//String ACTION_TYPE_ID_UPDATEFLAG = "UPDATEFLAG";

	//String ACTION_TYPE_ID_QUERY_INTEREST = "QUERY_INTEREST";

	String ACTION_TYPE_ID_REVERSAL_HX = "ACTION_TYPE_ID_REVERSAL_HX";

	

	

	// String ACTION_TYPE_ID_WITHDRAW_CASE = "WITHDRAW_CASE";

	// String ACTION_TYPE_ID_PROLONG_CASE = "PROLONG_CASE";

	

	//String ACTION_TYPE_ID_INSTALLMENT = "INSTALLMENT";

	//String ACTION_TYPE_ID_RETURN_ACTION = "RETURN_ACTION";

	//String ACTION_TYPE_ID_AUTO_COLLECTION = "AUTO_COLLECTION";

	String ACTION_TYPE_ID_CLOSE_SATISFY_ACTION = "_SYS_SATISFIED_CLOSE";

	String ACTION_TYPE_ID_PTP_FINISHED = "_SYS_PTP_FINISHED";

	//String ACTION_TYPE_ID_CUSTOMIZE_FIELD = "CUSTOMIZE_FIELD";

	String ACTION_TYPE_ID_AUTO_IMPORT = "_SYS_CC_AUTO_IMPORT";

	String PERFORMANCE_NEGATIVE = "Negative";

	String PERFORMANCE_POSITIVE = "Positive";

	String PERFORMANCE_NEUTRAL = "Neutral";

	// Tags in the template for the template translation. just some sample here,
	// should be riched in implementation phase.

	String TEMPLATE_CARD_NUMBER = "[[CARD_NUMBER]]";

	String TEMPLATE_DAYS_TO_PAY = "[[DAYS_TO_PAY]]";

	String TEMPLATE_CARD_TYPE = "[[CARD_TYPE]]";

	String TEMPLATE_PAY_AMOUNT = "[[PAY_AMOUNT]]";

	String TEMPLATE_CUSTOMER_NAME = "[[CUSTOMER_NAME]]";

	String TEMPLATE_CUSTOMER_MAILING_ADDRESS = "[[MAILING_ADDRESS]]";

	String TEMPLATE_CUSTOMER_MAILING_CITY = "[[MAILING_CITY]]";

	String TEMPLATE_CUSTOMER_MAILING_PROVINCE = "[[MAILING_PROVINCE]]";

	String TEMPLATE_CUSTOMER_MAILING_ZIPCODE = "[[MAILING_ZIPCODE]]";

	String TEMPLATE_CUSTOMER_GENDER = "[[CUSTOMER_GENDER]]";

	// USER FOR SYSTEM ACTION.
//	String SYSTEM_DEFAULT_USER = "SYSTEM";
//
//	String PRIORITY_HIGH = "HIGH";
//
//	String PRIORITY_MIDDLE = "MIDDLE";
//
//	String PRIORITY_LOW = "LOW";
//
	String REASON_JYZY = "JYZY";

	String REASON_CWRZ = "CWRZ";

	String REASON_FYTZ = "FYTZ";

	String REASON_GZRAJTZ = "GZRAJTZ";

	String REASON_TYZH = "TYZH";

	String REASON_AJGX = "AJGX";

//	String ACTION_RESULT_SATISFY = "SATISFY";
//
//	String ACTION_RESULT_BROKEN = "BROKEN";
//
//	String ACTION_RESULT_OVERRIDED = "OVERRIDED";
//
//	String ACTION_RESULT_SYSFORWARD = "SYSFORWARD";
//
//	String ACTION_RESULT_MANFORWARD = "MANFORWARD";

	// assign method
//	String ASSIGN_METHOD_GROUP = "GROUP";
//
//	String ASSIGN_METHOD_USER = "USER";
//
//	String ASSIGN_ML_WORKER = "003";
//
//	String ASSIGN_ML_MANAGER = "001";

//	String ASSIGN_STRATEGY_DOUBLE_BALANCE = "DOUBLE_BALANCE";
//
//	String ASSIGN_STRATEGY_PROPORTION = "PROPORTION";
//
//	String ASSIGN_STRATEGY_COUNT_BALANCE = "COUNT_BALANCE";



//	String TASK_CATEGORY_LAW_COLLECTION = "LAWC";            
//    
//	String TASK_CATEGORY_AGENT_COLLECTION = "AGTC";      
//                                                                   
//	String TASK_CATEGORY_VIP_COLLECTION = "VIPC";          
//                                                                   
//	String TASK_CATEGORY_EMPLOYEE_COLLECTION = "EMPC";
//                                                                   
//	String TASK_CATEGORY_CASE_APPROVE = "APRV";              
//                                                                   
//	String TASK_CATEGORY_SYSTEM_COLLECTION = "SYSC";    
//                                                                   
//	String TASK_CATEGORY_HX_COLLECTION = "HXCO";            
//                                                                   
//	String TASK_CATEGORY_END_COLLECTION = "ENDC";          
//                                                                   
//	String TASK_CATEGORY_INSTAL_COLLECTION = "INSTAL_COLLECTION";    
//                                                                   
//	String TASK_CATEGORY_HANG_COLLECTION = "HANG";        
//                                                                   
//	String TASK_CATEGORY_BANK_COLLECTION = "BANK";        
//                                                                   
//	String TASK_CATEGORY_GENERAL_COLLECTION = "GENC";  
//
//	String TASK_CATEGORY_ALL = "ALL";
//
//	String TASK_TYPE_ALL = "ALL";
//
//	String TASK_TYPE_CASE_APPROVE = "CASE_APPROVE";
//
//	String TASK_TYPE_SMS = "A001";
//
//	String TASK_TYPE_LETTER = "A002";
//
//	String TASK_TYPE_EMAIL = "A003";
//	
//	String TASK_TYPE_GENC_P_001="GENC_P_001";
//
//	String TASK_TYPE_END_COLLECTION = "END_COLLECTION";
//
//	String TASK_TYPE_ASSIGN_COLLECTION = "ASSIGN_COLLECTION";
//
//	String TASK_TYPE_INSTALL_COLLECTION = "INSTAL_COLLECTION";
//
//	String[] UNREASSIGNABLE_TASK_CATEGORY_LIST = new String[] {
//			TASK_CATEGORY_HANG_COLLECTION, TASK_CATEGORY_CASE_APPROVE,
//			TASK_CATEGORY_HX_COLLECTION, TASK_CATEGORY_END_COLLECTION };
//
//	// 系统参数应用
//
//	String OBJ_AUTH_OPERATION_CASE_EXPORT = "OPERATION_CASE_EXPORT";
//
	String PROC_SAVE_TO_HISTORY = "savetohistory";
//
	String PROC_KPI_DAILY_SUMMARY = "KPIDailySummary";//日结工作
	
	String PROC_KPI_PAYMENT_SUMMARY="KPIPaymentSummary";//回款统计
	
    
	String PROC_RUN_KPIREPORT="RUNKPIREPORT";//报表产生
	
	String PROC_KPI_REPORT_DATA_CLEAR="KPIREPORTCLEAR";//报表数据清除
	
	String PROC_KPI_DAILY_SUMMARY_CLEAR="KPIDATACLEAR";//日结工作数据清除
	
	String PROC_KPI_PAYMENT_SUMMARY_CLEAR="KPIDATACLEAR_MORNING";//回款统计工作数据清除

//	String DISTRIBUTION_METHOD_SYSTEM = "SYSTEM";
//
//	String DISTRIBUTION_METHOD_MANUAL = "MANUAL";
//
//	String TASK_CATEGORY_INIT_TASK = "_SYS_INIT";
//
//	String ENTITY_TYPE_CUSTOMER = "Customer";
//
	String BUSINESS_TIME_ID = "0001";
//
//	String TRANS_TYPE = "11";
//
	String ACC_UPDATE_FLAG_NEW = "A";

	String ACC_UPDATE_FLAG_UPDATE = "U";

	String ACC_UPDATE_FLAG_SATISFIED = "D";

	String ACC_DLQ_TYPE_COMMON = "00";

	String ACC_DLQ_TYPE_ANNUAL_FEE = "01";

	String ACC_DLQ_TYPE_MISC = "02";

	String ACC_REASON_CODE_FP = "FP";

	String ACC_REASON_CODE_OL = "OL";

	String ACC_REASON_CODE_DQ = "DQ";

	String ACC_REASON_CODE_DO = "DO";

	String ACC_REASON_CODE_XP = "XP";

	String ACC_REASON_CODE_MA = "MA";
	
	String ACC_REASON_CODE_MY = "MY";

	String CUST_TYPE_COMPANY = "CC";

	String CUST_TYPE_INDIVIDUAL = "OC";

	String CUST_UPDATE_FLAG_NEW = "A";

	String CUST_UPDATE_FLAG_UPDATE = "U";

	String CUST_UPDATE_FLAG_DELETE = "D";

	String CASE_TYPE_COLLECTION_CASE = "0001";

	String CASE_UPDATE_FLAG_NEW = "A";

	String CARD_UPDATE_FLAG_NEW = "A";
	
	String CARD_UPDATE_FLAG_UPDATE = "U";
	
	String CARD_UPDATE_FLAG_DELETE = "D";
	

	String CASE_UPDATE_FLAG_SATISFIED = "D";
	
	
//	
//	
//
	String PROJECT_COLLECTION_CASE = "10000001";
//
//	String SYS_PARAM_ACCT_PDT_ORDER = "ACCT_PDT_ORDER";
//
//	String SYS_PARAM_ACCT_STATUS_ORDER = "ACCT_STATUS_ORDER";
//
//	String SYS_PARAM_CARD_STATUS_ORDER = "CARD_STATUS_ORDER";
//
//	String SYS_PARAM_ACCT_BLK_CODE_ORDER = "ACCT_BLK_CODE_ORDER";
//
//	String SYS_PARAM_CARD_BLK_CODE_ORDER = "CARD_BLK_CODE_ORDER";
//
//	String SYS_PARAM_DLQ_TYPE_ORDER = "DLQ_TYPE_ORDER";
//
//	String ACC_PDT_DIAMOND = "DIA";
//
//	String ACC_PDT_GOLD = "GLD";
//
//	String ACC_PDT_PATIUM = "PAT";
//
//	String ACC_PDT_SILVER = "SIL";
//
//	String ACC_PDT_COMMON = "COM";
	String PAYMENT_TRANSCODE="PAYMENT_TRANSCODE";
	
	String HANG_TASK_TYPE="H_ASSIGN_Q";
	
	String ALERT_FLAG="Y";
	
	String ALERT_FALG_DEFAULT="N";
	
	String AGENT_PRE_TASK_TYPE="GOING_AG_Q";
	
	String AGENT_WAITING_REASSIGN_TASK_TYPE="";
	
	String CASE_IS_SATISFIED="Y";
	
	String CASE_IS_NOT_SATISFIED="N";
	
	String REMINDCODE_TQWW = "TQWW";
	
	Integer SYS_ACT_UNLO_MAX_VAL = 6;
	public static final String OUT_LIT_TYPE_SYSTEM = "S";//系统打标
	public static final String OUT_LIT_TYPE_USER = "M";//人工打标
	
}
