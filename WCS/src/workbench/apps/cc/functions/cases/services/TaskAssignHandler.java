package workbench.apps.cc.functions.cases.services;

import workbench.core.services.BeanLoader;

public class TaskAssignHandler {

	
    public static TaskAssignHandler getInstance(){
    	if(BeanLoader.containsBean(TaskAssignHandler.class))
    		return (TaskAssignHandler)BeanLoader.getBean(TaskAssignHandler.class);
    	else
    		return new TaskAssignHandler();
    }
	TaskAssignStrategyInterface taskAssginStrategy;

	public TaskAssignHandler() {
	
	}
	
	public void assignTask(){
		taskAssginStrategy.assignTask();
	}
}
