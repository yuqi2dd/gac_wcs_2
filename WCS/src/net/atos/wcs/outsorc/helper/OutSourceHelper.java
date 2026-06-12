package net.atos.wcs.outsorc.helper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AgentHelper;
import net.atos.wcs.agent.AssignBean;
import net.atos.wcs.agent.AssignError;
import net.atos.wcs.agent.command.LitigationCommand;
import net.atos.wcs.agent.command.OutsourceCommand;
import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.outsource.TempOutsourceLitiga;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.rule.help.RuleExecuteHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.PreAssignTempCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.StringUtils;


public class OutSourceHelper {
	private static OutSourceHelper _inst;
	private static Object _obj = new Object();
	
	public static OutSourceHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new OutSourceHelper();
			}
		}
		return _inst;
	}
	
	/**
	 * region的约束(根据专员区域映射表中的配置)
	 * @param sqlBuilder
	 * @param isHQL
	 * @param casesumAlias cm_case_sum(CaseSumNew)的别名
	 * @param type 1: 外包； 2： 诉讼； 3：外包和诉讼
	 * @param params 顺序为： userId， postionId 
	 */
	public static void addRegionCndt(SqlBuilder sqlBuilder, boolean isHQL,boolean smeFlag, String casesumAlias, String taskAlias, int type, Object ...params){
		StringBuffer sql = new StringBuffer();
		Object[] regionCdeParams={};
		if(!isHQL){
			sql.append(" and (taskAlias.follow_up_ps = ? or ");
			sql.append("      (taskAlias.follow_up_ps is null and casesumAlias.region_cde in ( select cca.area_code from ct_csuser_area cca where cca.user_id=? and cca.position_id=? ");
			sql.append("       and casesumAlias.OVERDUE_DD>=cca.od_days_start and casesumAlias.OVERDUE_DD<=cca.od_days_end ");
			sql.append("  and cca.type = ? ");
			sql.append(" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG = casesumAlias.OUTSOURCE_LITIGA_FLAG) ");
			switch(type){
			case 1:
				sql.append(" and cca.task_category=?) ");
				regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N",TaskConstant.CASE_TYPE_OUTSRC};
				break;
			case 2:
				sql.append(" and cca.task_category=?) ");
				regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N",TaskConstant.CASE_TYPE_LITIG};
				break;
			case 3:
			sql.append(" and (cca.task_category=? or cca.task_category=?) ) ");
			regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N",TaskConstant.CASE_TYPE_LITIG, TaskConstant.CASE_TYPE_OUTSRC};
			break;
			}
			sql.append("  ))");
		}
		else{
			sql.append(" and (taskAlias.followUpPs = ? or ");
			sql.append("       (taskAlias.followUpPs is null and casesumAlias.regionCde in ( select cca.id.areaCode from CsUserArea cca where cca.id.userId=? and cca.id.positionId=? ");
			sql.append("        and casesumAlias.overdueDD>=cca.id.odDaysStart and casesumAlias.overdueDD<=cca.id.odDaysEnd ");
			sql.append("  and cca.id.type = ? ");
			sql.append(" and (cca.id.outsourceLitigaFlag ='A' OR cca.id.outsourceLitigaFlag = casesumAlias.outsourceLitigaFlag) ");
			switch(type){
			case 1:
				sql.append(" and cca.id.taskCategory=?) ");
				regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N", TaskConstant.CASE_TYPE_OUTSRC};
				break;
			case 2:
				sql.append(" and cca.id.taskCategory=?) ");
				regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N",TaskConstant.CASE_TYPE_LITIG};
				break;
			case 3:
			sql.append(" and (cca.id.taskCategory=? or cca.id.taskCategory=?) ) ");
			regionCdeParams=new Object[]{params[0],params[1],params[2],smeFlag?"Y":"N",TaskConstant.CASE_TYPE_LITIG, TaskConstant.CASE_TYPE_OUTSRC};
			break;
			}
			sql.append("  ))");
		}
		
		String theSql = sql.toString().replaceAll("casesumAlias", casesumAlias);
		theSql = theSql.replaceAll("taskAlias", taskAlias);

		sqlBuilder.sql(theSql,regionCdeParams);
	}
	
	public List<AssignError> preAssign(String regionCode, String currPositionId, String currUserId, Date dueDate){
		
		SqlBuilder sqlBuilder = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?",TaskConstant.PRE_OUTSOURCE_CATEGORY)
			.sql(" and t.caseId not in (select caseId from RuTask where taskCategoryId=? and closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
			.sql(" and o.regionCde=?  and t.closedTime is null", regionCode)
			.sql(" and o.smeFlag = 'N' ");
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "o", "t", 1, currUserId, currUserId, currPositionId);
		SQL sql = sqlBuilder.end();
		
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);

		return AgentHelper.getInstance().preAssign(AgentHelper.ASSIGN_OUTSOURCE, caseList,currPositionId, currUserId, dueDate);
	}

	public List<AssignError> preAssignSME(String regionCode, String currPositionId, String currUserId, Date dueDate){
		
		SqlBuilder sqlBuilder = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?",TaskConstant.OUT_PRE_SME_CATEGORY)
			.sql(" and t.caseId not in (select caseId from RuTask where taskCategoryId=? and closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
			.sql(" and o.regionCde=?  and t.closedTime is null", regionCode)
			.sql(" and o.smeFlag ='Y' ");
		OutSourceHelper.addRegionCndt(sqlBuilder, true,true, "o", "t", 1, currUserId, currUserId, currPositionId);
		SQL sql = sqlBuilder.end();
		
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);

		return AgentHelper.getInstance().preAssignSME(AgentHelper.ASSIGN_OUTSOURCE, caseList,currPositionId, currUserId, dueDate);
	}
	
	public List<AbstractAgentCase> assign(final String currUserId,List<?> caseList){
		
		return AgentHelper.getInstance().assign(AgentHelper.ASSIGN_OUTSOURCE, caseList, currUserId);
	}
	public List<AbstractAgentCase> assignSME(final String currUserId,List<?> caseList){
		
		return AgentHelper.getInstance().assignSME(AgentHelper.ASSIGN_OUTSOURCE, caseList, currUserId);
	}
	
	public List<AssignError> preAssignOutLit(String regionCode, final String currPositionId, final String currUserId, final Date outsourceDueDate, final Date litigaDueDate){
		//只要caseId不在PM_TEMP_OUTSOURCE_LITIGA表中就需要外包诉讼同时预派案
		/*SQL sql = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?", TaskConstant.PRE_LITIGAT_CATEGORY)
			.sql(" and o.caseId not in (select oc.caseId from LitigaCase lc,OutsourceCase oc where lc.caseId = oc.caseId and lc.status = 'P' and oc.status = 'P')")	
			.sql(" and o.caseId in (select task.caseId from RuTask task where task.taskCategoryId=? and task.closedTime is null)", TaskConstant.PRE_OUTSOURCE_CATEGORY)	
			.sql(" and o.regionCde=? and t.closedTime is null", regionCode)
			.end();*/
		SqlBuilder sqlBuilder = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?", TaskConstant.PRE_LITIGAT_CATEGORY)
		.sql(" and o.caseId not in (select te.caseId from TempOutsourceLitiga te)")	
		.sql(" and o.caseId in (select task.caseId from RuTask task where task.taskCategoryId=? and task.closedTime is null)", TaskConstant.PRE_OUTSOURCE_CATEGORY)	
		.sql(" and o.regionCde=? and t.closedTime is null", regionCode);
		
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "o", "t", 3, currUserId, currUserId, currPositionId);
		SQL sql=sqlBuilder.end();
		
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		/*SQL sql2 = SQL.begin().sql("select t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?", TaskConstant.PRE_OUTSOURCE_CATEGORY)
			.sql(" and o.caseId not in (select oc.caseId from LitigaCase lc,OutsourceCase oc where lc.caseId = oc.caseId and lc.status = 'P' and oc.status = 'P')")		
			.sql(" and o.caseId in(select task.caseId from RuTask task where task.taskCategoryId=? and task.closedTime is null)", TaskConstant.PRE_LITIGAT_CATEGORY)	
			.sql(" and o.regionCde=? and t.closedTime is null", regionCode)
			.end();*/
		sqlBuilder = SQL.begin().sql("select t from CaseSumNew o, RuTask t where o.caseId=t.caseId and t.taskCategoryId=?", TaskConstant.PRE_OUTSOURCE_CATEGORY)
		.sql(" and o.caseId not in (select te.caseId from TempOutsourceLitiga te)")		
		.sql(" and o.caseId in(select task.caseId from RuTask task where task.taskCategoryId=? and task.closedTime is null)", TaskConstant.PRE_LITIGAT_CATEGORY)	
		.sql(" and o.regionCde=? and t.closedTime is null", regionCode);
		
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "o","t", 3, currUserId, currUserId, currPositionId);
		SQL sql2=sqlBuilder.end();
		 
		List<?> outsourceTaskList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		
		final Map<String,RuTask> outsourceTaskMap = new HashMap<String,RuTask>();
		for(Iterator<?> it=outsourceTaskList.iterator();it.hasNext();){
			RuTask task = (RuTask)it.next();
			outsourceTaskMap.put(task.getCaseId(), task);
		}
		outsourceTaskList.clear();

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
		
		//默认取一手外包队列
		SQL sqlPos = SQL.begin().sql("select task_category_id CAT,position_id POS from th_task_category_position where task_category_id in (select task_category_id from th_task_category where case_type_id=?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" and task_category_id  !=? and hand = '1')", TaskConstant.PRE_OUTSOURCE_CATEGORY).end();
		List<?> positionCatList = JdbcTemplateEx.getInstance().find(sqlPos);
		final Map<String, String> posCatMap = new HashMap<String, String>();
		for(Iterator<?> it=positionCatList.iterator();it.hasNext();){
			Map tc = (Map)it.next();
			posCatMap.put((String)tc.get("POS"), (String)tc.get("CAT"));
		}
		positionCatList.clear();
		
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
				//先找出TaskCategory的最大手别,如果是当前外包任务非最大手别,取taskCategory的手别+1的taskCategory值,否则取最大手别的taskCategory
//				SQL maxHandSql = SQL.begin().sql("select max(HAND) MAX_HAND from TH_TASK_CATEGORY")
//								 .end();
//				String maxHand = JdbcTemplateEx.getInstance().findFirst(maxHandSql).get("MAX_HAND").toString();
				
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					RuTask task = (RuTask)o[1];
					
					RuTask outsourceTask = outsourceTaskMap.get(caseSum.getCaseId());
					if(outsourceTask == null){
						AssignError error = new AssignError();
						error.setErrorCode("NO_OUTSOURCETASK");
						error.setErrorData("合同号:" + caseSum.getContractNo() + "案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
						
					String preLitiTaskCategoryId = RuleExecuteHelper.getInstance().calcLitDistCase(caseSum);
					if(preLitiTaskCategoryId == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_TASKCATEGORY");
						error.setErrorData("合同号:" + caseSum.getContractNo() + "案件号:" + caseSum.getCaseId());
						errorList.add(error);
						continue;
					}
					TaskCategory newLitiTaskCat = taskCategoryMap.get(preLitiTaskCategoryId);
					
					if(!newLitiTaskCat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_LITIG)
							||newLitiTaskCat.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY))
						throw Exceptions.code("TASK_CATEGORY_ERROR:").param("["+preLitiTaskCategoryId+"] is not a litiga category");
					
					// 若性能有问题，可缓存队列下有权处理的岗位列表
					AssignResult assignee = assignManager.preAssign(caseSum, newLitiTaskCat, false);
					
					if(assignee.getPositionId() == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_POSITION");
						error.setErrorData("队列信息:[" + newLitiTaskCat.getTaskCategoryId() + "]" + newLitiTaskCat.getTaskCategoryNameCn());
						errorList.add(error);
						continue;
					}
					if(newLitiTaskCat.getAssignMethod().equals("USER")){
						if(assignee.getUserId() == null){
							AssignError error = new AssignError();
							error.setErrorCode("UNMATCHED_USER");
							error.setErrorData("队列信息:[" + newLitiTaskCat.getTaskCategoryId() + "]" + newLitiTaskCat.getTaskCategoryNameCn()
									+"岗位编号:" + assignee.getPositionId());
							errorList.add(error);
							continue;
						}
					}
					
					AssignBean assignBean = new AssignBean(caseSum, task);
					assignBean.setCurrentPositionId(currPositionId);
					assignBean.setCurrentUserId(currUserId);
					// 诉讼退案日期
					assignBean.setDueDate(litigaDueDate);
					assignBean.setAssignee(assignee);
					
					String outsourceCategoryId = posCatMap.get(assignee.getPositionId());
					if(outsourceCategoryId == null)
						throw Exceptions.code("NO_OUTSOURCE_TASKCATEGORY_ERROR").param(assignee.getPositionId());
					TaskCategory newOutsourceTaskCat = taskCategoryMap.get(outsourceCategoryId);
					
					String agentId = agentMap.get(assignBean.getAssignee().getPositionId());
					if(agentId == null){
						AssignError error = new AssignError();
						error.setErrorCode("UNMATCHED_AGENT");
						error.setErrorData("岗位编号:" + assignee.getPositionId());
						errorList.add(error);
						continue;
					}
					
					LitigationCommand litigaCommant = new LitigationCommand();
					litigaCommant.preAssignAgentCase(assignBean, newLitiTaskCat,agentMap);
					
					assignBean.setTask(outsourceTask);
					
					// 外包退案日期
					assignBean.setDueDate(outsourceDueDate);
					OutsourceCommand outsourceCommant = new OutsourceCommand();
					
					//判断CASE_SUM的lasthand的数值,如果为空,则给outsourcecase一手外包队列.如果不为空,则在设置原outcase队列的下一手别队列,
//					if(!StringUtils.isNullOrEmpty(caseSum.getLastHand())){
//						Iterator taskCateIter = taskCategoryMap.entrySet().iterator();
//						while(taskCateIter.hasNext()){
//							Map.Entry entry = (Map.Entry) taskCateIter.next();
//							TaskCategory eachCategory = (TaskCategory) entry.getValue();
//							String nextHand = null;
//							//当案件已经是最大手别时,则设置为最大手别,否则手别加1
//							if(caseSum.getLastHand().equals(maxHand)){
//							nextHand = 	maxHand;
//							} else {
//							nextHand = Integer.toString(Integer.parseInt(caseSum.getLastHand())+1);
//							}
//							if(nextHand.equals(eachCategory.getHand())
//									&& eachCategory.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC)){
//								newOutsourceTaskCat = eachCategory;
//								break;
//							}
//						}
//					} 
					String newOutsourceTaskCatId = RuleExecuteHelper.getInstance().calcOutDistCase(caseSum);
					newOutsourceTaskCat = taskCategoryMap.get(newOutsourceTaskCatId);
					outsourceCommant.preAssignAgentCase(assignBean, newOutsourceTaskCat ,agentMap);
					TempOutsourceLitiga tempBean = (TempOutsourceLitiga)HibernateTemplateEx.getInstance().get(TempOutsourceLitiga.class, caseSum.getCaseId());
					if(tempBean == null){
						tempBean = new TempOutsourceLitiga();
						tempBean.setCaseId(caseSum.getCaseId());
					}
					tempBean.setLitigaTaskId(task.getTaskId());
					tempBean.setOutsourceTaskId(outsourceTask.getTaskId());
					HibernateTemplateEx.getInstance().saveOrUpdate(tempBean);
				}
				
				return null;
			}
		});
		
		return errorList;
	}
	
	public void assignOutLit(final String currPositionId, final String currUserId, final List<?> outCaseList, List<?> litigaTaskList){
		final Date dueTime = null;
		final Map<String,Object[]> litigaTaskMap = new HashMap<String,Object[]>();
		for(Iterator<?> it=litigaTaskList.iterator();it.hasNext();){
			Object[] objs = (Object[])it.next();
			RuTask task = (RuTask)objs[1];
			litigaTaskMap.put(task.getCaseId(), objs);
		}
		litigaTaskList.clear();
		
		this.handleOutLitError(currPositionId, currUserId);
		
		if(outCaseList == null || outCaseList.size() == 0)
			return ;
		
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
				for(Iterator<?> it=outCaseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					OutsourceCase agentCase = (OutsourceCase)o[1];
					RuTask oldTask = (RuTask)o[2];
					
					Object[] objs = litigaTaskMap.get(caseSum.getCaseId());
					LitigaCase litigaCase = (LitigaCase)objs[0];
					RuTask litigaOldTask = (RuTask)objs[1];
					TempOutsourceLitiga tempOutLit = (TempOutsourceLitiga)objs[2];
					//Outsource
					TaskCategory newTaskCat = taskCategoryMap.get(agentCase.getTaskCategoryId());
					if(o.length > 3){
						newTaskCat = (TaskCategory)o[3];
						agentCase.setHand(newTaskCat.getHand());
						agentCase.setTaskCategoryId(newTaskCat.getTaskCategoryId());
					}
					//外包诉讼同时派案,外包案件派到下一手别的任务队列
					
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
					assignBean.setCurrentPositionId(currPositionId);
					assignBean.setCurrentUserId(currUserId);
					assignBean.setAgentCase(agentCase);
					
					OutsourceCommand outCommand = new OutsourceCommand();
					outCommand.assignAgentCase(assignBean,"outLit");
					
					//Litiga
					TaskCategory newLitigaTaskCat = taskCategoryMap.get(litigaCase.getTaskCategoryId());
					TaskCategory fromLitigaTaskCat = taskCategoryMap.get(litigaOldTask.getTaskCategoryId());
					
					RuTask newLitigaTask = null;
					if(oldTask.getFollowUpPs()!=null&&oldTask.getFollowUpPs()!=""){//如果外包派案，任务存在跟进人，则将新生成的任务也存在跟进人
						newLitigaTask = TaskEngineFactory.transferCase(litigaOldTask, newLitigaTaskCat, fromLitigaTaskCat, currUserId, litigaCase.getPositionId(),  null, litigaOldTask.getLastUpdateTime(),oldTask.getFollowUpPs());
					}
					else {
						newLitigaTask = TaskEngineFactory.transferCase(litigaOldTask, newLitigaTaskCat, fromLitigaTaskCat, currUserId, litigaCase.getPositionId(),  null, litigaOldTask.getLastUpdateTime(),dueTime);
					}

					litigaCase.setTaskId(newLitigaTask.getTaskId());
					assignBean.setAgentCase(litigaCase);
					
					LitigationCommand litCommand = new LitigationCommand();
					litCommand.assignAgentCase(assignBean,"outLit");
					
					HibernateTemplateEx.getInstance().delete(tempOutLit);
					
				}
				return null;
			}
		});
	}
	private void handleOutLitError(String currPositionId ,String currUserId){
		
		SQL sql = SQL.begin().sql("select oc,lit,temp from OutsourceCase oc, TempOutsourceLitiga temp,LitigaCase lit,RuTask task where oc.taskId=temp.outsourceTaskId and lit.taskId=temp.litigaTaskId")
			.sql(" and oc.operatePosition=? and oc.operator=?",currPositionId, currUserId)
			.sql(" and ((temp.litigaTaskId=task.taskId and task.closedTime is not null) or (temp.outsourceTaskId=task.taskId and task.closedTime is not null))").end();
		
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(caseList == null || caseList.size() == 0)
			return;
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					OutsourceCase outsourceCase = (OutsourceCase)o[0];
					LitigaCase litigaCase = (LitigaCase)o[1];
					TempOutsourceLitiga temp = (TempOutsourceLitiga)o[2];
					
					if(!outsourceCase.getStatus().equals(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING)){
						outsourceCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
						HibernateTemplateEx.getInstance().update(outsourceCase);
					}
					if(!litigaCase.getStatus().equals(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING)){
						litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
						HibernateTemplateEx.getInstance().update(litigaCase);
					}
					HibernateTemplateEx.getInstance().delete(temp);
					
				}
				return null;
			}
		});
	}
	
	public BigDecimal getCasePlacAmount(ContractSum caseSum){
		if("Y".equals(caseSum.getWriteOffFlag())){
			BigDecimal outcaseAmt = new BigDecimal(0);
			//${writeoffs.packagePrincipal + writeoffs.packageInterest + writeoffs.packageCharge + writeoffs.wcsInterest + writeoffs.wcsCharge}
			SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.contractId = ?",caseSum.getContractId()).end();
			List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
			if(wfList!=null && wfList.size()>0){
				Writeoffs wf = (Writeoffs)wfList.get(0);
				
				outcaseAmt=new java.math.BigDecimal(wf.getPackagePrincipal()+wf.getPackageInterest()+wf.getPackageCharge()+wf.getWcsInterest()+wf.getWcsCharge());
				outcaseAmt=outcaseAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
				
			}
			return outcaseAmt;
		}else{
			BigDecimal ETAmt = TaskHelper.getContractEtAmt(caseSum);
			return ETAmt;
			
		}
	}
	
	/**
	 * 核销后外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（打包本金+打包利息）作为佣金计算基数
	 * 核销前外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（未偿还本金+逾期利息）作为佣金计算基数；
	 * 核销前外包收车  剩余本金总额+到期利息  2017-06-20
	 */
	public BigDecimal getPlacETAmt(ContractSum caseSum){
		if("Y".equals(caseSum.getWriteOffFlag())){
			BigDecimal outcaseAmt = new BigDecimal(0);
			//${writeoffs.packagePrincipal + writeoffs.packageInterest + writeoffs.packageCharge + writeoffs.wcsInterest + writeoffs.wcsCharge}
			SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.contractId = ?",caseSum.getContractId()).end();
			List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
			if(wfList!=null && wfList.size()>0){
				Writeoffs wf = (Writeoffs)wfList.get(0);
				outcaseAmt=new java.math.BigDecimal(wf.getPackagePrincipal()+wf.getApplyInterest());
				outcaseAmt=outcaseAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			}
			return outcaseAmt;
		}else{
			//BigDecimal ETAmt = caseSum.getOdInterestAmt().add(caseSum.getOdPricipalAmt());
			if("24".equals(caseSum.getRequestStatusCde())||"25".equals(caseSum.getRequestStatusCde())){
				return BigDecimal.ZERO;
			}
			BigDecimal ETAmt =  (caseSum.getResiduePrincipalAmt()==null?BigDecimal.ZERO:caseSum.getResiduePrincipalAmt()).add(caseSum.getOdInterestAmt()==null?BigDecimal.ZERO:caseSum.getOdInterestAmt());
					//caseSum.getOdInterestAmt().add(caseSum.getOdPricipalAmt());
			ETAmt=ETAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			return ETAmt;
		}
	}
	public Integer getOutSourceCount(String userId,String positionId,boolean smeFlag){
		SqlBuilder sqlBuilder = null;
		if(!smeFlag){
			sqlBuilder = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE po , TH_RU_TASK tt,cm_case_sum cc WHERE   po.TASK_ID =tt.TASK_ID  and po.case_id=cc.case_id")
				  .sql(" and cc.sme_flag ='N'  and tt.case_id not in (select case_id from th_ru_task where task_category_id=?  and closed_time is null)",TaskConstant.PRE_LITIGAT_CATEGORY);


			addRegionCndt(sqlBuilder, false,smeFlag, "cc", "tt", 1, userId, userId, positionId);

			SQL sqlCount = sqlBuilder.sql(" and tt.CLOSED_TIME IS NULL  and po.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE).end();
      
			return JdbcTemplateEx.getInstance().findInt(sqlCount);
		}else{
			sqlBuilder = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE po , TH_RU_TASK tt,cm_case_sum ccs ,cm_contract_sum cc WHERE ccs.case_id=cc.case_id and po.TASK_ID =tt.TASK_ID  and po.contract_no=cc.contract_no")
					  .sql(" and cc.sme_flag ='Y'  and tt.case_id not in (select case_id from th_ru_task where task_category_id=?  and closed_time is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
					  .sql(" and not exists (select 1 from PM_OUTSOURCE_CASE poc where cc.contract_no = poc.contract_no and poc.status = ? )",OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);

				addRegionCndt(sqlBuilder, false, smeFlag,"ccs", "tt", 1, userId, userId, positionId);

				SQL sqlCount = sqlBuilder.sql(" and tt.CLOSED_TIME IS NULL  and po.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE).end();
	      
				return JdbcTemplateEx.getInstance().findInt(sqlCount);
		}

	}
	public List getOutSourceList(String userId,String positionId,String preTaskCat,boolean smeFlag){
		if(!smeFlag){
			SqlBuilder sqlBuilder = SQL.begin().sql("select region_cde REGION,count(0) COUNT, sum(cc.total_od_amt) as AMOUNT from cm_case_sum cc, th_ru_task tt where cc.case_id=tt.case_id ")
				.sql(" and cc.sme_flag ='N' and tt.task_category_id=?", preTaskCat)
				.sql(" and tt.case_id not in (select case_id from th_ru_task where task_category_id=?  and closed_time is null)",TaskConstant.PRE_LITIGAT_CATEGORY);
			
			addRegionCndt(sqlBuilder, false, smeFlag,"cc", "tt", 1, userId, userId, positionId);
		
			SQL sql= sqlBuilder.sql(" and tt.closed_time is null group by cc.region_cde").end();
		
			return JdbcTemplateEx.getInstance().find(sql);
			
		}else{
			SqlBuilder sqlBuilder = SQL.begin().sql("select ccs.region_cde REGION,count(0) COUNT, sum(cc.total_od_amt) as AMOUNT from cm_case_sum ccs ,cm_contract_sum cc, th_ru_task tt where ccs.case_id = cc.case_id and ccs.case_id=tt.case_id ")
					.sql(" and cc.sme_flag ='Y' and tt.task_category_id=?", preTaskCat)
					.sql(" and ccs.case_id not in (select case_id from th_ru_task where task_category_id=?  and closed_time is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
			        .sql(" and not exists (select 1 from PM_OUTSOURCE_CASE poc where cc.contract_no = poc.contract_no and poc.status = ? )",OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);
				addRegionCndt(sqlBuilder, false,smeFlag, "ccs", "tt", 1, userId, userId, positionId);
				SQL sql= sqlBuilder.sql(" and tt.closed_time is null group by ccs.region_cde").end();
				return JdbcTemplateEx.getInstance().find(sql);
		}
	}
	public SQL getAssignResultCount(String userId,String positionId,String regionCode,boolean smeFlag){
		SqlBuilder sqlBuilder =null;
		if(smeFlag){
			sqlBuilder = SQL.begin().sql("select count(*) ")
				.sql(" from OutsourceCase o,Position p,RuTask task,ContractSum ccs,CaseSumNew csn where ccs.caseId = csn.caseId and o.taskId=task.taskId and o.contractNo=ccs.contractNo and task.closedTime is null and o.positionId=p.positionId ")
				.sql(" and task.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
				.sql(" and csn.smeFlag = ? ",smeFlag?"Y":"N" );
		}else{
			sqlBuilder =SQL.begin().sql("select count(*) ")
					.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn where o.taskId=task.taskId and o.contractNo=csn.contractNo and task.closedTime is null and o.positionId=p.positionId ")
					.sql(" and task.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
					.sql(" and csn.smeFlag = ? ",smeFlag?"Y":"N" );
		}
		addRegionCndt(sqlBuilder, true,smeFlag, "csn", "task", 1, userId, userId, positionId);
		if(!StringUtils.isNullOrEmpty(regionCode)){
			sqlBuilder.sql(" and csn.regionCde = ?",regionCode);
		}
		sqlBuilder.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" order by csn.overdueDD desc")
				.sql(" order by o.businessPartnerId")
				;
		return sqlBuilder.end();
	}
	public SQL getAssignResult(String userId,String positionId,String regionCode,boolean smeFlag){
		SqlBuilder sqlBuilder =null;
		if(smeFlag){
			sqlBuilder = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName,ccs.overdueDD,ccs.absFlag,csn.businessPartnerId ")
		//		.sql(", (select case when count(*) = 0 then 'N' else 'Y' end as assign_flag from OutsourceCase pc where pc.caseId = poc.caseId and pc.status = 'A') as assignFlag ")
				.sql(" from OutsourceCase o,Position p,RuTask task,ContractSum ccs,CaseSumNew csn where ccs.caseId=csn.caseId and o.taskId=task.taskId and o.contractNo=ccs.contractNo and task.closedTime is null and o.positionId=p.positionId ")
				.sql(" and task.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
				.sql(" and csn.smeFlag = ? ",smeFlag?"Y":"N" );
		}else{
			sqlBuilder = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName,csn.overdueDD,csn.absFlag,csn.businessPartnerId ")
					.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn where o.taskId=task.taskId and o.contractNo=csn.contractNo and task.closedTime is null and o.positionId=p.positionId ")
					.sql(" and task.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY)
					.sql(" and csn.smeFlag = ? ",smeFlag?"Y":"N" );
		}
		addRegionCndt(sqlBuilder, true,smeFlag, "csn", "task", 1, userId, userId, positionId);
		if(!StringUtils.isNullOrEmpty(regionCode)){
			sqlBuilder.sql(" and csn.regionCde = ?",regionCode);
		}
		sqlBuilder.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" order by csn.overdueDD desc")
				.sql(" order by o.contractNo ")
				;
		return sqlBuilder.end();
	}
	
	public OutsourceCase getOutsourceCaseByContractNo(String contractNo){
		SQL sql = SQL.begin().sql(" from OutsourceCase where contractNo = ? ",contractNo).end();
		OutsourceCase outCase = (OutsourceCase) HibernateTemplateEx.getInstance().findOneByHql(sql);
		return outCase;
	}
	public OutsourceCase getOutsourceCaseByCaseId(String caseId){
		SQL sql = SQL.begin().sql(" from OutsourceCase where caseId = ? ",caseId).end();
		OutsourceCase outCase = (OutsourceCase) HibernateTemplateEx.getInstance().findOneByHql(sql);
		return outCase;
	}
	public void updateOutsourceCasePosition(String caseId,String positionId,String agentId){
		SQL sql = SQL.begin().sql("update PM_OUTSOURCE_CASE set position_id = ? , agent_code = ? " ,positionId,agentId)
				.sql(" where case_id = ? " ,caseId).end();
	
		JdbcTemplateEx.getInstance().update(sql);
				
	}
}
