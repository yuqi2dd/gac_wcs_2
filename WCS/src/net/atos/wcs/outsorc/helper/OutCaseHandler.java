package net.atos.wcs.outsorc.helper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.agentcommission.service.AgentCommissionFeeHandler;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.agentcommission.AgentCommissionInfo;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.outsource.OutsourceCaseHs;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.collections.map.ListOrderedMap;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import EDU.oswego.cs.dl.util.concurrent.Takable;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class OutCaseHandler extends EntityDao {
	/**
	 * 
	 */
	private static final long serialVersionUID = 8688993096713363678L;
//	public static String CATEGORY_TYPE = "OUTSR_COLL";
//	public static String PRE_OUT_CATEGORY = "PRE_OUTSOC";
//	public static String PRE_OUT_CATEGORY_SME = "PRE_SMEOUT";
	
	public static String COLLECTION_CODE_QUIT = "OSQT";
	public static String COLLECTION_CODE_DEFER = "OSDF";
	public static String COLLECTION_CODE_USER_QUIT = "USQT";
	
	
	private static OutCaseHandler _inst;
	private static Object _obj = new Object();
	
	public static OutCaseHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new OutCaseHandler();
			}
		}
		return _inst;
	}
	
	public List getTransmitTaskTypeList() {
		SQL sql = SQL
				.begin()
				.sql(
						"select ctt.task_category_id as taskTypeId,ctt.task_category_name_cn as taskTypeName,")
				.sql(
						"ctt.case_type_id as categoryId from TH_TASK_CATEGORY ctt where ctt.case_type_id = ? and ctt.task_category_id != ?",
						TaskConstant.CASE_TYPE_OUTSRC,TaskConstant.PRE_OUTSOURCE_CATEGORY).end();
		List list = getJdbcTemplateEx().find(sql);
		return list;
	}

	public void doBatchTransmitSME(List<RuTask> tasks, final String taskCategory,
			final String currUserId, final String outPositonId,final String agentId) {
		final TaskCategory newTaskCat = (TaskCategory) EntityManager.get(
				TaskCategory.class, taskCategory);
		final Date dueTime = null;
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			final TaskCategory fromTaskCategory = (TaskCategory) EntityManager.get(
					TaskCategory.class, task.getTaskCategoryId());
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
							fromTaskCategory, currUserId, outPositonId, null, task
									.getLastUpdateTime(),dueTime);
					transferOutTaskSME(newTask, taskCategory, newTaskCat.getHand(), outPositonId, agentId, currUserId);
					CaseSumNew casesum = (CaseSumNew) EntityManager.get(CaseSumNew.class, task.getCaseId());
					casesum.setLastHand(newTaskCat.getHand());
					EntityManager.getInstance().saveOrUpdate(casesum);
					return null;
				}
			});
		}
	}
	
	public void doBatchTransmit(List<RuTask> tasks, final String taskCategory,
			final String currUserId, final String outPositonId,final String agentId) {
		final TaskCategory newTaskCat = (TaskCategory) EntityManager.get(
				TaskCategory.class, taskCategory);
		final Date dueTime = null;
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			final TaskCategory fromTaskCategory = (TaskCategory) EntityManager.get(
					TaskCategory.class, task.getTaskCategoryId());
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
							fromTaskCategory, currUserId, outPositonId, null, task
									.getLastUpdateTime(),dueTime);
					transferOutTask(newTask, taskCategory, newTaskCat.getHand(), outPositonId, agentId, currUserId);
					CaseSumNew casesum = (CaseSumNew) EntityManager.get(CaseSumNew.class, task.getCaseId());
					casesum.setLastHand(newTaskCat.getHand());
					EntityManager.getInstance().saveOrUpdate(casesum);
					return null;
				}
			});
		}
	}

	public void batchOutTaskTransmit(List<String> taskIds, String currUserId,
			String outPosition, String taskCategory) {
		String positionId = outPosition.substring(0, outPosition.indexOf(":"));
		String agentId = outPosition.substring(outPosition.indexOf(":")+1,outPosition.length() );
		List taskList = new ArrayList();
		for (Iterator iterator = taskIds.iterator(); iterator.hasNext();) {
			String taskId = (String) iterator.next();
			RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			if (task == null)
				continue;
			taskList.add(task);
			if (taskList.size() > 1000) {
				doBatchTransmit(taskList, taskCategory, currUserId, positionId,agentId);
				taskList.clear();
			}
		}
		doBatchTransmit(taskList, taskCategory, currUserId, positionId,agentId);
		taskList.clear();
	}

	public void batchOutTaskTransmitSME(List<String> caseIds, String currUserId,
			String outPosition, String taskCategory) {
		String positionId = outPosition.substring(0, outPosition.indexOf(":"));
		String agentId = outPosition.substring(outPosition.indexOf(":")+1,outPosition.length() );
		List taskList = new ArrayList();
		for (Iterator iterator = caseIds.iterator(); iterator.hasNext();) {
			String caseId = (String) iterator.next();
			//RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			RuTask task = ContractSumHander.getInstance().getAssgineContractTask(caseId);
			if (task == null)
				continue;
			taskList.add(task);
			if (taskList.size() > 1000) {
				doBatchTransmitSME(taskList, taskCategory, currUserId, positionId,agentId);
				taskList.clear();
			}
		}
		doBatchTransmitSME(taskList, taskCategory, currUserId, positionId,agentId);
		taskList.clear();
	}
	public void transferOutTaskSME(RuTask newTask, String taskCategoryId, String hands, String positionId, String agentCode, String currUserId) {
		List<OutsourceCase> outSourceCaseLis = ContractSumHander.getInstance().getAssgineContractSum( newTask.getCaseId());
		for (OutsourceCase outsourceCase : outSourceCaseLis) {
			transferOutCaseSME(outsourceCase, newTask, taskCategoryId, hands, positionId, agentCode, currUserId);;
		}
	}
	public void transferOutCaseSME(OutsourceCase outSourceCase,RuTask newTask, String taskCategoryId, String hands, String positionId, String agentCode, String currUserId) {
		/**
		 * 任务转派，佣金计算改变
		 */
		AgentCommissionInfo infoHis =AgentCommissionFeeHandler.getInstance().getAgentCommissionInfo(outSourceCase.getCaseId(),outSourceCase.getTaskId());
		OutsourceCaseHs outSourceCaseHs = new OutsourceCaseHs();
		outSourceCaseHs.setTaskId(outSourceCase.getTaskId());
		outSourceCaseHs.setCaseId(outSourceCase.getCaseId());
		outSourceCaseHs.setTaskCategoryId(outSourceCase.getTaskCategoryId());
		outSourceCaseHs.setOutsourceTimes(outSourceCase.getOutsourceTimes() == null ? null :outSourceCase.getOutsourceTimes()
				.longValue());
		outSourceCaseHs.setHand(outSourceCase.getHand());
		outSourceCaseHs.setDueDate(outSourceCase.getDueDate());
		outSourceCaseHs.setPlacDate(outSourceCase.getPlacDate());
		outSourceCaseHs.setSysPlacDate(outSourceCase.getSysPlacDate());
		outSourceCaseHs.setPlacAmount(outSourceCase.getPlacAmount() == null ? null :outSourceCase.getPlacAmount()
				.doubleValue());
		outSourceCaseHs.setPlacType(outSourceCase.getPlacType());
		outSourceCaseHs.setStatus(outSourceCase.getStatus());
		outSourceCaseHs.setSustainedDays(outSourceCase.getSustainedDays() == null ? null :outSourceCase.getSustainedDays()
				.longValue());
		outSourceCaseHs.setPositionId(outSourceCase.getPositionId());
		outSourceCaseHs.setAgentCode(outSourceCase.getAgentCode());
		outSourceCaseHs.setLastAssignedAgentCode(outSourceCase
				.getLastAssignedAgentCode());
		outSourceCaseHs.setContractNo(outSourceCase.getContractNo());
		outSourceCaseHs.setAssignOverdueDD(outSourceCase.getAssignOverdueDD());
		outSourceCaseHs.setAssignM2RiskLevel(outSourceCase.getAssignM2RiskLevel());
		outSourceCaseHs.setAssignEtAmt(outSourceCase.getAssignEtAmt());
		outSourceCaseHs.setAssignPerson(outSourceCase.getAssignPerson());
		EntityManager.getInstance().save(outSourceCaseHs);
		CaseSumNew casesum=(CaseSumNew) EntityManager.get(
				CaseSumNew.class, newTask.getCaseId());
		ContractSum contractSum=(ContractSum) ContractSumHander.getInstance().getContractSumByNo(outSourceCase.getContractNo());
		casesum.setLastHand(hands);
		outSourceCase.setPositionId(positionId);
		outSourceCase.setTaskId(newTask.getTaskId());
		outSourceCase.setHand(hands);
		outSourceCase.setOperator(currUserId);
		outSourceCase.setTaskCategoryId(taskCategoryId);
		outSourceCase.setAgentCode(agentCode);
		outSourceCase.setAssignOverdueDD(casesum.getOverdueDD());
		outSourceCase.setAssignM2RiskLevel(casesum.getM2RiskLevel());
		outSourceCase.setAssignPerson(currUserId);
		//派案时的ET结清金额
		outSourceCase.setAssignEtAmt(OutSourceHelper.getInstance().getCasePlacAmount(contractSum));
		outSourceCase.setSysPlacDate(DateUtils.getSysDate());
		outSourceCase.setPlacDate(DateUtils.getBusinessDate("0001"));
		EntityManager.getInstance().saveOrUpdate(outSourceCase);
		if(infoHis!=null){ 
			infoHis.setCloseTime(DateUtils.getBusinessDate("0001"));
			EntityManager.getInstance().saveOrUpdate(infoHis);
		}
		AgentCommissionInfo info = new AgentCommissionInfo();

		info.setAssignOverdueDD(casesum.getOverdueDD());
		info.setAssignPerson(currUserId);
		info.setCaseId(outSourceCase.getCaseId());
		info.setContractNo(outSourceCase.getContractNo());
		info.setPlacDate(DateUtils.getBusinessDate("0001"));
		info.setPlacType(infoHis.getPlacType());
		info.setPositionId(positionId);
		info.setTaskId(newTask.getTaskId());
		info.setPlacAmount(outSourceCase.getPlacAmount());
		info.setAgentCode(agentCode);
		info.setAssignPerson(currUserId);
		info.setTaskCategoryId(taskCategoryId);
		EntityManager.getInstance().save(info);
	}
	public void transferOutCase(OutsourceCase outSourceCase,RuTask newTask, String taskCategoryId, String hands, String positionId, String agentCode, String currUserId) {
		/**
		 * 任务转派，佣金计算改变
		 */
		AgentCommissionInfo infoHis =AgentCommissionFeeHandler.getInstance().getAgentCommissionInfo(outSourceCase.getCaseId(),outSourceCase.getTaskId());
		OutsourceCaseHs outSourceCaseHs = new OutsourceCaseHs();
		outSourceCaseHs.setTaskId(outSourceCase.getTaskId());
		outSourceCaseHs.setCaseId(outSourceCase.getCaseId());
		outSourceCaseHs.setTaskCategoryId(outSourceCase.getTaskCategoryId());
		outSourceCaseHs.setOutsourceTimes(outSourceCase.getOutsourceTimes() == null ? null :outSourceCase.getOutsourceTimes()
				.longValue());
		outSourceCaseHs.setHand(outSourceCase.getHand());
		outSourceCaseHs.setDueDate(outSourceCase.getDueDate());
		outSourceCaseHs.setPlacDate(outSourceCase.getPlacDate());
		outSourceCaseHs.setSysPlacDate(outSourceCase.getSysPlacDate());
		outSourceCaseHs.setPlacAmount(outSourceCase.getPlacAmount() == null ? null :outSourceCase.getPlacAmount()
				.doubleValue());
		outSourceCaseHs.setPlacType(outSourceCase.getPlacType());
		outSourceCaseHs.setStatus(outSourceCase.getStatus());
		outSourceCaseHs.setSustainedDays(outSourceCase.getSustainedDays() == null ? null :outSourceCase.getSustainedDays()
				.longValue());
		outSourceCaseHs.setPositionId(outSourceCase.getPositionId());
		outSourceCaseHs.setAgentCode(outSourceCase.getAgentCode());
		outSourceCaseHs.setLastAssignedAgentCode(outSourceCase
				.getLastAssignedAgentCode());
		outSourceCaseHs.setContractNo(outSourceCase.getContractNo());
		outSourceCaseHs.setAssignOverdueDD(outSourceCase.getAssignOverdueDD());
		outSourceCaseHs.setAssignM2RiskLevel(outSourceCase.getAssignM2RiskLevel());
		outSourceCaseHs.setAssignPerson(outSourceCase.getAssignPerson());
		outSourceCaseHs.setAssignEtAmt(outSourceCase.getAssignEtAmt());
		EntityManager.getInstance().save(outSourceCaseHs);
		CaseSumNew casesum=(CaseSumNew) EntityManager.get(
				CaseSumNew.class, newTask.getCaseId());
		ContractSum contractSum=(ContractSum) ContractSumHander.getInstance().getContractSumByNo(outSourceCase.getContractNo());
		outSourceCase.setPositionId(positionId);
		outSourceCase.setTaskId(newTask.getTaskId());
		outSourceCase.setHand(hands);
		outSourceCase.setOperator(currUserId);
		outSourceCase.setTaskCategoryId(taskCategoryId);
		outSourceCase.setAgentCode(agentCode);
		outSourceCase.setAssignOverdueDD(casesum.getOverdueDD());
		outSourceCase.setAssignM2RiskLevel(casesum.getM2RiskLevel());
		outSourceCase.setAssignPerson(currUserId);
		outSourceCase.setSysPlacDate(DateUtils.getSysDate());
		outSourceCase.setPlacDate(DateUtils.getBusinessDate("0001"));
		//派案时的ET结清金额
		outSourceCase.setAssignEtAmt(OutSourceHelper.getInstance().getCasePlacAmount(contractSum));
		EntityManager.getInstance().saveOrUpdate(outSourceCase);
		if(infoHis!=null){ 
			infoHis.setCloseTime(DateUtils.getBusinessDate("0001"));
			EntityManager.getInstance().saveOrUpdate(infoHis);
		}
		AgentCommissionInfo info = new AgentCommissionInfo();

		info.setAssignOverdueDD(casesum.getOverdueDD());
		info.setAssignPerson(currUserId);
		info.setCaseId(outSourceCase.getCaseId());
		info.setContractNo(outSourceCase.getContractNo());
		info.setPlacDate(DateUtils.getBusinessDate("0001"));
		info.setPlacType(infoHis.getPlacType());
		info.setPositionId(positionId);
		info.setTaskId(newTask.getTaskId());
		info.setPlacAmount(outSourceCase.getPlacAmount());
		info.setAgentCode(agentCode);
		info.setAssignPerson(currUserId);
		info.setTaskCategoryId(taskCategoryId);
		EntityManager.getInstance().save(info);
	}
	public void transferOutTask(RuTask newTask, String taskCategoryId,
			String hands, String positionId, String agentCode, String currUserId) {
		//OutsourceCase outSourceCase = (OutsourceCase) EntityManager.get(OutsourceCase.class, newTask.getCaseId());
		OutsourceCase outSourceCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId( newTask.getCaseId());
		
		transferOutCase(outSourceCase, newTask, taskCategoryId, hands, positionId, agentCode, currUserId);

	}

	public void batchOutTaskDefer(List<String> caseIds, String currUserId,
			String outPosition, Date deferDt) {
		List caseList = new ArrayList();
		
		for (Iterator iterator = caseIds.iterator(); iterator.hasNext();) {
			String caseId = (String) iterator.next();
			//OutsourceCase outCase = (OutsourceCase) EntityManager.get(OutsourceCase.class, caseId);
			OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
			if (caseId == null)
				continue;
			caseList.add(outCase);
			if (caseList.size() > 1000) {
				doBatchOutTaskDefer(caseList, currUserId, outPosition,deferDt);
				caseList.clear();
			}
		}
		doBatchOutTaskDefer(caseList, currUserId, outPosition,deferDt);
		caseList.clear();
	}
	public void batchOutTaskDeferSME(List<String> contractNos, String currUserId,
			String outPosition, Date deferDt) {
		List caseList = new ArrayList();
		
		for (Iterator iterator = contractNos.iterator(); iterator.hasNext();) {
			String contractNo = (String) iterator.next();
			//OutsourceCase outCase = (OutsourceCase) EntityManager.get(OutsourceCase.class, caseId);
			OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(contractNo);
			if (contractNo == null)
				continue;
			caseList.add(outCase);
			if (caseList.size() > 1000) {
				doBatchOutTaskDefer(caseList, currUserId, outPosition,deferDt);
				caseList.clear();
			}
		}
		doBatchOutTaskDefer(caseList, currUserId, outPosition,deferDt);
		caseList.clear();
	}
	public void doBatchOutTaskDefer(List<OutsourceCase> outCases,final String userId,final String positionId,Date deferDt){
		final CollectionCode collectionCode = getCollection(COLLECTION_CODE_DEFER);
		
		for (Iterator iter = outCases.iterator(); iter.hasNext();) {
			final OutsourceCase outCase = (OutsourceCase) iter.next();
					outCase.setDueDate(deferDt);
					outCase.setDelayFlag("Y");
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					EntityManager.getInstance().saveOrUpdate(outCase);
					doSysCollection(collectionCode,userId,positionId,outCase.getCaseId(),outCase.getTaskId(),outCase.getContractNo());
					return null;
				}
			});
			
			
		}
	}
	
	public void doSysCollection(CollectionCode collectionCode,String userId,String positionId,String caseId,String taskId,String contractNo){
		SysCollection sysCollection = new SysCollection();
		sysCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
		sysCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
		sysCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
		sysCollection.setCollectionUser(userId);
		sysCollection.setContractNo(contractNo);
		sysCollection.setPositionId(positionId);
		sysCollection.setCaseId(caseId);
		sysCollection.setTaskId(taskId);
		sysCollection.setCommitDate(DateUtils.getSysDate());
		HibernateTemplateEx.getInstance().save(sysCollection);
	}
	
	
	public void batchOutTaskQuit(List<String> taskIds, String currUserId,
			String outPosition,String cCode) throws Exception {
		List taskList = new ArrayList();
		for (Iterator iterator = taskIds.iterator(); iterator.hasNext();) {
			String taskId = (String) iterator.next();
			RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
			if (task == null)
				continue;
			taskList.add(task);
			if (taskList.size() > 1000) {
				doBatchQuit(taskList, currUserId, outPosition,cCode);
				taskList.clear();
			}
		}
		doBatchQuit(taskList, currUserId, outPosition,cCode);
		taskList.clear();
	}
	public void batchOutTaskQuitSME(List<String> contractNos, String currUserId,
			String outPosition,String cCode) throws Exception {
		List taskList = new ArrayList();
		for (Iterator iterator = contractNos.iterator(); iterator.hasNext();) {
			String contractNo = (String) iterator.next();
			OutsourceCase outsourceCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(contractNo);
			if (outsourceCase == null)
				continue;
			taskList.add(outsourceCase);
			if (taskList.size() > 1000) {
				doBatchQuitSME(taskList, currUserId, outPosition,cCode);
				taskList.clear();
			}
		}
		doBatchQuitSME(taskList, currUserId, outPosition,cCode);
		taskList.clear();
	}
	public void doBatchQuitSME(List<OutsourceCase> outsourceCases,final String currUserId, final String outPositonId,String cCode) throws Exception {
	//	final Date dueTime = null;
	//	final HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
		final CollectionCode collectionCode = getCollection(cCode);
	//	final TaskCategory newTaskCat = (TaskCategory) hibernateTemplateEx.get( TaskCategory.class, PRE_OUT_CATEGORY);
		final Date currDt = DateUtils.getBusinessDate("0001");
		for (Iterator iter = outsourceCases.iterator(); iter.hasNext();) {
			final OutsourceCase outsourceCase = (OutsourceCase) iter.next();
			//final TaskCategory fromTaskCategory = (TaskCategory) hibernateTemplateEx.get(TaskCategory.class, outsourceCase.getTaskCategoryId());
			HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
			try{
				hibernateEx.runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException {
						RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, outsourceCase.getTaskId());
						if(outsourceCase.getAssignFlag()==1){
//							CaseSumNew casesum =  (CaseSumNew) hibernateTemplateEx.get(CaseSumNew.class, outsourceCase.getCaseId());
							
//							AssignResult assignee = TaskAssignDepressedMananger.assign(casesum, newTaskCat, false);
//							if(assignee.getPositionId() == null){
//								throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(newTaskCat.getTaskCategoryId());
//							}
//							String method = newTaskCat.getAssignMethod();
//							if(method.equals("USER")){
//								if(assignee.getUserId() == null)
//									throw Exceptions.code("ASSIGNED_USER_EMPTY").param(newTaskCat.getTaskCategoryId()).param(assignee.getPositionId());
//								
//							}
							//人工退案及系统退案都创建系统的待外包任务，为了满足核销不再追偿逻辑
							//RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,fromTaskCategory, "SYSTEM", assignee.getPositionId(), null, task.getLastUpdateTime(),dueTime);
							TaskEngineFactory.closeTask(task,  "SYSTEM");
						}
						outCaseQuit(outsourceCase,currDt);
						doSysCollection(collectionCode,currUserId,outPositonId,task.getCaseId(),task.getTaskId(),"");
						return null;
					}
	
				});
			}catch (Exception e) {
				throw new Exception(e.toString());
			}
		}
	}
	public void doBatchQuit(List<RuTask> tasks,final String currUserId, final String outPositonId,String cCode) throws Exception {
		final Date dueTime = null;
		final HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
		final CollectionCode collectionCode = getCollection(cCode);
		final TaskCategory newTaskCat = (TaskCategory) hibernateTemplateEx.get(
				TaskCategory.class, TaskConstant.PRE_OUTSOURCE_CATEGORY);
		final Date currDt = DateUtils.getBusinessDate("0001");
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			final TaskCategory fromTaskCategory = (TaskCategory) hibernateTemplateEx.get(
					TaskCategory.class, task.getTaskCategoryId());
			HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
			try{
				hibernateEx.runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException {
						CaseSumNew casesum =  (CaseSumNew) hibernateTemplateEx.get(CaseSumNew.class, task.getCaseId());
						AssignResult assignee = TaskAssignDepressedMananger.assign(casesum, newTaskCat, false);
						
						if(assignee.getPositionId() == null){
							throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(newTaskCat.getTaskCategoryId());
						}
						String method = newTaskCat.getAssignMethod();
						if(method.equals("USER")){
							if(assignee.getUserId() == null)
								throw Exceptions.code("ASSIGNED_USER_EMPTY").param(newTaskCat.getTaskCategoryId()).param(assignee.getPositionId());
							
						}
						//人工退案及系统退案都创建系统的待外包任务，为了满足核销不再追偿逻辑
						RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
								fromTaskCategory, "SYSTEM", assignee.getPositionId(), null, task
										.getLastUpdateTime(),dueTime);
						outCaseQuit(task,currDt);
						doSysCollection(collectionCode,currUserId,outPositonId,task.getCaseId(),task.getTaskId(),"");
						return null;
					}
	
				});
			}catch (Exception e) {
				throw new Exception(e.toString());
			}
		}
		
	}
	public void outCaseQuit(OutsourceCase outSourceCase ,Date currDt){
		OutsourceCaseHs outSourceCaseHs = new OutsourceCaseHs();
		outSourceCaseHs.setTaskId(outSourceCase.getTaskId());
		outSourceCaseHs.setCaseId(outSourceCase.getCaseId());
		outSourceCaseHs.setTaskCategoryId(outSourceCase.getTaskCategoryId());
		outSourceCaseHs.setOutsourceTimes(outSourceCase.getOutsourceTimes() == null ? null :outSourceCase.getOutsourceTimes()
				.longValue());
		outSourceCaseHs.setHand(outSourceCase.getHand());
		outSourceCaseHs.setDueDate(outSourceCase.getDueDate());
		outSourceCaseHs.setPlacDate(outSourceCase.getPlacDate());
		outSourceCaseHs.setSysPlacDate(outSourceCase.getSysPlacDate());
		outSourceCaseHs.setPlacAmount(outSourceCase.getPlacAmount() == null ? null :outSourceCase.getPlacAmount()
				.doubleValue());
		outSourceCaseHs.setPlacType(outSourceCase.getPlacType());
		outSourceCaseHs.setStatus(outSourceCase.getStatus());
		outSourceCaseHs.setSustainedDays(outSourceCase.getSustainedDays() == null ? null :outSourceCase.getSustainedDays()
				.longValue());
		outSourceCaseHs.setPositionId(outSourceCase.getPositionId());
		outSourceCaseHs.setAgentCode(outSourceCase.getAgentCode());
		outSourceCaseHs.setLastAssignedAgentCode(outSourceCase
				.getLastAssignedAgentCode());
		outSourceCaseHs.setContractNo(outSourceCase.getContractNo());
		outSourceCaseHs.setRealDueDate(currDt);
		
		outSourceCaseHs.setAssignPerson(outSourceCase.getAssignPerson());
		outSourceCaseHs.setAssignOverdueDD(outSourceCase.getAssignOverdueDD());
		outSourceCaseHs.setAssignM2RiskLevel(outSourceCase.getAssignM2RiskLevel());
		outSourceCaseHs.setAssignEtAmt(outSourceCase.getAssignEtAmt());
		
		HibernateTemplateEx.getInstance().save(outSourceCaseHs);
		outSourceCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_RETURN);
		HibernateTemplateEx.getInstance().saveOrUpdate(outSourceCase);
	}
	public void outCaseQuit(RuTask rutask,Date currDt){
	//	OutsourceCase outSourceCase = (OutsourceCase) HibernateTemplateEx.getInstance().get(OutsourceCase.class, rutask.getCaseId());
		OutsourceCase outSourceCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(rutask.getCaseId());
		this.outCaseQuit(outSourceCase, currDt);
	}
	
	public CollectionCode getCollection(String cCode){
		SQL sql = SQL
		.begin()
		.sql(" from CollectionCode cc where cc.collectionCodeName = ?",cCode).end();
		return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
	}
	
	//不在专员管理的区域代码
	public String csUserManagerArea(String userId,String positionId){
		StringBuffer areaCode = new StringBuffer();
		SQL sql = SQL
		.begin()
		.sql("select REGION_CODE FROM CT_REGION CR WHERE CR.REGION_CODE NOT IN (SELECT AREA_CODE FROM CT_CSUSER_AREA WHERE TASK_CATEGORY = ? AND USER_ID = ? AND POSITION_ID = ?",TaskConstant.CASE_TYPE_OUTSRC,userId,positionId)
		.sql(")").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sql);
		for (Iterator iter = sqlResultList.iterator(); iter.hasNext();) {
			ListOrderedMap aCode = (ListOrderedMap) iter.next();
			areaCode.append(aCode.get("REGION_CODE").toString());
			areaCode.append(";");
		}
		return areaCode.toString();
	}
	public void batchOutTypeModifySME(List<String> contractNos, String currUserId,
			String placType) throws Exception {
		List outContractList = new ArrayList();
		for (Iterator iterator = contractNos.iterator(); iterator.hasNext();) {
			String contractNo = (String) iterator.next();
			if (contractNo == null)
				continue;
			outContractList.add(contractNo);
			if (outContractList.size() > 1000) {
				doBatchOutTypeModSME(outContractList, currUserId, placType);
				outContractList.clear();
			}
		}
		doBatchOutTypeModSME(outContractList, currUserId, placType);
		outContractList.clear();
	}
	public void batchOutTypeModify(List<String> caseIds, String currUserId,
			String placType) throws Exception {
		List outCaseList = new ArrayList();
		for (Iterator iterator = caseIds.iterator(); iterator.hasNext();) {
			String caseId = (String) iterator.next();
			if (caseId == null)
				continue;
			outCaseList.add(caseId);
			if (outCaseList.size() > 1000) {
				doBatchOutTypeMod(outCaseList, currUserId, placType);
				outCaseList.clear();
			}
		}
		doBatchOutTypeMod(outCaseList, currUserId, placType);
		outCaseList.clear();
	}
    
	public void doBatchOutTypeModSME(List<String> outCases,final String currUserId, final String placType) throws Exception {
	//	final CollectionCode collectionCode = getCollection(COLLECTION_CODE_QUIT);
	//	final TaskCategory newTaskCat = (TaskCategory) EntityManager.get(TaskCategory.class, PRE_OUT_CATEGORY);
		
		for (Iterator iter = outCases.iterator(); iter.hasNext();) {
			final String contractNo = (String) iter.next();
			try{

				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						modifyPlacTypeSME(contractNo,currUserId,placType);
						return null;
					}
				});
			}catch (Exception e) {
				throw new Exception(e.toString());
			}
		}
     }
	public void doBatchOutTypeMod(List<String> outCases,final String currUserId, final String placType) throws Exception {
		
	//	final CollectionCode collectionCode = getCollection(COLLECTION_CODE_QUIT);
	//	final TaskCategory newTaskCat = (TaskCategory) EntityManager.get(TaskCategory.class, PRE_OUT_CATEGORY);
		
		
		for (Iterator iter = outCases.iterator(); iter.hasNext();) {
			final String caseId = (String) iter.next();
			
			try{
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					
					public Object doInHibernate(Session session) throws HibernateException {
						modifyPlacType(caseId,currUserId,placType);
						return null;
					}
	
				});
			}catch (Exception e) {
				throw new Exception(e.toString());
			}
		}
		
	}
	public void modifyPlacTypeSME(String contractNo,String currUser,String palcType){
		//OutsourceCase outSourceCase = (OutsourceCase) EntityManager.get(OutsourceCase.class, caseId);
		OutsourceCase outSourceCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(contractNo);
		//CaseSumNew casesumNew = (CaseSumNew) EntityManager.get(CaseSumNew.class, caseId);
		ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
		if("A".equals(palcType)){
				//outSourceCase.setPlacAmount(casesumNew.getResidueTotalAmt());
				
			BigDecimal ETAmt = new BigDecimal(0);
				//OutSourceHelper outSourceHelper=OutSourceHelper.getInstance();
			
			if(OutSourceHelper.getInstance().getCasePlacAmount(contractSum)!=null)
				ETAmt=OutSourceHelper.getInstance().getCasePlacAmount(contractSum);		
			outSourceCase.setPlacAmount(ETAmt);
		}else if(palcType.equals("O")){
			outSourceCase.setPlacAmount(contractSum.getTotalOdAmt());
		}else{
			BigDecimal ETAmt = new BigDecimal(0);
			OutSourceHelper outSourceHelper=OutSourceHelper.getInstance();
			if(outSourceHelper.getCasePlacAmount(contractSum)!=null)
				 ETAmt=outSourceHelper.getCasePlacAmount(contractSum);
			outSourceCase.setPlacAmount(ETAmt);
		}
		outSourceCase.setPlacType(palcType);
		EntityManager.getInstance().saveOrUpdate(outSourceCase);
		AgentCommissionInfo info =AgentCommissionFeeHandler.getInstance().getAgentCommissionInfo(outSourceCase.getCaseId(),outSourceCase.getTaskId());
		if(info!=null){
			if("A".equals(palcType)||palcType.equals("O")){
				info.setPlacAmount(outSourceCase.getPlacAmount());
			}else{
				 /**
				 * 核销后外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（打包本金+打包利息）作为佣金计算基数
				 * 核销前外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（未偿还本金+逾期利息）作为佣金计算基数；
				 */
				BigDecimal placETAmt = new BigDecimal(0);
				placETAmt =OutSourceHelper.getInstance().getPlacETAmt(contractSum);
				if(placETAmt!=null){
					info.setPlacAmount(placETAmt);
				}else{
					info.setPlacAmount(new BigDecimal(0));
				}
			}
			info.setPlacType(palcType);
			EntityManager.getInstance().saveOrUpdate(info);
		}
	}
	public void modifyPlacType(String caseId,String currUser,String palcType){
		//OutsourceCase outSourceCase = (OutsourceCase) EntityManager.get(OutsourceCase.class, caseId);
		OutsourceCase outSourceCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
//		CaseSumNew casesumNew = (CaseSumNew) EntityManager.get(CaseSumNew.class, caseId);
		ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(outSourceCase.getContractNo());
		
		if("A".equals(palcType)){
			//outSourceCase.setPlacAmount(casesumNew.getResidueTotalAmt());
			BigDecimal ETAmt = new BigDecimal(0);
			if(OutSourceHelper.getInstance().getCasePlacAmount(contractSum)!=null)
				ETAmt=OutSourceHelper.getInstance().getCasePlacAmount(contractSum);		
			outSourceCase.setPlacAmount(ETAmt);
		}else if(palcType.equals("O")){
			outSourceCase.setPlacAmount(contractSum.getTotalOdAmt());
		}else{
			BigDecimal ETAmt = new BigDecimal(0);
			if(OutSourceHelper.getInstance().getCasePlacAmount(contractSum)!=null)
				ETAmt=OutSourceHelper.getInstance().getCasePlacAmount(contractSum);
			outSourceCase.setPlacAmount(ETAmt);
		}
		outSourceCase.setPlacType(palcType);
		EntityManager.getInstance().saveOrUpdate(outSourceCase);
		AgentCommissionInfo info =AgentCommissionFeeHandler.getInstance().getAgentCommissionInfo(outSourceCase.getCaseId(),outSourceCase.getTaskId());
		if(info!=null){
			if("A".equals(palcType)||palcType.equals("O")){
				info.setPlacAmount(outSourceCase.getPlacAmount());
			}else{
				 /**
				 * 核销后外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（打包本金+打包利息）作为佣金计算基数
				 * 核销前外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（未偿还本金+逾期利息）作为佣金计算基数；
				 */
				BigDecimal placETAmt = new BigDecimal(0);
				placETAmt =OutSourceHelper.getInstance().getPlacETAmt(contractSum);
				if(placETAmt!=null){
					info.setPlacAmount(placETAmt);
				}else{
					info.setPlacAmount(new BigDecimal(0));
				}
			}
			info.setPlacType(palcType);
			EntityManager.getInstance().saveOrUpdate(info);
		}
	}
}
