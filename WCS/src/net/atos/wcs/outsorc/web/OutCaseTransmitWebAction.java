package net.atos.wcs.outsorc.web;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.outsorc.helper.OutCaseHandler;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.web.QueryWebAction;

public class OutCaseTransmitWebAction extends QueryWebAction {
	private OutCaseHandler outCaseHandler;
	
	public Object actView() {
		super.actView();
		String csArea = outCaseHandler.csUserManagerArea(this.getUserId(),this.getPositionId());
		setTransientVar("csArea", csArea);
		
		setTransientVar("userId", this.getUserId());
		setTransientVar("positionId", this.getPositionId());
		return success();
	}
	
	
	public Object actDoQuery(){
		super.actDoQuery();
		
		
		return success();
	}
	
	public Object actTaskTypes(){
		List list = outCaseHandler.getTransmitTaskTypeList();
		StringBuilder cateArray = null;
		if(list!=null && list.size()>0){
			cateArray = new StringBuilder("[");
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String taskTypeId = map.get("taskTypeId")+"";
				String taskTypeName = map.get("taskTypeName")+"";
				String categoryId = map.get("categoryId")+"";
				cateArray.append("{\"taskTypeId\" : \"" + taskTypeId + "\",\"categoryId\" : \"" + categoryId + "\", \"taskTypeName\" : \"" + taskTypeName + "\"},");
			}
			cateArray.deleteCharAt(cateArray.length() - 1).append("]");
		}
		setTransientVar("ajaxString",cateArray);
		return finish();
	}
	
	public Object actAgentPosition(){
		List list = EnumLoader.getInstance().loadByName("agentInfoPosition").getData();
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
	
	public Object actDoQueryPlacType(){
		super.actDoQuery();
		List outTypeModifySerch = EnumLoader.getInstance().loadByName("outTypeList").getData();
		setTransientVar("outTypeModifySerch", outTypeModifySerch);
		return success();
	}
	public Object actPageMoveNext(){
		List outTypeModifySerch = EnumLoader.getInstance().loadByName("outTypeList").getData();
		setTransientVar("outTypeModifySerch", outTypeModifySerch);
		return super.actPageMoveNext();
	}
	public Object actPageMovePrev(){
		List outTypeModifySerch = EnumLoader.getInstance().loadByName("outTypeList").getData();
		setTransientVar("outTypeModifySerch", outTypeModifySerch);
		return super.actPageMovePrev();
	}
	public Object actPageMoveTo(){
		List outTypeModifySerch = EnumLoader.getInstance().loadByName("outTypeList").getData();
		setTransientVar("outTypeModifySerch", outTypeModifySerch);
		return super.actPageMoveTo();
	}
	public List<String> getCaseIdList(){

		String selectAll=request("selectAll").stringValue();
		String caseIds=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		List<String> caseList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			caseIds=this.request("sendData").stringValue();
			if(caseIds!=null){
				caseList=Arrays.asList(caseIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		return caseList;
		
	}
	
	public Object actCheckTransmit(){
		String selectAll=request("selectAll").stringValue();
		String positionId=request("positionId").stringValue();
		String taskIds=this.request("sendData").stringValue();
		String agentId=positionId.split(":")[1];
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".taskId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				taskList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<String> it=taskList.iterator();it.hasNext();){
			String taskId = (String) it.next();
			RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			String caseId=task.getCaseId();
			OutsourceCase osc = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId); //(OutsourceCase) EntityManager.get(OutsourceCase.class, caseId);
			CaseSumNew caseSum = (CaseSumNew) EntityManager.get(CaseSumNew.class, caseId);
			AgentInfomation ai = (AgentInfomation) EntityManager.get(AgentInfomation.class, agentId);
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(osc.getDueDate().compareTo(ai.getPartnerStartDate())<0||osc.getDueDate().compareTo(ai.getPartnerEndDate())>0){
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
	
	public Object actTransmit(){
		String selectAll=request("selectAll").stringValue();
		String taskTypeId=request("taskTypeId").stringValue();
		String positionId=request("positionId").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		String currUserId = this.getUserId();
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".taskId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				taskList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		
		outCaseHandler.batchOutTaskTransmit(taskList, currUserId, positionId,taskTypeId);
		
		return this.actView();
	}
	public Object actSmeTransmit(){
		String selectAll=request("selectAll").stringValue();
		String taskTypeId=request("taskTypeId").stringValue();
		String positionId=request("positionId").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		String currUserId = this.getUserId();
		List<String> caseIdList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			String caseId=this.request("sendData").stringValue();
			if(caseId!=null){
				caseIdList=Arrays.asList(caseId.split(";"));
			}
		}else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select distinct "+tableAlias.get("OutsourceCase")+".caseId "+fromSql;
				int i  = fromSql.indexOf("order by");
				if(i>0){
					fromSql = fromSql.substring(0,i);
				}
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseIdList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		
		outCaseHandler.batchOutTaskTransmitSME(caseIdList, currUserId, positionId,taskTypeId);
		
		return this.actView();
	}
	public Object actSmeModifyType(){
		String selectAll=request("selectAll").stringValue();
		String placType=request("placType").stringValue();
		String currUserId = this.getUserId();
		List<String> contractNoList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			String contractNos=this.request("sendData").stringValue();
			if(contractNos!=null){
				contractNoList=Arrays.asList(contractNos.split(";"));
			}
		}else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".contractNo "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				contractNoList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			} else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		try {
			outCaseHandler.batchOutTypeModifySME(contractNoList, currUserId, placType);
		} catch (Exception e) {
			logger.error("修改异常"+e.getMessage(),e);
		}
		return this.actView();
	}
	public Object actModifyType(){
		String selectAll=request("selectAll").stringValue();
		String placType=request("placType").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		String currUserId = this.getUserId();
		List<String> caseIdList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				caseIdList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("OutsourceCase")!=-1){
				fromSql="select "+tableAlias.get("OutsourceCase")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseIdList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		
		try {
			outCaseHandler.batchOutTypeModify(caseIdList, currUserId, placType);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return this.actView();
	}
	
	public OutCaseHandler getOutCaseHandler() {
		return outCaseHandler;
	}

	public void setOutCaseHandler(OutCaseHandler outCaseHandler) {
		this.outCaseHandler = outCaseHandler;
	}
}
