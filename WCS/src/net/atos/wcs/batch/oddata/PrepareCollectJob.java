package net.atos.wcs.batch.oddata;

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
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

public class PrepareCollectJob extends JobTask implements GacBatchConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
	}

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void prepareCollect(ApplicationContext ctx) {
		this.setSeq(2041);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_PREPARE_COLL);
		this.setTaskName(GacBatchConstants.JOB_PREPARE_COLL);
		
		Calendar calStart = Calendar.getInstance();
		
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();
		
		HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
		
		JobTaskInfo jobTaskInfo = BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_PREPARE_COLL,
						 SchedulerConstant.JOB_STATUS_RUNNING,"1");
				
		if (GacBatchHandler.isHoliday()) {
			this.addMessage("今日为节假日，不执行该任务！");
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);
			templateEx.flush();
		} else {
			
			//执行存储过程
			this.handleOverdueContract();
			this.handleCollectContract();
			// 写入执行成功日志
			jobTaskInfo.setStopTime(new Date());
			jobTaskInfo.setStatus(JOB_STATUS_STOPPED);
			templateEx.saveOrUpdate(jobTaskInfo);

			Calendar calEnd = Calendar.getInstance();

			BatchRunListener.updateGacDataTaskLog(templateEx, JOB_PREPARE_COLL, bizDate, calStart, calEnd, JOB_PREPARE_COLL);
		}
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		if(GacBatchHandler.isHoliday()){
 			this.addMessage("今日为节假日，不执行该任务！");
		}
		else{
			this.handleOverdueContract();
			this.handleCollectContract();
		}
	}

	private void handleOverdueContract() {

		this.addMessage("开始处理当日的逾期合同列表...");

		final String procName = PROC_HANDLE_OVERDUE_CONTRACT;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName, processingDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

		int size = GacBatchHandler.getInstance().countTable(
				"GAC_OVERDUE_CONTRACT");

		this.addMessage("处理当日的逾期合同列表结束! " + size);

	}

	private void handleCollectContract() {

		this.addMessage("开始处理当日的入催合同列表...");

		final String procName = PROC_HANDLE_COLLECT_CONTRACT;

		Date processingDate = GacBatchHandler.queryCmsDate();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(
				procName, processingDate);

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

		int size = GacBatchHandler.getInstance().countTable(
				"GAC_COLLECT_CONTRACT");

		this.addMessage("处理当日的入催合同列表结束! " + size);

	}

	protected void addMessage(String message){
		super.addMessage(message);
	}

}
