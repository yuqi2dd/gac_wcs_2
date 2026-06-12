package net.atos.wcs.batch.taskquit;

import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.outsorc.helper.OutCaseHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 外包自动退案(关门批)
 *
 */
public class OutTaskQuitJob extends JobTask implements GacBatchConstants{

	
	List<String> taskIds = null;
	List<String> contractNos = null;
	
	String currUserId = null;
	String outPosition = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void outTaskQuitJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2010);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_OUTCASE_QUIT);
		this.setTaskName(GacBatchConstants.JOB_OUTCASE_QUIT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUTCASE_QUIT,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUTCASE_QUIT,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {

		init();
		this.addMessage("开始外包自动退案...");
		this.addMessage("需要处理的案件数量:" + taskIds == null ? "0" : new Integer(taskIds.size()).toString());
		OutCaseHandler.getInstance().batchOutTaskQuit(taskIds,"SYSTEM","SYSTEM",OutCaseHandler.COLLECTION_CODE_QUIT);
		if(taskIds!=null){
			taskIds.clear();
		}
		this.addMessage("需要处理的案件数量:" + contractNos == null ? "0" : new Integer(contractNos.size()).toString());
		OutCaseHandler.getInstance().batchOutTaskQuitSME(contractNos, "SYSTEM","SYSTEM",OutCaseHandler.COLLECTION_CODE_QUIT);
		if(contractNos!=null){
			contractNos.clear();
		}
	}
	
	private void init() {
		String bizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL sqlStr = SQL.begin().sql("SELECT outcase.taskId FROM OutsourceCase outcase,CaseSumNew cn,RuTask rutask WHERE outcase.caseId = cn.caseId and cn.smeFlag ='N' and outcase.taskId = rutask.taskId and rutask.closedTime is null ")
		.sql(" and outcase.status IN ('A')  AND TO_CHAR(outcase.dueDate,'YYYY-MM-DD') =?",bizDate).end();
		taskIds = (List<String>)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
		//System.out.println(taskIds.size());
		SQL sql2Str = SQL.begin().sql("SELECT outcase.contractNo FROM OutsourceCase outcase,CaseSumNew cn,RuTask rutask WHERE outcase.caseId = cn.caseId and cn.smeFlag ='Y' and outcase.taskId = rutask.taskId and rutask.closedTime is null ")
				.sql(" and outcase.status IN ('A')  AND TO_CHAR(outcase.dueDate,'YYYY-MM-DD') =?",bizDate).end();
		contractNos = (List<String>)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
	}

}
