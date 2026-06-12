package net.atos.wcs.task.runtime.batchtrans;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.runtime.AbstractTaskService;
import net.atos.wcs.task.runtime.TaskCommand;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;

public class BatchTransferTaskRuntimeService extends AbstractTaskService{

	@Override
	public RuTask createTask(TaskCommand command) {
		RuTask newTask = this.newTask(command);
		
		return newTask;
	}
	
	@Override
	public void afterTransfer(TaskCommand command){
		AbstractTaskCountCollector positionCollector = TaskDataStatManager.getInstance().getCollector(PositionTaskCountCollector.class);
		AbstractTaskCountCollector userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		
		AssignResult currAssignee = new AssignResult();
		currAssignee.setCategoryId(command.getTargetTaskCategory().getTaskCategoryId());
		currAssignee.setPositionId(command.getPositionId());
		currAssignee.setUserId(command.getUserId());
		positionCollector.add(currAssignee.getPositionId(),currAssignee.getCategoryId());
		userCollector = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		userCollector.add(currAssignee.getUserId(), currAssignee.getCategoryId());
	}

}
