package net.atos.wcs.litiga.helper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AgentHelper;
import net.atos.wcs.agent.AssignError;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.utils.DateUtils;


public class LitigaCaseHelper {
	public static String COLLECTION_CODE_DEFER = "LCDF";
	private static LitigaCaseHelper _inst;
	private static Object _obj = new Object();
	
	public static LitigaCaseHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new LitigaCaseHelper();
			}
		}
		return _inst;
	}
	
	public void transferInternal(final String[] taskIds, final String currUserId,final String userId,final String positionId){
		SQL sql = SQL.begin().sql("select o,cs from RuTask o,CaseSumNew cs where o.caseId=cs.caseId and o.taskId").in(taskIds).end();
		final List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		final Date dueTime = null;
		final TaskCategory fromTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, TaskConstant.PRE_LITIGAT_CATEGORY);
		final TaskCategory  targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, TaskConstant.LITIGA_INTERNAL_CATEGORY);

		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=taskList.iterator();it.hasNext();){
					Object[] os = (Object[])it.next();
					RuTask task = (RuTask)os[0];
					CaseSumNew caseSum = (CaseSumNew)os[1];
					//AssignResult assignee = TaskAssignDepressedMananger.assign(null,targetTaskCategory, false);
					
//					if(assignee.getPositionId() == null){
//						throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(targetTaskCategory.getTaskCategoryId());
//					}
//					String method = targetTaskCategory.getAssignMethod();
//					if(method.equals("USER")){
//						if(assignee.getUserId() == null)
//							throw Exceptions.code("ASSIGNED_USER_EMPTY").param(targetTaskCategory.getTaskCategoryId()).param(assignee.getPositionId());
//						
//					}
					
					RuTask newTask = TaskEngineFactory.transferCase(task, targetTaskCategory, 
							fromTaskCategory, currUserId, positionId, userId, 
							task.getLastUpdateTime(),dueTime);
					
					LitigaCase litigaCase = createLitigaCase(caseSum, null, targetTaskCategory);
					litigaCase.setOperator(currUserId);
					litigaCase.setTaskCategoryId(targetTaskCategory.getTaskCategoryId());
					litigaCase.setTaskId(newTask.getTaskId());
					litigaCase.setPlacDate(DateUtils.getBusinessDate("0001"));
					litigaCase.setPositionId(positionId);
					litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);
					
					LitigaDetail litigaDetail = (LitigaDetail)HibernateTemplateEx.getInstance().get(LitigaDetail.class, litigaCase.getCaseId());
					if(litigaDetail == null){
						litigaDetail = new LitigaDetail();
						litigaDetail.setCaseId(litigaCase.getCaseId());
					}
					litigaDetail.setCreateDate(litigaCase.getPlacDate());
					litigaDetail.setCreateUser(litigaCase.getOperator());
					
					String seq = DateUtils.format(litigaCase.getPlacDate(), "yyyy-MM")
						+ "-CS-" + LitigaCaseHelper.getInstance().getLitigaSequence();
					litigaDetail.setLawsuitSn(seq);
					HibernateTemplateEx.getInstance().save(litigaCase);
					HibernateTemplateEx.getInstance().saveOrUpdate(litigaDetail);
					
					HibernateTemplateEx.getInstance().saveOrUpdate(litigaCase);
				}
				return null;
			}
		});
	}
	
	public List<AssignError> preAssign(String regionCode, String currPositionId, String currUserId, Date dueDate){
		
		SqlBuilder sqlBuilder = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t  where o.caseId=t.caseId and t.taskCategoryId=?",TaskConstant.PRE_LITIGAT_CATEGORY)
			.sql(" and o.regionCde=? and t.closedTime is null", regionCode);
			
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "o", "t", 2, currUserId, currUserId, currPositionId);
		SQL sql = sqlBuilder.sql(" and o.caseId not in (select lc.caseId from LitigaCase lc where lc.status = 'P')").end();
		
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);

		return AgentHelper.getInstance().preAssign(AgentHelper.ASSIGN_LITIGA, caseList, currPositionId,currUserId, dueDate);
	}
	
	public List<AbstractAgentCase> assign(final String currUserId, List<?> caseList){
		
		return AgentHelper.getInstance().assign(AgentHelper.ASSIGN_LITIGA, caseList, currUserId);
	}
	
	private LitigaCase createLitigaCase(CaseSumNew caseSum, Date dueDate, TaskCategory taskCategory){
		LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance()
			.get(LitigaCase.class, caseSum.getCaseId());
		if(litigaCase == null)
			litigaCase = new LitigaCase();
		
		//litigaCase.setAgentCode(agentCode);
		//litigaCase.setLastAssignedAgentCode(lastAssignedAgentCode);
		litigaCase.setCaseId(caseSum.getCaseId());
		litigaCase.setContractNo(caseSum.getContractNo());
		litigaCase.setDueDate(dueDate);
		litigaCase.setAgentCode(null);
		
		return litigaCase;
	}
	
	public String getLitigaSequence(){
		SQL sql = new SQL("select SEQUENCE_LITIGA.nextval as ID_KEY from dual");
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		Map<?,?> m = (Map<?,?>)list.get(0);
		BigDecimal id = (BigDecimal)m.get("ID_KEY");
		String s = id.intValue() + "";
		while(s.length()<4){
			s = "0" + s;
		}
		return s;
	}
	
	public void batchLitigaTaskDefer(List<String> caseIds, String currUserId,
			String outPosition, Date deferDt) {
		List caseList = new ArrayList();
		
		for (Iterator iterator = caseIds.iterator(); iterator.hasNext();) {
			String caseId = (String) iterator.next();
			LitigaCase litigaCase = (LitigaCase) EntityManager.get(LitigaCase.class, caseId);
			if (caseId == null)
				continue;
			caseList.add(litigaCase);
			if (caseList.size() > 1000) {
				doBatchLitigaTaskDefer(caseList, currUserId, outPosition,deferDt);
				caseList.clear();
			}
		}
		doBatchLitigaTaskDefer(caseList, currUserId, outPosition,deferDt);
		caseList.clear();
	}
	
	public void doBatchLitigaTaskDefer(List<LitigaCase> litigaCases,final String userId,final String positionId,Date deferDt){
		final CollectionCode collectionCode = getCollection(COLLECTION_CODE_DEFER);
		
		for (Iterator iter = litigaCases.iterator(); iter.hasNext();) {
			final LitigaCase litigaCase = (LitigaCase) iter.next();
			     litigaCase.setDueDate(deferDt);
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					EntityManager.getInstance().saveOrUpdate(litigaCase);
					doSysCollection(collectionCode,userId,positionId,litigaCase.getCaseId(),litigaCase.getTaskId(),litigaCase.getContractNo());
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
	
	
	public CollectionCode getCollection(String cCode){
		SQL sql = SQL
		.begin()
		.sql(" from CollectionCode cc where cc.collectionCodeName = ?",cCode).end();
		return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
	}
}
