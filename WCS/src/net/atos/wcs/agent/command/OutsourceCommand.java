package net.atos.wcs.agent.command;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AssignBean;
import net.atos.wcs.agent.IAgentCommand;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.agentcommission.AgentCommissionInfo;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.rule.help.RuleExecuteHelper;
import net.atos.wcs.task.TaskConstant;

public class OutsourceCommand implements IAgentCommand{

	public void preAssignAgentCase(AssignBean assignBean, TaskCategory targetCategory,Map<String,String> agentMap) {
		String placType = RuleExecuteHelper.getInstance().calcOutTypeTask(assignBean.getCaseSum());
		if(placType == null || placType.equals(""))
			throw Exceptions.code("AGENT_TYPE_EMPTY");
		List list = ContractSumHander.getInstance().getNotAssgineContractSum(assignBean.getCaseSum().getCaseId());
		if(list!=null){
			for (Object object : list) {
				
				OutsourceCase outCase = createOutsourceCase((ContractSum)object,assignBean.getDueDate(), targetCategory,placType);
				outCase.setTaskId(assignBean.getTask().getTaskId());
				outCase.setOperatePosition(assignBean.getCurrentPositionId());
				outCase.setOperator(assignBean.getCurrentUserId());
				outCase.setPositionId(assignBean.getAssignee().getPositionId());
				outCase.setUserId(assignBean.getAssignee().getUserId());
				String agentId = agentMap.get(assignBean.getAssignee().getPositionId());
				outCase.setAgentCode(agentId);
				outCase.setPlacType(placType);
				
				HibernateTemplateEx.getInstance().saveOrUpdate(outCase);
			}
		}
	}
	

	public List<AbstractAgentCase> handleError(String currUserId) {
		final List<AbstractAgentCase> errorCase = new ArrayList<AbstractAgentCase>();
		
		SQL sql = SQL.begin().sql("select oc from OutsourceCase oc, RuTask t where oc.taskId=t.taskId and oc.operator=?",currUserId)
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is not null").end();
		
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(caseList == null || caseList.size() == 0)
			return errorCase;
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					OutsourceCase outsourceCase = (OutsourceCase)it.next();
					
					outsourceCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
					HibernateTemplateEx.getInstance().update(outsourceCase);
					errorCase.add(outsourceCase);
					
				}
				return null;
			}
		});
		return errorCase;
	}

	public void assignAgentCase(AssignBean assignBean, String assignChannel) {
		OutsourceCase outsourceCase = (OutsourceCase)assignBean.getAgentCase();
		CaseSumNew caseMan = assignBean.getCaseSum();
		ContractSum caseSum =ContractSumHander.getInstance().getContractSumByNo(outsourceCase.getContractNo());
		AgentCommissionInfo info = new AgentCommissionInfo();
		outsourceCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);
		// 更新委外金额
		String placType = outsourceCase.getPlacType();
		BigDecimal ETAmt = new BigDecimal(0);
		OutSourceHelper outSourceHelper=OutSourceHelper.getInstance();
		if(outSourceHelper.getCasePlacAmount(caseSum)!=null){
			ETAmt=outSourceHelper.getCasePlacAmount(caseSum);
		}

		if(placType.equals(OutsourceConstant.PLAC_TYPE_A)){
				outsourceCase.setPlacAmount(ETAmt);
				info.setPlacAmount(outsourceCase.getPlacAmount());
		}else if(placType.equals(OutsourceConstant.PLAC_TYPE_O)){
			outsourceCase.setPlacAmount(caseSum.getTotalOdAmt());
			info.setPlacAmount(outsourceCase.getPlacAmount());
		}else{
			outsourceCase.setPlacAmount(ETAmt);
			/**
			 * 核销后外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（打包本金+打包利息）作为佣金计算基数
			 * 核销前外包收车：外包专员登记收车后，佣金计算取外包派案时案件的（未偿还本金+逾期利息）作为佣金计算基数；
			 */
			BigDecimal placETAmt = new BigDecimal(0);
			placETAmt =outSourceHelper.getPlacETAmt(caseSum);
			if(placETAmt!=null){
				info.setPlacAmount(placETAmt);
			}else{
				info.setPlacAmount(new BigDecimal(0));
			}
		}
		outsourceCase.setPlacDate(DateUtils.getBusinessDate("0001"));
		//添加派案时逾期天数
		outsourceCase.setAssignOverdueDD(caseSum.getOverdueDD());
		//设置外包派案当天的业务日期用于以后排查，因"委案日期"placDate可能会被重置
		outsourceCase.setSysPlacDate(DateUtils.getSysDate());
		/**
		 * 根据规则重置影响外包费率的"派案时逾期天数"和"外包日期"
		 * 规则是：找出该合同在该外包机构下所有历史外包记录，按关闭时间倒叙排列，对比当前外包时间与上一次外包的关闭时间的间隔，在15天内的，就取上一条外包记录的值。
		 * 并且按同样规则对比上条记录与上上条记录的时间间隔，直至不满足条件
		 * 只针对零售合同，sme合同不作重置
		 */
		if("notSme".equals(assignChannel) || "outLit".equals(assignChannel)){
			processSmeOutsourceLogic(outsourceCase);
		}
		outsourceCase.setAssignPerson(assignBean.getCurrentUserId());
		outsourceCase.setAssignM2RiskLevel(caseSum.getRiskLevel());
		outsourceCase.setAssignEtAmt(ETAmt);

		caseSum.setLastHand(outsourceCase.getHand());
		caseMan.setLastHand(outsourceCase.getHand());
		
		info.setTaskCategoryId(outsourceCase.getTaskCategoryId());
		info.setAgentCode(outsourceCase.getAgentCode());
		info.setAssignOverdueDD(outsourceCase.getAssignOverdueDD());
		info.setAssignPerson(outsourceCase.getAssignPerson());
		info.setCaseId(outsourceCase.getCaseId());
		info.setContractNo(outsourceCase.getContractNo());
		info.setPlacDate(outsourceCase.getPlacDate());
		info.setPlacType(outsourceCase.getPlacType());
		info.setPositionId(outsourceCase.getPositionId());
		info.setTaskId(outsourceCase.getTaskId());
		HibernateTemplateEx.getInstance().update(caseSum);
		HibernateTemplateEx.getInstance().update(caseMan);
		HibernateTemplateEx.getInstance().update(outsourceCase);
		HibernateTemplateEx.getInstance().save(info);
	}

	/**
	 * 处理SME外包特殊逻辑
	 * 根据规则重置影响外包费率的"派案时逾期天数"和"外包日期"
	 */
	public static void processSmeOutsourceLogic(OutsourceCase outsourceCase) {
		SQL sql = SQL.begin()
				.sql("SELECT p.PLAC_DATE, t.CLOSED_TIME, p.ASSIGN_OVERDUE_DD ")
				.sql("FROM PM_OUTSOURCE_CASE_HS p ")
				.sql("LEFT JOIN TH_RU_TASK t ON p.TASK_ID = t.TASK_ID ")
				.sql("LEFT JOIN BD_AGENT_INFOMATION b ON p.AGENT_CODE = b.AGENT_ID ")
				.sql("WHERE b.AGENT_TYPE = 'OCA' ")
				.sql("AND t.CLOSED_TIME IS NOT NULL ")
				.sql("AND p.CASE_ID = ? AND p.AGENT_CODE = ? ", outsourceCase.getCaseId(), outsourceCase.getAgentCode())
				.sql("ORDER BY t.CLOSED_TIME DESC")
				.end();

		List<?> historyList = JdbcTemplateEx.getInstance().find(sql);
		Date currentDate = outsourceCase.getPlacDate();

		for (Object obj : historyList) {
			@SuppressWarnings("unchecked")
			Map<String, Object> record = (Map<String, Object>) obj;
			Date closedTime = (Date) record.get("CLOSED_TIME");

			if (compareTime(currentDate, closedTime)) {
				currentDate = (Date) record.get("PLAC_DATE");
				outsourceCase.setPlacDate(currentDate);
				outsourceCase.setAssignOverdueDD(Integer.parseInt(String.valueOf(record.get("ASSIGN_OVERDUE_DD"))));
			} else {
				break;
			}
		}
	}

	/**
	 * 比较两个日期的时间差是否在15天以内
	 * @param now 当前日期
	 * @param before 比较的历史日期
	 * @return true:时间差的绝对值在15天以内; false:时间差超过15天或日期参数为空
	 */
	private static boolean compareTime(Date now, Date before){
		// 参数校验,任一日期为空则返回false
		if(now == null || before == null) {
			return false;
		}
		
		boolean result = false;
		//两个时间的时间差毫秒数(允许为负数)
		long diffInMillies = now.getTime() - before.getTime();
		//15天的时间差毫秒数
		long time15 = TimeUnit.DAYS.toMillis(15);

		// 比较时间差是否小于或等于15天
		if (diffInMillies <= time15) {
			result = true;
		}

		return result;
	}

	public String executeAssignRule(AssignBean assignBean) {
		String taskCategoryId = RuleExecuteHelper.getInstance().calcOutDistCase(assignBean.getCaseSum());
		if(taskCategoryId == null || taskCategoryId.equals(""))
			return null;
		TaskCategory targetCat = assignBean.getTargetTaskCategory(taskCategoryId);
		if(!targetCat.getCaseTypeId().equals(TaskConstant.CASE_TYPE_OUTSRC)
				||(targetCat.getTaskCategoryId().equals(TaskConstant.PRE_OUTSOURCE_CATEGORY)))
			throw Exceptions.code("Task_Category_ERROR").param("["+taskCategoryId+"] is not an outscourcing category");
		
		return taskCategoryId;
	}
	
	private OutsourceCase createOutsourceCase(ContractSum caseSum, Date dueDate, TaskCategory taskCategory,String placType){
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(caseSum.getContractNo());
		CaseSumNew casesumNew=(CaseSumNew) EntityManager.get(
				CaseSumNew.class, caseSum.getCaseId());
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseSum.getCaseId());
		if(outCase == null)
			outCase= new OutsourceCase();
		outCase.setCaseId(caseSum.getCaseId());
		outCase.setDueDate(dueDate);
		outCase.setContractNo(caseSum.getContractNo());
		outCase.setHand(taskCategory.getHand());
		outCase.setAssignM2RiskLevel(casesumNew.getM2RiskLevel());
		if(outCase.getOutsourceTimes() == null)
			outCase.setOutsourceTimes(0);
		BigDecimal ETAmt = OutSourceHelper.getInstance().getCasePlacAmount(caseSum);
		if(placType.equals(OutsourceConstant.PLAC_TYPE_A)){
				outCase.setPlacAmount(ETAmt);
			
		}else if(placType.equals(OutsourceConstant.PLAC_TYPE_O)){
			outCase.setPlacAmount(caseSum.getTotalOdAmt());
		}else if (placType.equals(OutsourceConstant.PLAC_TYPE_C)){
			 outCase.setPlacAmount(ETAmt);
		}
		else{
			outCase.setPlacAmount(null);
		}
		outCase.setAssignEtAmt(ETAmt);
		outCase.setPlacDate(null);
		outCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_PRE);
		outCase.setTaskCategoryId(taskCategory.getTaskCategoryId());
		//outCase.setLastAssignedAgentId(lastAssignedAgentId);
		
		return outCase;
	}
}
