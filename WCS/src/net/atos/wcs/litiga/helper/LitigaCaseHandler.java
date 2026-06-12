package net.atos.wcs.litiga.helper;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.litiga.LitigaCaseHs;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.collections.map.ListOrderedMap;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class LitigaCaseHandler extends EntityDao {
	public static String CATEGORY_TYPE = "LITIG_COLL";
	public static String PRE_OUT_CATEGORY = "PRE_LITIGA";
	public static String COLLECTION_CODE_QUIT = "OSQT";
	
	
	private static LitigaCaseHandler _inst;
	private static Object _obj = new Object();
	
	public static LitigaCaseHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new LitigaCaseHandler();
			}
		}
		return _inst;
	}
	
	public void doClose(final String procInstId, final String currUserId,final String taskId, 
			final String positionId,final String comments){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments,positionId);
				HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
				WfProcInst procInst=(WfProcInst)hibernateTemplateEx.get(WfProcInst.class, procInstId);

				List taskList = new ArrayList();
				
				if(taskId!=null){
					RuTask task = (RuTask) hibernateTemplateEx.get(RuTask.class, taskId);
					taskList.add(task);
				}
				//TaskCategory taskCategory=(TaskCategory) EntityManager.get(TaskCategory.class, "LIT_CLOSED");
				
				try{
					LitigaCaseHandler.getInstance().doBatchTransmit(taskList, "LIT_CLOSED",procInst.getApplyMan(),"");
					//转到诉讼关闭队列
					
					//pm_litiga_case原队列状态更改 Q 需加入数据至pm_litiga_case_hs
					
				}catch (Exception e) {
					throw Exceptions.code(e.getMessage());
				}
				return null;
			}
		});
	}
	
	public void batchLitigaQuit(List<String> taskIds, String currUserId,
			String outPosition) throws Exception{
		List taskList = new ArrayList();
		for (Iterator iterator = taskIds.iterator(); iterator.hasNext();) {
			String taskId = (String) iterator.next();
			RuTask task = (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
			if (task == null)
				continue;
			taskList.add(task);
			if (taskList.size() > 1000) {
				doBatchQuit(taskList, currUserId, outPosition);
				taskList.clear();
			}
		}
		doBatchQuit(taskList, currUserId, outPosition);
		taskList.clear();
	}
	
	
	public void doBatchQuit(List<RuTask> tasks,final String currUserId, final String outPositonId) throws Exception {
			final Date dueTime = null;
			final CollectionCode collectionCode = getCollection(COLLECTION_CODE_QUIT);
			final TaskCategory newTaskCat = (TaskCategory) HibernateTemplateEx.getInstance().get(
					TaskCategory.class, PRE_OUT_CATEGORY);
			final String cuserId = currUserId;
			final Date currDt = DateUtils.getBusinessDate("0001");
			
			for (Iterator iter = tasks.iterator(); iter.hasNext();) {
				final RuTask task = (RuTask) iter.next();
				final HibernateTemplateEx hibernateEx=HibernateTemplateEx.getInstance();
				final TaskCategory fromTaskCategory = (TaskCategory) hibernateEx.get(
						TaskCategory.class, task.getTaskCategoryId());
				
				try{
					hibernateEx.runInTransaction(new HibernateRunnable() {
						
						public Object doInHibernate(Session session) throws HibernateException {
							CaseSumNew casesum = (CaseSumNew) hibernateEx.get(CaseSumNew.class, task.getCaseId());
							AssignResult assignee = TaskAssignDepressedMananger.assign(casesum, newTaskCat, false);
							if(assignee.getPositionId() == null){
								throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(newTaskCat.getTaskCategoryId());
							}
							String method = newTaskCat.getAssignMethod();
							if(method.equals("USER")){
								if(assignee.getUserId() == null)
									throw Exceptions.code("ASSIGNED_USER_EMPTY").param(newTaskCat.getTaskCategoryId()).param(assignee.getPositionId());
								
							}
							//人工退案及系统退案都创建系统的待诉讼任务，为了满足核销不再追偿逻辑
							RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
									fromTaskCategory, "SYSTEM", assignee.getPositionId(), null, task
											.getLastUpdateTime(),dueTime);
							

							litigaCaseQuit(task,currDt);
							doSysCollection(collectionCode,cuserId,outPositonId,task.getCaseId(),task.getTaskId(),"");
							return null;
						}
		
					});
				}catch (Exception e) {
					throw new Exception(e.toString());
				}
			}
	}
	
	public CollectionCode getCollection(String cCode){
		SQL sql = SQL
		.begin()
		.sql(" from CollectionCode cc where cc.collectionCodeName = ?",cCode).end();
		return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
	}
	
	public void litigaCaseQuit(RuTask task,Date currDt){
		LitigaCase litigaCase = (LitigaCase) HibernateTemplateEx.getInstance().get(LitigaCase.class, task.getCaseId());
		
		LitigaCaseHs litigaCaseHs = new LitigaCaseHs();
		litigaCaseHs.setCaseId(litigaCase.getCaseId());
		litigaCaseHs.setTaskCategoryId(litigaCase.getTaskCategoryId());
		litigaCaseHs.setTaskId(litigaCase.getTaskId());
		litigaCaseHs.setDueDate(litigaCase.getDueDate());
		litigaCaseHs.setPlacDate(litigaCase.getPlacDate());
		litigaCaseHs.setStatus(litigaCase.getStatus());
		litigaCaseHs.setSustainedDays(litigaCase.getSustainedDays());
		litigaCaseHs.setPositionId(litigaCase.getPositionId());
		litigaCaseHs.setAgentCode(litigaCase.getAgentCode());
		litigaCaseHs.setLastAssignedAgentCode(litigaCase.getLastAssignedAgentCode());
		litigaCaseHs.setOperator(litigaCase.getOperator());
		litigaCaseHs.setContractNo(litigaCase.getContractNo());
		litigaCaseHs.setRealDueDate(currDt);
		HibernateTemplateEx.getInstance().save(litigaCaseHs);
		litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_RETURN);
		HibernateTemplateEx.getInstance().saveOrUpdate(litigaCase);
	}
	
	public void litigaCaseQuitClosed(RuTask task,Date currDt){
		LitigaCase litigaCase = (LitigaCase) HibernateTemplateEx.getInstance().get(LitigaCase.class, task.getCaseId());
		
		if(litigaCase!=null){
			LitigaCaseHs litigaCaseHs = new LitigaCaseHs();
			litigaCaseHs.setCaseId(litigaCase.getCaseId());
			litigaCaseHs.setTaskCategoryId(litigaCase.getTaskCategoryId());
			litigaCaseHs.setTaskId(litigaCase.getTaskId());
			litigaCaseHs.setDueDate(litigaCase.getDueDate());
			litigaCaseHs.setPlacDate(litigaCase.getPlacDate());
			litigaCaseHs.setStatus(litigaCase.getStatus());
			litigaCaseHs.setSustainedDays(litigaCase.getSustainedDays());
			litigaCaseHs.setPositionId(litigaCase.getPositionId());
			litigaCaseHs.setAgentCode(litigaCase.getAgentCode());
			litigaCaseHs.setLastAssignedAgentCode(litigaCase.getLastAssignedAgentCode());
			litigaCaseHs.setOperator(litigaCase.getOperator());
			litigaCaseHs.setContractNo(litigaCase.getContractNo());
			litigaCaseHs.setRealDueDate(currDt);
			HibernateTemplateEx.getInstance().save(litigaCaseHs);
			litigaCase.setStatus(OutsourceConstant.LIT_CLOSED);
			HibernateTemplateEx.getInstance().saveOrUpdate(litigaCase);
		}
	}
	
	
	public void doBatchTransmit(List<RuTask> tasks, final String taskCategory,
			final String currUserId,final String agentId) {
		final Date dueTime = null;
		final HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
		final TaskCategory newTaskCat = (TaskCategory) hibernateTemplateEx.get(
				TaskCategory.class, taskCategory);
		final Date currDt = DateUtils.getBusinessDate("0001");
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			final RuTask task = (RuTask) iter.next();
			final TaskCategory fromTaskCategory = (TaskCategory) hibernateTemplateEx.get(
					TaskCategory.class, task.getTaskCategoryId());
			HibernateTemplateEx hiberateEx=HibernateTemplateEx.getInstance();
			hiberateEx.runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					CaseSumNew casesum = (CaseSumNew) hibernateTemplateEx.get(CaseSumNew.class, task.getCaseId());

					AssignResult assignee = TaskAssignDepressedMananger.assign(casesum, newTaskCat, false);
					
					if(assignee.getPositionId() == null){
						throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(newTaskCat.getTaskCategoryId());
					}
					String method = newTaskCat.getAssignMethod();
					if(method.equals("USER")){
						if(assignee.getUserId() == null)
							throw Exceptions.code("ASSIGNED_USER_EMPTY").param(newTaskCat.getTaskCategoryId()).param(assignee.getPositionId());
						
					}
					RuTask newTask = TaskEngineFactory.transferCase(task, newTaskCat,
							fromTaskCategory, currUserId, assignee.getPositionId(), assignee.getUserId(),task
									.getLastUpdateTime(),dueTime);
					litigaCaseQuitClosed(newTask, currDt);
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
	
//	不在专员管理的区域代码
	public String csUserManagerArea(String userId,String positionId){
		StringBuffer areaCode = new StringBuffer();
		SQL sql = SQL
		.begin()
		.sql("select REGION_CODE FROM CT_REGION CR WHERE CR.REGION_CODE NOT IN (SELECT AREA_CODE FROM CT_CSUSER_AREA WHERE TASK_CATEGORY = ? AND USER_ID = ? and POSITION_ID = ?",LitigaCaseHandler.CATEGORY_TYPE,userId,positionId)
		.sql(")").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sql);
		for (Iterator iter = sqlResultList.iterator(); iter.hasNext();) {
			ListOrderedMap aCode = (ListOrderedMap) iter.next();
			areaCode.append(aCode.get("REGION_CODE").toString());
			areaCode.append(";");
		}
		return areaCode.toString();
	}
	
	
	
}
