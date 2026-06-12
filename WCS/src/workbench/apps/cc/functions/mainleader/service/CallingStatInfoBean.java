package workbench.apps.cc.functions.mainleader.service;

public class CallingStatInfoBean{
	private Integer totalCallingCount;//通话量
	private Integer totalCallingSuccCount;//接通量
	
	private String readyDuration;//就绪时长
	private String dialingDuration;//拨号时长
	private String totalCalling;//通话时长
	private String postHandlingDuration;//后处理时长
	private String meetingDuration;//会议时长
	private String trainningDuration;//培训时长
	
	public Integer getTotalCallingCount() {
		return totalCallingCount;
	}
	public void setTotalCallingCount(Integer totalCallingCount) {
		this.totalCallingCount = totalCallingCount;
	}
	public Integer getTotalCallingSuccCount() {
		return totalCallingSuccCount;
	}
	public void setTotalCallingSuccCount(Integer totalCallingSuccCount) {
		this.totalCallingSuccCount = totalCallingSuccCount;
	}
	public String getReadyDuration() {
		return readyDuration;
	}
	public void setReadyDuration(String readyDuration) {
		this.readyDuration = readyDuration;
	}
	public String getDialingDuration() {
		return dialingDuration;
	}
	public void setDialingDuration(String dialingDuration) {
		this.dialingDuration = dialingDuration;
	}
	public String getTotalCalling() {
		return totalCalling;
	}
	public void setTotalCalling(String totalCalling) {
		this.totalCalling = totalCalling;
	}
	public String getPostHandlingDuration() {
		return postHandlingDuration;
	}
	public void setPostHandlingDuration(String postHandlingDuration) {
		this.postHandlingDuration = postHandlingDuration;
	}
	public String getMeetingDuration() {
		return meetingDuration;
	}
	public void setMeetingDuration(String meetingDuration) {
		this.meetingDuration = meetingDuration;
	}
	public String getTrainningDuration() {
		return trainningDuration;
	}
	public void setTrainningDuration(String trainningDuration) {
		this.trainningDuration = trainningDuration;
	}		
	
}
