package net.atos.wcs.litiga.web;
/**
 * 诉讼外包延案
 */
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.proc.WfTrace;
import net.atos.wcs.litiga.helper.LitigaCaseHandler;
import net.atos.wcs.litiga.helper.LitigaCaseHelper;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.services.PositionHandler;

public class LitigaCaseDeferWebAction extends QueryWebAction {
	private static final String LITI_DEFER_CHECK = "LITI_DEFER_CHECK";
	private static final String LITI_DEFER_APPROVE = "LITI_DEFER_APPROVE";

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
		setTransientVar("onWayMap", this.searchOnWayCaseIdMap());
		return success();
	}

	
	public Object actDefer(){
		Date deferDate = request("ProlongDT").dateValue();
		String currUserId = this.getUserId();
		String positionId = this.getPositionId();

		List<String> caseList=getCaseIdList();
		
		LitigaCaseHelper.getInstance().batchLitigaTaskDefer(caseList, currUserId, positionId,deferDate);
		
		return this.actView();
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
			if(fromSql.indexOf("LitigaCase")!=-1){
				fromSql="select "+tableAlias.get("LitigaCase")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				caseList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:LitigaCase").param(fromSql);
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

	/**
	 * 检索“已申请延案且未完成审批”的案件号
	 * @return
	 */
	private Map searchOnWayCaseIdMap(){
		SQL sql = SQL.begin().sql("SELECT CASE_ID FROM WF_PROC_INST WHERE PROC_DEF_KEY = ? AND STATUS = ?", ProcConstraint.LITIGA_DEFER,ProcConstraint.PROC_ALIVE).end();
		List onWayCaseIds = JdbcTemplateEx.getInstance().find(sql);
		Map onWayMap = new HashMap();
		Map tempMap = null;
		for(int i=0; i<onWayCaseIds.size(); i++){
			tempMap = (Map)onWayCaseIds.get(i);
			onWayMap.put(tempMap.get("CASE_ID").toString(), "exit");
		}
		return onWayMap;
	}


	public Object actCheckDefer(){
		this.setTransientVar("ajaxString","Y");
		List<String> caseIdList=getCaseIdList();
		if(caseIdList==null || caseIdList.size()==0){
			this.setTransientVar("ajaxString","Z");//不存在“可申请延案”的合同
		}

		return success();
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

		List userList = PositionHandler.getInstance().findUsersByPosition(SysParamHandler.getInstance().getParamValue(LITI_DEFER_CHECK));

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
			final String title = "关于["+ contractMap.get("BUSINESS_PARTNER_NME").toString() +"]诉讼延案的申请";
			final String comments = request("deferReason").stringValue();
			final String approver = request("approver").stringValue();
			final String approverPosition = SysParamHandler.getInstance().getParamValue(LITI_DEFER_CHECK);
			final String deferDate = request("deferDate").stringValue();
			final String applyPosition = this.getPositionId();

			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

				public Object doInHibernate(Session session) throws HibernateException {
					ProcessRuntimeService.getInstance()
							.startProcessForDefer(ProcConstraint.LITIGA_DEFER, caseId, contractNo, currUserId, title, comments, approver, approverPosition, deferDate, applyPosition);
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
			List userList = PositionHandler.getInstance().findUsersByPosition(SysParamHandler.getInstance().getParamValue(LITI_DEFER_APPROVE));
			this.setTransientVar("userList", userList);
		}else{//审批环节

		}

		return finish();
	}


	public Object actApprove() throws Exception{
		final String procId = request("procInstId").stringValue();
		final String approver = request("approver").stringValue();
		final String approvePosition = SysParamHandler.getInstance().getParamValue(LITI_DEFER_APPROVE);
		final String comments = request("comments").stringValue();
		final String currUser = this.getUserId();

		SQL statusSql = SQL.begin().sql("SELECT c.STATUS FROM PM_LITIGA_CASE c,WF_PROC_INST i WHERE c.CASE_ID = i.CASE_ID AND i.PROC_INST_ID =?",procId).end();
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
						SQL memoSql = SQL.begin().sql("SELECT MEMO FROM WF_TRACE WHERE PROC_INST_ID = ? AND NODE_DEF_KEY = 'APPLY-LITIGA-DEFER' ",procId).end();
						List memoRs = JdbcTemplateEx.getInstance().find(memoSql);
						final String positionId = ((Map)memoRs.get(0)).get("MEMO").toString();
						List<String> caseList=new ArrayList<String>();
						caseList.add(procInst.getCaseId());

						LitigaCaseHelper.getInstance().batchLitigaTaskDefer(caseList, currUserId, positionId,deferDate);
					}else{
					}
					return null;
				}
			});
		}else{//异常情况：已不在外包
			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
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
			trace.setMemo("合同已不处于外包诉讼状态，自动取消");
			trace.setTraceId(UUID.randomUUID().toString().replaceAll("-", ""));

			HibernateTemplateEx.getInstance().save(trace);
		}

		this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=LitiDeferQuery");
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

		this.setTransientVar("redirect","base/wf/procinstlist_defer.jsp?objectName=ProcessInstDefer&objectEvent=LitiDeferQuery");
		return finish();
	}
}
