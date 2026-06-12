package net.atos.wcs.task.runtime;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;

public class TaskCommand {
	private String caseId;
	private Timestamp dueTime;
	private TaskCategory targetTaskCategory;
	private TaskCategory fromTaskCategory;
	private String operateUserId;
	private RuTask originalTask;
	private Date lastUpdateTime;
	private String positionId;
	private String userId;
	private String followUpPs;
	
	public String getFollowUpPs() {
		return followUpPs;
	}

	public void setFollowUpPs(String followUpPs) {
		this.followUpPs = followUpPs;
	}

	private Map<String,Object> params;
	
	public TaskCommand(){
		params = new HashMap<String, Object>();
	}
	
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public Timestamp getDueTime() {
		return dueTime;
	}
	public void setDueTime(Timestamp dueTime) {
		this.dueTime = dueTime;
	}
	
	public String getOperateUserId() {
		return operateUserId;
	}
	public void setOperateUserId(String operateUserId) {
		this.operateUserId = operateUserId;
	}

	public Map<String, Object> getParams() {
		return params;
	}

	public void setParams(Map<String, Object> params) {
		this.params = params;
	}

	public RuTask getOriginalTask() {
		return originalTask;
	}

	public void setOriginalTask(RuTask originalTask) {
		this.originalTask = originalTask;
	}

	public Date getLastUpdateTime() {
		return lastUpdateTime;
	}

	public void setLastUpdateTime(Date lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	public TaskCategory getTargetTaskCategory() {
		return targetTaskCategory;
	}

	public void setTargetTaskCategory(TaskCategory targetTaskCategory) {
		this.targetTaskCategory = targetTaskCategory;
	}

	public TaskCategory getFromTaskCategory() {
		return fromTaskCategory;
	}

	public void setFromTaskCategory(TaskCategory fromTaskCategory) {
		this.fromTaskCategory = fromTaskCategory;
	}
	
	public void putParmas(String key, Object value){
		this.params.put(key, value);
	}

	public String getPositionId() {
		return positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	
}
