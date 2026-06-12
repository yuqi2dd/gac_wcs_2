package net.atos.wcs.task.runtime.close;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.runtime.AbstractTaskService;
import net.atos.wcs.task.runtime.TaskCommand;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;

public class CloseCaseTaskRuntimeService extends AbstractTaskService{
	public RuTask createTask(TaskCommand command){

		return null;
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
		
	}
}
