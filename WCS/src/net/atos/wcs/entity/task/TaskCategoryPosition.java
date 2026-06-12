package net.atos.wcs.entity.task;

public class TaskCategoryPosition {
	private TaskCategoryPositionId id;
	private Integer power;
	
	public TaskCategoryPosition(){}
	
	public TaskCategoryPosition(String positionId,String taskCategoryId){
		this.id = new TaskCategoryPositionId();
		this.id.setPositionId(positionId);
		this.id.setTaskCategoryId(taskCategoryId);
	}
	
	public TaskCategoryPositionId getId() {
		return id;
	}
	public void setId(TaskCategoryPositionId id) {
		this.id = id;
	}
	public Integer getPower() {
		return power;
	}
	public void setPower(Integer power) {
		this.power = power;
	}
	
}
