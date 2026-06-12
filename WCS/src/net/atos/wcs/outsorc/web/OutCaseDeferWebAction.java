package net.atos.wcs.outsorc.web;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.proc.WfTrace;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutCaseHandler;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.services.PositionHandler;

public class OutCaseDeferWebAction  extends QueryWebAction {
	private OutCaseHandler outCaseHandler;
	private static final String OUT_DEFER_CHECK = "OUT_DEFER_CHECK";
	private static final String OUT_DEFER_APPROVE = "OUT_DEFER_APPROVE";

	public Object actView() {
		super.actView();
		String csArea = outCaseHandler.csUserManagerArea(this.getUserId(),this.getPositionId());
		setTransientVar("csArea", csArea);
		
		setTransientVar("userId", this.getUserId());
		setTransientVar("positionId", this.getPositionId());
		return success();
	}
	
	public Object actCheckDefer(){
		List<String> caseIdList=getCaseIdList();
		Date deferDate = request("ProlongDT").dateValue();
		//caseIdList 需要延案的案件 
		SqlBuilder sb = SQL.begin().sql("select cs, oc, ai from CaseSumNew cs, OutsourceCase oc,AgentInfomation ai where cs.caseId=oc.caseId and ai.positionId=oc.positionId")		
				.sql(" and oc.caseId").in(caseIdList.toArray());
		SQL sql = sb.end();
		
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<?> it=caseList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			CaseSumNew caseSum = (CaseSumNew)o[0];
			OutsourceCase osc = (OutsourceCase)o[1];
			AgentInfomation  ai= (AgentInfomation)o[2];
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(deferDate.compareTo(ai.getPartnerStartDate())<0||deferDate.compareTo(ai.getPartnerEndDate())>0){
				checkResult.append(caseSum.getContractNo()+";");
			}
		}
		
		if(checkResult.toString().equals("以下合同号：")){//如果没有在合同有效外派案的
			this.setTransientVar("ajaxString","Y");
			if(caseIdList==null || caseIdList.size()==0){
				this.setTransientVar("ajaxString","Z");//不存在“可申请延案”的合同
			}
		}else{
			this.setTransientVar("ajaxString", checkResult.toString()+"退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
		}
		return success();
	}
	
	public List<String> getCaseIdList(){
		String selectAll=request("selectAll").stringValue();

		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		List<String> caseList=null;
		List<String> returnCaseList = new ArrayList<String>();
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			String caseIds=this.request("sendData").stringValue();
			if(caseIds!=null){
				returnCaseList=Arrays.asList(caseIds.split(";"));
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
			Map onWayMap = this.searchOnWayCaseIdMap();
			for(int i=0; i<caseList.size(); i++){
				if(!onWayMap.containsKey(caseList.get(i))){
					returnCaseList.add(caseList.get(i));
				}
			}
			caseList.clear();
		}
		return returnCaseList;
		
	}
	public Object actDefer(){
		Date deferDate = request("ProlongDT").dateValue();
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();
		
		List<String> caseList=getCaseIdList();
		
		outCaseHandler.batchOutTaskDefer(caseList, currUserId, positionId,deferDate);
		
		return this.actView();
	}
	public Object actDeferSME(){
		Date deferDate = request("ProlongDT").dateValue();
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();
		String selectAll=request("selectAll").stringValue();
		//	String contractNos=this.request("sendData").stringValue();
			
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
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
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		outCaseHandler.batchOutTaskDeferSME(contractNoList, currUserId, positionId,deferDate);
		
		return this.actView();
	}
	
	public Object actOutQuitCaseSME(){
		String selectAll=request("selectAll").stringValue();
	//	String contractNos=this.request("sendData").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();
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
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:OutsourceCase").param(fromSql);
			}
		}
		try{
			outCaseHandler.batchOutTaskQuitSME(contractNoList, currUserId, positionId,OutCaseHandler.COLLECTION_CODE_USER_QUIT);
		}catch (Exception e) {
			throw Exceptions.code(e.getMessage());
		}
		
		
		return this.actView();
	}
	
	public Object actOutQuitCase() throws Exception{
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
			}
		}else{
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
		try{
			outCaseHandler.batchOutTaskQuit(taskList, currUserId, positionId,OutCaseHandler.COLLECTION_CODE_USER_QUIT);
		}catch (Exception e) {
			throw Exceptions.code(e.getMessage());
		}
		
		
		return this.actView();
	}
	
	public OutCaseHandler getOutCaseHandler() {
		return outCaseHandler;
	}

	public void setOutCaseHandler(OutCaseHandler outCaseHandler) {
		this.outCaseHandler = outCaseHandler;
	}

	/**
	 * 检索“已申请延案且未完成审批”的案件号
	 * @return
	 */
	private Map searchOnWayCaseIdMap(){
		SQL sql = SQL.begin().sql("SELECT CASE_ID FROM WF_PROC_INST WHERE PROC_DEF_KEY = ? AND STATUS = ?",ProcConstraint.OUTSOURCE_DEFER,ProcConstraint.PROC_ALIVE).end();
		List onWayCaseIds = JdbcTemplateEx.getInstance().find(sql);
		Map onWayMap = new HashMap();
		Map tempMap = null;
		for(int i=0; i<onWayCaseIds.size(); i++){
			tempMap = (Map)onWayCaseIds.get(i);
			onWayMap.put(tempMap.get("CASE_ID").toString(), "exit");
		}
		return onWayMap;
	}

	public Object actDoQuery(){
		setTransientVar("onWayMap", this.searchOnWayCaseIdMap());
		Map paramMap = getRequest().getParameterMap();
		if(!this.getPositionId().equals(request("VALUE_CsUserArea.id.positionId").stringValue())){
			Exception ex = new Exception("禁止越权访问!");
			getRequest().setAttribute("ex", ex);
			return forward("/base/error.jsp");
		}

		return super.actDoQuery();
	}

	public Object actPreApply() throws Exception{
		String deferDate = request("ProlongDT").stringValue();
		List<String> caseList=getCaseIdList();
		StringBuffer sb = new StringBuffer();
		for(int i=0; i<caseList.size(); i++){
			if(i > 0){
				sb.append(",");
			}
			sb.append(caseList.get(i));
		}

		List userList = PositionHandler.getInstance().findUsersByPosition(SysParamHandler.getInstance().getParamValue(OUT_DEFER_CHECK));

		getHttpSession().setAttribute("caseIds",sb.toString());
		setTransientVar("userList", userList);
		setTransientVar("deferDate",deferDate);
		setTransientVar("applyUserId",this.getUserId());
		setTransientVar("applyPositionId",this.getPositionId());

		return finish();
	}

	public Object actApply() throws Exception{
		String caseIds = getHttpSession().getAttribute("caseIds").toString();
		caseIds = "'" + caseIds.replaceAll(",","','") + "'";

		SQL sql = SQL.begin().sql("SELECT CASE_ID ,CONTRACT_NO ,BUSINESS_PARTNER_NME FROM CM_CASE_SUM WHERE CASE_ID IN ("+caseIds+")").end();
		List contractList = JdbcTemplateEx.getInstance().find(sql);
		Map contractMap = null;
		for(int i=0; i<contractList.size(); i++){
			contractMap = (Map)contractList.get(i);

			final String caseId = contractMap.get("CASE_ID").toString();
			final String contractNo = contractMap.get("CONTRACT_NO").toString();
			final String currUserId = this.getUserId();
			final String title = "关于["+ contractMap.get("BUSINESS_PARTNER_NME").toString() +"]外包延案的申请";
			final String comments = request("deferReason").stringValue();
			final String approver = request("approver").stringValue();
			final String approverPosition = SysParamHandler.getInstance().getParamValue(OUT_DEFER_CHECK);
			final String deferDate = request("deferDate").stringValue();
			final String applyPosition = this.getPositionId();

			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

				public Object doInHibernate(Session session) throws HibernateException {
					ProcessRuntimeService.getInstance()
							.startProcessForDefer(ProcConstraint.OUTSOURCE_DEFER, caseId, contractNo, currUserId, title, comments, approver, approverPosition, deferDate, applyPosition);
					return null;
				}
			});
		}

		this.setTransientVar("type", "saved");
		return finish();
	}

	public Object actPreApprove() throws Exception{
		String procId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		this.setTransientVar("procInst", procInst);

		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procId);
		this.setTransientVar("traceList", traceList);

		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
		if("Check".equals(currNode.getNodeDefNameEn())){//复核环节
			this.setTransientVar("isCheck", "Y");
			List userList = PositionHandler.getInstance().findUsersByPosition(SysParamHandler.getInstance().getParamValue(OUT_DEFER_APPROVE));
			this.setTransientVar("userList", userList);
		}else{//审批环节

		}

		return finish();
	}

	public synchronized Object actApprove() throws Exception{
		final String procId = request("procInstId").stringValue();
		final String approver = request("approver").stringValue();
		final String approvePosition = SysParamHandler.getInstance().getParamValue(OUT_DEFER_APPROVE);
		final String comments = request("comments").stringValue();
		final String currUser = this.getUserId();

		//校验重复提交
		/*复核
			新进		--当前节点是“复核”，审批件status=0，inst_result=空
			重复
				拒绝	--当前节点是“复核”，审批件status=1，inst_result=1
				通过	--当前节点是“审批”，审批件status=0，inst_result=空
		审批
			新进		--当前节点是“审批”，审批件status=0，inst_result=空
			重复
				拒绝	--当前节点是“审批”，审批件status=1，inst_result=1
				通过	--当前节点是“审批”，审批件status=1，inst_result=0*/
		final String isCheck = request("isCheck").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		if("Y".equals(isCheck)){
			if(!("CHECK-OUTSOC-DEFER".equals(procInst.getCurrNodeDefKey()) &&  "0".equals(procInst.getStatus()) && StringUtils.isBlank(procInst.getInstResult()))){
				this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery");
				return finish();
			}
		}else{
			if("1".equals(procInst.getStatus())){
				this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery");
				return finish();
			}
		}


		SQL statusSql = SQL.begin().sql("SELECT c.STATUS FROM PM_OUTSOURCE_CASE c,WF_PROC_INST i WHERE c.CASE_ID = i.CASE_ID AND i.PROC_INST_ID =?",procId).end();
		List statusRs = JdbcTemplateEx.getInstance().find(statusSql);
		final String status = ((Map)statusRs.get(0)).get("STATUS").toString();

		if(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING.equals(status)){//正常情况：还在外包中
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

				@Override
				public Object doInHibernate(Session session) throws HibernateException {
					boolean status = ProcessRuntimeService.getInstance().approveWaive(procId, approver, comments,approvePosition, "Y", currUser);
					if(status){
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
						WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
						Date parseDate = null;
						try{
							parseDate = sdf.parse(procInst.getMemo());
						}catch (Exception e){
							logger.info("defer approve prase date exception,contractNo=" + procInst.getContractNo() + ",memo=" + procInst.getMemo());
							throw Exceptions.code(e.getMessage());
						}
						final Date deferDate = parseDate;
						final String currUserId = procInst.getApplyMan();
						SQL memoSql = SQL.begin().sql("SELECT MEMO FROM WF_TRACE WHERE PROC_INST_ID = ? AND NODE_DEF_KEY = 'APPLY-OUTSOC-DEFER' ",procId).end();
						List memoRs = JdbcTemplateEx.getInstance().find(memoSql);
						final String positionId = ((Map)memoRs.get(0)).get("MEMO").toString();
						List<String> caseList=new ArrayList<String>();
						caseList.add(procInst.getCaseId());

						outCaseHandler.batchOutTaskDefer(caseList, currUserId, positionId,deferDate);
					}else{
					}
					return null;
				}
			});
		}else{//异常情况：已不在外包
//			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
			procInst.setStatus(ProcConstraint.PROC_CANCEL);
			HibernateTemplateEx.getInstance().save(procInst);

			NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			WfTrace trace = new WfTrace();
			trace.setCaseId(procInst.getCaseId());
			trace.setComments(comments);
			trace.setHandleResult(ProcConstraint.APPROVED);
			trace.setHandleTime(new Timestamp(Calendar.getInstance().getTimeInMillis()));
			trace.setHandleUser(currUser);
			trace.setNodeDefKey(currNode.getNodeDefKey());
			trace.setNodeDefName(currNode.getNodeDefNameCn());
			trace.setProcInstId(procId);
			trace.setMemo("合同已不处于外包状态，自动取消");
			trace.setTraceId(UUID.randomUUID().toString().replaceAll("-", ""));

			HibernateTemplateEx.getInstance().save(trace);
		}

		this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery");
		return finish();
	}

	public Object actReject(){
		final String currUser = this.getUserId();
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				return null;
			}
		});

		this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=OutDeferQuery");
		return finish();
	}
}
