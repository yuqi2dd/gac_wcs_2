package net.atos.wcs.batch.taskassign;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;

public class TaskAssignTempBean {
	private String taskCaseType;
	private RuTask oldTask;
	private TaskCategory newTaskCategory;
	
	public String getTaskCaseType() {
		return taskCaseType;
	}
	public void setTaskCaseType(String taskCaseType) {
		this.taskCaseType = taskCaseType;
	}
	public RuTask getOldTask() {
		return oldTask;
	}
	public void setOldTask(RuTask oldTask) {
		this.oldTask = oldTask;
	}
	public TaskCategory getNewTaskCategory() {
		return newTaskCategory;
	}
	public void setNewTaskCategory(TaskCategory newTaskCategory) {
		this.newTaskCategory = newTaskCategory;
	}
	
}
