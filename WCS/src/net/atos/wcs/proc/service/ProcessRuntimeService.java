package net.atos.wcs.proc.service;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.proc.WfTrace;
import net.atos.wcs.proc.ProcConstraint;

public class ProcessRuntimeService {
	private static ProcessRuntimeService _inst;
	private static Object _obj = new Object();
	
	public static ProcessRuntimeService getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new ProcessRuntimeService();
			}
		}
		return _inst;
	}
	
	public Map<String, ProcessDef> getProcDefMap(){
		Map<String, ProcessDef> procDefMap = new HashMap<String, ProcessDef>();
		
		SQL sql = SQL.begin().sql("select o from ProcessDef o").end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		for(Iterator it=list.iterator();it.hasNext();){
			ProcessDef def = (ProcessDef)it.next();
			procDefMap.put(def.getProcDefKey(), def);
		}
		
		return procDefMap;
	}
	
	public NodeDef getNextNode(String procDefKey, String currNodeDefKey){
		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procDefKey);
		Set nodeList = procDef.getNodeList();
		
		NodeDef nextNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef node = (NodeDef)it.next();
			if(node.getNodeDefKey().equals(currNodeDefKey)){
				if(it.hasNext()){
					nextNode = (NodeDef)it.next();
				}
				break;
			}
		}
		return nextNode;
	}
	public NodeDef getCurrNode(String procDefKey, String currNodeDefKey){
		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procDefKey);
		Set nodeList = procDef.getNodeList();
		
		NodeDef currNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef node = (NodeDef)it.next();
			if(node.getNodeDefKey().equals(currNodeDefKey)){
				currNode = node;
				break;
			}
		}
		return currNode;
	}
	public NodeDef getNextNode(String currNodeDefKey,Set nodeList){
		NodeDef nextNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef node = (NodeDef)it.next();
			if(node.getNodeDefKey().equals(currNodeDefKey)){
				if(it.hasNext()){
					nextNode = (NodeDef)it.next();
				}
				break;
			}
		}
		return nextNode;
	}
	public NodeDef getFirstNode(String procDefKey){
		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procDefKey);
		Set nodeList = procDef.getNodeList();
		for(Iterator it=nodeList.iterator();it.hasNext();){
			return (NodeDef)it.next();
		}
		return null;
	}
	
	public String orgPrivilege(String procInstId,String procDefKey,String currNodeDefKey, String currentUser){
		NodeDef nextNode = this.getNextNode(procDefKey, currNodeDefKey);
		if(nextNode != null){
			String nodePrivilege = nextNode.getNodePrivilege();
		}
		
		return null;
	}
	
	public WfProcInst startProcess(String procDefKey,CaseSumNew caseSum,String currUserId,String title,String comments,String approver,String approverPosition){
		return startProcess(procDefKey,caseSum,currUserId,title,comments,approver,approverPosition,"");
	}
	
	public WfProcInst startProcess(String procDefKey,CaseSumNew caseSum,String currUserId,String title,String comments,String approver,String approverPosition,String memo){
		WfProcInst procInst = new WfProcInst();
		procInst.setTitle(title);
		procInst.setContractNo(caseSum.getContractNo());
		procInst.setCurrentUser(approver);
		procInst.setCurrentPosition(approverPosition);
		procInst.setCaseId(caseSum.getCaseId());
		
		NodeDef firstNode = this.getFirstNode(procDefKey);
		NodeDef nextNode = this.getNextNode(procDefKey, firstNode.getNodeDefKey());
		procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
		procInst.setProcDefKey(procDefKey);
		procInst.setTitle(title);
		procInst.setMemo(memo);
		procInst.setStatus(ProcConstraint.PROC_ALIVE);
		procInst.setApplyMan(currUserId);
		procInst.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		procInst.setLastApproveDate(procInst.getCreateDate());
		
		HibernateTemplateEx.getInstance().save(procInst);
		
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUserId, firstNode, procInst.getProcInstId(),memo);
		
		return procInst;
	}
	
	public WfProcInst startProcess(String procDefKey,String currUserId,String title,String comments,String approver,String approverPosition,String memo){
		WfProcInst procInst = new WfProcInst();
		procInst.setTitle(title);
		procInst.setCurrentUser(approver);
		procInst.setCurrentPosition(approverPosition);
		
		NodeDef firstNode = this.getFirstNode(procDefKey);
		NodeDef nextNode = this.getNextNode(procDefKey, firstNode.getNodeDefKey());
		procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
		procInst.setProcDefKey(procDefKey);
		procInst.setTitle(title);
		procInst.setMemo(memo);
		procInst.setStatus(ProcConstraint.PROC_ALIVE);
		procInst.setApplyMan(currUserId);
		procInst.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		procInst.setLastApproveDate(procInst.getCreateDate());
		
		HibernateTemplateEx.getInstance().save(procInst);
		
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUserId, firstNode, procInst.getProcInstId(),memo);
		return procInst;
		
	}
	
	public WfProcInst startProcess(String procDefKey,String currUserId,String title,String comments,String approver,String approverPosition,String memo, CaseSumNew caseSumNew){
		WfProcInst procInst = new WfProcInst();
		procInst.setTitle(title);
		procInst.setCurrentUser(approver);
		procInst.setCurrentPosition(approverPosition);
		procInst.setCaseId(caseSumNew.getCaseId());
		procInst.setContractNo(caseSumNew.getContractNo());
		NodeDef firstNode = this.getFirstNode(procDefKey);
		NodeDef nextNode = this.getNextNode(procDefKey, firstNode.getNodeDefKey());
		procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
		procInst.setProcDefKey(procDefKey);
		procInst.setTitle(title);
		procInst.setMemo(memo);
		procInst.setStatus(ProcConstraint.PROC_ALIVE);
		procInst.setApplyMan(currUserId);
		procInst.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		procInst.setLastApproveDate(procInst.getCreateDate());
		
		HibernateTemplateEx.getInstance().save(procInst);
		
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUserId, firstNode, procInst.getProcInstId(),memo);
		return procInst;
		
	}
	
	public String startProcess(HashMap<String,Object> map){
//		double waiveAmt = map.get("waiveAmt") == null ? 0 : new Double(map.get("waiveAmt").toString());
		
		WfProcInst procInst = new WfProcInst();
		procInst.setTitle(map.get("title").toString());
		procInst.setContractNo(map.get("contractNo").toString());
		procInst.setCurrentUser(map.get("approver").toString());
		procInst.setCurrentPosition(map.get("approverPosition").toString());
		procInst.setCaseId(map.get("caseId").toString());
		
		NodeDef firstNode = this.getFirstNode(map.get("procKey").toString());
		NodeDef nextNode = this.getNextNode(map.get("procKey").toString(), firstNode.getNodeDefKey());
		procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
		procInst.setProcDefKey(map.get("procKey").toString());
		procInst.setStatus(ProcConstraint.PROC_ALIVE);
		procInst.setApplyMan(map.get("currentUser").toString());
		procInst.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		procInst.setLastApproveDate(procInst.getCreateDate());
		procInst.setMemo(map.get("memo")==null ? null : map.get("memo").toString());
		
//		if(waiveAmt > 0){
			HibernateTemplateEx.getInstance().save(procInst);
			System.out.println("============"+procInst.getProcInstId());
			this.logTrace(procInst.getCaseId(), map.get("comment").toString(), ProcConstraint.APPROVED, map.get("currentUser").toString(), firstNode, procInst.getProcInstId());
//		}
		
		return procInst.getProcInstId();
	}

	/**
	 * 专用于 延迟派案申请流程
	 * @param procDefKey
	 * @param caseId
	 * @param contractNo
	 * @param currUserId
	 * @param title
	 * @param comments
	 * @param approver
	 * @param approverPosition
	 * @param deferDate
	 * @param applyPosition
	 * @return
	 */
	public WfProcInst startProcessForDefer(String procDefKey,String caseId,String contractNo,String currUserId,String title,String comments,String approver,String approverPosition,String deferDate,String applyPosition){
		WfProcInst procInst = new WfProcInst();
		procInst.setTitle(title);
		procInst.setContractNo(contractNo);
		procInst.setCurrentUser(approver);
		procInst.setCurrentPosition(approverPosition);
		procInst.setCaseId(caseId);

		NodeDef firstNode = this.getFirstNode(procDefKey);
		NodeDef nextNode = this.getNextNode(procDefKey, firstNode.getNodeDefKey());
		procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
		procInst.setProcDefKey(procDefKey);
		procInst.setMemo(deferDate);
		procInst.setStatus(ProcConstraint.PROC_ALIVE);
		procInst.setApplyMan(currUserId);
		procInst.setCreateDate(DateUtils.getBusinessTimestamp("0001"));
		procInst.setLastApproveDate(procInst.getCreateDate());

		HibernateTemplateEx.getInstance().save(procInst);

		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUserId, firstNode, procInst.getProcInstId(),applyPosition);

		return procInst;
	}
	
	/**
	 * 审批通过
	 * @param procInstId
	 * @param currUser
	 * @param comments
	 * @return
	 */
	public boolean approve(String procInstId,String currUser,String comments,String currentPosition){
		boolean isFinished = false;
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);

		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procInst.getProcDefKey());
		Set nodeList = procDef.getNodeList();

		NodeDef currNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef no = (NodeDef)it.next();
			if(no.getNodeDefKey().equals(procInst.getCurrNodeDefKey())){
				currNode = no;
				break;
			}
		}

		NodeDef nextNode = this.getNextNode(procInst.getCurrNodeDefKey(), nodeList);
		if(nextNode == null){
			isFinished = true;
			procInst.setLastApproveDate(DateUtils.getBusinessTimestamp("0001"));
			procInst.setStatus(ProcConstraint.PROC_FINISHED);
			procInst.setInstResult(ProcConstraint.APPROVED);
		}else{
			procInst.setLastApproveDate(DateUtils.getBusinessTimestamp("0001"));
			procInst.setCurrentUser(currUser);
			procInst.setCurrentPosition(currentPosition);
			procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
			isFinished = false;
		}
		HibernateTemplateEx.getInstance().update(procInst);
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUser, currNode, procInstId);
		return isFinished;

	}
	/**
	 * 减免审批通过
	 * @param procInstId
	 * @param approver 下一审批人
	 * @param comments
	 * @param appPosition 下一审批人岗位
	 * @param overMaxWaiveAmt 专用于费用减免，如果减免金额没有大于该节点的审批金额权限则直接审批通过。否则才进一步判断是否为最后节点。
	 * @param currUser 当前处理人
	 * @return
	 */
	public boolean approveWaive(String procInstId,String approver,String comments,String appPosition,String overMaxWaiveAmt,String currUser){
		boolean isFinished = false;
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
		
		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procInst.getProcDefKey());
		Set nodeList = procDef.getNodeList();
		
		NodeDef currNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef no = (NodeDef)it.next();
			if(no.getNodeDefKey().equals(procInst.getCurrNodeDefKey())){
				currNode = no;
				break;
			}
		}

		NodeDef nextNode = this.getNextNode(procInst.getCurrNodeDefKey(), nodeList);
		if("N".equals(overMaxWaiveAmt)||nextNode == null){
			isFinished = true;
			procInst.setLastApproveDate(DateUtils.getBusinessTimestamp("0001"));
			procInst.setStatus(ProcConstraint.PROC_FINISHED);
			procInst.setInstResult(ProcConstraint.APPROVED);
		}
		else{
			procInst.setLastApproveDate(DateUtils.getBusinessTimestamp("0001"));
			procInst.setCurrentUser(approver);
			procInst.setCurrentPosition(appPosition);
			procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
			//加入联合贷逻辑后，下一个审批节点可能是顺延的下一个（overMaxWaiveAmt=Y），也可能是银行审批节点（overMaxWaiveAmt=B，当前金额权限足够，但减免额高于银行审批金额）
			if("B".equals(overMaxWaiveAmt)){
				SQL sql2 = SQL.begin().sql("SELECT NODE_DEF_KEY FROM WF_NODE_DEF WHERE PROC_DEF_KEY = ? AND NODE_DEF_DESC ='bankApprove'",procInst.getProcDefKey()).end();
				Map m = JdbcTemplateEx.getInstance().findFirst(sql2);
				procInst.setCurrNodeDefKey((String)m.get("NODE_DEF_KEY"));
			}
			isFinished = false;
		}
		HibernateTemplateEx.getInstance().update(procInst);
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.APPROVED, currUser, currNode, procInstId);
		return isFinished;
		
	}
	/**
	 * 拒绝
	 * @param procInstId
	 * @param currUser
	 * @param comments
	 */
	public void reject(String procInstId,String currUser,String comments){
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
		
		ProcessDef procDef = (ProcessDef)HibernateTemplateEx.getInstance().get(ProcessDef.class, procInst.getProcDefKey());
		Set nodeList = procDef.getNodeList();
		
		NodeDef currNode = null;
		for(Iterator it=nodeList.iterator();it.hasNext();){
			NodeDef no = (NodeDef)it.next();
			if(no.getNodeDefKey().equals(procInst.getCurrNodeDefKey())){
				currNode = no;
				break;
			}
		}
		procInst.setStatus(ProcConstraint.PROC_FINISHED);
		procInst.setInstResult(ProcConstraint.REJECTED);
		HibernateTemplateEx.getInstance().update(procInst);
		this.logTrace(procInst.getCaseId(), comments, ProcConstraint.REJECTED, currUser, currNode, procInstId);
	}
	
	private void logTrace(String caseId,String comments,String handleResult, String currUser,NodeDef node, String procInstId){
		logTrace(caseId,comments,handleResult, currUser, node,  procInstId,"");
	}
	
	private void logTrace(String caseId,String comments,String handleResult, String currUser,NodeDef node, String procInstId,String memo){
		WfTrace trace = new WfTrace();
		trace.setCaseId(caseId);
		trace.setComments(comments);
		trace.setHandleResult(handleResult);
		trace.setHandleTime(new Timestamp(Calendar.getInstance().getTimeInMillis()));
		trace.setHandleUser(currUser);
		trace.setNodeDefKey(node.getNodeDefKey());
		trace.setNodeDefName(node.getNodeDefNameCn());
		trace.setProcInstId(procInstId);
		trace.setMemo(memo);
		trace.setTraceId(UUID.randomUUID().toString().replaceAll("-", ""));
		
		HibernateTemplateEx.getInstance().save(trace);
	}
	
	public List<?> getTraceListByProcInstId(String procInstId){
		SQL sql = SQL.begin().sql("select o from WfTrace o where o.procInstId=? order by HANDLE_TIME desc",procInstId).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		return list;
	}
}
