package net.atos.wcs.entity.appinfo;

import java.util.Date;

public class AppRoute {
	
	private String id;
	private String type;
	private String memoContent;
	private String currState;
	private String taskLineId;
	private Date createDate;
	private Date updateDate;
	private String startSignId;
	private String endSignId;
	private String userId;
	private Double distance;
	private String flag;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getMemoContent() {
		return memoContent;
	}
	public void setMemoContent(String memoContent) {
		this.memoContent = memoContent;
	}
	public String getCurrState() {
		return currState;
	}
	public void setCurrState(String currState) {
		this.currState = currState;
	}
	 
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
	public String getStartSignId() {
		return startSignId;
	}
	public void setStartSignId(String startSignId) {
		this.startSignId = startSignId;
	}
	public String getEndSignId() {
		return endSignId;
	}
	public void setEndSignId(String endSignId) {
		this.endSignId = endSignId;
	}
	public Double getDistance() {
		return distance;
	}
	public void setDistance(Double distance) {
		this.distance = distance;
	}
	public String getTaskLineId() {
		return taskLineId;
	}
	public void setTaskLineId(String taskLineId) {
		this.taskLineId = taskLineId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public Date getUpdateDate() {
		return updateDate;
	}
	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}
	public String getFlag() {
		return flag;
	}
	public void setFlag(String flag) {
		this.flag = flag;
	}
	
}
