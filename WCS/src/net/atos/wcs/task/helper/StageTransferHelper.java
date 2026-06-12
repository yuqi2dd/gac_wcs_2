package net.atos.wcs.task.helper;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.stageapply.StageApplication;
import net.atos.wcs.entity.stageapply.StageApplicationRecord;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.ParamConstants;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class StageTransferHelper {
	
	private static StageTransferHelper _inst;
	private static Object _obj = new Object();
	
	public static StageTransferHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new StageTransferHelper();
			}
		}
		return _inst;
	}
	
	public void transfer(final String procInstId, final String currUserId,final String approvedStage, final String comments, final String smeFlag){
		final Date dueTime = null;
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				WfProcInst procInst=(WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
				
				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments+"["+approvedStage+"]","");
				StageApplication apply = (StageApplication)HibernateTemplateEx.getInstance().get(StageApplication.class, procInstId);

				RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, apply.getTaskId());
				TaskCategory category = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
				if(task.getClosedTime() != null)
					throw Exceptions.code("TASK_CLOSED").param(task.getTaskId());
				String targetCatId = null;
				if(approvedStage.equals(TaskConstant.CASE_TYPE_OUTSRC)) {
					if (smeFlag.equals("Y")) {
						targetCatId = TaskConstant.OUT_PRE_SME_CATEGORY;
					} else {
						targetCatId = TaskConstant.PRE_OUTSOURCE_CATEGORY;
					}
				} else if(approvedStage.equals(TaskConstant.CASE_TYPE_FIELD)) {
					if (smeFlag.equals("Y")) {
						targetCatId = TaskConstant.CFV_SME_FIELD_CATEGORY;
					} else {
						targetCatId = TaskConstant.CFV_FIELD_CATEGORY;
					}
				} else if(approvedStage.equals(TaskConstant.CASE_TYPE_LITIG)) {
					if (smeFlag.equals("Y")) {
						targetCatId = TaskConstant.PRE_SME_LITIGAT_CATEGORY;
					} else {
						targetCatId = TaskConstant.PRE_LITIGAT_CATEGORY;
					}
				} else if(approvedStage.equals(TaskConstant.PRE_WRITEOFF_CATEGORY)) {
					if (smeFlag.equals("Y")) {
						targetCatId = TaskConstant.PRE_SME_WRTOFF_CATEGORY;
					} else {
						targetCatId = TaskConstant.PRE_WRITEOFF_CATEGORY;
					}
				} else if(approvedStage.equals(TaskConstant.CASE_TYPE_REPAIR)) {
					if (smeFlag.equals("Y")) {
						targetCatId = TaskConstant.SKIP_SME_CATEGORY;
					} else {
						targetCatId = TaskConstant.SKIP_TRACE_CATEGORY;
					}
					
				} 
				TaskCategory targetTaskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, targetCatId);
				
				CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, apply.getCaseId());
				
				AssignResult assignee = TaskAssignDepressedMananger.assign(caseSum, targetTaskCategory, false);
				
				if(assignee.getPositionId() == null){
					throw Exceptions.code("ASSIGNED_POSITION_EMPTY").param(targetTaskCategory.getTaskCategoryId());
				}
				String method = targetTaskCategory.getAssignMethod();
				if(method.equals("USER")){
					if(assignee.getUserId() == null)
						throw Exceptions.code("ASSIGNED_USER_EMPTY").param(targetTaskCategory.getTaskCategoryId()).param(assignee.getPositionId());
					
				}
				if("Y".equals(task.getIsentrustment())){
					String sql = "update BD_CASE_ENTRUSTMENT ce set VALID='N' where TASK_ID='"+ task.getTaskId() +"'";
					JdbcTemplateEx.getInstance().execute(sql);
				}
				if(targetTaskCategory.getTaskCategoryId().equals(TaskConstant.PRE_WRITEOFF_CATEGORY)){
					TaskEngineFactory.createNewCaseTask(task.getCaseId(), procInst.getApplyMan(), targetTaskCategory, assignee.getPositionId(), assignee.getUserId());
					//手动转核销记录状态
					try{
						CaseOperateHandler. updateManWriteOffFlag(caseSum,"W");
					}catch(Exception e){
						throw Exceptions.code("CASE_NULL").param("NULL");
					}
				}	
				else{
					TaskEngineFactory.transferCase(task, targetTaskCategory, category, procInst.getApplyMan(), assignee.getPositionId(), assignee.getUserId(), task.getLastUpdateTime(),dueTime);
					//转阶段时,增加转阶段记录
					//addRecords(task);
				}	
				addRecords(task,targetCatId);
				HibernateTemplateEx.getInstance().delete(apply);
				return null;
			}
		});
	}
	public void addRecords(RuTask task,String targetStage,String type){
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
		StageApplicationRecord record = new StageApplicationRecord();
		record.setFromStage(taskCategory.getCaseTypeId());
		record.setCaseId(task.getCaseId());
		record.setRecordId(UUID.randomUUID().toString().replaceAll("-", ""));
		record.setTransferTime(DateUtils.getBusinessTimestamp("0001"));
		record.setStatus("Y");
		record.setType(type);
		record.setTargetStage(targetStage);
		record.setTaskId(task.getTaskId());
		HibernateTemplateEx.getInstance().save(record);
	}
	//转阶段时,记录该案件的原阶段
	public void addRecords(RuTask task,String targetStage){
		addRecords(task,targetStage,"T");
	}
	
	//将转阶段记录置为失效
	public void removeRecords(String caseId){
		SQL sqlUpdate = SQL.begin().sql("update BD_STAGE_APPLICATION_RECORD set status = 'N'")
				.sql(" where case_id=?",caseId)
				.end();
		JdbcTemplateEx.getInstance().update(sqlUpdate);
	}
}
