package net.atos.wcs.batch.taskassign;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.stageapply.StageApplicationRecord;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.rule.help.RuleExecuteHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.data.FatalException;
import workbench.apps.cc.functions.data.ReassignCaseStat;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.constants.WfConstants;
import workbench.entities.generated.MyCase;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;


public class TaskAssignWorkerThread extends Thread implements CCaseConstants, WfConstants {

	static Logger logger = Logger.getLogger(TaskAssignWorkerThread.class);

	private ReassignCaseStat stat;
	private AssignmentCaseQueue queue = null;
	private SQL caseSql = null;
	private SQL taskSql = null;

	private TaskAssignErrorCounter errorCounter;
	private TaskAssignmentJob taskAssignJob;

	private volatile Throwable ex = null;
	private volatile boolean terminateFlag = false;
	private Map errorMap = new HashMap();

	public TaskAssignWorkerThread(String name, AssignmentCaseQueue queue,
			Date bizDate) {
		super(name);
		this.queue = queue;
		//String paramId = CCParamConstants.SYS_PARAM_REASSIGN_TASK_TYPE;//重组队列列表
		//String param = SysParamHandler.getInstance().getParamValue(paramId);
		//Assert.notNull(param);
		//this.taskTypeList = Arrays.asList(param.split(","));
		this.stat = new ReassignCaseStat();
		}//ACTIVE_TASK_STATUS_GEN = 0400,0300,0410

	public void run() {

		try {
			HibernateTemplateEx.getInstance().executeWithSession(
					new HibernateCallback() {
						public Object doInHibernate(Session session) throws HibernateException, SQLException {
							List idList;
							while (true) {
								if (terminateFlag) {
									logger.info(getName() + " is terminated!");
									break;
								}
								try {
									idList = (List) queue.getIdList();
								} catch (NoSuchElementException e) {
									// the queue is empty, break current thread
									break;
								}
								assignTask(idList);
								idList.clear();
							}
							return null;
						}
					});
		} catch (Throwable e) {
			e.printStackTrace();
			ex = e;
			logger.fatal("reassign faild!", e);
		}
	}

	public ReassignCaseStat getStat() {
		return stat;
	}

	public void assignTask(List idList){
		LinkedList<TaskAssignSaveBean> caseList = new LinkedList<TaskAssignSaveBean>();
		HashMap<String,List<RuTask>> taskMap = new HashMap<String,List<RuTask>>();
		HashMap<String,String> ptpCaseMap = new HashMap<String, String>();
		
		prepareCaseInfo(caseList, taskMap, idList,ptpCaseMap);

		try {
			batchAssign(caseList, taskMap,ptpCaseMap);
		} catch (FatalException e) {
			throw e;
		} catch (Exception e) {
			logger.error(e);
			singleAssign(caseList, taskMap,ptpCaseMap);
		} finally {
			caseList.clear();
			taskMap.clear();
			ptpCaseMap.clear();
			HibernateTemplateEx.getInstance().clear();
		}
	}
	
	private void prepareCaseInfo(LinkedList<TaskAssignSaveBean> caseList,HashMap<String,List<RuTask>> taskMap,
			List caseIdList, HashMap<String,String> ptpCaseMap){
		caseSql = SQL.begin()
			//.sql("select cs,mc from CaseSum cs inner join fetch cs.myCase left join fetch cs.bpMain where cs.caseId ")
			.sql("select cs, mc from CaseSumNew cs inner join cs.myCase mc where cs.caseId ").in(caseIdList)
			.sql("  order by (case cs.balloonRestructureStatus when 'T' then 0 else 1 end) asc ,cs.totalOdAmt desc ").end();
		
		taskSql = SQL.begin().sql("from RuTask task where task.caseId ")
			.in(caseIdList).sql(" and task.closedTime is null").end();
		
		List queryList = HibernateTemplateEx.getInstance().findByHQL(this.caseSql);
		
		CaseSumNew caseSum = null;
		MyCase myCase = null;
		for (Iterator iterator = queryList.iterator(); iterator.hasNext();) {
			Object[] o = (Object[]) iterator.next();
			caseSum = (CaseSumNew) o[0];
			myCase = (MyCase) o[1];
			caseList.addLast(new TaskAssignSaveBean(caseSum,myCase));
		}
		queryList.clear();
		queryList = HibernateTemplateEx.getInstance().findByHQL(this.taskSql);
		RuTask tmpTask = null;
		for (Iterator iterator = queryList.iterator(); iterator.hasNext();) {
			tmpTask = (RuTask) iterator.next();
			List<RuTask> taskList = taskMap.get(tmpTask.getCaseId());
			if(taskList == null){
				taskList = new LinkedList<RuTask>();
				taskMap.put(tmpTask.getCaseId(), taskList);
			}
			taskList.add(tmpTask);
		}
		queryList.clear();
		
		SQL sqlPtp = SQL.begin().sql("select cc from CustCollection cc,PtpCollection pc, CaseSumNew cs")
			.sql(" where cc.caseId=cs.caseId and cc.collectionId=pc.collectionId and cs.ptpStatus=?", "Y")
			.sql(" and cc.ptpFlag=? and cs.caseId ","Y")
			.in(caseIdList).end();
		queryList = HibernateTemplateEx.getInstance().findByHQL(sqlPtp);
		for (Iterator<?> iterator = queryList.iterator(); iterator.hasNext();) {
			CustCollection cust = (CustCollection) iterator.next();
			ptpCaseMap.put(cust.getCaseId(), cust.getTaskId());
		}
		queryList.clear();
	}
	
	/**
	 * 
	 * @param caseList
	 * @param taskMap
	 */
	private void batchAssign(final LinkedList<TaskAssignSaveBean> caseList, final HashMap<String,List<RuTask>> taskMap
			,final HashMap<String,String> ptpCaseMap) {

		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				TaskAssignSaveBean assignSaveBean = null;
				for (Iterator<TaskAssignSaveBean> it = caseList.iterator(); it
						.hasNext();) {
					assignSaveBean = it.next();

					List<RuTask> taskList = taskMap.get(assignSaveBean.getMyCase().getCaseId());
					assign(assignSaveBean.getMyCase(), assignSaveBean.getCaseSum(), taskList,ptpCaseMap);
				}
				return null;
			}
		});
	}
	private void singleAssign(final LinkedList<TaskAssignSaveBean> caseList, final HashMap<String,List<RuTask>> taskMap
			,final HashMap<String,String> ptpCaseMap) {

		for (Iterator<TaskAssignSaveBean> it = caseList.iterator(); it.hasNext();) {
			final TaskAssignSaveBean reassignSaveBean = (TaskAssignSaveBean) it.next();
			try {
				HibernateTemplateEx.getInstance().runInTransaction(
						new HibernateRunnable() {
							public Object doInHibernate(Session session)
									throws HibernateException {
								List<RuTask> taskList = taskMap.get(reassignSaveBean.getMyCase().getCaseId());
								HibernateTemplateEx.getInstance().refresh(
										reassignSaveBean.getMyCase());
								HibernateTemplateEx.getInstance().refresh(
										reassignSaveBean.getCaseSum());
//								if (satisfyStatus.equals(reassignSaveBean
//										.getMyCase().getStatusId()))
//									return null;
								if (taskList != null){
									for(Iterator<RuTask> itTask = taskList.iterator();itTask.hasNext();){
										HibernateTemplateEx.getInstance().refresh(itTask.next());
									}
								}
								assign(reassignSaveBean.getMyCase(),reassignSaveBean.getCaseSum(), taskList,ptpCaseMap);
								return null;
							}
						});
			} catch (Exception e) {
				e.printStackTrace();
				logger.error("Reassign error, caseId:"
						+ reassignSaveBean.getMyCase().getCaseId() + " "
						, e);
				error("Reassign error, caseId:"
						+ reassignSaveBean.getMyCase().getCaseId() + " "
						,
						reassignSaveBean.getMyCase().getCaseId());
			}

		}
	}
	
	private void assign(MyCase myCase, CaseSumNew caseSum, List<RuTask> taskList, HashMap<String,String> ptpCaseMap) {
		
		Date ipd = caseSum.getInputDate();
		Date opd = caseSum.getOutputDate();
		String updf = caseSum.getUpdateFlag();
		String disf = caseSum.getDisplayFlag();
		String caseStatus = myCase.getStatusId();
		
		/*if (taskList == null || myCase.getTaskCount().intValue()==0)	// 当日入催案件（包括首次入催和再次入催）
			this.handleNewCase(myCase, caseSum);
		else{
			this.handleExistsCase(myCase, caseSum, taskList);
		}*/
		//this.doAssign(myCase,caseSum, taskList);
		try{
			this.doAssignNew(myCase,caseSum, taskList, ptpCaseMap);
			myCase.setLastAssignDate(DateUtils.getBusinessTimestamp("0001"));
			HibernateTemplateEx.getInstance().update(myCase);
		}catch(Exception e){
			logger.error("assignException,contractNo = " + caseSum.getContractNo());
			e.printStackTrace();
		}
		
	}
	
	private void doAssignNew(MyCase myCase, CaseSumNew caseSum, List<RuTask> taskList, HashMap<String,String> ptpCaseMap){
		ArrayList<String> classifyRstArr = RuleExecuteHelper.getInstance().caseTaskClassify(caseSum);
		myCase.setTaskCount(classifyRstArr.size());
		
		Map<String, TaskAssignTempBean> tempBeanMap = new HashMap<String,TaskAssignTempBean>();
		
		//需转入阶段
		for(Iterator<String> it=classifyRstArr.iterator();it.hasNext();){
			String newTaskCat = it.next();
			TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(newTaskCat); 
			
			TaskAssignTempBean tempBean = new TaskAssignTempBean();
			tempBean.setNewTaskCategory(taskCategory);
			tempBean.setTaskCaseType(taskCategory.getCaseTypeId());
			tempBeanMap.put(taskCategory.getCaseTypeId(), tempBean);
		}
		//原任务		TODO // 如果以后出现一阶段多任务的情况，需要在这里增加修正逻辑 或单独写批次任务
		//Map<String,RuTask> existTaskMap = new HashMap<String, RuTask>();
		String hangupFlag = "N";
		if(taskList != null && taskList.size() != 0){
			for(Iterator<RuTask> it=taskList.iterator();it.hasNext();){
				RuTask task = it.next();
				hangupFlag = "N";
				TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(task.getTaskCategoryId());
				if((taskCategory.getCaseTypeId().equals(TaskConstant.CASE_TYPE_PHONE) || taskCategory.getCaseTypeId().equals(TaskConstant.CASE_TYPE_FIELD))
						&& !taskCategory.getTaskCategoryId().equals(TaskConstant.SKIP_TRACE_CATEGORY)
						&& taskCategory.getHangupFlag()!=null && taskCategory.getHangupFlag().equals("Y")){
					hangupFlag = "Y";
				}
				
				TaskAssignTempBean tempBean = tempBeanMap.get(taskCategory.getCaseTypeId());
				if(tempBean == null){
					tempBean = new TaskAssignTempBean();
					tempBeanMap.put(taskCategory.getCaseTypeId(), tempBean);
				}
				tempBean.setOldTask(task);
			}
		}
		// 处理任务分配
		int newTaskCount = 0;
		RuTask noMathchTask = null;
		
		//如果在执行PTP，则所有阶段都不执行规则
		boolean ptpStatus = false;
		if(caseSum.getPtpStatus() != null && caseSum.getPtpStatus().equals("Y"))
			ptpStatus = true;
		
		MainLabel:
		for(Iterator<String> it=tempBeanMap.keySet().iterator();it.hasNext();){
			String caseTypeId = it.next();
			TaskAssignTempBean tempBean = tempBeanMap.get(caseTypeId);
			//不处理不匹配队列中的任务，在for循环后统一处理
			if(tempBean.getOldTask()!= null && tempBean.getOldTask().getTaskCategoryId().equals(TaskConstant.NO_MATCH_CATEGORY)){
				noMathchTask = tempBean.getOldTask();
				continue;
			}
			
			if(!hangupFlag.equals("Y") && !ptpStatus && checkAssignable(caseSum,tempBean,ptpCaseMap)){
				if(tempBean.getNewTaskCategory() == null){
					RuTask oldTask = tempBean.getOldTask();
					if(oldTask.getCreateType().equals(TaskConstant.TASK_TYPE_SYSTEM)){
						TaskEngineFactory.closeTask(oldTask,"SYSTEM");
					}
					continue;
				}
				
				//如果此案件 是已经执行转阶段,并且未满意出催,则转阶段的原阶段不执行规则
				List<StageApplicationRecord> stagesExistsList = this.taskAssignJob.caseStageTransRecordMap.get(caseSum.getCaseId());
				if(stagesExistsList != null){
				for(StageApplicationRecord sar:stagesExistsList){
					if(sar.getFromStage().equals(tempBean.getNewTaskCategory().getCaseTypeId())){
						logger.info("----------------案件:" + sar.getCaseId() + " 已通过转阶段申请,跳过分案阶段" + tempBean.getNewTaskCategory().getCaseTypeId());
						continue MainLabel;
						}
					}
				}
				
				TaskCategory newTaskCat = tempBean.getNewTaskCategory();
				AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, newTaskCat, true);
				
				if(assignee.getPositionId() == null){
					assignee.setPositionId("NOTMATCH_P");
					assignee.setUserId(null);
				}
				String method = newTaskCat.getAssignMethod();
				if(method.equals("USER")){
					if(assignee.getUserId() == null)
						assignee.setUserId("NOTMATCH_U");
				}
				
				if(tempBean.getOldTask()!=null && tempBean.getOldTask().getTaskCategoryId().equals(tempBean.getNewTaskCategory().getTaskCategoryId())){
					if(assignee.getPositionId().equals("NOTMATCH_P")
						||assignee.getUserId().equals("NOTMATCH_U")){
						getherStat(tempBean);
						newTaskCount ++;
						continue;
					}
				}
				
				if(tempBean.getOldTask() == null){
					newTaskCount ++;
					TaskEngineFactory.createNewCaseTask(myCase.getCaseId(), "SYSTEM", newTaskCat, assignee.getPositionId(), assignee.getUserId());
				}else{
					RuTask oldTask = tempBean.getOldTask();
					TaskCategory fromTaskCategory = this.taskAssignJob.taskCategoryMap.get(oldTask.getTaskCategoryId());
					//TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, "SYSTEM", targetOperator, oldTask.getLastUpdateTime());
					TaskEngineFactory.batchTransferCase(oldTask, newTaskCat, fromTaskCategory, "SYSTEM", assignee.getPositionId(), assignee.getUserId());
					newTaskCount ++;
				}
			}else{
				//不分配，只更新统计数据
				if(tempBean.getOldTask() != null){
					getherStat(tempBean);
					newTaskCount ++;
				}
			}
		}
		//如果没有任务，则转入不匹配队列
		if(newTaskCount == 0){
			if(noMathchTask == null){
				TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(TaskConstant.NO_MATCH_CATEGORY); 
				AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, taskCategory, true);
				if(assignee.getPositionId() == null){
					assignee.setPositionId("NOTMATCH_P");
					assignee.setUserId(null);
				}
				String method = taskCategory.getAssignMethod();
				if(method.equals("USER")){
					if(assignee.getUserId() == null)
						assignee.setUserId("NOTMATCH_U");
				}
				TaskEngineFactory.createNewCaseTask(myCase.getCaseId(), "SYSTEM", taskCategory, assignee.getPositionId(), assignee.getUserId());
				
			}
		}else if(noMathchTask !=null){
			TaskEngineFactory.closeTask(noMathchTask,"SYSTEM");
		}
		stat.addUpdateCaseCount();
	}
	private boolean checkAssignable(CaseSumNew caseSum,TaskAssignTempBean tempBean,final HashMap<String,String> ptpCaseMap){
		if(tempBean.getOldTask() !=null){
			RuTask oldTask = tempBean.getOldTask();
			// 如果正在执行承诺还款则不分配
			if(caseSum.getPtpStatus() != null && caseSum.getPtpStatus().equals("Y")){
				String taskId = ptpCaseMap.get(caseSum.getCaseId());
				if(taskId !=null && taskId.equals(oldTask.getTaskId()))
					return false;
			}
			//果原任务队列是暂挂队列，则不分配
			TaskCategory cat = this.taskAssignJob.taskCategoryMap.get(oldTask.getTaskCategoryId());
			if(cat.getHangupFlag().equals("Y"))
				return false;
			// 如果原任务是外包任务，则不分配
			if((cat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC) && !cat.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY))
				||(cat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_LITIG) && !cat.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY))){
				return false;
			}
			// 如果原任务是由人工创建的，则不处理  只处理汇总信息
			if(oldTask.getCreateType().equals(TaskConstant.TASK_TYPE_USER)){
				return false;
			}
			// 如果分配前后队列相同，且已分配到岗位或人，则不分配
			if(tempBean.getNewTaskCategory()!=null 
					&& tempBean.getNewTaskCategory().getTaskCategoryId().equals(tempBean.getOldTask().getTaskCategoryId())){
				String assignMethod = tempBean.getNewTaskCategory().getAssignMethod();
				if(assignMethod.equals("GROUP")) {
					if(!tempBean.getOldTask().getPositionId().equals("NOTMATCH_P")){
						//队列相同，且为组默认，已分到岗位，则不分配
						return false;
					}
				}else{
					String positionId = tempBean.getOldTask().getPositionId();
					String userId = tempBean.getOldTask().getUserId();
					if(positionId != null && !positionId.equals("NOTMATCH_P")
							&&userId !=null && !userId.equals("NOTMATCH_U")){
						//队列相同，且为用户默认，已分到用户，则不分配
						return false;
					}
				}
			}
			
		}

		return true;
	}
	/*
	private void doAssign(MyCase myCase, CaseSumNew caseSum, List<RuTask> taskList) {
		//TODO
		//if (!"N".equals(caseSum.getIsSatisfied()))
		//	caseSum.setIsSatisfied("N");
		
		ArrayList<String> classifyRstArr = RuleExecuteHelper.getInstance().caseTaskClassify(caseSum);
		myCase.setTaskCount(classifyRstArr.size());
		
		Map<String, TaskAssignTempBean> tempBeanMap = new HashMap<String,TaskAssignTempBean>();
		
		//需转入阶段
		for(Iterator<String> it=classifyRstArr.iterator();it.hasNext();){
			String newTaskCat = it.next();
			TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(newTaskCat); 
			
			TaskAssignTempBean tempBean = new TaskAssignTempBean();
			tempBean.setNewTaskCategory(taskCategory);
			tempBean.setTaskCaseType(taskCategory.getCaseTypeId());
			tempBeanMap.put(taskCategory.getCaseTypeId(), tempBean);
		}
		//原任务		TODO // 如果以后出现一阶段多任务的情况，需要在这里增加修正逻辑 或单独写批次任务
		//Map<String,RuTask> existTaskMap = new HashMap<String, RuTask>();
		boolean keepOldTaskFlag = false;
		if(taskList != null && taskList.size() != 0){
			for(Iterator<RuTask> it=taskList.iterator();it.hasNext();){
				RuTask task = it.next();
				
				TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(task.getTaskCategoryId());
				TaskAssignTempBean tempBean = tempBeanMap.get(taskCategory.getCaseTypeId());
				if(tempBean == null){
					tempBean = new TaskAssignTempBean();
					tempBeanMap.put(taskCategory.getCaseTypeId(), tempBean);
				}
				tempBean.setOldTask(task);
				
				if(taskCategory.getHangupFlag().equals("Y")||task.getCreateType().equals(TaskConstant.TASK_TYPE_USER))
					keepOldTaskFlag = true;
				if(task.getTaskCategoryId().equals(TaskConstant.NO_MATCH_CATEGORY))
					keepOldTaskFlag = true;
			}
		}
		if(classifyRstArr.size()==0 || !keepOldTaskFlag){
			TaskCategory taskCategory = this.taskAssignJob.taskCategoryMap.get(TaskConstant.NO_MATCH_CATEGORY); 
			
			TaskAssignTempBean tempBean = new TaskAssignTempBean();
			tempBean.setNewTaskCategory(taskCategory);
			tempBean.setTaskCaseType(taskCategory.getCaseTypeId());
			tempBeanMap.put(taskCategory.getCaseTypeId(), tempBean);
		}
		// 处理任务分配
		for(Iterator<String> it=tempBeanMap.keySet().iterator();it.hasNext();){
			String caseTypeId = it.next();
			TaskAssignTempBean tempBean = tempBeanMap.get(caseTypeId);
			//在该阶段存在原任务的情况
			if(tempBean.getOldTask() !=null){
				RuTask oldTask = tempBean.getOldTask();
				//果原任务队列是暂挂队列，则不分配
				TaskCategory cat = this.taskAssignJob.taskCategoryMap.get(oldTask.getTaskCategoryId());
				if(cat.getHangupFlag().equals("Y"))
					continue;
				// 如果原任务是外包任务，则不分配
				if((cat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC) && !cat.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY))
					||(cat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_LITIG) && !cat.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY))){
					continue;
				}
				// 如果原任务是由人工创建的，则不处理  只处理汇总信息
				if(oldTask.getCreateType().equals(TaskConstant.TASK_TYPE_USER)){
					getherStat(tempBean);
				}
			}
			//如果目标队列为空，且原任务不是人工创建，则直接关闭原任务
			if(tempBean.getNewTaskCategory() == null){
				RuTask oldTask = tempBean.getOldTask();
				if(oldTask.getCreateType().equals(TaskConstant.TASK_TYPE_SYSTEM)){
					TaskEngineFactory.closeTask(oldTask,"SYSTEM");
				}
				continue;
			}
			// 如果分配前后队列相同，且已分配到岗位或人，则不处理
			boolean reAssignFlag = false;
			if(tempBean.getOldTask()!=null && tempBean.getNewTaskCategory().getTaskCategoryId().equals(tempBean.getOldTask().getTaskCategoryId())){
				String assignMethod = tempBean.getNewTaskCategory().getAssignMethod();
				if(assignMethod.equals("GROUP")) {
					if(!tempBean.getOldTask().getPositionId().equals("NOTMATCH_P")){
						//队列相同，且为组默认，已分到岗位，则不处理，只更新统计信息
						getherStat(tempBean);
						continue;
					}
				}else{
					String positionId = tempBean.getOldTask().getPositionId();
					String userId = tempBean.getOldTask().getUserId();
					if(positionId != null && !positionId.equals("NOTMATCH_P")
							&&userId !=null && !userId.equals("NOTMATCH_U")){
						//队列相同，且为用户默认，已分到用户，则不处理，只更新统计信息
						getherStat(tempBean);
						continue;
					}
				}
				reAssignFlag = true;
			}
			
			TaskCategory newTaskCat = tempBean.getNewTaskCategory();
			
			AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, newTaskCat, true);
			
			if(assignee.getPositionId() == null){
				assignee.setPositionId("NOTMATCH_P");
				assignee.setUserId(null);
			}
			String method = newTaskCat.getAssignMethod();
			if(method.equals("USER")){
				if(assignee.getUserId() == null)
					assignee.setUserId("NOTMATCH_U");
			}
			
			if(reAssignFlag){
				if(assignee.getPositionId().equals("NOTMATCH_P")
					||assignee.getUserId().equals("NOTMATCH_U")){
					getherStat(tempBean);
					continue;
				}
			}
			
			if(tempBean.getOldTask() == null){
				TaskEngineFactory.createNewCaseTask(myCase.getCaseId(), "SYSTEM", newTaskCat, assignee.getPositionId(), assignee.getUserId());
			}else{
				RuTask oldTask = tempBean.getOldTask();
				TaskCategory fromTaskCategory = this.taskAssignJob.taskCategoryMap.get(oldTask.getTaskCategoryId());
				//TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, "SYSTEM", targetOperator, oldTask.getLastUpdateTime());
				TaskEngineFactory.batchTransferCase(oldTask, newTaskCat, fromTaskCategory, "SYSTEM", assignee.getPositionId(), assignee.getUserId());
			}
		}
		
		stat.addUpdateCaseCount();
	}
	*/
	private void getherStat(TaskAssignTempBean tempBean){
		AbstractTaskCountCollector positionCollector = TaskDataStatManager.getInstance().getCollector(PositionTaskCountCollector.class);
		AbstractTaskCountCollector userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		
		AssignResult currAssignee = new AssignResult();
		currAssignee.setCategoryId(tempBean.getOldTask().getTaskCategoryId());
		currAssignee.setPositionId(tempBean.getOldTask().getPositionId());
		currAssignee.setUserId(tempBean.getOldTask().getUserId());
		positionCollector.add(currAssignee.getPositionId(), currAssignee.getCategoryId());
		//userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		userCollector.add(currAssignee.getUserId(), currAssignee.getCategoryId());
	}
	
	private void error(String log, String caseId) {
		if (errorMap.containsKey(caseId))
			return;
		errorMap.put(caseId, null);
		stat.addErrorCaseCount();
		logger.warn(log);
		if (errorCounter.addCount() > errorCounter.getMax()) {
			setTerminateFlag(true);
			throw new FatalException("Errors are more than "
					+ taskAssignJob.getMaxErrorNum() + ", Terminate.");
		}
	}

	private static class TaskAssignSaveBean {

		private MyCase myCase;
		private CaseSumNew caseSum;

		public TaskAssignSaveBean(CaseSumNew caseSum, MyCase myCase) {
			super();
			// TODO Auto-generated constructor stub
			this.myCase = myCase;
			this.caseSum = caseSum;
		}

		public CaseSumNew getCaseSum() {
			return caseSum;
		}

		public void setCaseSum(CaseSumNew caseSum) {
			this.caseSum = caseSum;
		}

		public MyCase getMyCase() {
			return myCase;
		}

		public void setMyCase(MyCase myCase) {
			this.myCase = myCase;
		}

	}

	public Throwable getEx() {
		return ex;
	}

	public void setEx(Throwable ex) {
		this.ex = ex;
	}

	public boolean isTerminateFlag() {
		return terminateFlag;
	}

	public void setTerminateFlag(boolean terminateFlag) {
		this.terminateFlag = terminateFlag;
	}

	public TaskAssignErrorCounter getErrorCounter() {
		return errorCounter;
	}

	public void setErrorCounter(TaskAssignErrorCounter errorCounter) {
		this.errorCounter = errorCounter;
	}

	public TaskAssignmentJob getRcmt() {
		return taskAssignJob;
	}

	public void setRcmt(TaskAssignmentJob rcmt) {
		this.taskAssignJob = rcmt;
	}

	public Map getErrorMap() {
		return errorMap;
	}

	public void setErrorMap(Map errorMap) {
		this.errorMap = errorMap;
	}

}
