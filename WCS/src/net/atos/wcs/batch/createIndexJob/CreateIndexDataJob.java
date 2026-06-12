package net.atos.wcs.batch.createIndexJob;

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
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class CreateIndexDataJob  extends JobTask implements AgentConstants, GacBatchConstants {  


 	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}
 	

 	@Override
 	public void run(JobExecutionContext context) throws Exception {
 		this.errorList.clear();
		this.getWorkThread("createIndex").start();
 		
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
 				System.out.println("-------开始执行创建索引---");
 				CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 				Date bizDate = wcsCutOver.getCurrDate();
 				SQL sql = new SqlBuilder()
 				.sql("select 1 from gac_data_task_log where task_name = ? ", this.tableName)
 				.end();
 			List<?> list = JdbcTemplateEx.getInstance().find(sql);
 			if (list != null && list.size() > 0) {
 					this.addMessage("createIndex数据库索引已创建,忽略跳过!");
 					this.workStatus = SUCCESS;
 			}else{
 				Calendar calStart = Calendar.getInstance();
 				String startDate = DateUtils.format(calStart.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				this.handleTable(tableName);
 				this.addMessage(tableName+ "成功处理!");
 				
 				//写入执行成功日志
 				Calendar calEnd = Calendar.getInstance();
 				String endDate = DateUtils.format(calEnd.getTime(), DateUtils.DEFAULT_PATTERN_S);
 				
 				String sqlSuccess = "INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) "+
 					"VALUES('"+this.tableName+"', to_date('" +DateUtils.format(bizDate, DateUtils.DATE_PATTERN_S)+ "','yyyy-MM-dd'), to_date('"+startDate+"','yyyy-MM-dd hh24:mi:ss'), to_date('"+endDate+"','yyyy-MM-dd hh24:mi:ss'), 'Create Index')";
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
 					
 					String sql1="analyze table RENTAL_AMORTIZATION_SCHEDULE  compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql1);
 					String sql2="analyze table CONTRACT compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql2);
 					String sql3="analyze table FINANCIAL_AGREEMENT compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql3);
 					String sql4="analyze table REQUEST_STATUS_CODE compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql4);
 					String sql5="analyze table contract_receivable_paid  compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql5);
 					String sql6="analyze table Receivable_Paid  compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql6);
 					String sql7="analyze table repayment_plan  compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql7);
 					String sql8="analyze table CM_CASE_SUM  compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql8);
 					String sql9="analyze table CTR_CHARGE_RECEIVABLE compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql9);
 					String sql10="analyze table bp_main compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql10);
 					String sql11="analyze table bp_role compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql11);
 					String sql12="analyze table bp_role_code compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql12);
 					String sql13="analyze table bp_phone compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql13);
 					String sql14="analyze table phone_type_code compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql14);
 					String sql15="analyze table contract_bp compute statistics for table for all indexes for all columns";
 					JdbcTemplateEx.getInstance().execute(sql15);
 					return null;
 				}};
 			HibernateTemplateEx.getInstance().runInTransaction(callback);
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
