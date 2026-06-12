package workbench.apps.css.job;

import java.util.Properties;

import workbench.utils.PropertiesFileUtil;

public interface TfsBatchConstants {
	public static Properties props = PropertiesFileUtil.loadProperties("Interface.properties", 5);
	public static String PROC_HANDLE_OVERDUE_CONTRACT 	 	= "HANDLE_OVERDUE_CONTRACT";
	public static String PROC_HANDLE_COLLECT_CONTRACT 	 	= "HANDLE_COLLECT_CONTRACT";
	public static String PROC_HANDLE_RENTAL_REPORT  	 	= "HANDLE_RENTAL_REPORT";
	public static String PROC_UPDATE_CONTRACT_BASIC_INFO 	= "UPDATE_CONTRACT_BASIC_INFO";
	public static String PROC_UPDATE_CONTRACT_OVERDUE_INFO  = "UPDATE_CONTRACT_OVERDUE_INFO";
	public static String PROC_UPDATE_CONTRACT_AMT_INFO 		= "UPDATE_CONTRACT_AMT_INFO";
	public static String PROC_UPDATE_CONTRACT_PAID_INFO 	= "UPDATE_CONTRACT_PAID_INFO";
	public static String PROC_UPDATE_CASESUM_STATUS 		= "UPDATE_CASESUM_STATUS";

	public static String SQL_BATCH_RESET_CASE_QUERY 		= "BATCH_RESET_CASE_QUERY";
	public static String SQL_BATCH_RESET_CASE_HANDLE 		= "BATCH_RESET_CASE_HANDLE";

	public String BATCH_DAY_END = "defaultJobGroup.TfsDayEndBatch";
	public String BATCH_DAY_OPEN = "defaultJobGroup.TfsDayOpenBatch";

	public String JOB_TASK_BUSN_DATE_SWITCH = "BusinessDateSwitchJobTask";
	public String JOB_TASK_BATCH_DATE_SWITCH ="BatchDateSwitchJobTask";

	public String PROCESSING_DTE = "PROCESSING_DTE";

	public String DBLINK_NAME_RETAIL = "CMS_RETAIL";
	public String DBLINK_NAME_INTERFACE  = props.getProperty("WCS_DBLINK_NAME");
	public String FES_DBLINK_NAME_INTERFACE  = props.getProperty("FES_DBLINK_NAME");
	

}
