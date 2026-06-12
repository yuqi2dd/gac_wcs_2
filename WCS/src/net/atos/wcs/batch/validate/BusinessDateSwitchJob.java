package net.atos.wcs.batch.validate;

import java.util.Calendar;
import java.util.Date;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 业务日期切换任务作业(关门批)
 *
 */
public class BusinessDateSwitchJob extends JobTask  implements GacBatchConstants{

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void businessDateSwitchJob(ApplicationContext ctx) throws Exception{		
		this.setSeq(1101);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_BUSINESS_DATE_SWITCH);
		this.setTaskName(GacBatchConstants.JOB_BUSINESS_DATE_SWITCH);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_BUSINESS_DATE_SWITCH,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		JobTaskInfoId businessDateSwitchJobId = new JobTaskInfoId(
				BATCH_DAY_END, GacBatchHandler.getWcsCutOver().getPreDate(),
				JOB_BUSINESS_DATE_SWITCH);
		JobTaskInfo businessDateSwitchJobInfo = (JobTaskInfo) HibernateTemplateEx.getInstance()
				.get(JobTaskInfo.class,
						businessDateSwitchJobId);
		if (businessDateSwitchJobInfo == null) {
			businessDateSwitchJobInfo = new JobTaskInfo();
		}
			businessDateSwitchJobInfo.setStopTime(new Date());
			businessDateSwitchJobInfo.setId(businessDateSwitchJobId);
			businessDateSwitchJobInfo.setStatus(SchedulerConstant.JOB_STATUS_STOPPED);
		    HibernateTemplateEx.getInstance().saveOrUpdate(businessDateSwitchJobInfo);
	
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始关门批次业务日期切换.....");
		final CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		wcsCutOver.setPreDate(wcsCutOver.getCurrDate());
		Calendar cal = Calendar.getInstance();
		if(wcsCutOver.getNextDate()==null){
			cal.setTime(wcsCutOver.getCurrDate());
			cal.add(Calendar.DAY_OF_MONTH, 1);
			wcsCutOver.setCurrDate(cal.getTime());
		}else{
			cal.setTime(wcsCutOver.getNextDate());
			wcsCutOver.setCurrDate(wcsCutOver.getNextDate());
		}
		cal.add(Calendar.DAY_OF_MONTH, 1);
		wcsCutOver.setNextDate(cal.getTime());
		HibernateTemplateEx hibernateEx=	HibernateTemplateEx.getInstance();
		hibernateEx.runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().saveOrUpdate(wcsCutOver);
				return null;
			}
		});
		this.addMessagePreDate("关门批次业务日期切换结束.....");
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
