package net.atos.wcs.batch.taskquit;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.infoRepair.service.OutInfRepairHandler;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 外包自动退案(关门批)
 *
 */
public class OutInfoRepairQuitJob extends JobTask implements GacBatchConstants{

	public static String COLLECTION_CODE_QUIT = "OSQT";
	public static String INFO_STOCK_MAXDAYS = "INFO_STOCK_MAXDAYS";
	public static String INFO_STOCK_BACKDAYS = "INFO_STOCK_BACKDAYS";
	static Logger logger = Logger.getLogger(OutInfoRepairQuitJob.class);
	
	List<RuTask> tasks = null;
	String currUserId = null;
	String outPosition = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void outTaskQuitJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2010);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_OUT_INFO_QUIT);
		this.setTaskName(GacBatchConstants.JOB_OUT_INFO_QUIT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUT_INFO_QUIT,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUT_INFO_QUIT,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始外包信息修复自动退案...");
		init();
		this.addMessage("需要处理的案件数量:" + (tasks == null ? "0" : new Integer(tasks.size()).toString()));
		if(tasks!=null){
			doBatchQuit(tasks, "SYSTEM", "SYSTEM", COLLECTION_CODE_QUIT);
			tasks.clear();
		}
	//【信息修复暂挂】队列后30天自动跳出并关闭案件
		this.addMessage("开始信息修复存量退案...");
		initPending();//PENDING
		this.addMessage("需要处理的案件数量:" + (tasks == null ? "0" : new Integer(tasks.size()).toString()));
		if(tasks!=null){
			doBatchPendingQuit(tasks);
			tasks.clear();
		}
		
	}
	
	private void doBatchPendingQuit(List<RuTask> tasks2) throws Exception {
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
			try{
				hibernateEx.runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						TaskEngineFactory.closeTask(task, "admin");
						return null;
					}
				});
			}catch (Exception e) {
				logger.error("出现异常：", e);
				throw new Exception(e.toString());
			}
		}
	}

	private void initPending() {
		int maxOverduedays = 120;
		int backDays = 30;
		try{
			SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,INFO_STOCK_MAXDAYS).end();
			
			Map m = JdbcTemplateEx.getInstance().findFirst(sql);
			
			String v = m==null?"120":(m.get("value")==null?"120":(String)m.get("value"));
			maxOverduedays = Integer.parseInt(v);
		}catch(Exception e){
			logger.error("获取配置存量队列最大逾期天数失败，使用默认值120.",e);
			maxOverduedays = 120;
		}
		try{
			SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,INFO_STOCK_BACKDAYS).end();
			
			Map m = JdbcTemplateEx.getInstance().findFirst(sql);
			
			String v = m==null?"30":(m.get("value")==null?"30":(String)m.get("value"));
			backDays = Integer.parseInt(v);
		}catch(Exception e){
			logger.error("获取配置存量队列退案天数失败，使用默认值30.",e);
			backDays = 30;
		}
		Calendar c =DateUtils.getBusinessCalendar("0001");
		c.add(Calendar.DATE, -backDays);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		SQL sqlStr = SQL.begin().sql("SELECT rutask FROM RuTask rutask WHERE   TO_CHAR(rutask.createTime,'YYYY-MM-DD') <=?",sdf.format(c.getTime()))
//				.sql(" AND rutask.closedTime is null ")
//				.sql(" AND rutask.taskCategoryId = ?",TaskConstant.INFO_STOCK_CATEGORY).end();
				
		SQL sqlStr = SQL.begin().sql("SELECT rutask FROM RuTask rutask,CaseSumNew csn WHERE  csn.caseId= rutask.caseId ")
		.sql(" AND rutask.closedTime is null ")
		.sql(" AND (csn.overdueDD > ? or TO_CHAR(rutask.createTime,'YYYY-MM-DD') <=? )",maxOverduedays,sdf.format(c.getTime()))
		.sql(" AND rutask.taskCategoryId = ?",TaskConstant.INFO_STOCK_CATEGORY).end();

		tasks = (List<RuTask>)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
	}

	private void init() {
		String bizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL sqlStr = SQL.begin().sql("SELECT rutask FROM RuTask rutask WHERE  rutask.closedTime is null ")
		.sql("   AND TO_CHAR(rutask.dueTime,'YYYY-MM-DD') =?",bizDate).end();
		tasks = (List<RuTask>)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
	}
	
	private void doBatchQuit(List<RuTask> tasks,final String currUserId, final String outPositonId,String cCode) throws Exception {
		final CollectionCode collectionCode = 	OutInfRepairHandler.getInstance().getCollection(cCode);
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
			try{
				hibernateEx.runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException {
							TaskHelper.outSourceCaseReasign(task.getTaskId());
							OutInfRepairHandler.getInstance().doSysCollection(collectionCode,currUserId,outPositonId,task.getCaseId(),task.getTaskId(),"");
							return null;
					}
				});
			}catch (Exception e) {
				logger.error("出现异常：", e);
				throw new Exception(e.toString());
			}
		}
		
	}

}
