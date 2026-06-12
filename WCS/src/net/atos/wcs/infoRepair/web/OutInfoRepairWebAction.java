package net.atos.wcs.infoRepair.web;

import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.infoRepair.service.OutInfRepairHandler;
import net.atos.wcs.task.helper.TaskHelper;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.functions.query.web.QueryWebAction;

public class OutInfoRepairWebAction extends QueryWebAction {
	OutInfRepairHandler outInfRepairHandler;
	
	public OutInfRepairHandler getOutInfRepairHandler() {
		return outInfRepairHandler;
	}

	public void setOutInfRepairHandler(OutInfRepairHandler outInfRepairHandler) {
		this.outInfRepairHandler = outInfRepairHandler;
	}

	public Object actView() {
		super.actView();
		String csArea = outInfRepairHandler.csUserManagerArea(this.getUserId(),this.getPositionId());
		setTransientVar("csArea", csArea);
		
		setTransientVar("userId", this.getUserId());
		setTransientVar("positionId", this.getPositionId());
		return success();
	}
	
	public Object actAgentPosition(){
		List list = EnumLoader.getInstance().loadByName("infRepairAgentInfoPosition").getData();
		StringBuilder cateArray = null;
		if(list!=null && list.size()>0){
			cateArray = new StringBuilder("[");
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String id = map.get("id")+"";
				String agent_id = map.get("agent_id")+"";
				String value = map.get("value")+"";
				cateArray.append("{\"id\" : \"" + id + "\",\"agent_id\" : \"" + agent_id + "\", \"value\" : \"" + value + "\"},");
			}
			cateArray.deleteCharAt(cateArray.length() - 1).append("]");
		}
		setTransientVar("ajaxString",cateArray);
		return finish();
	}
	public Object actCheckTransfer(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		String taskCategoryId = "PRE_OUTINF";
		
		String targetCategoryId = "OUTINF_REP";
		String positionInfo = request("positionId").stringValue();
		
		Date dueTime = request("ProlongDT").dateValue();
		
		String agentId = positionInfo.substring(positionInfo.indexOf(":")+1,positionInfo.length());
		
		TaskCategory taskCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		String casetypeid=taskCategory.getCaseTypeId();
		TaskCategory targetCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, targetCategoryId);
		String targetCasetypeid=targetCategory.getCaseTypeId();
		String isSameCasetype="N";
		if(casetypeid.equals(targetCasetypeid)){//判断转的队列与当前队列是否在同一阶段，如果同一级阶段则表示"Y",不同阶段为"N".
			isSameCasetype="Y";
		}
		
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				SQL sql = SQL.begin().sql("select o.taskId from RuTask o where o.taskId ").in(taskList).end();
				taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
				}
		}else{
			String subSql="select o.taskId from RuTask o  where o.taskCategoryId='"+taskCategoryId+"' and o.closedTime is null";
			SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId in ("+subSql+")").end();
			taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		}
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<String> it=taskList.iterator();it.hasNext();){
			String taskId = (String) it.next();
			RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			String caseId=task.getCaseId();
			CaseSumNew caseSum = (CaseSumNew) EntityManager.get(CaseSumNew.class, caseId);
			AgentInfomation ai = (AgentInfomation) EntityManager.get(AgentInfomation.class, agentId);
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(dueTime.compareTo(ai.getPartnerStartDate())<0||dueTime.compareTo(ai.getPartnerEndDate())>0){
				checkResult.append(caseSum.getContractNo()+";");
			}
		}
		
		if(checkResult.toString().equals("以下合同号：")){//如果没有在合同有效外派案的
			this.setTransientVar("ajaxString","Y");
		}
		else{
			this.setTransientVar("ajaxString", checkResult.toString()+"退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
		}
		return success();
		
	}
	public Object actTransfer(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		String taskCategoryId = "PRE_OUTINF";
		
		String targetCategoryId = "OUTINF_REP";
		String positionInfo = request("positionId").stringValue();
		
		Date dueTime = this.request("ProlongDT").dateValue();
		
		String positionId = positionInfo.substring(0, positionInfo.indexOf(":"));
		
		TaskCategory taskCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		String casetypeid=taskCategory.getCaseTypeId();
		TaskCategory targetCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, targetCategoryId);
		String targetCasetypeid=targetCategory.getCaseTypeId();
		String isSameCasetype="N";
		if(casetypeid.equals(targetCasetypeid)){//判断转的队列与当前队列是否在同一阶段，如果同一级阶段则表示"Y",不同阶段为"N".
			isSameCasetype="Y";
		}
		
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId ").in(taskList).end();
				taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
				}
		}else{
			String subSql="select o.taskId from RuTask o  where o.taskCategoryId='"+taskCategoryId+"' and o.closedTime is null";
			SQL sql = SQL.begin().sql("select o from RuTask o where o.taskId in ("+subSql+")").end();
			taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		}
		
		TaskHelper.batchTransferCategory(taskList,isSameCasetype, targetCategoryId, this.getUserId(), positionId, null,dueTime);
		return this.actView();
		
	}
}
