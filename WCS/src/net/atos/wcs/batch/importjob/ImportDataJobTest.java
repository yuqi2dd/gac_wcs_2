package net.atos.wcs.batch.importjob;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.apps.css.job.agent.AgentConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class ImportDataJobTest  extends JobTask implements AgentConstants, GacBatchConstants {  

	public void testData() throws Exception{
		//如果两个时间一致，则需要从中间库同步数据
 		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 		CutOver cmsCutOver = GacBatchHandler.getCMSCutOverFromWSC();
 		String wcsDateStr = DateUtils.format(wcsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		String cmsDateStr = DateUtils.format(cmsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		if(!wcsDateStr.equals(cmsDateStr)){
 			System.out.println("今日为节假日，不执行数据同步！");
 		}else{
 		System.out.println("今日为工作日，需执行数据同步！");
 		this.threadList.clear();
 		//加载中间表
 		this.getWorkThread("middlewriteoff").start();
 		this.getWorkThread("middlelitegation").start();
 		//加载每日跑批表
 		this.getWorkThread("ADDRESS_PROPERTY").start();
 		this.getWorkThread("APPLICATION").start();
 		this.getWorkThread("ASSET_MAIN").start();
 		this.getWorkThread("asset_invoice").start();
 		this.getWorkThread("VEHICLE_INFORMATION").start();
 		this.getWorkThread("BP_ADDRESS").start();
 		this.getWorkThread("BP_BANK").start();
 		this.getWorkThread("BP_EMAIL").start();
 		this.getWorkThread("BP_EMPLOYMENT").start();
 		this.getWorkThread("BP_INDIVIDUAL").start();
 		this.getWorkThread("BP_MAIN").start();
 		this.getWorkThread("BP_PHONE").start();
 		this.getWorkThread("BP_RELATIONSHIP").start();
 		this.getWorkThread("BP_ROLE").start();
 		this.getWorkThread("CTR_CHARGE_RECEIVABLE").start();
 		this.getWorkThread("CTR_CHARGE_RECEIVABLE_TRANS").start();
 		this.getWorkThread("application_score_result").start();
 		this.getWorkThread("CONTRACT").start();
 		this.getWorkThread("contract_detail").start();
 		this.getWorkThread("CONTRACT_ASSET").start();
 		this.getWorkThread("CONTRACT_BP").start();
 		this.getWorkThread("CONTRACT_ADDRESS").start();
 		this.getWorkThread("CONTRACT_RECEIVABLE_PAID").start();
 		this.getWorkThread("FINANCIAL_AGREEMENT").start();
 		this.getWorkThread("FINANCIAL_PRODUCT").start();
 		this.getWorkThread("FINANCIAL_PRODUCT_GROUP").start();
 		this.getWorkThread("GIRO_FORMAT").start();
 		this.getWorkThread("COLLECTION_FOLLOWUP_DETAIL").start();
 		this.getWorkThread("insurance_policy_detail").start();
 		this.getWorkThread("PROCESSING_DATE").start();
 		this.getWorkThread("RENTAL_AMORTIZATION_SCHEDULE").start();
 		this.getWorkThread("RENTAL_OVERDUE").start();
 		this.getWorkThread("RENTAL_OVERDUE_TRANS").start();
 		this.getWorkThread("RENTAL_TRANS").start();
 		this.getWorkThread("REPAYMENT_PLAN").start();
 		this.getWorkThread("RECEIVABLE_PAID").start();
 		this.getWorkThread("default_outsourcing_request").start();
 		this.getWorkThread("CONTRACT_REPOSSESSION_AGENT").start();
 		this.getWorkThread("REPOSSESSION").start();
 	
 		
 		this.getWorkThread("COUNTRY_CODE").start();
 		this.getWorkThread("CITY_CODE").start();
 		this.getWorkThread("STATE_CODE").start();
 		this.getWorkThread("OCCUPATION_CODE").start();
 		this.getWorkThread("ID_CARD_TYPE").start();
 		this.getWorkThread("LOAN_CLASSIFICATION_CODE").start();
 		this.getWorkThread("ADDRESS_TYPE_CODE").start();
 		this.getWorkThread("APPLICANT_EDUCATION_CODE").start();
 		this.getWorkThread("ASSET_CONDITION_CODE").start();
 		this.getWorkThread("ASSET_BRAND_CODE").start();
 		this.getWorkThread("asset_color_code").start();
 		this.getWorkThread("ASSET_MAKE_CODE").start();
 		this.getWorkThread("ASSET_MODEL_CODE").start();
 		this.getWorkThread("ASSET_GROUP_CODE").start();
 		this.getWorkThread("CHARGE_TYPE_CODE").start();
 		this.getWorkThread("BP_ROLE_CODE").start();
 		this.getWorkThread("PHONE_TYPE_CODE").start();
 		this.getWorkThread("MARITAL_STATUS_CODE").start();
 		this.getWorkThread("TITLE_CODE").start();
 		this.getWorkThread("RELATIONSHIP_CODE").start();
 		this.getWorkThread("request_type_code").start();
 		this.getWorkThread("REQUEST_STATUS_CODE").start();
 		this.getWorkThread("property_type_code").start();
 		this.getWorkThread("transaction_status_code").start();
 		this.getWorkThread("loan_grade_code").start();
 		this.getWorkThread("INDUSTRY_TYPE_CODE").start();
 		this.getWorkThread("ID_TYPE_CODE").start();
 		this.getWorkThread("street_type_code").start();
 		}
 		while (this.threadList.size() != 0) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0)
 			throw new Exception(buffer.toString());
	}
	
	

 	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}
 	

 	@Override
 	public void run(JobExecutionContext context) throws Exception {

 		//如果两个时间一致，则需要从中间库同步数据
 		/*CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 		CutOver cmsCutOver = GacBatchHandler.getCMSCutOverFromWSC();
 		String wcsDateStr = DateUtils.format(wcsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		String cmsDateStr = DateUtils.format(cmsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		if(!wcsDateStr.equals(cmsDateStr)){*/
 		if(GacBatchHandler.isHoliday()){
 			System.out.println("今日为节假日，不执行数据同步！");
 		}else{
	 		System.out.println("今日为工作日，需执行数据同步！");
	 		this.threadList.clear();
	 		//加载中间表
	 		this.getWorkThread("middlewriteoff").start();
	 		this.getWorkThread("middlelitegation").start();
	 		//加载每日跑批表
	 		this.getWorkThread("APPLICATION").start();
	 		this.getWorkThread("ASSET_MAIN").start();
	 		this.getWorkThread("asset_invoice").start();
	 		this.getWorkThread("VEHICLE_INFORMATION").start();
	 		this.getWorkThread("BP_ADDRESS").start();
	 		this.getWorkThread("BP_BANK").start();
	 		this.getWorkThread("BP_EMAIL").start();
	 		this.getWorkThread("BP_EMPLOYMENT").start();
	 		this.getWorkThread("BP_INDIVIDUAL").start();
	 		this.getWorkThread("BP_MAIN").start();
	 		this.getWorkThread("BP_PHONE").start();
	 		this.getWorkThread("BP_RELATIONSHIP").start();
	 		this.getWorkThread("BP_ROLE").start();
	 		this.getWorkThread("CTR_CHARGE_RECEIVABLE").start();
	 		this.getWorkThread("CTR_CHARGE_RECEIVABLE_TRANS").start();
	 		this.getWorkThread("application_score_result").start();
	 		this.getWorkThread("CONTRACT").start();
	 		this.getWorkThread("contract_detail").start();
	 		this.getWorkThread("CONTRACT_ASSET").start();
	 		this.getWorkThread("CONTRACT_BP").start();
	 		this.getWorkThread("CONTRACT_ADDRESS").start();
	 		this.getWorkThread("CONTRACT_RECEIVABLE_PAID").start();
	 		this.getWorkThread("FINANCIAL_AGREEMENT").start();
	 		this.getWorkThread("FINANCIAL_PRODUCT").start();
	 		this.getWorkThread("FINANCIAL_PRODUCT_GROUP").start();
	 		this.getWorkThread("GIRO_FORMAT").start();
	 		this.getWorkThread("COLLECTION_FOLLOWUP_DETAIL").start();
	 		this.getWorkThread("insurance_policy_detail").start();
	 		this.getWorkThread("PROCESSING_DATE").start();
	 		this.getWorkThread("RENTAL_AMORTIZATION_SCHEDULE").start();
	 		this.getWorkThread("RENTAL_OVERDUE").start();
	 		this.getWorkThread("RENTAL_OVERDUE_TRANS").start();
	 		this.getWorkThread("RENTAL_TRANS").start();
	 		this.getWorkThread("REPAYMENT_PLAN").start();
	 		this.getWorkThread("RECEIVABLE_PAID").start();
	 		this.getWorkThread("default_outsourcing_request").start();
	 		this.getWorkThread("CONTRACT_REPOSSESSION_AGENT").start();
	 		this.getWorkThread("REPOSSESSION").start();
	 		this.getWorkThread("ADDRESS_PROPERTY").start();
	 		
	 		this.getWorkThread("COUNTRY_CODE").start();
	 		this.getWorkThread("CITY_CODE").start();
	 		this.getWorkThread("STATE_CODE").start();
	 		this.getWorkThread("OCCUPATION_CODE").start();
	 		this.getWorkThread("ID_CARD_TYPE").start();
	 		this.getWorkThread("LOAN_CLASSIFICATION_CODE").start();
	 		this.getWorkThread("ADDRESS_TYPE_CODE").start();
	 		this.getWorkThread("APPLICANT_EDUCATION_CODE").start();
	 		this.getWorkThread("ASSET_CONDITION_CODE").start();
	 		this.getWorkThread("ASSET_BRAND_CODE").start();
	 		this.getWorkThread("asset_color_code").start();
	 		this.getWorkThread("ASSET_MAKE_CODE").start();
	 		this.getWorkThread("ASSET_MODEL_CODE").start();
	 		this.getWorkThread("ASSET_GROUP_CODE").start();
	 		this.getWorkThread("CHARGE_TYPE_CODE").start();
	 		this.getWorkThread("BP_ROLE_CODE").start();
	 		this.getWorkThread("PHONE_TYPE_CODE").start();
	 		this.getWorkThread("MARITAL_STATUS_CODE").start();
	 		this.getWorkThread("TITLE_CODE").start();
	 		this.getWorkThread("RELATIONSHIP_CODE").start();
	 		this.getWorkThread("request_type_code").start();
	 		this.getWorkThread("REQUEST_STATUS_CODE").start();
	 		this.getWorkThread("property_type_code").start();
	 		this.getWorkThread("transaction_status_code").start();
	 		this.getWorkThread("loan_grade_code").start();
	 		this.getWorkThread("INDUSTRY_TYPE_CODE").start();
	 		this.getWorkThread("ID_TYPE_CODE").start();
	 		this.getWorkThread("street_type_code").start();
 		}
 		while (this.threadList.size() != 0) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0)
 			throw new Exception(buffer.toString());

 	}

 	private int threadNum = 1;

 	private List<WorkThread> threadList = new ArrayList<WorkThread>();
 	
 	private List<WorkThread> errorList = new ArrayList<WorkThread>();

 	private synchronized void clearList() {
 		for (Iterator<WorkThread> iter = this.threadList.iterator(); iter.hasNext();) {
 			WorkThread thread = iter.next();
 			String workStatus = thread.getWorkStatus();
 			if (WorkThread.PENDING.equals(workStatus)) continue;
 			else if (WorkThread.RUNNING.equals(workStatus)) continue;
 			if (WorkThread.FAILURE.equals(workStatus)) errorList.add(thread);
 			iter.remove();
 		}
 	}

 	private synchronized WorkThread getWorkThread(String tableName) throws Exception {
 		while (this.threadList.size() == this.threadNum) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}
 		WorkThread thread = new WorkThread(this, tableName);
 		this.threadList.add(thread);
 		return thread;
 	}

 	class WorkThread extends Thread {

 		public static final String PENDING = "P";
 		public static final String RUNNING = "R";
 		public static final String SUCCESS = "S";
 		public static final String FAILURE = "F";

 		private JobTask jobTask;

 		private String tableName;

 		private String workStatus;

 		private String errorDesc;

 		public WorkThread(JobTask jobTask, String tableName) {
 			super();
 			this.jobTask = jobTask;
 			this.tableName = tableName;
 			this.workStatus = PENDING;
 		}

 		public void run() {
 			try {
 				this.workStatus = RUNNING;
 				System.out.println("-------开始处理---"+tableName);
 				CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 				Date bizDate = wcsCutOver.getCurrDate();
 				boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(tableName,bizDate);

 				if (runFlag) {
 					System.out.println(tableName+"表当日已导入,忽略跳过!");
 					this.workStatus = SUCCESS;
 				}else{
 				Calendar calStart = Calendar.getInstance();
 				String startDate = DateUtils.format(calStart.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				
 				String needToDoSQL = "select count(1) from " + getRemoteTableName(tableName);
 			
 				int needToDo = JdbcTemplateEx.getInstance().queryForInt(needToDoSQL);
 				//int needToDo = 	HibernateTemplateEx.getInstance().find(needToDoSQL);
 				System.out.println(tableName + "需要处理数量" + needToDo + "...");
 				this.handleTable(tableName);
 				String currToDoSQL = "select count(1) from " + tableName;
 				int currToDo = JdbcTemplateEx.getInstance().queryForInt(currToDoSQL);
 				System.out.println(tableName + "成功处理数量" + currToDo + "!");
 				
 				//写入执行成功日志
 				Calendar calEnd = Calendar.getInstance();
 				String endDate = DateUtils.format(calEnd.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				
 				String sqlSuccess = "INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) "+
 					"VALUES('"+tableName+"', to_date('" +DateUtils.format(bizDate, DateUtils.DATE_PATTERN_S)+ "','yyyy-MM-dd'), to_date('"+startDate+"','yyyy-MM-dd hh24:mi:ss'), to_date('"+endDate+"','yyyy-MM-dd hh24:mi:ss'), 'Data Import')";
 				JdbcTemplateEx.getInstance().execute(sqlSuccess);
 				this.workStatus = SUCCESS;
 				}
 			} catch (Exception e) {
 				e.printStackTrace();
 				this.workStatus = FAILURE;
 				this.errorDesc = e.getMessage() != null ? e.getMessage() : e.toString();
 			}
 		}

 		private void handleTable(final String tableName) {
 			HibernateRunnable callback = new HibernateRunnable(){
 				public Object doInHibernate(Session session) throws HibernateException {
 					JdbcTemplateEx.getInstance().execute("truncate table " + tableName);
 					String remoteName = getRemoteTableName(tableName);
 					String sql="insert /* + append */ into " + tableName + " select * from " + remoteName;
 					JdbcTemplateEx.getInstance().execute(sql);
 					return null;
 				}};
 			HibernateTemplateEx.getInstance().runInTransaction(callback);
 		}

 		private String getRemoteTableName(String tableName) {
 			return tableName + "@" + DBLINK_NAME_INTERFACE;
 		}

 		protected void addMessage(String message) {
 			this.jobTask.addMessages(message);
 		}

 		public String getWorkStatus() {
 			return this.workStatus;
 		}

 		public String getErrorDesc() {
 			return errorDesc;
 		}

 	}

        

   
    

    

 } 
