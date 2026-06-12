package net.atos.wcs.app.task.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.user.services.PositionHandler;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.entrustment.CaseEntrustment;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.stageapply.StageApplication;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class StageTransferWebAction extends AppWebAction{
	
	/**
	 *准备转阶段申请
	 * @return
	 */
	public Object actPreStageTransfer(){
		Map<String, Object> result = new HashMap<String, Object>();
		
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		
		try{
		
			this.setTransientVar("taskId", taskId);
			this.setTransientVar("caseId", caseId);
			String user=null;
			Map rresult = new HashMap();
			
			RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
			TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, taskCategory.getCaseTypeId());
			CaseSumNew casesum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			
			Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
			Position parentPosition = position.getParentPosition();
//			if(parentPosition != null){
//				List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
//				//this.setTransientVar("userList", userList);
//				
//			}
			if("Y".equals(task.getIsentrustment())){
				String hql = "from CaseEntrustment ce where ce.caseSumNew.caseId='"+ task.getCaseId() +"' and ce.valid='Y'";
				List<CaseEntrustment> list = HibernateTemplateEx.getInstance().find(hql);
				if(list!=null && list.size()>0){
					user = list.get(0).getNewuserId();
				}
			}else{
				user = task.getUserId();
			}
			result.put("state", "001");
			rresult.put("caseType", caseType.getCaseTypeNameCn());
			rresult.put("taskCategory", taskCategory.getTaskCategoryNameCn());
			rresult.put("taskAssignee", user);
			rresult.put("type", "presaved");
			rresult.put("parentPositionId", parentPosition.getPositionId());
			rresult.put("absFlag", casesum.getAbsFlag());
			result.put("data", rresult);
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "准备发起转阶段申请异常："+e.getMessage());
    		logger.error("准备发起转阶段申请异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 查看用户上级岗位用户
	 * @return
	 */
	public Object actQueryPreUser(){
		Map result = new HashMap();
		try{
				//String positionId=request("positionId").stringValue();
				Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
				Position parentPosition = position.getParentPosition();
				List sb = new ArrayList();
				
				if(parentPosition != null){
					List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
					//this.setTransientVar("userList", userList);
					for(Iterator<?> it=userList.iterator();it.hasNext();){
						User u = (User)it.next();
						//sb.append(","+u.getUserId()+"");
						Map m = new HashMap();
						m.put("name", u.getUserNameI18N());
						m.put("value",u.getUserId());
						sb.add(m);
					}
				}
				//sb.append("--");
				
				result.put("state", "001");
				result.put("data", sb);
			}catch (Exception e) {
				result.put("state", "001");
				result.put("msg", "查询用户信息异常："+e.getMessage());
				logger.error("查询用户信息异常：+"+e.getMessage(),e);	
			}
			paraseJsonDateFormatDefault(result);
			return finish();
	}
	/**
	 * 发起转阶段申请
	 * @return
	 */
	public Object actStageTransfer(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{		
			final String parentPositionId = request("parentPositionId").stringValue();
			final String taskId = request("taskId").stringValue();
			String caseId = request("caseId").stringValue();
			final CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			final String currUserId = this.getUserId();
			final String currStage = request("currStage").stringValue();
			final String expectStage = request("expectedTo").stringValue();
			final String title = "关于["+caseSum.getBpMain().getBusinessPartnerNme()+"]从["+currStage+"]转入["+expectStage+"]的申请";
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
			result.put("state", "001");
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "发起转阶段申请异常："+e.getMessage());
    		logger.error("发起转阶段申请异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	public Object actCheck(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
		
			String caseId = request("caseId").stringValue();
			SQL sql = SQL.begin().sql("select o from StageApplication o where o.caseId=?",caseId).end();
			List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(list!=null && list.size() > 0){
				result.put("checkResult", "ERR");
			}else{
				result.put("checkResult", "OK");
			}
			result.put("state", STATUS_SUCC);
		}catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "发起转阶段申请异常："+e.getMessage());
    		logger.error("发起转阶段申请异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
