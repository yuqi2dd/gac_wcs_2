package net.atos.wcs.batch.importjob;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.apps.css.job.agent.AgentConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImportDataJob  extends JobTask implements AgentConstants, GacBatchConstants {  
	public static Map dataMap=new HashMap();
	public static Map dbLinkMap=new HashMap();

	private static final String[] KCSS_DIM_TABLES = {
			"WCS_VIN_DIM",
			"WCS_DEALER_DIM",
			"WCS_COLLATERAL_ENTERPRISE_DIM",
			"WCS_COLLATERAL_PERSONAL_DIM",
			"WCS_PROTOCOL_DIM",
			"WCS_DEALER_BRAND_DIM"
	};

	private static final long KCSS_DIM_SYNC_CHECK_INTERVAL_MS = 1000L * 60 * 10;

	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}

 	public void importData(ApplicationContext ctx) throws Exception{
 		this.setSeq(2029);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_IMPORT_DATA);
		this.setTaskName(GacBatchConstants.JOB_IMPORT_DATA);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_IMPORT_DATA,
				  SchedulerConstant.JOB_STATUS_RUNNING,"1");
		
 		run(null);
		
 		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_IMPORT_DATA,
				  SchedulerConstant.JOB_STATUS_STOPPED,"2");
 	}

 	@Override
 	public void run(JobExecutionContext context) throws Exception {
                this.workErrorList.clear();
 		this.dataMap.put("CONTRACT_CONFIGURATION", "CONTRACT_CONFIGURATION");
 		this.dbLinkMap.put("BL_RTL_CON_CLT_SCR_FACT", DBLINK_NAME_BI);
 		//M2评分表同步
 		this.dbLinkMap.put("BL_RTL_CON_CLT_SCR_FACT_M2", DBLINK_NAME_BI);
 		//库存诉讼模块相关同步表
		this.dbLinkMap.put("WCS_VIN_DIM", DBLINK_NAME_BI);
		this.dbLinkMap.put("WCS_DEALER_DIM", DBLINK_NAME_BI);
		this.dbLinkMap.put("WCS_COLLATERAL_ENTERPRISE_DIM", DBLINK_NAME_BI);
		this.dbLinkMap.put("WCS_COLLATERAL_PERSONAL_DIM", DBLINK_NAME_BI);
		this.dbLinkMap.put("WCS_DEALER_BRAND_DIM", DBLINK_NAME_BI);
		this.dbLinkMap.put("WCS_PROTOCOL_DIM", DBLINK_NAME_BI);

 		//如果两个时间一致，则需要从中间库同步数据
 		if(GacBatchHandler.isHoliday()){
 			this.addMessages("今日为节假日，不执行数据同步！");
 		}else{
	 		this.addMessages("今日为工作日，需执行数据同步！");
			//导表线程数实现可配置	by wusj 2020-06-27
			try{
				workThreadNum = Integer.parseInt(IMPORTDATA_THREAD_NUM);//从配置文件读取线程数
			}catch(Exception e){
				workThreadNum = 3;
				e.printStackTrace();
			}
	 		this.workThreadList.clear();
	 		String presql="alter session enable parallel dml";
			JdbcTemplateEx.getInstance().execute(presql);
	 		//加载中间表
//	 		this.getWorkThread("middlewriteoff").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("REPAYMENT_PLAN").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		
//	 		this.getWorkThread("middlelitegation").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		//加载每日跑批表
	 	//	this.getWorkThread("work_request_trans").start();此表不再迁移
//	 		this.getWorkThread("ADDRESS_PROPERTY").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("APPLICATION").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_MAIN").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("asset_invoice").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("VEHICLE_INFORMATION").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_ADDRESS").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_BANK").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_EMAIL").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_EMPLOYMENT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_INDIVIDUAL").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_MAIN").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_PHONE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_RELATIONSHIP").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_ROLE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CTR_CHARGE_RECEIVABLE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CTR_CHARGE_RECEIVABLE_TRANS").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("RENTAL_AMORTIZATION_SCHEDULE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("application_score_result").start();评分一期不做
//	 		this.getWorkThread("CONTRACT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("contract_detail").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_ASSET").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_BP").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_ADDRESS").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_RECEIVABLE_PAID").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("FINANCIAL_AGREEMENT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("FINANCIAL_PRODUCT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("FINANCIAL_PRODUCT_GROUP").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		
	 	//	this.getWorkThread("COLLECTION_FOLLOWUP_DETAIL").start();此表放置数据迁移
//	 		this.getWorkThread("insurance_policy_detail").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("PROCESSING_DATE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		
	 	
//	 		this.getWorkThread("RENTAL_OVERDUE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("RENTAL_OVERDUE_TRANS").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 	//方便测试临时注释此表
//	 		this.getWorkThread("GIRO_FORMAT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("RECEIVABLE_PAID").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("default_outsourcing_request").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_REPOSSESSION_AGENT").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("REPOSSESSION").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("COUNTRY_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		this.getWorkThread("CITY_CODE").start();
//	 		this.getWorkThread("STATE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("OCCUPATION_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ID_CARD_TYPE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("LOAN_CLASSIFICATION_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ADDRESS_TYPE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("APPLICANT_EDUCATION_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_CONDITION_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_BRAND_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("asset_color_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_MAKE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_MODEL_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ASSET_GROUP_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		this.getWorkThread("CONTRACT_CONFIGURATION").start();// add Gap_Cost_Ind 2014-12-17
//	 		this.getWorkThread("CHARGE_TYPE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("BP_ROLE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("PHONE_TYPE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("MARITAL_STATUS_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		this.getWorkThread("TITLE_CODE").start();
//	 		this.getWorkThread("RELATIONSHIP_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("request_type_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("REQUEST_STATUS_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("property_type_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("RENTAL_TRANS").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("transaction_status_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("loan_grade_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("INDUSTRY_TYPE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("ID_TYPE_CODE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("street_type_code").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("DIARY_MANAGER").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
//	 		this.getWorkThread("CONTRACT_DIARY").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		
//	 		this.getWorkThread("WCS_LOW_RISK_CONTRACT").start();//免电催标识，鲲腾项目去掉该表的同步
	 		this.getWorkThread("CONTRACT_MORTAGE_DTL").start();//免抵押标识
	 		
//	 		this.getWorkThread("APPLICANT_TYPE").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		this.getWorkThread("APP_SHAREHOLDER_VW").start();
	 		this.getWorkThread("APP_G_PERSONNAL_REF_VW").start();
	 		this.getWorkThread("APP_G_INDIVIDUAL_VW").start();
	 		this.getWorkThread("APP_G_EMPLOYER_VW").start();
	 		this.getWorkThread("APP_G_ADDRESS_VW").start();
	 		this.getWorkThread("APP_G_ADDRESS_PH_VW").start();
	 		this.getWorkThread("APP_B_PERSONNAL_REF_VW").start();
//	 		this.getWorkThread("APP_B_COMPANY_VW").start();		因耗时过长，不进行导表，采用在数据库设置同义词的方式
	 		this.getWorkThread("APP_B_BANK_VW").start();
	 		this.getWorkThread("APP_B_ADDRESS_VW").start();
	 		this.getWorkThread("APP_B_ADDRESS_PH_VW").start();
	 		this.getWorkThread("APP_B_ACCOUNTANT_REF_VW").start();
	 		this.getWorkThread("APP_ASSET_FINANCIAL_TERMS_VW").start();
	 		this.getWorkThread("APP_APPLICATION_VW").start();
	 		this.getWorkThread("BL_RTL_CON_CLT_SCR_FACT").start();//评分表

			this.getWorkThread("BL_RTL_CON_CLT_SCR_FACT_M2").start();//M2评分表数据同步

 		}

		// 库存诉讼模块6张维度表：异步提交，等待8点后顺序同步
		ExecutorService kcssDimExecutor = Executors.newCachedThreadPool();
		final ImportDataJob jobTask = this;
		kcssDimExecutor.submit(new Callable<String>() {
			public String call() {
				try {
					jobTask.syncKcssDimTablesSequentially();
				} catch (Exception e) {
					e.printStackTrace();
					jobTask.addMessages(">>> 库存诉讼模块维度表同步异常: "
							+ (e.getMessage() != null ? e.getMessage() : e.toString()));
				}
				return "";
			}
		});

 		while (this.workThreadList.size() != 0) {
 			this.clearWorkList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.workErrorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0){
 			BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_IMPORT_DATA,
 					  SchedulerConstant.TASK_STATUS_FAILED,"2");
 			throw new Exception(buffer.toString());
 		}else{
 			//成功导入数据后，进行统计信息收集操作	by wusj 2020-03-04
			try{
				gatherThreadNum = Integer.parseInt(GATHER_THREAD_NUM);//从配置文件读取线程数
			}catch(Exception e){
				gatherThreadNum = 3;
				e.printStackTrace();
			}
			String[] gatherTables = null;
			try{
				gatherTables = GATHER_TABLES.split(",");//从配置文件读取需要收集的表
			}catch (Exception e){
				gatherTables = "RECEIVABLE_PAID,REPAYMENT_PLAN,RENTAL_AMORTIZATION_SCHEDULE,RENTAL_TRANS,CONTRACT_RECEIVABLE_PAID,CONTRACT,BP_ADDRESS,FINANCIAL_AGREEMENT,BP_INDIVIDUAL,BP_MAIN,BP_PHONE".split(",");
				e.printStackTrace();
			}
			String estimatePercent = null;
			try{
				estimatePercent = Integer.parseInt(ESTIMATE_PERCENT) + "";//从配置文件读取采样比例
			}catch(Exception e){
				estimatePercent = "10";
				e.printStackTrace();
			}
 			this.gatherErrorList.clear();
 			this.gatherThreadList.clear();
 			Date startTime = new Date();
 			for(int i=0; i<gatherTables.length; i++){
				this.getGatherThread(gatherTables[i], estimatePercent).start();
			}
			while (this.gatherThreadList.size() != 0) {
				this.clearGatherList();
				Thread.sleep(1000L * 5);
			}
			Date endTime = new Date();
			addMessages("--收集统计信息总耗时=" + (endTime.getTime()-startTime.getTime())/1000 + "秒");
			if(gatherErrorList.size() > 0){
				for (Iterator<GatherThread> iter = this.gatherErrorList.iterator(); iter.hasNext();){
					GatherThread errorThread = iter.next();
					addMessages("-ImportDataJob-统计信息收集失败-tableName=" + errorThread.getTableName() + "。" + errorThread.getErrorDesc());
				}
			}
 		}
 	}

	private void syncKcssDimTablesSequentially() throws Exception {
		waitUntilBiFinished();
		addMessages(">>> 开始顺序同步库存诉讼模块6张维度表");
		StringBuffer buffer = new StringBuffer();
		for (String tableName : KCSS_DIM_TABLES) {
			try {
				syncSingleTable(tableName);
			} catch (Exception e) {
				buffer.append(tableName).append(": ")
						.append(e.getMessage() != null ? e.getMessage() : e.toString())
						.append("\r\n");
			}
		}
		if (buffer.length() > 0) {
			throw new Exception(buffer.toString());
		}
		addMessages(">>> 库存诉讼模块6张维度表同步完成");
	}

	private void waitUntilBiFinished() throws InterruptedException {
		while (!isBiFinished()) {
			addMessages(">>> 库存诉讼模块表同步等待中，BI系统尚未完成处理...");
			Thread.sleep(KCSS_DIM_SYNC_CHECK_INTERVAL_MS);
		}
		addMessages(">>> BI系统已经完成处理，开始执行库存诉讼模块表同步");
	}

	private boolean isBiFinished() {
		SQL sql = SQL.begin().sql("SELECT COUNT(1) FROM BLADM.ETL_AUDIT_TRAIL@" + DBLINK_NAME_BI + " e")
				.sql(" LEFT JOIN SM_CUTOVER sc ON sc.CASE_TYPE_ID ='0001'")
				.sql(" WHERE e.PROGRAM_NAME IN ('SP_WCS_VIN_DIM')")
				.sql(" AND e.LOG_TEXT = 'Program Completed!'")
				.sql(" AND e.LOG_TIME >= sc.CURR_DATE").end();
		int total = JdbcTemplateEx.getInstance().findInt(sql);
		return total > 0;
	}

	private void syncSingleTable(String tableName) {
		WorkThread thread = new WorkThread(this, tableName);
		thread.run();
		if (WorkThread.FAILURE.equals(thread.getWorkStatus())) {
			throw new RuntimeException(thread.getErrorDesc());
		}
	}

 	private int workThreadNum = 1;
	private int gatherThreadNum = 3;

 	private List<WorkThread> workThreadList = new ArrayList<WorkThread>();
 	private List<WorkThread> workErrorList = new ArrayList<WorkThread>();

	private List<GatherThread> gatherThreadList = new ArrayList<GatherThread>();
	private List<GatherThread> gatherErrorList = new ArrayList<GatherThread>();

 	private synchronized void clearWorkList() {
 		for (Iterator<WorkThread> iter = this.workThreadList.iterator(); iter.hasNext();) {
 			WorkThread thread = iter.next();
 			String workStatus = thread.getWorkStatus();
 			if (WorkThread.PENDING.equals(workStatus)) continue;
 			else if (WorkThread.RUNNING.equals(workStatus)) continue;
 			if (WorkThread.FAILURE.equals(workStatus)) workErrorList.add(thread);
 			iter.remove();
 		}
 	}

 	private synchronized WorkThread getWorkThread(String tableName) throws Exception {
 		while (this.workThreadList.size() == this.workThreadNum) {
 			this.clearWorkList();
 			Thread.sleep(1000L * 5);
 		}
 		WorkThread thread = new WorkThread(this, tableName);
 		this.workThreadList.add(thread);
 		return thread;
 	}

	private synchronized void clearGatherList() {
		for (Iterator<GatherThread> iter = this.gatherThreadList.iterator(); iter.hasNext();) {
			GatherThread thread = iter.next();
			String gatherStatus = thread.getGatherStatus();
			if (GatherThread.PENDING.equals(gatherStatus)) continue;
			else if (GatherThread.RUNNING.equals(gatherStatus)) continue;
			if (GatherThread.FAILURE.equals(gatherStatus)) gatherErrorList.add(thread);
			iter.remove();
		}
	}

	private synchronized GatherThread getGatherThread(String tableName, String estimatePercent) throws Exception {
		while (this.gatherThreadList.size() == this.gatherThreadNum) {
			this.clearGatherList();
			Thread.sleep(1000L * 5);
		}
		GatherThread thread = new GatherThread(this, tableName, estimatePercent);
		this.gatherThreadList.add(thread);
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
				CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
				Date bizDate = wcsCutOver.getCurrDate();
				final HibernateTemplateEx templateEx=HibernateTemplateEx.getInstance();
				JdbcTemplateEx jdbcTemplate=JdbcTemplateEx.getInstance();
 				this.workStatus = RUNNING;

 				boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(tableName,bizDate);

 				if (runFlag) {
 					addMessages(tableName+"表当日已导入,忽略跳过!");
 					this.workStatus = SUCCESS;
 				}else{
 				Calendar calStart = Calendar.getInstance();
 				//String startDate = DateUtils.format(calStart.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				
 				String needToDoSQL = "select count(1) from " + getRemoteTableName(tableName);
 			
 				int needToDo = jdbcTemplate.queryForInt(needToDoSQL);
 				addMessages(tableName + "需要处理数量" + needToDo + "...");
 				this.handleTable(tableName);
 				String currToDoSQL = "select count(1) from " + tableName;
 				int currToDo = jdbcTemplate.queryForInt(currToDoSQL);
 				addMessages(tableName + "成功处理数量" + currToDo + "!");
 				
 				//写入执行成功日志
 				Calendar calEnd = Calendar.getInstance();
 				//String endDate = DateUtils.format(calEnd.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				BatchRunListener.updateGacDataTaskLog(templateEx, tableName, bizDate, calStart, calEnd, "Data Import");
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
 					if(dataMap.get(tableName)!=null){
 					String sql="insert /* + append PARALLEL( "+ tableName + " ,4)*/ into " + tableName + " select  * from " + remoteName;
 					JdbcTemplateEx.getInstance().execute(sql);
 					}else{
 						String sql="insert /* + append */ into " + tableName + " select * from " + remoteName;
 	 					JdbcTemplateEx.getInstance().execute(sql);
 					}
 					return null;
 				}};
 			HibernateTemplateEx.getInstance().runInTransaction(callback);
 		}

 		private String getRemoteTableName(String tableName) {
 			if(dbLinkMap.containsKey(tableName)){
 				if("BL_RTL_CON_CLT_SCR_FACT_M2".equals(tableName)){
					return "BLFCT."+tableName + "@" + dbLinkMap.get(tableName);
				}
 				return tableName + "@" + dbLinkMap.get(tableName);
 			}else{//因为在同一个数据库，弃用dblink方式	by wusj 2020-6-16
 				if(StringUtils.isBlank(WCS_SCHEMA_NAME)){
 					return "WCSMD." + tableName;
				}else{
					return WCS_SCHEMA_NAME + "." + tableName;
				}
 			}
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

	class GatherThread extends Thread {

		public static final String PENDING = "P";
		public static final String RUNNING = "R";
		public static final String SUCCESS = "S";
		public static final String FAILURE = "F";

		private JobTask jobTask;
		private String tableName;
		private String estimatePercent;
		private String gatherStatus;
		private String errorDesc;

		public GatherThread(JobTask jobTask, String tableName, String estimatePercent) {
			super();
			this.jobTask = jobTask;
			this.tableName = tableName;
			this.estimatePercent = estimatePercent;
			this.gatherStatus = PENDING;
		}

		public void run() {
			try {
				Date startTime = new Date();
				HibernateRunnable callback = new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						JdbcTemplateEx.getInstance().execute("begin dbms_stats.gather_table_stats(ownname => 'WCSMD',tabname => '"+ tableName +"',estimate_percent => "+ estimatePercent +",method_opt => 'for all columns size 1',cascade => TRUE,force=>true,degree=>2,no_invalidate=>FALSE); end;");
						return null;
					}
				};
				HibernateTemplateEx.getInstance().runInTransaction(callback);
				Date endTime = new Date();
				addMessages(tableName + "-收集耗时=" + (endTime.getTime()-startTime.getTime())/1000 + "秒");

				this.gatherStatus = SUCCESS;
			} catch (Exception e) {
				e.printStackTrace();
				this.gatherStatus = FAILURE;
				this.errorDesc = e.getMessage() != null ? e.getMessage() : e.toString();

			}
		}

		protected void addMessage(String message) {
			this.jobTask.addMessages(message);
		}

		public String getGatherStatus() {
			return this.gatherStatus;
		}

		public String getErrorDesc() {
			return errorDesc;
		}

		public String getTableName(){
			return tableName;
		}

	}

 } 
