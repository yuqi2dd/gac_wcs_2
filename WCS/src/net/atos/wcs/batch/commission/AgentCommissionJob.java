package net.atos.wcs.batch.commission;

import net.atos.wcs.batch.GacBatchConstants;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 佣金结算任务(开门批)
 * 
 */
public class AgentCommissionJob extends JobTask implements GacBatchConstants{

	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void agentCommissionStatJob(ApplicationContext ctx) throws Exception{
		this.setSeq(3011);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_COMMISSION);
		this.setTaskName(GacBatchConstants.JOB_COMMISSION);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_COMMISSION,
				  SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_COMMISSION,
				  SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		addMessages("开始佣金结算...");
		final String procName = PROC_HANDLE_AGENT_COMMISSION;

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

		addMessages("佣金结算完毕...");
	}

}
