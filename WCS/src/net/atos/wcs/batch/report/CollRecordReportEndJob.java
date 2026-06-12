package net.atos.wcs.batch.report;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.phoneCollPerf.PhoneCollPerformanceHis;
import net.atos.wcs.entity.phoneCollRecord.PhoneCollRecordHis;

import org.apache.log4j.Logger;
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
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 电催报表处理(关门批)
 */
public class CollRecordReportEndJob extends JobTask implements AgentConstants,
		 GacBatchConstants{

	static Logger logger = Logger.getLogger(JobTask.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void collRecordReportEndJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2199);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_COLLRECORD_REPORT_JOBEND);
		this.setTaskName(GacBatchConstants.JOB_COLLRECORD_REPORT_JOBEND);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_COLLRECORD_REPORT_JOBEND,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_COLLRECORD_REPORT_JOBEND,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		// 如果两个时间一致，则需要从中间库同步数据
		this.errorList.clear();
		this.threadList.clear();
		// 处理报表数据
		this.getWorkThread("collRportEnd").start();

		// this.importBusinessDataJob();
		while (this.threadList.size() != 0) {
			this.clearList();
			Thread.sleep(1000L * 5);
		}

		StringBuffer buffer = new StringBuffer();
		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter
				.hasNext();) {
			buffer.append(iter.next().getErrorDesc()).append("\r\n");
		}

		if (buffer.toString().length() > 0)
			throw new Exception(buffer.toString());

	}

	private int threadNum = 1;

	private List<WorkThread> threadList = new ArrayList<WorkThread>();

	private List<WorkThread> errorList = new ArrayList<WorkThread>();

	private synchronized void clearList() {
		for (Iterator<WorkThread> iter = this.threadList.iterator(); iter
				.hasNext();) {
			WorkThread thread = iter.next();
			String workStatus = thread.getWorkStatus();
			if (WorkThread.PENDING.equals(workStatus))
				continue;
			else if (WorkThread.RUNNING.equals(workStatus))
				continue;
			if (WorkThread.FAILURE.equals(workStatus))
				errorList.add(thread);
			iter.remove();
		}
	}

	private synchronized WorkThread getWorkThread(String tableName)
			throws Exception {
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
				CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
				Date bizDate = wcsCutOver.getCurrDate();
			//	Date preDate = wcsCutOver.getPreDate();
				boolean runFlag = GacBatchHandler.getInstance()
						.checkJobHasBeanRun(tableName, bizDate);

				if (runFlag) {
					addMessages(tableName + "表当日已导入,忽略跳过!");
					this.workStatus = SUCCESS;
				} else {
					Calendar calStart = Calendar.getInstance();
					String startDate = DateUtils.format(calStart.getTime(),
							DateUtils.DEFAULT_PATTERN_S);
					this.addMessage("-------开始处理生成催收报表明细与绩效数据---");
					this.handleTable(tableName, bizDate);
					this.handlePorfTable(bizDate);
					this.addMessage("成功处理催收报表数量!");
					// 写入执行成功日志
					Calendar calEnd = Calendar.getInstance();

					HibernateTemplateEx templateEx = HibernateTemplateEx
							.getInstance();
					BatchRunListener.updateGacDataTaskLog(templateEx, tableName, bizDate, calStart, calEnd, "Gen collRport End");
					this.workStatus = SUCCESS;
				}
			} catch (Exception e) {
				e.printStackTrace();
				this.workStatus = FAILURE;
				this.errorDesc = e.getMessage() != null ? e.getMessage() : e
						.toString();
			}
		}
		
/**更新电话催收明细记录
 * add by yanshun
 * */
		private void handleTable(final String tableName, final Date bizDate) {
			final String dateStr = new SimpleDateFormat("yyyy-MM-dd")
					.format(bizDate);
			HibernateRunnable callback = new HibernateRunnable() {
				public Object doInHibernate(Session session)
						throws HibernateException {
					// 清除对应业务日期的报表数据
					JdbcTemplateEx.getInstance().execute(
							"delete from  PHONE_COLL_RECORD_HIS pcrh where pcrh.BIZ_DATE=to_date('"
									+ dateStr + "', 'YYYY-MM-DD')");
					// 读取对应业务日期报表数据
					List<PhoneCollRecordHis> recordReportList = new ArrayList<PhoneCollRecordHis>();
									
					String queryReportSql = "	      select user_id,sum(count) as count,sum(remainingPrincipal) as remainingPrincipal,sum(AllOutstandingAmount) as AllOutstandingAmount,sum(TotalOdAmt) as TotalOdAmt, "
							+ "     sum(TotalSettledAmount) as TotalSettledAmount,sum(ContractNum) as ContractNum "
							+ "   from "
							+ " ( SELECT tt.user_id,count(*) as count,   "
							+ "  sum(nvl(cs.RESIDE_DUE_PRINCIPAL_AMT,0)) as remainingPrincipal, "
							+ "   sum(nvl(cs.RESIDUAL_TOTAL_AMT,0)) as AllOutstandingAmount, "
							+ "   sum(nvl(cs.TOTAL_OD_AMT,0)) as TotalOdAmt,'' AS TotalSettledAmount,sum(case when nvl(cs.TOTAL_OD_AMT,0)>0  then 1 else 0 end) AS ContractNum         "
							+ "   FROM TH_RU_TASK tt "
							+ "  LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  "
							+ "  LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID  "
							+ "  WHERE (tt.user_id is NOT NULL and tt.IS_ENTRUSTMENT != 'Y'  "
							+ " and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')  "
							+ "  GROUP BY tt.user_id "
							+ "     UNION all "
							+ "   SELECT ce.newuser_id as user_id,count(*), "
							+ "   sum(nvl(cs.RESIDE_DUE_PRINCIPAL_AMT,0)) as remainingPrincipal, "
							+ "   sum(nvl(cs.RESIDUAL_TOTAL_AMT,0)) as AllOutstandingAmount, "
							+ "  sum(nvl(cs.TOTAL_OD_AMT,0)) as TotalOdAmt,'' AS TotalSettledAmount,sum(case when nvl(cs.TOTAL_OD_AMT,0)>0  then 1 else 0 end) AS ContractNum     "
							+ "      FROM TH_RU_TASK tt "
							+ "   LEFT JOIN BD_CASE_ENTRUSTMENT ce ON tt.TASK_ID = ce.TASK_ID "
							+ "    LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  "
							+ "  LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID     "
							+ "  WHERE (tt.user_id is NOT NULL AND tt.IS_ENTRUSTMENT = 'Y' AND CE.ARTCANCEL_DATE IS NULL "
							+ "   and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')  "
							+ "   GROUP BY ce.newuser_id "
							+ "    ) tmp  "
							+ "   group by user_id ";

					SQL reportSql = SQL.begin().sql(queryReportSql).end();
					List reportRecordList = JdbcTemplateEx.getInstance().find(reportSql);
					if (reportRecordList != null && reportRecordList.size() > 0) {
						for (int i = 0; i < reportRecordList.size(); i++) {
							Map caseMap = (Map) reportRecordList.get(i);
							PhoneCollRecordHis phoneCollReport = new PhoneCollRecordHis();
							phoneCollReport.setBizDate(bizDate);
							phoneCollReport
									.setUserId(caseMap.get("USER_ID") == null ? ""
											: caseMap.get("USER_ID") + "");
							phoneCollReport
									.setCount(caseMap.get("count") == null ? ""
											: caseMap.get("count") + "");
							phoneCollReport.setRemainingprincipal(caseMap
									.get("REMAININGPRINCIPAL") == null ? 0.0D
									: Double.parseDouble(caseMap
											.get("REMAININGPRINCIPAL")
											+ ""));
							phoneCollReport.setAlloutstandingamount(caseMap
									.get("ALLOUTSTANDINGAMOUNT") == null ? 0.0D
									: Double.parseDouble(caseMap
											.get("ALLOUTSTANDINGAMOUNT")
											+ ""));
							phoneCollReport.setTotalodamt(caseMap
									.get("TOTALODAMT") == null ? 0.0D
									: Double.parseDouble(caseMap
											.get("TOTALODAMT")
											+ ""));

							phoneCollReport.setTotalsettledamount(caseMap
									.get("TOTALSETTLEDAMOUNT") == null ? 0.0D
									: Double.parseDouble(caseMap
											.get("TOTALSETTLEDAMOUNT")
											+ "")); 
							phoneCollReport.setContractnum(caseMap
									.get("CONTRACTNUM") == null ? "" : caseMap
									.get("CONTRACTNUM")
									+ "");
						
							recordReportList.add(phoneCollReport);
						}

					}
					for (int i = 0; i < recordReportList.size(); i++) {
						PhoneCollRecordHis reportColl = recordReportList.get(i);
						// 读取所有的数据从bd_middlelitegation表中
						HibernateTemplateEx.getInstance().save(reportColl);
					}

					return null;
				}
			};
			HibernateTemplateEx.getInstance().runInTransaction(callback);
		}
		
		/**更新电话催收绩效记录
		 * add by YuQi
		 * */
		private void handlePorfTable(final Date bizDate) {
			final String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(bizDate);
			HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				// 清除对应业务日期的报表数据
				JdbcTemplateEx.getInstance().execute("delete from  PHONE_COLL_PERFORMANCE_HIS pcph where pcph.BIZ_DATE=to_date('"
						+ dateStr + "', 'YYYY-MM-DD')");
				// 读取对应业务日期报表数据
				List<PhoneCollPerformanceHis> performanceList = new ArrayList<PhoneCollPerformanceHis>();
				String queryReportSql ="select user_id,sum(queueCount) as queuecount,sum(Overdue_count) as Overdue_count,sum(Overdue_amt) as Overdue_amt," +
						"sum(first_Input_Count) as first_Input_Count,sum(first_Input_amt) as first_Input_amt,sum(Handle_count) as Handle_count," +
						"sum(Handle_amt) as Handle_amt,sum(Early_Count) as early_count,sum(restructure_count) as restructure_count,sum(create_ptp_count_day) as create_ptp_count_day  " +
						"from (SELECT tt.user_id," +
						"(SELECT count(1) FROM TH_TASK_CATEGORY_POSITION WHERE POSITION_ID in (SELECT POSITION_ID FROM SM_USER_POSITION WHERE USER_id=tt.USER_ID)) AS queueCount," +
						"count(cs.case_id) as Overdue_count," +
						"sum(nvl(cs.TOTAL_OD_AMT,0)) as Overdue_amt," +
						"sum(case when CS.CURR_RENTAL_ID=2 then 1 else 0 end) first_Input_Count," +
						"sum(case when CS.CURR_RENTAL_ID=2 then nvl(cs.TOTAL_OD_AMT,0) else 0 end) first_Input_amt," +
						"sum(case when (tt.status='0410' or tt.status='0420')  then 1 else 0 end) Handle_count," +
						"sum(case when (tt.status='0410' or tt.status='0420')  then nvl(cs.TOTAL_OD_AMT,0) else 0 end) Handle_amt," +
						"sum(case when (cs.REQUEST_STATUS_CDE=24 OR CS.REQUEST_STATUS_CDE=25) and to_char(cs.LAST_PAID_DATE,'YYYY-mm-dd') ='"+ dateStr+"' then 1 else 0 end) as Early_Count," +
						"sum(case when CS.RESTRUCTURE_STATUS='T' then 1 else 0 end) as restructure_count," +
						"count(bc.collection_id) create_ptp_count_day "+
						" from TH_RU_TASK tt   LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  " +
						" LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID  " +
						" left join BD_CUST_COLLECTION bc on (bc.task_id=tt.task_id and bc.COLLECTION_CODE_ID = '00000001' and to_char(bc.create_datetime,'YYYY-mm-dd') ='"+ dateStr+"' )" +
						" WHERE (tt.user_id is NOT NULL "+ //and tt.IS_ENTRUSTMENT != 'Y'  " +
						" and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')  GROUP BY tt.user_id " +
						// UCR4 需求：修改电催业绩报表，将代管的业绩计算在原催收人员名下
						/*" UNION all " +
						" SELECT ce.newuser_id as user_id," +
						"(SELECT count(1) FROM TH_TASK_CATEGORY_POSITION WHERE POSITION_ID in (SELECT POSITION_ID FROM SM_USER_POSITION WHERE " +
						"USER_id=ce.newuser_id)) AS queueCount," +
						"count(cs.case_id) as Overdue_count," +
						"sum(nvl(cs.TOTAL_OD_AMT,0)) as Overdue_amt," +
						"sum(case when CS.CURR_RENTAL_ID=2 then 1 else 0 end) first_Input_Count," +
						"sum(case when CS.CURR_RENTAL_ID=2 then nvl(cs.TOTAL_OD_AMT,0) else 0 end) first_Input_amt," +
						"sum(case when (tt.status='0410' or tt.status='0420') then 1 else 0 end) Handle_count," +
						"sum(case when (tt.status='0410' or tt.status='0420') then nvl(cs.TOTAL_OD_AMT,0) else 0 end) Handle_amt," +
						"sum(case when (cs.REQUEST_STATUS_CDE=24 OR CS.REQUEST_STATUS_CDE=25) and to_char(cs.LAST_PAID_DATE,'YYYY-mm-dd') = '"+dateStr+"' then 1 else 0 end) as Early_Count," +
						"sum(case when CS.RESTRUCTURE_STATUS='T' then 1 else 0 end) as restructure_count," +
						"count(bc.collection_id) create_ptp_count_day "+
						"FROM TH_RU_TASK tt " +
						"LEFT JOIN BD_CASE_ENTRUSTMENT ce ON tt.TASK_ID = ce.TASK_ID " +
						"LEFT JOIN CM_CASE_SUM CS ON tt.CASE_ID = cs.CASE_ID  " +
						"LEFT JOIN TH_TASK_CATEGORY tc ON Tt.TASK_CATEGORY_ID = TC.TASK_CATEGORY_ID " +
						" left join BD_CUST_COLLECTION bc on (bc.task_id=tt.task_id and bc.COLLECTION_CODE_ID = '00000001' and to_char(bc.create_datetime,'YYYY-mm-dd') ='"+ dateStr+"' )" +
						"WHERE (tt.user_id is NOT NULL AND tt.IS_ENTRUSTMENT = 'Y' AND CE.ARTCANCEL_DATE IS NULL " +
						"and TT.CLOSED_TIME IS NULL AND TC.CASE_TYPE_ID = 'PHONE_COLL')  " +
						"GROUP BY ce.newuser_id " +*/   
						" ) tmp  " +
						" group by user_id ";
				SQL reportSql = SQL.begin().sql(queryReportSql).end();
				List list = JdbcTemplateEx.getInstance().find(reportSql);
				if (list != null && list.size() > 0) {
					for (int i = 0; i < list.size(); i++) {
							Map caseMap = (Map) list.get(i);
							PhoneCollPerformanceHis phoneCollPerformanceHis = new PhoneCollPerformanceHis();
							phoneCollPerformanceHis.setBizDate(bizDate);
							phoneCollPerformanceHis.setUserId(caseMap.get("USER_ID") == null ? "": caseMap.get("USER_ID") + "");
							phoneCollPerformanceHis.setQueueCount(caseMap.get("queueCount") == null ? "": caseMap.get("queueCount") + "");
							phoneCollPerformanceHis.setOverdueCount(caseMap.get("Overdue_count") == null ? "": caseMap.get("Overdue_count") + "");
							phoneCollPerformanceHis.setOverdueAmt(caseMap.get("Overdue_amt") == null ? 0.0D	: Double.parseDouble(caseMap.get("Overdue_amt") + ""));
							phoneCollPerformanceHis.setFirstInputCount(caseMap.get("first_Input_Count") == null ? "": caseMap.get("first_Input_Count") + "");
							phoneCollPerformanceHis.setFirstInputAmt(caseMap.get("first_Input_amt") == null ? 0.0D : Double.parseDouble(caseMap.get("first_Input_amt") + ""));
							phoneCollPerformanceHis.setHandleAmt(caseMap.get("Handle_amt") == null ? 0.0D : Double.parseDouble(caseMap.get("Handle_amt") + ""));
							phoneCollPerformanceHis.setHandleCount(caseMap.get("Handle_count") == null ? "": caseMap.get("Handle_count") + "");
							phoneCollPerformanceHis.setRestructureCount(caseMap.get("restructure_count") == null ? "": caseMap.get("restructure_count") + "");
							phoneCollPerformanceHis.setEarlyCount(caseMap.get("Early_Count") == null ? "": caseMap.get("Early_Count") + "");
							phoneCollPerformanceHis.setCreatePtpCountDay(caseMap.get("create_ptp_count_day") == null ? "": caseMap.get("create_ptp_count_day") + "");
							performanceList.add(phoneCollPerformanceHis);
					}

				}
				for (int i = 0; i < performanceList.size(); i++) {
						PhoneCollPerformanceHis reportColl = performanceList.get(i);
						// 读取所有的数据从bd_middlelitegation表中
						HibernateTemplateEx.getInstance().save(reportColl);
				}
						return null;
					}
				};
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
