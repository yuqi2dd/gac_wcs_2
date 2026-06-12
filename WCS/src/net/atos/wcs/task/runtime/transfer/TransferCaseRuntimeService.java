package net.atos.wcs.task.runtime.transfer;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.runtime.AbstractTaskService;
import net.atos.wcs.task.runtime.TaskCommand;

public class TransferCaseRuntimeService extends AbstractTaskService{

	@Override
	public RuTask createTask(TaskCommand command) {
		RuTask newTask = this.newTask(command);
		
		return newTask;
	}
	
}
