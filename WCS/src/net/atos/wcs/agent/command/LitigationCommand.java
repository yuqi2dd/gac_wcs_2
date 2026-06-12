package net.atos.wcs.agent.command;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AssignBean;
import net.atos.wcs.agent.IAgentCommand;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.litiga.helper.LitigaCaseHelper;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.rule.help.RuleExecuteHelper;
import net.atos.wcs.task.TaskConstant;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class LitigationCommand implements IAgentCommand{

	public List<AbstractAgentCase> handleError(String currUserId) {
		final List<AbstractAgentCase> errorCase = new ArrayList<AbstractAgentCase>();
		
		SQL sql = SQL.begin().sql("select oc from LitigaCase oc, RuTask t where oc.taskId=t.taskId and oc.operator=?",currUserId)
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is not null").end();
		
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(caseList == null || caseList.size() == 0)
			return errorCase;
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					LitigaCase litigaCase = (LitigaCase)it.next();
					
					litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
					HibernateTemplateEx.getInstance().update(litigaCase);
					errorCase.add(litigaCase);
					
				}
				return null;
			}
		});
		return errorCase;
	}

	public void assignAgentCase(AssignBean assignBean, String assignChannel) {
		LitigaCase litigaCase = (LitigaCase)assignBean.getAgentCase();
		litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);
		CaseSumNew caseSum = assignBean.getCaseSum();
		litigaCase.setPlacDate(DateUtils.getBusinessDate("0001"));
		
		LitigaDetail litigaDetail = (LitigaDetail)HibernateTemplateEx.getInstance().get(LitigaDetail.class, litigaCase.getCaseId());
		if(litigaDetail == null){
			litigaDetail = new LitigaDetail();
			litigaDetail.setCaseId(litigaCase.getCaseId());
		}
		litigaDetail.setCreateDate(litigaCase.getPlacDate());
		litigaDetail.setCreateUser(litigaCase.getOperator());
		String agentCode = litigaCase.getAgentCode();
		
		AgentInfomation agentInformation = (AgentInfomation)HibernateTemplateEx.getInstance().get(AgentInfomation.class, agentCode);
		
		// 客户要求诉讼编号里包含律所简称
		if(agentInformation!=null && agentInformation.getShortName()!=null){
			agentCode = agentInformation.getShortName();
		}
		else{
			if(agentCode !=null && agentCode.length() > 4){
				agentCode = agentCode.substring(agentCode.length() - 4);
			}
		}
		String seq = DateUtils.format(litigaCase.getPlacDate(), "yyyy-MM")
			+ "-" + agentCode +"-"+ LitigaCaseHelper.getInstance().getLitigaSequence();
		litigaDetail.setLawsuitSn(seq);
		//添加派案时逾期天数
		litigaCase.setAssignOverdueDD(caseSum.getOverdueDD());
		litigaCase.setAssignPerson(assignBean.getCurrentUserId());
		//保存“前手外包律所”
		caseSum.setPrePositionId(litigaCase.getPositionId());
		HibernateTemplateEx.getInstance().update(caseSum);
		HibernateTemplateEx.getInstance().update(litigaCase);
		HibernateTemplateEx.getInstance().saveOrUpdate(litigaDetail);
	}


	public String executeAssignRule(AssignBean assignBean) {
		String taskCategoryId = RuleExecuteHelper.getInstance().calcLitDistCase(assignBean.getCaseSum());
		if(taskCategoryId == null || taskCategoryId.equals(""))
			return null;
		TaskCategory targetCat = assignBean.getTargetTaskCategory(taskCategoryId);
		if(!targetCat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_LITIG)
				||targetCat.getTaskCategoryId().equals(TaskConstant.PRE_LITIGAT_CATEGORY))
			throw Exceptions.code("Task_Category_ERROR").param("["+taskCategoryId+"] is not a litiga category");
		return taskCategoryId;
	}

	public void preAssignAgentCase(AssignBean assignBean, TaskCategory targetCategory, Map<String,String> agentMap) {
		CaseSumNew caseSum = assignBean.getCaseSum();
		LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance()
			.get(LitigaCase.class, caseSum.getCaseId());
		if(litigaCase == null)
			litigaCase = new LitigaCase();
		
		String agentId = agentMap.get(assignBean.getAssignee().getPositionId());
		//litigaCase.setLastAssignedAgentCode(litigaCase.getAgentCode());
		litigaCase.setAgentCode(agentId);
		
		litigaCase.setCaseId(caseSum.getCaseId());
		litigaCase.setContractNo(caseSum.getContractNo());
		litigaCase.setDueDate(assignBean.getDueDate());
		
		litigaCase.setOperator(assignBean.getCurrentUserId());
		litigaCase.setOperatePosition(assignBean.getCurrentPositionId());
		litigaCase.setTaskCategoryId(targetCategory.getTaskCategoryId());
		litigaCase.setTaskId(assignBean.getTask().getTaskId());
		litigaCase.setPlacDate(DateUtils.getBusinessDate("0001"));
		litigaCase.setPositionId(assignBean.getAssignee().getPositionId());
		litigaCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_PRE);
		litigaCase.setUserId(assignBean.getAssignee().getUserId());
		HibernateTemplateEx.getInstance().saveOrUpdate(litigaCase);
		
	}

}
