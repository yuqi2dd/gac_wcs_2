package net.atos.wcs.task.runtime;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.runtime.close.CloseCaseTaskRuntimeService;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

import com.atos.batch.ApplicationInstance;

public abstract class AbstractTaskService {
	protected List<ITaskRule> rulesBeforeTransfer;
	
	public List<ITaskRule> getRulesBeforeTransfer() {
		return rulesBeforeTransfer;
	}
	public void setRulesBeforeTransfer(List<ITaskRule> rulesBeforeTransfer) {
		this.rulesBeforeTransfer = rulesBeforeTransfer;
	}
	
	public RuTask fireTaskEngine(TaskCommand command){
		if(this instanceof CloseCaseTaskRuntimeService){
			
		}else{
			if(command.getPositionId()==null || command.getPositionId().equals(""))
				throw Exceptions.code("POSITIONID_EMPTY").param(command.getOriginalTask().getTaskId());
		}
		RuTask oldTask = command.getOriginalTask();
		if(oldTask!=null && oldTask.getClosedTime() != null)
			throw Exceptions.code("TASK_CLOSED").param(oldTask.getTaskId()).param(oldTask.getCaseId());
		this.beforeTransfer(command);
		RuTask newTask = this.createTask(command);
		this.afterTransfer(command);
		ITaskCategoryEvent event = getCategoryEvent(command);
		if(event !=null)
			event.invoke(command);
		
		return newTask;
	}
	public abstract RuTask createTask(TaskCommand command);
	
	private void beforeTransfer(TaskCommand command){
		if(rulesBeforeTransfer != null)
			for(Iterator<ITaskRule> it= rulesBeforeTransfer.iterator();it.hasNext();){
				it.next().execute(command);
			}
	}
	
	protected void afterTransfer(TaskCommand command){
		AssignResult prevAssignee = new AssignResult();
		prevAssignee.setCategoryId(command.getOriginalTask().getTaskCategoryId());
		prevAssignee.setPositionId(command.getOriginalTask().getPositionId());
		prevAssignee.setUserId(command.getOriginalTask().getUserId());
	
		AbstractTaskCountCollector positionCollector = TaskDataStatManager.getInstance().getCollector(PositionTaskCountCollector.class);
		positionCollector.minus(prevAssignee.getPositionId(), prevAssignee.getCategoryId());
		AbstractTaskCountCollector userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		userCollector.minus(prevAssignee.getUserId(), prevAssignee.getCategoryId());
		
		AssignResult currAssignee = new AssignResult();
		currAssignee.setCategoryId(command.getTargetTaskCategory().getTaskCategoryId());
		currAssignee.setPositionId(command.getPositionId());
		currAssignee.setUserId(command.getUserId());
		positionCollector.add(currAssignee.getPositionId(), currAssignee.getCategoryId());
		userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		userCollector.add(currAssignee.getUserId(),currAssignee.getCategoryId());

	}
	public RuTask newTask(TaskCommand command){
		RuTask task = new RuTask();
		task.setPositionId(command.getPositionId());
		if(command.getUserId() != null && !command.getUserId().equals(""))
			task.setUserId(command.getUserId());
		task.setCaseId(command.getCaseId());
		task.setCreateTime(DateUtils.getBusinessTimestamp("0001"));
		task.setLastUpdateTime(task.getCreateTime());
		task.setDueTime(command.getDueTime());
		task.setTaskCategoryId(command.getTargetTaskCategory().getTaskCategoryId());
		task.setTaskCategoryName(command.getTargetTaskCategory().getTaskCategoryNameCn());
		task.setTaskId(UUID.randomUUID().toString().replaceAll("-", ""));
		task.setStatus(TaskConstant.TASK_STATUS_NEW);
		task.setFollowUpPs(command.getFollowUpPs());
		
		if(command.getOperateUserId().toUpperCase().equals("SYSTEM")){
			task.setCreateType("S");
		}else
			task.setCreateType("M");
		
		HibernateTemplateEx.getInstance().save(task);
		
		return task;
	}
	
	private ITaskCategoryEvent getCategoryEvent(TaskCommand command){
		if(command.getTargetTaskCategory() == null )
			return null;
		TaskCategoryEventBuilder eventBuilder;
		if(CommonUtils.isWebApp()){
			eventBuilder = (TaskCategoryEventBuilder)BeanLoader.getBean("taskCategoryEventBuilder");
		}
		else{
		   eventBuilder = (TaskCategoryEventBuilder)ApplicationInstance.ctx.getBean("taskCategoryEventBuilder");
		}
		return eventBuilder.getEvent(command.getTargetTaskCategory().getTaskCategoryId());
	}
}
