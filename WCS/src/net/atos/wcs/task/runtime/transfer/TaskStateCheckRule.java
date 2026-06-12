package net.atos.wcs.task.runtime.transfer;

import net.atos.wcs.task.runtime.ITaskRule;
import net.atos.wcs.task.runtime.TaskCommand;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class TaskStateCheckRule implements ITaskRule{

	public void execute(TaskCommand command) {
		String lstDate = DateUtils.format(command.getOriginalTask().getLastUpdateTime(), DateUtils.DEFAULT_PATTERN_S);
		String lstDateOpen = DateUtils.format(command.getLastUpdateTime(), DateUtils.DEFAULT_PATTERN_S);
		if(!lstDate.equals(lstDateOpen)){
			throw Exceptions.code("TASK_PROCESSED").param(command.getOriginalTask().getLastUpdateTime());
		}
	}
	
}
