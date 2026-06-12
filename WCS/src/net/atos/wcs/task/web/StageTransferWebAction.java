package net.atos.wcs.task.web;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.entrustment.CaseEntrustment;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.stageapply.StageApplication;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.StageTransferHelper;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;

public class StageTransferWebAction extends DaoWebAction{
	
	public Object actPreStageTransfer(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		String user=null;
		
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, taskCategory.getCaseTypeId());
		CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		Position parentPosition = position.getParentPosition();
		if(parentPosition != null){
			List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
			this.setTransientVar("userList", userList);
		}
		if("Y".equals(task.getIsentrustment())){
			String hql = "from CaseEntrustment ce where ce.caseSumNew.caseId='"+ task.getCaseId() +"' and ce.valid='Y'";
			List<CaseEntrustment> list = HibernateTemplateEx.getInstance().find(hql);
			if(list!=null && list.size()>0){
				user = list.get(0).getNewuserId();
			}
		}else{
			user = task.getUserId();
		}
		this.setTransientVar("caseType", caseType);
		this.setTransientVar("taskCategory",taskCategory);
		this.setTransientVar("taskAssignee", user);
		this.setTransientVar("type", "presaved");
		this.setTransientVar("parentPositionId", parentPosition.getPositionId());
		this.setTransientVar("absFlag", casesum.getAbsFlag());
		
		return finish();
	}
	public Object actCheck(){
		String caseId = request("caseId").stringValue();
		SQL sql = SQL.begin().sql("select o from StageApplication o where o.caseId=?",caseId).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(list!=null && list.size() > 0){
			this.setTransientVar("ajaxString", "ERR");
		}else{
			this.setTransientVar("ajaxString", "OK");
		}
		return finish();
	}
	public Object actStageTransfer(){
		final String parentPositionId = request("parentPositionId").stringValue();
		final String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		final CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		final String currUserId = this.getUserId();
		final String currStage = request("currStage").stringValue();
		final String expectStage = request("expectedTo").stringValue();
		final String expectStageCn = approveStage(expectStage);
		final String title = "关于["+caseSum.getBpMain().getBusinessPartnerNme()+"]从["+currStage+"]转入["+expectStageCn+"]的申请";
		final String comments = request("comment").stringValue();
		final String approver = request("approver").stringValue();
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				WfProcInst procInst = ProcessRuntimeService.getInstance()
					.startProcess(ProcConstraint.PROC_STAGE, caseSum, currUserId, title, comments,approver,parentPositionId);
				StageApplication stageApply = new StageApplication();
				stageApply.setCaseId(caseSum.getCaseId());
				stageApply.setContractNo(caseSum.getContractNo());
				stageApply.setProcInstId(procInst.getProcInstId());
				stageApply.setTargetStage(expectStage);
				//stageApply.setTaskCategoryId(taskCategoryId);
				stageApply.setTaskId(taskId);
				stageApply.setCurrentStage(currStage);
				
				HibernateTemplateEx.getInstance().save(stageApply);
				return null;
			}
		});
		this.setTransientVar("type", "saved");
		return finish();
	}
	
	public Object actPreApprove(){
		String procId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		this.setTransientVar("procInst", procInst);
		
		StageApplication apply = (StageApplication)HibernateTemplateEx.getInstance().get(StageApplication.class, procId);
		this.setTransientVar("apply", apply);
		
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procId);
		this.setTransientVar("traceList", traceList);

		String hql = "from ContractSum cs where cs.contractNo='"+ apply.getContractNo() +"'";
		List<ContractSum> list = HibernateTemplateEx.getInstance().find(hql);
		if(list!=null && list.size()>0){
			this.setTransientVar("contractId", list.get(0).getContractId());
		}

		String hql2 = "from CollectionCode cc where cc.collectionCodeName='PRCFV-P'";
		List collectionCodes = HibernateTemplateEx.getInstance().find(hql2);
		this.setTransientVar("collectionCodes", collectionCodes);

		List linkMan = EnumLoader.getInstance().loadByName("List", "DefaultContactPerson").getData();
		List linkMethod = EnumLoader.getInstance().loadByName("List", "DefaultContactType").getData();
		setTransientVar("linkMan",linkMan);
		setTransientVar("linkMethod",linkMethod);

		String bdate = null;
		if(collectionCodes==null || collectionCodes.size()==0) {
            bdate = this.getBdate(0);
        }else{
            CollectionCode code = (CollectionCode)collectionCodes.get(0);
            bdate = this.getBdate(code.getAppointmentDay()==null ? 0 : code.getAppointmentDay().intValue());
        }
		this.setTransientVar("bdate", bdate);

		return finish();
	}

	private String getBdate(int appointmentDay){
        Calendar businCalendar = DateUtils.getBusinessCalendar("0001");
        businCalendar.add(Calendar.DATE,appointmentDay);
        return DateUtils.format(businCalendar.getTime(),DateUtils.DEFAULT_PATTERN_S);
    }

	public Object actApprove(){
		String procInstId = request("procInstId").stringValue();
		String currUserId = this.getUserId();
		String approvedStage = this.request("stage").stringValue();
		String comments = request("ApprovalMemo").stringValue();
		String caseId = request("caseId").stringValue();
		SQL sql = SQL.begin().sql("select sme_flag from cm_case_sum where case_id=?",caseId).end();
	    String smeFlag = (String) JdbcTemplateEx.getInstance().findFirst(sql).get("sme_flag");
	    
		StageTransferHelper.getInstance().transfer(procInstId, currUserId,approvedStage, comments, smeFlag);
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
				StageApplication apply = (StageApplication)HibernateTemplateEx.getInstance().get(StageApplication.class, procInstId);
				HibernateTemplateEx.getInstance().delete(apply);
				return null;
			}
		});
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	
	private String approveStage(String approveStage) {
		String resultStage = null;
		if (approveStage.equals(TaskConstant.CASE_TYPE_FIELD)) {
			resultStage = "实地阶段";
		} else if (approveStage.equals(TaskConstant.CASE_TYPE_OUTSRC)) {
			resultStage = "外包阶段";
		} else if (approveStage.equals(TaskConstant.CASE_TYPE_LITIG)) {
			resultStage = "诉讼阶段";
		} else if (approveStage.equals(TaskConstant.CASE_TYPE_PHONE)) {
			resultStage = "电话阶段";
		} else if (approveStage.equals(TaskConstant.CASE_TYPE_WRITE)) {
			resultStage = "核销阶段";
		} else if (approveStage.equals(TaskConstant.CASE_TYPE_REPAIR)) {
			resultStage = "信息修复阶段";
		} else {
			resultStage = "不匹配";
		}
		return resultStage;
		
	}
}
