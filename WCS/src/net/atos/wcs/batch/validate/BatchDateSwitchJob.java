package net.atos.wcs.batch.validate;

import net.atos.wcs.batch.GacBatchConstants;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

public class BatchDateSwitchJob extends JobTask {

	public void batchSwitchJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2499);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_BATCH_SWITCH_RULE);
		this.setTaskName(GacBatchConstants.JOB_BATCH_SWITCH_RULE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_BATCH_SWITCH_RULE,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		addMessages("开门批次执行完成");
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_BATCH_SWITCH_RULE,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	@Override
	public void run(JobExecutionContext context) throws Exception {
		//DO NOTHING
		this.addMessage("开门批次执行完成");
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
