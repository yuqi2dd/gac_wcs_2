package workbench.functions.cases.services;

import java.math.BigDecimal;
/**
 * BEAN---用于存放分配到岗/用户的相关信息
 * @author SongChaoqun
 *
 */
public class ReassignHelper {
	private String userId;
	private String userNameCn;
	private String userNameEn;
	private int power;
	private String positionId;
	private int tasksCount;
	private String positionName;
	private BigDecimal amtDueSum = new BigDecimal(0);//某岗位在某队列下所有案件延滞金额汇总
	
	public ReassignHelper(){};
	
	public ReassignHelper(String positionId){
		this.positionId = positionId;
	}
	
	public ReassignHelper(String userId, String positionId, int power) {
		this.userId = userId;
		this.power = power;
		this.positionId = positionId;
	}


	public ReassignHelper(String userId, String userNameCn, String userNameEn,
			String positionId,int tasksCount) {
		this.userId = userId;
		this.userNameCn = userNameCn;
		this.userNameEn = userNameEn;
		this.positionId = positionId;
		this.tasksCount = tasksCount;
	}


	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUserNameCn() {
		return userNameCn;
	}
	public void setUserNameCn(String userNameCn) {
		this.userNameCn = userNameCn;
	}
	public String getUserNameEn() {
		return userNameEn;
	}
	public void setUserNameEn(String userNameEn) {
		this.userNameEn = userNameEn;
	}
	public int getPower() {
		return power;
	}
	public void setPower(int power) {
		this.power = power;
	}
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public int getTasksCount() {
		return tasksCount;
	}

	public void setTasksCount(int tasksCount) {
		this.tasksCount = tasksCount;
	}

	public BigDecimal getAmtDueSum() {
		return amtDueSum;
	}


	public void setAmtDueSum(BigDecimal amtDueSum) {
		this.amtDueSum = amtDueSum;
	}
	
	public void addAmtDue(BigDecimal amtDue){
		this.amtDueSum = this.amtDueSum.add(amtDue);
	}

	public void addTaskCount(int taskCount){
		this.tasksCount = this.tasksCount+taskCount;
	}

	public String getPositionName() {
		return positionName;
	}

	public void setPositionName(String positionName) {
		this.positionName = positionName;
	}
}
