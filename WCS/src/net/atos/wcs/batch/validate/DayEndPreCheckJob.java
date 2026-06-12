package net.atos.wcs.batch.validate;

import java.util.Date;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 日终批次(关门批次)前置检查任务作业
 *
 */
public class DayEndPreCheckJob extends JobTask implements GacBatchConstants{

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void dayEndPreCheckJob(ApplicationContext ctx) throws Exception{
		this.setSeq(1011);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_DAYEND_PRECHECK);
		this.setTaskName(GacBatchConstants.JOB_DAYEND_PRECHECK);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_DAYEND_PRECHECK,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_DAYEND_PRECHECK,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("关门批次验证开始执行");
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		
		SQL sql = SQL.begin().sql("SELECT COUNT(1) FROM BM_JOB_TASK_INFO WHERE JOB_FULL_NAME =?", BATCH_DAY_OPEN )
			.sql(" and BIZ_DATE=?",wcsCutOver.getCurrDate()).end();
		Integer cou = JdbcTemplateEx.getInstance().findInt(sql);
		if(cou != 0){
			JobTaskInfoId id = new JobTaskInfoId(BATCH_DAY_OPEN, wcsCutOver.getCurrDate(), JOB_TASK_BATCH_DATE_SWITCH);
			JobTaskInfo entity = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, id);
			if(entity == null || !entity.getStatus().equals(JOB_STATUS_STOPPED))
				throw new Exception("开门批次未完成");
		}else{
			throw new Exception("开门批次未执行，请检查先执行当日开门批次!");
		}
		
		Date cmsDateNow = GacBatchHandler.queryCmsDateDirectly();
		
		if (cmsDateNow.before(wcsCutOver.getCurrDate()))
			throw new Exception("CMS批次日期不能小于业务日期");
		
		this.addMessage("关门批次验证通过");
		
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
