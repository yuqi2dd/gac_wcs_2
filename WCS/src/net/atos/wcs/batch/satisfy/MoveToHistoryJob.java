package net.atos.wcs.batch.satisfy;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 转移满意案件(关门批)
 *
 */
public class MoveToHistoryJob extends JobTask implements GacBatchConstants{

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void moveToHistoryJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2020);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_MOVETO_HISTORY);
		this.setTaskName(GacBatchConstants.JOB_MOVETO_HISTORY);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_MOVETO_HISTORY,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_MOVETO_HISTORY,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		
		this.moveToHistory();
		
	}
	private void moveToHistory() {

		this.addMessages("开始转移出催案件任务...");

		final String procName = PROC_MOVE_SATISFY_TASK;

		CutOver wcsCutover = GacBatchHandler.getWcsCutOver();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(procName,wcsCutover.getCurrDate());

		if (runFlag) {
			this.addMessages("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};
		HibernateTemplateEx hibernateEx=	HibernateTemplateEx.getInstance();
		hibernateEx.runInTransaction(callback);
		this.addMessages("转移出催案件任务结束...");

	}
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
