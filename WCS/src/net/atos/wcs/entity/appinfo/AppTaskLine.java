package net.atos.wcs.entity.appinfo;

import java.util.Date;

public class AppTaskLine {
	
	private String id;
	private String type;
	private String memoContent;
	private String currState;
	private String planId;
	private String contractNo;
	private String taskId;//如果存在
	private String caseId;//如果存在
	private Date createDate;
	
	private String planAddress;//计划地址
	
	private int orderNumber;//暂时不用
	private int distance;// ，暂时不用
	String startTitle;//暂时不用
	//坐标暂时不用
	double startLongitude;
	double startLatitude;
	//暂时不用
	String endTitle;
	//坐标暂时不用
	double endLongitude;
	double endLatitude;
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
	public String getPlanId() {
		return planId;
	}
	public void setPlanId(String planId) {
		this.planId = planId;
	}
	
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public String getTaskId() {
		return taskId;
	}
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
	public int getOrderNumber() {
		return orderNumber;
	}
	public void setOrderNumber(int orderNumber) {
		this.orderNumber = orderNumber;
	}
	public int getDistance() {
		return distance;
	}
	public void setDistance(int distance) {
		this.distance = distance;
	}
	public String getStartTitle() {
		return startTitle;
	}
	public void setStartTitle(String startTitle) {
		this.startTitle = startTitle;
	}
	public double getStartLongitude() {
		return startLongitude;
	}
	public void setStartLongitude(double startLongitude) {
		this.startLongitude = startLongitude;
	}
	public double getStartLatitude() {
		return startLatitude;
	}
	public void setStartLatitude(double startLatitude) {
		this.startLatitude = startLatitude;
	}
	public String getEndTitle() {
		return endTitle;
	}
	public void setEndTitle(String endTitle) {
		this.endTitle = endTitle;
	}
	public double getEndLongitude() {
		return endLongitude;
	}
	public void setEndLongitude(double endLongitude) {
		this.endLongitude = endLongitude;
	}
	public double getEndLatitude() {
		return endLatitude;
	}
	public void setEndLatitude(double endLatitude) {
		this.endLatitude = endLatitude;
	}
	public String getPlanAddress() {
		return planAddress;
	}
	public void setPlanAddress(String planAddress) {
		this.planAddress = planAddress;
	}
	
}
