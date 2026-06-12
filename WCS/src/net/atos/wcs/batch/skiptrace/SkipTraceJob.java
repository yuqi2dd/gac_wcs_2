package net.atos.wcs.batch.skiptrace;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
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
import workbench.exceptions.global.exceptions.CommonException;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 信息修复处理
 *
 */
public class SkipTraceJob extends JobTask implements GacBatchConstants{
	Logger logger = Logger.getLogger(SkipTraceJob.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void skipTraceJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2085);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_SKIPTRACE);
		this.setTaskName(GacBatchConstants.JOB_SKIPTRACE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SKIPTRACE,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SKIPTRACE,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始信息修复处理作业...");
		String skipTraceCategoryId = TaskConstant.SKIP_TRACE_CATEGORY;
		
		String skipTraceDaysStr;
		String dateStr;
		if(CommonUtils.isWebApp()){
		  skipTraceDaysStr = SysParamHandler.getInstance().getParamValue("SKIP_TRACE_DAYS");
		  dateStr = DateUtils.format(this.getBizDate(), DateUtils.DATE_PATTERN_S);
		}
		else{
		  skipTraceDaysStr = GacBatchConstants.SKIP_TRACE_DAYS;
		  dateStr = DateUtils.format(this.getBizDate("0001"), DateUtils.DATE_PATTERN_S);
		}
		Integer skipDays = 7;
				
		try{
			skipDays = Integer.parseInt(skipTraceDaysStr);
		}catch(Exception e){
			this.addMessage("信息修复天数参数配置错误[SKIP_TRACE_DAYS]，使用默认值(7)");
		}
		//如果实地已经有任务，则忽略, 直接将信息修复任务关闭
		
		String sqlStr = "select cs,task from CaseSumNew cs,RuTask task where cs.caseId=task.caseId and task.taskCategoryId=? and task.closedTime is null";
		SQL sql = SQL.begin().sql(sqlStr, skipTraceCategoryId)
			.sql(" and to_date(to_char(task.createTime,'yyyy-MM-dd'), 'yyyy-MM-dd')+?<=to_date(?,'yyyy-MM-dd')",skipDays,dateStr).end();

		List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		SQL sql2 = SQL.begin().sql("select o from TaskCategory o").end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql2);
		Map<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		list.clear();
		
		for(Iterator<?> it=taskList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			
			final CaseSumNew caseSum = (CaseSumNew)o[0];
			final RuTask task = (RuTask)o[1];
			
			String targetCategoryId = TaskConstant.CFV_FIELD_CATEGORY;
			if(caseSum.getLastHand() !=null && !caseSum.getLastHand().equals("")){	//转待外包
				targetCategoryId = TaskConstant.PRE_OUTSOURCE_CATEGORY;
			}
			final TaskCategory fromCategory = taskCategoryMap.get(task.getTaskCategoryId());
			final TaskCategory targetCategory = taskCategoryMap.get(targetCategoryId);
			try{
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException{
						
						transfer(caseSum, task, fromCategory, targetCategory);
						return null;
					}
				});
			}catch(Exception ex){
				logger.error("案件[" + caseSum.getCaseId()+"]转信息修复失败");
				//ex.printStackTrace(System.out);
			}
		}
		this.addMessage("信息修复处理作业结束...");
	}
	
	public void transfer(CaseSumNew caseSum, RuTask task, TaskCategory fromCategory, TaskCategory targetCategory){
//		AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, targetCategory, false);
//		String method = targetCategory.getAssignMethod();
//		final Date dueTime = null;
//		if(method.equals("USER")){
//			if(assignee.getUserId() == null){
//				// 不跑出异常，直接跳过该案件，否则会断批
//				//throw Exceptions.code("ASSIGNED_USER_EMPTY").param(targetCategory.getTaskCategoryId()).param(assignee.getPositionId());
//				return;
//			}
//		}
		try{
//			TaskEngineFactory.transferCase(task, targetCategory, fromCategory, "SYSTEM", assignee.getPositionId(), assignee.getUserId(), task.getLastUpdateTime(),dueTime);
			TaskEngineFactory.closeTask(task,"SYSTEM");
		}catch(Exception e){
			if(e instanceof CommonException){
				CommonException ce = (CommonException)e;
				if(ce.getErrorCode().equals("UNIQUE_TASK_CHECK_FAILED")){
					TaskEngineFactory.closeTask(task, "SYSTEM");
				}
				else
					throw new RuntimeException(e);
			}
			else
				throw new RuntimeException(e);
		}
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
