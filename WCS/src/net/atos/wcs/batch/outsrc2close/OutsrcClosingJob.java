package net.atos.wcs.batch.outsrc2close;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.helper.OutCaseHandler;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 外包阶段的案件，在客户还清后, 案件进入外包关闭队列
 *
 */
public class OutsrcClosingJob extends JobTask implements GacBatchConstants{
	
	public void outsrcClosingJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2059);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_OUTCASE_CLOSING);
		this.setTaskName(GacBatchConstants.JOB_OUTCASE_CLOSING);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUTCASE_CLOSING,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_OUTCASE_CLOSING,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始外包案件转关闭队列处理...");
		
		int earlyPaidOut = 24;
		int paidOut = 25;
		// 已还清，未核销的外包案件任务
		SQL sqlStr = SQL.begin().sql("SELECT outcase.id FROM OutsourceCase outcase, ContractSum cs ")
				.sql(" WHERE outcase.contractNo = cs.contractNo ")
				.sql(" and outcase.status IN ('A')  AND (cs.requestStatusCde =? or cs.requestStatusCde =?) and (cs.writeOffFlag='N' and cs.writeOffFlag is null)",earlyPaidOut, paidOut).end();
		List taskIds = (List)HibernateTemplateEx.getInstance().findByHQL(sqlStr);
		
		List caseList = new ArrayList();
		for (Iterator iterator = taskIds.iterator(); iterator.hasNext();) {
			String id = (String) iterator.next();
			//RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
			OutsourceCase outCase = (OutsourceCase) HibernateTemplateEx.getInstance().get(OutsourceCase.class, id);
			if (outCase == null)
				continue;
			caseList.add(outCase);
			if (caseList.size() > 1000) {
				toClosingQueue(caseList,"SYSTEM","SYSTEM",OutCaseHandler.COLLECTION_CODE_QUIT);
				caseList.clear();
			}
		}
		
		toClosingQueue(caseList,"SYSTEM","SYSTEM",OutCaseHandler.COLLECTION_CODE_QUIT);
		caseList.clear();
	}
	
	/**
	 * 
	 * @param tasks  要转到外包关闭队列的任务
	 * @param currUserId  固定为 SYSTEM
	 * @param outPositonId 固定为 SYSTEM
	 * @param cCode 固定为 OutTaskQuitJob.COLLECTION_CODE_QUIT
	 * @throws Exception
	 */
	public void toClosingQueue(List<OutsourceCase> outCaseList,final String currUserId, final String outPositonId,String cCode) throws Exception {
		final Date dueTime = null;
		final HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
		
		final OutCaseHandler outCaseHandler = OutCaseHandler.getInstance();
		
		final CollectionCode collectionCode = outCaseHandler.getCollection(cCode);
		
		final TaskCategory newTaskCat = (TaskCategory) hibernateTemplateEx.get(
				TaskCategory.class, TaskConstant.OUTSRC_CLS_CATEGORY);
		final TaskCategory newSmeTaskCat = (TaskCategory) hibernateTemplateEx.get(
				TaskCategory.class, TaskConstant.OUTSME_CLS_CATEGORY);
		final Date currDt = DateUtils.getBusinessDate("0001");
		for (Iterator<OutsourceCase> iter = outCaseList.iterator(); iter.hasNext();) {
			final OutsourceCase outCase = (OutsourceCase) iter.next();
			HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
			try{
				hibernateEx.runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException {
						RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, outCase.getTaskId());
						if(task!=null&&task.getClosedTime()==null){
							TaskCategory fromTaskCategory = (TaskCategory) hibernateTemplateEx.get(TaskCategory.class, task.getTaskCategoryId());
							CaseSumNew casesum =  (CaseSumNew) hibernateTemplateEx.get(CaseSumNew.class, task.getCaseId());
							AssignResult assignee = null;
							if("Y".equals(casesum.getSmeFlag())){
								assignee = TaskAssignDepressedMananger.assign(casesum, newSmeTaskCat, false);
							}else{
								assignee = TaskAssignDepressedMananger.assign(casesum, newTaskCat, false);
							}
							if(assignee.getPositionId() == null){
								throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(newTaskCat.getTaskCategoryId());
							}
							String method = newTaskCat.getAssignMethod();
							if(method.equals("USER")){
								if(assignee.getUserId() == null)
									throw Exceptions.code("ASSIGNED_USER_EMPTY").param(newTaskCat.getTaskCategoryId()).param(assignee.getPositionId());
								
							}
							// 根据用户需求，任务转到外包关闭队列
							RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
									fromTaskCategory, "SYSTEM", assignee.getPositionId(), null, task
											.getLastUpdateTime(),dueTime);
						}
						// 外包案件退案, 参考OutCaseHandler.doBatchQuit()
						outCaseHandler.outCaseQuit(outCase,currDt);
						outCaseHandler.doSysCollection(collectionCode,currUserId,outPositonId,outCase.getCaseId(),outCase.getTaskId(),"");
						return null;
					}
	
				});
			}catch (Exception e) {
				throw new Exception(e.toString());
			}
		}
		
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}
}
