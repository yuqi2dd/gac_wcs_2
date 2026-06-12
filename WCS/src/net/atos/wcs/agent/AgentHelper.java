package net.atos.wcs.agent;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.PreAssignTempCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class AgentHelper {
	public static final String ASSIGN_LITIGA = "litigaAssign";
	public static final String ASSIGN_OUTSOURCE = "outsourceAssign";
	private static AgentHelper _inst;
	private static Object _obj = new Object();
	
	public static AgentHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new AgentHelper();
			}
		}
		return _inst;
	}
	public List<AssignError> preAssign(String type,List<?> caseList, String currPositionId, String currUserId, Date dueDate){
		IAgentCommand command = AgentCommandBuilder.newCommand(type);
		return this.preAssign(command, caseList, currPositionId, currUserId, dueDate);
	}
	public List<AssignError> preAssignSME(String type,List<?> caseList, String currPositionId, String currUserId, Date dueDate){
		IAgentCommand command = AgentCommandBuilder.newCommand(type);
		return this.preAssignSME(command, caseList, currPositionId, currUserId, dueDate);
	}
	private List<AssignError> preAssign(final IAgentCommand command, final List<?> caseList, final String currPositionId, final String currUserId, final Date dueDate){
		final List<AssignError> errorList = new ArrayList<AssignError>();
		
		if(caseList == null || caseList.size() == 0)
			return errorList;
		
		SQL catSql = SQL.begin().sql("select o from TaskCategory o ").end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(catSql);
		final HashMap<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		list.clear();
		//机构信息
		final Map<String, String> agentMap = new HashMap<String, String>();
		SQL sqlAgent = new SQL("select position_id PID,agent_id AGENTID, agent_name AGENTNAME  from bd_agent_infomation");
		List<?> agentList = JdbcTemplateEx.getInstance().find(sqlAgent);
		for(Iterator<?> it=agentList.iterator();it.hasNext();){
			Map<?,?> m = (Map<?,?>) it.next();
			
			String positionId = (String)m.get("PID");
			String agentId = (String)m.get("AGENTID");
			agentMap.put(positionId, agentId);
		}
		agentList.clear();
		
		final TaskAssignDepressedMananger assignManager = new TaskAssignDepressedMananger();
		//临时岗位-任务统计数据
		AbstractTaskCountCollector positionTaskCollector = TaskDataStatManager.getInstance()
			.getCollector(PositionTaskCountCollector.class);
		PreAssignTempCollector tempPositionCollector =PreAssignTempCollector.copy(positionTaskCollector);
		
		assignManager.setTempPositionCollector(tempPositionCollector);
		//临时用户-任务统计数据
		AbstractTaskCountCollector userTaskCollector = TaskDataStatManager.getInstance()
			.getCollector(UserTaskCountCollector.class);
		PreAssignTempCollector tempUserCollector = PreAssignTempCollector.copy(userTaskCollector);
		
		assignManager.setTempUserCollector(tempUserCollector);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					RuTask task = (RuTask)o[1];
					
					AssignBean assignBean = new AssignBean(caseSum, task);
					assignBean.setCurrentPositionId(currPositionId);
					assignBean.setCurrentUserId(currUserId);
					assignBean.setTaskCategoryMap(taskCategoryMap);
					assignBean.setDueDate(dueDate);
					
					String taskCategoryId = command.executeAssignRule(assignBean);
					if(taskCategoryId == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_TASKCATEGORY");
						error.setErrorData("合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
					TaskCategory newTaskCat = taskCategoryMap.get(taskCategoryId);
					
					
					// 若性能有问题，可缓存队列下有权处理的岗位列表
					AssignResult assignee = assignManager.preAssign(caseSum, newTaskCat, false);
					
					if(assignee.getPositionId() == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_POSITION");
						error.setErrorData("队列信息:[" + newTaskCat.getTaskCategoryId() + "]" + newTaskCat.getTaskCategoryNameCn() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
					if(newTaskCat.getAssignMethod().equals("USER")){
						if(assignee.getUserId() == null){
							AssignError error = new AssignError();
							error.setErrorCode("UNMATCHED_USER");
							error.setErrorData("队列信息:[" + newTaskCat.getTaskCategoryId() + "]" + newTaskCat.getTaskCategoryNameCn()
									+"岗位编号:" + assignee.getPositionId() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
							errorList.add(error);
							continue;
						}
					}

					assignBean.setAssignee(assignee);
					
					String agentId = agentMap.get(assignBean.getAssignee().getPositionId());
					if(agentId == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_AGENT");
						error.setErrorData("岗位编号:" + assignee.getPositionId() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
					
					command.preAssignAgentCase(assignBean,newTaskCat,agentMap);
				}
				
				return null;
			}
		});
		
		return errorList;
	}
	private List<AssignError> preAssignSME(final IAgentCommand command, final List<?> caseList, final String currPositionId, final String currUserId, final Date dueDate){
		final List<AssignError> errorList = new ArrayList<AssignError>();
		
		if(caseList == null || caseList.size() == 0)
			return errorList;
		
		SQL catSql = SQL.begin().sql("select o from TaskCategory o ").end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(catSql);
		final HashMap<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		list.clear();
		//机构信息
		final Map<String, String> agentMap = new HashMap<String, String>();
		SQL sqlAgent = new SQL("select position_id PID,agent_id AGENTID, agent_name AGENTNAME  from bd_agent_infomation");
		List<?> agentList = JdbcTemplateEx.getInstance().find(sqlAgent);
		for(Iterator<?> it=agentList.iterator();it.hasNext();){
			Map<?,?> m = (Map<?,?>) it.next();
			
			String positionId = (String)m.get("PID");
			String agentId = (String)m.get("AGENTID");
			agentMap.put(positionId, agentId);
		}
		agentList.clear();
		
		final TaskAssignDepressedMananger assignManager = new TaskAssignDepressedMananger();
		//临时岗位-任务统计数据
		AbstractTaskCountCollector positionTaskCollector = TaskDataStatManager.getInstance()
			.getCollector(PositionTaskCountCollector.class);
		PreAssignTempCollector tempPositionCollector =PreAssignTempCollector.copy(positionTaskCollector);
		
		assignManager.setTempPositionCollector(tempPositionCollector);
		//临时用户-任务统计数据
		AbstractTaskCountCollector userTaskCollector = TaskDataStatManager.getInstance()
			.getCollector(UserTaskCountCollector.class);
		PreAssignTempCollector tempUserCollector = PreAssignTempCollector.copy(userTaskCollector);
		
		assignManager.setTempUserCollector(tempUserCollector);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					RuTask task = (RuTask)o[1];
					List<OutsourceCase>  l =ContractSumHander.getInstance().getAssgineContractSum(caseSum.getCaseId());
					AssignBean assignBean = new AssignBean(caseSum, task);
					assignBean.setCurrentPositionId(currPositionId);
					assignBean.setCurrentUserId(currUserId);
					assignBean.setTaskCategoryMap(taskCategoryMap);
					assignBean.setDueDate(dueDate);
					AssignResult assignee = null;
					TaskCategory newTaskCat  = null;
					if(l==null||l.isEmpty()){
					
						String taskCategoryId = command.executeAssignRule(assignBean);
						if(taskCategoryId == null){
							AssignError error = new AssignError();
							error.setErrorCode("UNMATCHED_TASKCATEGORY");
							error.setErrorData("合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
							errorList.add(error);
							continue;
						}
						newTaskCat = taskCategoryMap.get(taskCategoryId);
						
						
						// 若性能有问题，可缓存队列下有权处理的岗位列表
						assignee = assignManager.preAssign(caseSum, newTaskCat, false);
						
						if(assignee.getPositionId() == null){
							AssignError error = new AssignError();
							error.setErrorCode("UNMATCHED_POSITION");
							error.setErrorData("队列信息:[" + newTaskCat.getTaskCategoryId() + "]" + newTaskCat.getTaskCategoryNameCn() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
							errorList.add(error);
							continue;
						}
						if(newTaskCat.getAssignMethod().equals("USER")){
							if(assignee.getUserId() == null){
								AssignError error = new AssignError();
								error.setErrorCode("UNMATCHED_USER");
								error.setErrorData("队列信息:[" + newTaskCat.getTaskCategoryId() + "]" + newTaskCat.getTaskCategoryNameCn()
										+"岗位编号:" + assignee.getPositionId() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
								errorList.add(error);
								continue;
							}
						}
					}else{
						assignee = new AssignResult();
						OutsourceCase oc = l.get(0);
						assignee.setCategoryId(oc.getTaskCategoryId());
						assignee.setPositionId(oc.getPositionId());
						newTaskCat = taskCategoryMap.get(oc.getTaskCategoryId());
						String method = newTaskCat.getAssignMethod();
						if(method.equals("USER")){
						   assignee.setUserId(oc.getUserId());
							//count++ 
							//userTaskCollector.add(assignee.getUserId(), assignee.getCategoryId());
						}
					}
					assignBean.setAssignee(assignee);
					
					String agentId = agentMap.get(assignBean.getAssignee().getPositionId());
					if(agentId == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_AGENT");
						error.setErrorData("岗位编号:" + assignee.getPositionId() + " 合同号:" + caseSum.getContractNo() + " 案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
					
					command.preAssignAgentCase(assignBean,newTaskCat,agentMap);
				}
				
				return null;
			}
		});
		
		return errorList;
	}
	public List<AbstractAgentCase> assign(String type,List<?> caseList, String currUserId){
		IAgentCommand command = AgentCommandBuilder.newCommand(type);
		return this.assign(command, caseList, currUserId);
	}
	public List<AbstractAgentCase> assignSME(String type,List<?> caseList, String currUserId){
		IAgentCommand command = AgentCommandBuilder.newCommand(type);
		return this.assignSME(command, caseList, currUserId);
	}
	private List<AbstractAgentCase> assignSME(final IAgentCommand command,final List<?> caseList,final String currUserId){
		final Date dueTime = null;
		List<AbstractAgentCase> errorCase = command.handleError(currUserId);
		
		if(caseList == null || caseList.size() == 0)
			return errorCase;
		
		SQL catSql = SQL.begin().sql("select o from TaskCategory o ").end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(catSql);
		final HashMap<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		list.clear();
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				Map taskTempMap = new HashMap();
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					AbstractAgentCase agentCase = (AbstractAgentCase)o[1];
					RuTask oldTask = (RuTask)o[2];
					RuTask newTask = null;
					
					if(agentCase.getAssignFlag()==0&&!taskTempMap.containsKey(caseSum.getCaseId())){
						TaskCategory newTaskCat = taskCategoryMap.get(agentCase.getTaskCategoryId());
						newTask = TaskEngineFactory.createNewCaseTask(caseSum.getCaseId(), currUserId, newTaskCat, agentCase.getPositionId(), agentCase.getUserId());
						//TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, currUserId, agentCase.getPositionId(), agentCase.getUserId(), oldTask.getLastUpdateTime(),oldTask.getFollowUpPs());
//						TaskCategory fromTaskCategory = taskCategoryMap.get(oldTask.getTaskCategoryId());
//						if(oldTask.getFollowUpPs()!=null&&oldTask.getFollowUpPs()!=""){//如果外包派案，任务存在跟进人，则将新生成的任务也存在跟进人
//							newTask = TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, currUserId, agentCase.getPositionId(), agentCase.getUserId(), oldTask.getLastUpdateTime(),oldTask.getFollowUpPs());
//						}else {
//							newTask = TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, currUserId, agentCase.getPositionId(), agentCase.getUserId(), oldTask.getLastUpdateTime(),dueTime);
//						}
						taskTempMap.put(caseSum.getCaseId(), newTask);
					}else if(taskTempMap.containsKey(caseSum.getCaseId())){
						newTask = (RuTask) taskTempMap.get(caseSum.getCaseId());
					}else if(agentCase.getAssignFlag()>0){
						newTask = ContractSumHander.getInstance().getAssgineContractTask(caseSum.getCaseId());
						if(newTask!=null){
							taskTempMap.put(caseSum.getCaseId(), newTask);
						}
								
					}
					
					agentCase.setTaskId(newTask.getTaskId());
					
					AssignBean assignBean = new AssignBean(caseSum, newTask);
					assignBean.setCurrentUserId(currUserId);
					assignBean.setAgentCase(agentCase);
					
					command.assignAgentCase(assignBean,"sme");
					
				}
				taskTempMap.clear();
				return null;
			}
		});
		return errorCase;
	}
	private List<AbstractAgentCase> assign(final IAgentCommand command,final List<?> caseList,final String currUserId){
		final Date dueTime = null;
		List<AbstractAgentCase> errorCase = command.handleError(currUserId);
		
		if(caseList == null || caseList.size() == 0)
			return errorCase;
		
		SQL catSql = SQL.begin().sql("select o from TaskCategory o ").end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(catSql);
		final HashMap<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			TaskCategory tc = (TaskCategory)it.next();
			taskCategoryMap.put(tc.getTaskCategoryId(), tc);
		}
		list.clear();
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					AbstractAgentCase agentCase = (AbstractAgentCase)o[1];
					RuTask oldTask = (RuTask)o[2];
					
					TaskCategory newTaskCat = taskCategoryMap.get(agentCase.getTaskCategoryId());
					
					TaskCategory fromTaskCategory = taskCategoryMap.get(oldTask.getTaskCategoryId());
					RuTask newTask = null;
					if(oldTask.getFollowUpPs()!=null&&oldTask.getFollowUpPs()!=""){//如果外包派案，任务存在跟进人，则将新生成的任务也存在跟进人
						newTask = TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, currUserId, agentCase.getPositionId(), agentCase.getUserId(), oldTask.getLastUpdateTime(),oldTask.getFollowUpPs());
					}
					else {
						newTask = TaskEngineFactory.transferCase(oldTask, newTaskCat, fromTaskCategory, currUserId, agentCase.getPositionId(), agentCase.getUserId(), oldTask.getLastUpdateTime(),dueTime);
					}

					agentCase.setTaskId(newTask.getTaskId());
					
					AssignBean assignBean = new AssignBean(caseSum, newTask);
					assignBean.setCurrentUserId(currUserId);
					assignBean.setAgentCase(agentCase);
					
					command.assignAgentCase(assignBean,"notSme");
					
				}
				return null;
			}
		});
		return errorCase;
	}
}
