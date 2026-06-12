package net.atos.wcs.task.runtime;


public interface ITaskCategoryEvent {
	public void invoke(TaskCommand command);
}
