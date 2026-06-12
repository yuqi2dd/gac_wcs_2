package net.atos.wcs.batch.taskstatus;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.task.TaskConstant;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 任务状态更新
 *
 */
public class UpdateTaskStatusJob extends JobTask implements GacBatchConstants{
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void updateTaskStatusJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2030);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_UPDATE_TASK_STATUS);
		this.setTaskName(GacBatchConstants.JOB_UPDATE_TASK_STATUS);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_TASK_STATUS,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_TASK_STATUS,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始更新任务的状态");
		
		String sql = "UPDATE th_ru_task trt set trt.status='0420' WHERE trt.status='0410' ";
		JdbcTemplateEx.getInstance().execute(sql);
		this.addMessage("任务状态更新完毕");
       
		this.addMessage("开始处理SME核销数据");
        sql = "insert into bd_writeoffs(writeoff_id,case_id,contractno,contract_id,customername,Write_Off_Flag,apply_date) select sys_guid(), s.case_id,s.contract_no,s.contract_id,s.business_partner_nme,'W',c.curr_date from cm_contract_sum s inner join sm_cutover c on 1=1 where c.case_type_id ='0001' and s.sme_flag ='Y' and exists (select 1 from th_ru_task t where t.case_id = s.case_id and t.closed_time is null and t.task_category_id ='"+TaskConstant.PRE_SME_WRTOFF_CATEGORY+"') and not exists (select 1 from bd_writeoffs w where s.contract_id = w.contract_id)";
		JdbcTemplateEx.getInstance().execute(sql);
		this.addMessage("处理SME核销数据完毕");
		
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
}
