package net.atos.wcs.litiga.web;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.litiga.helper.LitigaCaseHandler;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.services.PositionHandler;

public class LitigaCaseQuitWebAction extends QueryWebAction {
	
	public Object actView() {
		super.actView();
		String positionId = this.getPositionId();
		String csArea = LitigaCaseHandler.getInstance().csUserManagerArea(this.getUserId(),positionId);
		setTransientVar("csArea", csArea);
		
		setTransientVar("userId", this.getUserId());
		setTransientVar("positionId", this.getPositionId());
		return success();
	}
	
	public Object actDoQuery(){
		super.actDoQuery();
		List agentList = EnumLoader.getInstance()
				.loadByName("List", "agentList").getData();
		Map<String,String> agentMap=new HashMap<String, String>();
		for(Iterator it=agentList.iterator();it.hasNext();){
			Map map=(Map) it.next();
			String id=map.get("ID").toString();
			String name=map.get("VALUE").toString();
			agentMap.put(id, name);
		}
		setTransientVar("agentMap", agentMap);
		return success();
	}

	
	public Object actPreApplyCloseLiti() throws Exception{
		String caseId=request("caseId").stringValue();
		CaseSumNew caseSum =(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String positionId=SysParamHandler.getInstance().getParamValue("POS_ID_LITI_CLOSE"); 
		List userList = PositionHandler.getInstance().findUsersByPosition(positionId);
		
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", caseSum.getContractNo());
		this.setTransientVar("userList", userList);
		
		SQL sql=SQL.begin().sql("select wpi.status from wf_proc_inst wpi where wpi.status = '0' and  wpi.case_id=? ",caseId)
				.sql(" and wpi.proc_def_key = ?" ,ProcConstraint.LITIGA_CLOSE).end();
		Map<String,Object> map=JdbcTemplateEx.getInstance().findFirst(sql);
		
		boolean hasApplied=false;
		if(map!=null){
			String status=map.get("status").toString();
			if(status.equals("0")){
				hasApplied=true;
			}
		}
		
		this.setTransientVar("hasApplied",hasApplied );
		
		return success();
	}
	
	public Object actApplyCloseLiti() throws Exception{
		
		String caseId=request("caseId").stringValue();
		SQL sql=SQL.begin().sql("select wpi.status from wf_proc_inst wpi where wpi.status = '0' and  wpi.case_id=? ",caseId)
				.sql(" and wpi.proc_def_key = ?" ,ProcConstraint.LITIGA_CLOSE).end();
		Map<String,Object> map=JdbcTemplateEx.getInstance().findFirst(sql);
		
		if(map!=null&&!map.isEmpty()){
			this.setTransientVar("type", "hasApplied");
		}else{
			final CaseSumNew caseSum=(CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			final String title = "关于关闭诉讼案件["+caseSum.getContractNo()+" "+caseSum.getBpMain().getBusinessPartnerNme()+"]的申请";
			final String reason = request("reason").stringValue();
			final String approverPositionId = SysParamHandler.getInstance().getParamValue("POS_ID_LITI_CLOSE"); 
			final String approver = request("approver").stringValue();
			
			final String memo = request("memo").stringValue();//备注
			
			final String currUserId = this.getUserId();
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
				public Object doInHibernate(Session session) throws HibernateException {
					ProcessRuntimeService.getInstance()
						.startProcess(ProcConstraint.LITIGA_CLOSE, caseSum, currUserId, title, reason,approver,approverPositionId,memo);
					return null;
				}
			});				
			
			this.setTransientVar("type", "saved");
		}
		return finish();
	}
	
	public Object actPreApprLitiClose() throws Exception{
		String procId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		this.setTransientVar("procInst", procInst);
		
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procId);
		this.setTransientVar("traceList", traceList);
		
		
		return finish();
	}
	
	public Object actApprove() throws Exception{
		String caseId = request("caseId").stringValue();
		String procInstId = request("procInstId").stringValue();
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();

		String comments = request("ApprovalMemo").stringValue();
		
		SQL sql=SQL.begin().sql("select t.task_id taskId from th_ru_task t where t.task_category_id in " +
				"(select ttc.task_category_id from th_task_category ttc where ttc.case_type_id='LITIG_COLL') and t.closed_time is null and t.case_id=?",caseId).end();
		//String taskId = (String) JdbcTemplateEx.getInstance().findFirst(sql).get("taskId");
		List taksList = JdbcTemplateEx.getInstance().find(sql);
		String taskId="";
	    if (taksList==null || taksList.size()==0){
	    	taskId="";
	    }else{
	    	Map map =(Map) taksList.get(0);
	    	taskId=map.get("taskId")+"";
	    }
		try{
			
			LitigaCaseHandler.getInstance().doClose(procInstId,currUserId,taskId,positionId,comments);
			
		}catch (Exception e) {
			throw Exceptions.code(e.getMessage().trim());
		}
		
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	
	public Object actReject(){
		final String procInstId = request("procInstId").stringValue();
		final String currUser = this.getUserId();
		final String comments = request("ApprovalMemo").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				return null;
			}
		});
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	
	public Object actLitigaCaseQuit() throws Exception{
		String fromTask = request("fromTask").stringValue();
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		if(fromTask != null && "Y".equals(fromTask)){
			taskIds = request("taskId").stringValue()+";";
			RuTask task = (RuTask) EntityManager.get(RuTask.class, request("taskId").stringValue());
			setTransientVar("categoryCode", task == null ? "" : task.getTaskCategoryId());
			
		}
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			if(fromTask != null && "Y".equals(fromTask)){
				taskIds = request("taskId").stringValue()+";";
			}else{
				taskIds=this.request("sendData").stringValue();
			}
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
			}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);
			
			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("LitigaCase")!=-1){
				fromSql="select "+tableAlias.get("LitigaCase")+".taskId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				taskList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		try{
		LitigaCaseHandler.getInstance().batchLitigaQuit(taskList, currUserId, positionId);
		}catch (Exception e) {
			throw Exceptions.code(e.getMessage());
			
		}
		if(fromTask != null && "Y".equals(fromTask)){
			
			return success();
		}else{
			return this.actView();
		}
		
		
		//return new TaskManagerWebAction().actQueryTaskList();
	}
	
}
