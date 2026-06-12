package net.atos.wcs.task.runtime;

import java.sql.Timestamp;
import java.util.Date;

import org.springframework.context.ApplicationContext;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;

import com.atos.batch.ApplicationInstance;

public class TaskEngineFactory{
	
	public static RuTask createNewCaseTask(String caseId,String currentUserId,
			TaskCategory taskCategory,String positionId,String userId){
				
		TaskCommand command = new TaskCommand();
		command.setCaseId(caseId);
		command.setOperateUserId(currentUserId);
		//command.setDueTime(dueTime);
		//command.setParams(params);
		command.setPositionId(positionId);
		command.setUserId(userId);
		command.setTargetTaskCategory(taskCategory);
		
		AbstractTaskService taskService;
		if(CommonUtils.isWebApp()){
		   taskService = (AbstractTaskService)BeanLoader.getBean("newCaseTaskService");
		}
		else{
			ApplicationContext ctx = ApplicationInstance
					.getApplicationContextInstance();
			taskService = (AbstractTaskService)ctx.getBean("newCaseTaskService");
		}
		
		return taskService.fireTaskEngine(command);
	}
	
	public static RuTask transferCase(RuTask originalTask, TaskCategory targetTaskCategory,TaskCategory fromTaskCategory,
			String currentUserId, String positionId, String userId, Date lastUpdateTime,Date dueTime){
		TaskCommand command = new TaskCommand();
		command.setCaseId(originalTask.getCaseId());
		command.setOperateUserId(currentUserId);
		//command.setDueTime(dueTime);
		//command.setParams(params);
		command.setPositionId(positionId);
		command.setUserId(userId);
		command.setTargetTaskCategory(targetTaskCategory);
		command.setFromTaskCategory(fromTaskCategory);
		command.setOriginalTask(originalTask);
		command.setLastUpdateTime(lastUpdateTime);
		if(dueTime != null){
			command.setDueTime(new java.sql.Timestamp(dueTime.getTime()));
		}
		
		

		AbstractTaskService taskService;
		if(CommonUtils.isWebApp()){
			taskService = (AbstractTaskService)BeanLoader.getBean("transferTaskService");
		}
		else{
		   taskService = (AbstractTaskService)ApplicationInstance.getApplicationContextInstance().getBean("transferTaskService");
		}
		return taskService.fireTaskEngine(command);
	}
	
	//外包派案，如果有外包跟进人，则需要将根今人也添加上
	public static RuTask transferCase(RuTask originalTask, TaskCategory targetTaskCategory,TaskCategory fromTaskCategory,
			String currentUserId, String positionId, String userId, Date lastUpdateTime,String followUpPs){
		TaskCommand command = new TaskCommand();
		command.setCaseId(originalTask.getCaseId());
		command.setOperateUserId(currentUserId);
		//command.setDueTime(dueTime);
		//command.setParams(params);
		command.setPositionId(positionId);
		command.setUserId(userId);
		command.setTargetTaskCategory(targetTaskCategory);
		command.setFromTaskCategory(fromTaskCategory);
		command.setOriginalTask(originalTask);
		command.setLastUpdateTime(lastUpdateTime);
		command.setFollowUpPs(followUpPs);

		AbstractTaskService taskService;
		if(CommonUtils.isWebApp()){
			taskService = (AbstractTaskService)BeanLoader.getBean("transferTaskService");
		}
		else{
		   taskService = (AbstractTaskService)ApplicationInstance.getApplicationContextInstance().getBean("transferTaskService");
		}
		return taskService.fireTaskEngine(command);
	}
	/**
	 * 批次中批量转队列 **** 其他功能勿用
	 * @param originalTask
	 * @param targetTaskCategory
	 * @param fromTaskCategory
	 * @param currentUserId
	 * @param positionId
	 * @param userId
	 * @return
	 */
	public static RuTask batchTransferCase(RuTask originalTask, TaskCategory targetTaskCategory,TaskCategory fromTaskCategory,
			String currentUserId, String positionId, String userId){
		
		TaskCommand command = new TaskCommand();
		command.setCaseId(originalTask.getCaseId());
		command.setOperateUserId(currentUserId);
		//command.setDueTime(dueTime);
		//command.setParams(params);
		command.setPositionId(positionId);
		command.setUserId(userId);
		command.setTargetTaskCategory(targetTaskCategory);
		command.setFromTaskCategory(fromTaskCategory);
		command.setOriginalTask(originalTask);
		command.setLastUpdateTime(originalTask.getLastUpdateTime());

		AbstractTaskService taskService;
		if(CommonUtils.isWebApp()){
		   taskService = (AbstractTaskService)BeanLoader.getBean("jobBatchTransferTaskService");
		}
		else{
			taskService = (AbstractTaskService)ApplicationInstance.getApplicationContextInstance().getBean("jobBatchTransferTaskService");
		}
		return taskService.fireTaskEngine(command);
	}
	/**
	 * 直接关闭某个任务
	 * @param originalTask
	 */
	public static void closeTask(RuTask originalTask,String currentUserId){
		TaskCommand command = new TaskCommand();
		//command.setCaseId(originalTask.getCaseId());
		//command.setDueTime(dueTime);
		//command.setParams(params);
		//command.setTargetOperator(targetOperator);
		//command.setTargetTaskCategory(targetTaskCategory);
		//command.setFromTaskCategory(fromTaskCategory);
		//command.setTargetOperatorType(targetTaskCategory.getAssignMethod());
		command.setOperateUserId(currentUserId);
		command.setOriginalTask(originalTask);
		//command.setLastUpdateTime(originalTask.getLastUpdateTime());
		//command.putParmas("existTask", existsTaskList);

		AbstractTaskService taskService;
		if(CommonUtils.isWebApp()){
		   taskService = (AbstractTaskService)BeanLoader.getBean("onlyCloseTaskService");
		}
		else{
			taskService = (AbstractTaskService)ApplicationInstance.getApplicationContextInstance().getBean("onlyCloseTaskService");
		}
		
		taskService.fireTaskEngine(command);
	}
	/**
	 * 将任务更新为已处理，但不关闭该任务
	 * @param ruTask
	 * @param currentUserId
	 */
	public static void handleTask(RuTask ruTask, String currentUserId){
		ruTask.setStatus(TaskConstant.TASK_STATUS_HANDLED);
		ruTask.setLastUpdateTime(DateUtils.getBusinessTimestamp("0001"));
		
		HibernateTemplateEx.getInstance().update(ruTask);
	}

}
