package net.atos.wcs.batch.validate;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.utils.DateUtils;

public class DayOpenPreCheckJob extends JobTask implements GacBatchConstants{

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void preCheckJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2011);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_TASK_PRE_CHECK);
		this.setTaskName(GacBatchConstants.JOB_TASK_PRE_CHECK);
		
		run(null);
		
	}
	@Override
	public void run(JobExecutionContext context) throws Exception {
		//每天开门批次进行规则发布，防止规则更新后不能及时生效
		DroolsHelper.deployAll();
		
		/**
		 * 执行逻辑： 1. WCS每天都跑批； 2. WCS保存两个日期：WCS业务日期与CMS业务日期 3.
		 * 执行批次时，判断这两个日期是否一致，如果一致则同步数据，否则只执行WCS的业务逻辑
		 */
		final HibernateTemplateEx templateEx = HibernateTemplateEx
				.getInstance();
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		JobTaskInfoId id = new JobTaskInfoId(BATCH_DAY_END,
				wcsCutOver.getPreDate(), JOB_TASK_BUSN_DATE_SWITCH);
		JobTaskInfo entity = (JobTaskInfo) templateEx
				.get(JobTaskInfo.class, id);
		if (entity != null && !JOB_STATUS_STOPPED.equals(entity.getStatus())) {
			throw new Exception("日终批次没有完成");
		}
		// 判断此任务状态
		JobTaskInfoId jobTaskInfoId = new JobTaskInfoId(BATCH_DAY_OPEN,
				wcsCutOver.getCurrDate(), JOB_TASK_PRE_CHECK);
		JobTaskInfo jobTaskInfo = (JobTaskInfo) templateEx.get(
				JobTaskInfo.class, jobTaskInfoId);
		// 判断此批次任务是否已经成功执行过，若执行过则不再执行此批次任务
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				JOB_TASK_PRE_CHECK, bizDate);
		if (runFlag) {
			this.addMessage(JOB_TASK_PRE_CHECK + "当日已处理,忽略跳过!");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
		} else {
			// final HibernateTemplateEx templateEx=(HibernateTemplateEx)
			// ctx.getBean("hibernateTemplateEx");
			Calendar calStart = Calendar.getInstance();
			
			if (jobTaskInfo == null) {
				jobTaskInfo = new JobTaskInfo();
			}
			jobTaskInfo.setStartTime(new Date());
			jobTaskInfo.setId(jobTaskInfoId);
			jobTaskInfo.setStatus(JOB_STATUS_RUNNING);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
		Map<?,?> cmsDateMap = GacBatchHandler.queryCmsDateInfoDirectly();
			Date cmsDateNow = (Date) cmsDateMap
					.get(GacBatchHandler.PROCESSING_DTE);
		
		final CutOver cmsCutOver = GacBatchHandler.getCMSCutOverFromWSC();
		cmsCutOver.setCurrDate(cmsDateNow);
			cmsCutOver.setPreDate((Date) cmsDateMap
					.get(GacBatchHandler.PREV_PROCESSING_DTE));
		
			templateEx.runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session)
						throws HibernateException {
					templateEx.saveOrUpdate(cmsCutOver);
				return null;
			}
		});
		
		//如果CMS业务日期早于WCS业务日期，则说明有问题
			if (cmsDateNow.before(wcsCutOver.getCurrDate())) {
			throw new Exception("CMS批次日期不能小于业务日期");
			}
		this.addMessage("开门批次验证通过");
			this.addMessage("WCS业务日期为：["
					+ DateUtils.format(wcsCutOver.getCurrDate(),
							DateUtils.DATE_PATTERN_S)
					+ "] CMS业务日期为["
					+ DateUtils.format(cmsCutOver.getCurrDate(),
							DateUtils.DATE_PATTERN_S) + "]");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
			Calendar calEnd = Calendar.getInstance();

			BatchRunListener.updateGacDataTaskLog(templateEx, JOB_TASK_PRE_CHECK, bizDate, calStart, calEnd, "Day Open Check");
		}
	}

}
