package net.atos.wcs.batch.taskquit;

import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.litiga.helper.LitigaCaseHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 诉讼案件自动退案(关门批)
 *
 */
public class LitigaCaseQuitJob extends JobTask implements GacBatchConstants{

	public static String PRE_OUT_CATEGORY = "PRE_OUTSOC";
	public static String COLLECTION_CODE_QUIT = "OSQT";
	
	List<String> taskIds = null;
	String currUserId = null;
	String outPosition = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void litigaCaseQuitJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2019);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_LITIGA_CASE_QUIT);
		this.setTaskName(GacBatchConstants.JOB_LITIGA_CASE_QUIT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_LITIGA_CASE_QUIT,
				  SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_LITIGA_CASE_QUIT,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		init();
		this.addMessage("开始诉讼自动退案...");
		this.addMessage("需要处理的案件数量:" + taskIds == null ? "0" : new Integer(taskIds.size()).toString());

		LitigaCaseHandler.getInstance().batchLitigaQuit(taskIds,"SYSTEM","SYSTEM");
		this.addMessage("诉讼自动退案结束...");
		
	}
	
	private void init() {
		String bizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL sqlStr = SQL.begin().sql("SELECT litigaCase.taskId FROM LitigaCase litigaCase,RuTask rutask WHERE litigaCase.taskId = rutask.taskId and rutask.closedTime is null")
			.sql(" and litigaCase.status IN ('A') AND TO_CHAR(litigaCase.dueDate,'YYYY-MM-DD') =?",bizDate).end();
		taskIds = (List<String>)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
	}
}
