/*
 * Created on Mar 23, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.agent.services;



/**
 * @author Ivan Yang
 *
 */
public interface AgentConstant {
	public static final Object agentTransferLockObj = new Object();//用于保证委外预派案和转队列两个操作只有一个能在同一时间点上运行	
	public static final String AGENT_CASE_STATUS_PENDING = "0";//委外中
	public static final String AGENT_CASE_STATUS_REBACK = "1";//退案
	public static final String AGENT_CASE_STATUS_CLOSE = "2";//满意结案
	
	
	/**
	 * 外包退案类型
	 */
	public static final String AGENT_REBACK_CDE_DUE_DATE = "0";//到达退案日期正常退案
	public static final String AGENT_REBACK_CDE_MANUAL = "1";//人工撤案
	public static final String AGENT_REBACK_CDE_ABOART = "2";//终止委外
	public static final String AGENT_REBACK_CDE_SATISFY = "3";//满意自动退案
	
	/*
	 * 还款的交易类型码
	 */
	public static final String AGENT_TX_CODE_8200 = "8200";//
	public static final String AGENT_TX_CODE_8400 = "8400";//
	public static final String AGENT_TX_CODE_8600 = "8600";//

	public static final String PATH_REBACK = "REBACK_INCOMING";
	public static final String PATH_PROLONG = "PROLONG_INCOMING";
	public static final String PATH_CUST_ACTION = "CUST_ACTION_INCOMING";
	public static final String PATH_CUST_ACTION_INFO = "CUST_ACTION_INFO_INCOMING";
	public static final String PATH_REBACK_NEW = "REBACK_NEW_INCOMING";
	public static final String PATH_TRANSFER="TRANSFER_INCOMING";
	public static final String PATH_TRANSFER_AGENTCASE = "TRANSFER_AGENTCASE_INCOMING";
	
	public static final String PATH_HISTORY = "HISTORY";
	public static final String PATH_CURRENT = "CURRENT";
	
	public static final int MAX_FILE_RECORDS = 2000;
	public static final String AGENTCODE_PREX = "GDB0100";
	
	public static final String MONTH_FORMAT = "yyyyMM";
	public static final long MAX_FILE_SIZ = 10485760L;
	String DEFAULT_BRANCH="0000";
	
	public static final String ERR_DB_SAVE_ERROR = "dbSaveError";
	public static final String NO_TARGET_TASKTYPE_ID ="noTaskTypeId";//转派文件记录目标队列ID错误
	
	public static final String ERR_TIME_OUT ="agent.handerTimeOut";//处理超时
	public static final String ERR_SUBMMIT_TRANSACTION ="agent.submmit_transaction";//委外案件找不到任务
	public static final String ERR_NO_TASK ="agent.caseNoFoundTask";//委外案件找不到任务
	public static final String WITHDRAW_SUCCESS ="agent.rebackSuccessfully";//退案成功
	public static final String PROLONG_SUCCESS ="agent.prolongSuccessfully";//退案成功
	public static final String IMPORTACTIONINFO_SUCCESS ="agent.ImportCustActionInfoSuccessfully";//导入催收信息成功
	public static final String TRANSFER_AGENTCASE_SUCCESS ="agent.transferAgentCaseSuccessfully";//委外案件转派成功
	public static final String ERR_AGENT_DUEDATE="agent.agentCaseDueDateisNULL";//委外案件的到期日为空
	public static final String ERR_HAD_PROLONGED="agent.caseProlonged";//案件已经延案成功
	public static final String ERR_AGENT_STATUS="agent.agentCaseStatusNotPening";//案件不是处于委外状态
	public static final String ERR_AGENT_EXIST ="agent.agenCaseHadWithdrawed";//案件已经成功退案
	public static final String ERR_AGENT_SEQ = "agent.agentSeqNotMatched";//外包序号不匹配
	public static final String ERR_CASE_SATISFIED = "agent.agentCaseSatisfied";//案件已经满意
	public static final String EXIST_AGENT_SEQ ="agent.agentSeqExist"; //重复案件
	public static final String ERR_AGENT_STATUS_REBACK = "agent.CaseRebacked";//判断是否已退案
	public static final String ERR_AGENT_STATUS_CLOSE = "agent.CaseClosed";//判断是否已结案
	public static final String ERR_AGENT_ID = "agent.agentNotMatched";//催收委外机构不匹配
	public static final String ERR_CASE_ID = "agent.caseIdNotMatched";//催收索引号不匹配
	public static final String ERR_CARD_NO = "agent.cardNoNotMatched";//卡号不匹配
	public static final String ERR_CUSTNBR = "agent.cutnbrNotMatched";//客户号不匹配
	public static final String ERR_BANK = "agent.bankNotMatched";//行所号不匹配
	public static final String ERR_PROLONG_DATE = "agent.ProlongDateErr";//延案日期错误
	public static final String ERR_ACTION_CODE = "agent.ActionCodeErr";//行动代码错误
	public static final String ERR_NEWINFO_CONTENT ="agent.NewInfoErr";//是否有新信息代码出错填的内容只有"Y""N"
	public static final String ERR_ACTION_METHOD = "agent.ActionMethodErr";//联系方式错误
	public static final String ERR_WF_RUNNING="agent.wfRunningErr";//工作流调用出错
	public static final String ERR_HANDLE="agent.handlerError";//处理出错
	public static final String ERR_DUEDATE_FORMAT="agent.dueDateFormatErr";//计划退案日格式错误
	public static final String ERR_MATCH_FAIL="agent.matchFail";//不匹配
	public static final String ERR_ACCT_EXISTS = "agent.acctExist";//帐户重复导入
	public static final String ERR_TASKTYPE_CATEGORY = "agent.taskTypeCategoryErr";//目标队列非委外队列
	public static final String ERR_BATCH_MATCH_FAIL = "agent.batchMatchErr";//目标批次不匹配
	public static final String ERR_EX_ACTION_TIME ="agent.exActionTimeErr";//外包机构外部行动行动时间格式错误
	public static final String ERR_AGENTING = "agent.agenting";//案件委外中
	
	public static final String ERR_REBACK_CODE_LENGTH="agent.rebackCodeLenErr";//退案代码长度错误
	public static final String ERR_AGENT_COMMENT_LENGTH="agent.agentCommentLenErr";
	public static final String ERR_NULL_CODE_COMMENT="agent.rebackCodeCommentNullErr";
	
	public static final String ERR_OPERATOR_LENGTH="agent.operatorLenErr";//操作员长度出错
	public static int   OPERATOR_LENGTH = 10;
	public static final String ERR_CreateDateTime_LENGTH="agent.CreateDateLenErr";//开始时间长度出错
	public static int   CreateDateTime_LENGTH = 14;
	public static final String ERR_CloseDateTime_LENGTH="agent.CloseDateLenErr";//结束时间长度长度出错
	public static int   CloseDateTime_LENGTH = 14;
	public static final String ERR_COMMENT_LENGTH="agent.CommentLenErr";//结束时间长度长度出错
	public static int   COMMENT_LENGTH = 600;
	
	
	public static final String ERR_RECODECODE_LENGTH = "agent.RebackCodeLenErr";
	public static int  REBACKCODELEN = 30;
	public static final String  ERR_REBACKREASON_LENGTH ="agent.RebackReasonLenErr";
	public static final  int REBACKREASONLEN = 20;
	public static final String ERR_REBACKCOMMENT_LENGTH ="agent.RebackCommentLenErr";
	public static final int  REBACKCOMMENTLEN = 750;
	
	
	public static final String FILE_TYPE_REBACK = "RB";
	public static final String FILE_TYPE_PROLONG = "PL";
	public static final String FILE_TYPE_ACTION = "AC";
	public static final String FILE_TYPE_ACTION_INFO = "AI";
	public static final String FILE_TYPE_TRANSFER_AGENTCASE = "TC";
	
	//是否是有新信息
	public static final String YES = "Y";
	public static final String NO = "N";

	
	public static final int  MAX_FILE_RECORD = 1000;
	
	public static final int MAX_RECORD_NUM_2K =  2000;
	public static final int MAX_RECORD_NUM_1K = 1000;
	public static final int MAX_RECORD_NUM_2 =  1000;
	
	public static final Integer PS_CZL_HAND = new Integer(4);
	public static final Integer PL_CZL_HAND = new Integer(5);
	
	Integer DEFAULT_HAND=new Integer(1);
	
	public static final String ERR_NOT_HANG_TID = "agent.notHangTaskTypeId";
	public static final String ERR_DUP_TASK = "agent.duplicateTask";
	public static final String ERR_SAME_TASK_TYPE = "agent.sameTaskType";
	public static final String TRANSFER_SUCCESS= "transferSuccess";
	public static final String ERR_CUBR_EXISTS = "Trans.custNbrExist";//持卡人代号重复导入
	
	public static final String No_CustNbr ="NoCustNbr";
	public static final String ERR_SAME_TASK = "agent.sameTaskType";


//	BigDecimal DEFAULT_CALC_ASSIGN_WEIGHT=new BigDecimal(1);
	
	//电话类型
	public static final String COMPANY_PHONE_TYPE_CDE = "00001";
	public static final String FAMILY_PHONE_TYPE_CDE = "00002";
	public static final String MOBILE_PHOEN_TYPE_CDE = "00003";
	
	//地址类型
	public static final String FAMILY_ADDRESS_TYPE_CDE = "00002";
	public static final String COMPANY_ADDRESS_TYPE_CDE = "00003";
	public static final String REGISTERED_RESIDENCE_ADDRESS_TYPE_CDE = "00004";
	
	//ContractBp role code
	public static final String BORROWER_ROLE_CDE = "00003";
	public static final String CO_BORROWER_ROLE_CDE = "00004";
	public static final String GUARANTOR_ROLE_CDE = "00005";
	
	public static final String AGENT_MONITOR = "AGENT_MONITOR";//外包监控SQL名字
	public static final String BATCHNUMBER_MONITOR = "BATCHNUMBER_MONITOR"; //外包批次监控SQL名字
}

