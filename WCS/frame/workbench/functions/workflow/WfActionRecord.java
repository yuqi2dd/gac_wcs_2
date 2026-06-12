package workbench.functions.workflow;

import java.io.Serializable;
import java.util.Map;

public class WfActionRecord implements Serializable{
	private final static long serialVersionUID = 11;
	
	String actionId;
//	String taskId;
	Map params;
	int wfActionId;
	
	public WfActionRecord(String actionId, int wfActionId, Map params) {
		this.actionId = actionId;
	//	this.taskId = taskId;
		this.wfActionId = wfActionId;
		this.params = params;
	}


	public String getActionId() {
		return actionId;
	}

	public int getWfActionId(){
		return wfActionId;
	}

	public void setActionId(String actionId) {
		this.actionId = actionId;
	}

	/*
	public String getTaskId() {
		return taskId;
	}


	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
*/
	
	public Map getParams() {
		return params;
	}


	public void setParams(Map params) {
		this.params = params;
	}


	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

}
