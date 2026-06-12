package net.atos.wcs.agent;

import java.util.Date;
import java.util.HashMap;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.assign.AssignResult;

public class AssignBean {

	private CaseSumNew caseSum;
	private RuTask task;
	private HashMap<String, TaskCategory> taskCategoryMap;
	private AssignResult assignee;
	private String currentPositionId;
	private String currentUserId;
	private Date dueDate;
	private AbstractAgentCase agentCase;
	
	public AssignBean(CaseSumNew caseSum, RuTask task){
		this.caseSum = caseSum;
		this.task = task;
	}
	
	public CaseSumNew getCaseSum() {
		return caseSum;
	}
	public void setCaseSum(CaseSumNew caseSum) {
		this.caseSum = caseSum;
	}
	public RuTask getTask() {
		return task;
	}
	public void setTask(RuTask task) {
		this.task = task;
	}

	public HashMap<String, TaskCategory> getTaskCategoryMap() {
		return taskCategoryMap;
	}

	public void setTaskCategoryMap(HashMap<String, TaskCategory> taskCategoryMap) {
		this.taskCategoryMap = taskCategoryMap;
	}

	public AssignResult getAssignee() {
		return assignee;
	}

	public void setAssignee(AssignResult assignee) {
		this.assignee = assignee;
	}

	public String getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(String currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public AbstractAgentCase getAgentCase() {
		return agentCase;
	}

	public void setAgentCase(AbstractAgentCase agentCase) {
		this.agentCase = agentCase;
	}
	
	public TaskCategory getTargetTaskCategory(String taskCategoryId){
		return this.taskCategoryMap.get(taskCategoryId);
	}

	public String getCurrentPositionId() {
		return currentPositionId;
	}

	public void setCurrentPositionId(String currentPositionId) {
		this.currentPositionId = currentPositionId;
	}
	
}
