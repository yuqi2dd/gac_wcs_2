package net.atos.wcs.batch.satisfy;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.helper.StageTransferHelper;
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
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 满意案件处理
 *
 */
public class SatisfyCaseJob extends JobTask implements GacBatchConstants {
	static Logger logger = Logger.getLogger(JobTask.class);
	/**
	 * 调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void satisfyCaseJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2088);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_SATISFY_CASE);
		this.setTaskName(GacBatchConstants.JOB_SATISFY_CASE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SATISFY_CASE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_SATISFY_CASE,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		/**
		 * 同时满足一下情况则满意
		 * 1. 逾期款为0（对于核销案件，所有核销金额均还清）
		 * 2. 不在诉讼状态
		 * 3. 不在外包状态
		 */
		
		this.handleSatisfyCase();
		
		this.closeCase();
		this.addMessage("处理完成...");
	}
	
	private void handleSatisfyCase() {
		this.addMessage("开始处理当日出催合同...");
		logger.info("开始处理当日出催合同...");
		final String procName = PROC_HANDLE_SATISFY_CASE;

		CutOver wcsCutover = GacBatchHandler.getWcsCutOver();
		boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun(procName,wcsCutover.getCurrDate());

		if (runFlag) {
			this.addMessage("当日任务已处理,忽略跳过!");
			return;
		}

		HibernateRunnable callback = new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				JdbcTemplateEx.getInstance().callProc(procName, null);
				return null;
			}
		};

		HibernateTemplateEx.getInstance().runInTransaction(callback);

	}
	
	private void closeCase(){
		this.addMessage("开始关闭满意案件...");
		
		SQL sql = SQL.begin().sql("select task from RuTask task,TmpSatisfyCase sc where task.caseId=sc.caseId and task.closedTime is null").end();
		final List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=taskList.iterator();it.hasNext();){
					RuTask task = (RuTask)it.next();
					TaskEngineFactory.closeTask(task, "SYSTEM");
					//对于自然日期还没跨日就开始执行开门批的情况，任务关闭时间取值为“业务日期+当前时间”，这样会影响电话催收明细报表的统计
					//所以针对这种情况做以下处理：日期保留，把时间抹为0
					SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
					if(!fmt.format(new Date()).equals(fmt.format(task.getClosedTime()))){
						try{
							String tempTime = fmt.format(task.getClosedTime());
							task.setClosedTime(new Timestamp(fmt.parse(tempTime).getTime()));
							HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
							templateEx.saveOrUpdate(task);
						}catch (Exception e){
							e.printStackTrace();
						}
					}
					//满意出催后,将转阶段记录置为失效
					StageTransferHelper.getInstance().removeRecords(task.getCaseId());
				}
				return null;
			}
		});
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generate)d method stub
		
	}

}
