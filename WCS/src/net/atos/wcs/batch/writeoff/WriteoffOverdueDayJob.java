package net.atos.wcs.batch.writeoff;

import java.util.Calendar;
import java.util.Date;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class WriteoffOverdueDayJob extends JobTask  implements GacBatchConstants{

	public void  writeoffOverdueDay(ApplicationContext ctx) throws Exception {
		this.setSeq(2021);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_TASK_WRITE_OFF_OD);
		this.setTaskName(GacBatchConstants.JOB_TASK_WRITE_OFF_OD);
		
		run(null);
	}


	@Override
	public void run(JobExecutionContext context) throws Exception {
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		JobTaskInfoId jobTaskInfoId = new JobTaskInfoId(BATCH_DAY_OPEN,
				wcsCutOver.getCurrDate(), JOB_TASK_WRITE_OFF_OD);
		JobTaskInfo jobTaskInfo = (JobTaskInfo) HibernateTemplateEx
				.getInstance().get(JobTaskInfo.class, jobTaskInfoId);
		// 若此任务未任务或者状态不为stopped则表示可重新执行此批次任务
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				JOB_TASK_WRITE_OFF_OD, bizDate);
		if (runFlag) {
			this.addMessage(JOB_TASK_WRITE_OFF_OD + "当日已处理,忽略跳过!");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			HibernateTemplateEx.getInstance().saveOrUpdate(jobTaskInfo);
			HibernateTemplateEx.getInstance().flush();
		} else {
			final HibernateTemplateEx templateEx = HibernateTemplateEx
					.getInstance();
			Calendar calStart = Calendar.getInstance();
			
			if (jobTaskInfo == null) {
				jobTaskInfo = new JobTaskInfo();
			}
			jobTaskInfo.setStartTime(new Date());
			jobTaskInfo.setId(jobTaskInfoId);
			jobTaskInfo.setStatus(JOB_STATUS_RUNNING);
			templateEx.saveOrUpdate(jobTaskInfo);
			
			this.addMessage("开始处理核销后逾期天数清零");
			//查找核销案件，将逾期天数清零
			String sql1 = "update cm_contract_sum set overdue_DD=0 where write_Off_Flag='Y' and overdue_DD>0 and case_id  in (select case_id from bd_writeoffs where write_off_flag = 'Y' and (package_charge + package_interest + package_principal+ wcs_interest+ wcs_charge) = 0) ";
			JdbcTemplateEx jdbcTemplate = JdbcTemplateEx.getInstance();
			jdbcTemplate.execute(sql1);
			this.addMessage("核销后逾期天数清零完毕");
			this.addMessage("开始处理核销案件逾期天数");
			//查找核销案件，将逾期天数加一
			String sql = "update cm_contract_sum set overdue_DD=overdue_DD +1 where write_Off_Flag='Y' and display_Flag='Y' and case_id not in (select case_id from bd_writeoffs where write_off_flag = 'Y' and (package_charge + package_interest + package_principal+ wcs_interest+ wcs_charge) = 0) ";
			jdbcTemplate.execute(sql);
			this.addMessage("核销案件逾期天数处理完毕");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
			Calendar calEnd = Calendar.getInstance();
		
			
			BatchRunListener.updateGacDataTaskLog(templateEx, JOB_TASK_WRITE_OFF_OD, bizDate, calStart, calEnd, "Write off OD Cases Job");
		}
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
