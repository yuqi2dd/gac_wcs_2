package workbench.app.cc.entities.generated;

import java.util.Date;

/**
 * 坐席话务量历史信息
 * @author jayce
 *
 */
public class CallingStatHistory implements java.io.Serializable {
	private Long id;
	private Date recordDate;
	private String userId;
	private String agentId;
	private Integer outBoundCount=0;		//呼出数量
	private Integer outBoundSuccCount=0;	//呼出成功数量
	private Integer inBoundCount=0;			//呼入数量
	private Integer inBoundSuccCount=0;		//应答数量										
	private Integer totalCallingCount=0;	//通话总量,呼出数量+呼入数量
	private Integer totalCallingSuccCount=0;//成功总量,呼出成功数量+应答数量
	
	//通话时长，以秒为单位
	private Integer inBoundDurationSec=0;  		//呼入通话时长(秒)
	private Integer outBoundDurationSec=0;		//呼出通话时长(秒)
	private Integer totalCallDurationSec=0;		//合计时长,呼出通话时长+呼入通话时长(秒)
	private Integer dialingDurationSec=0;			//拨号时长(秒)
	private Integer readyDurationSec=0;				//就绪时长(秒)
	private Integer breakDurationSec=0;		    //小休时长(秒)
	private Integer holdDurationSec=0;				//保持时长(秒)
	private Integer meetingDurationSec=0;		  //会议时长(秒)
	private Integer trainingDurationSec=0;		//培训时长(秒)
	private Integer afterDurationSec=0;				//后处理时长(秒)
	private Integer otherDurationSec=0;				//其他时长(秒)
	//通话时长，折算成分钟
	private Integer inBoundDuration=0;		//呼入通话时长
	private Integer outBoundDuration=0;		//呼出通话时长
	private Integer totalCallingDuration=0;	//合计时长,呼出通话时长+呼入通话时长
	private Integer dialingDuration=0;		//拨号时长
	private Integer readyDuration=0;		//就绪时长
	private Integer breakDuration=0;		//小休时长
	private Integer holdDuration=0;			//保持时长
	private Integer meetingDuration=0;		//会议时长
	private Integer trainingDuration=0;		//培训时长
	private Integer afterTreatmentDuration=0;//后处理时长
	private Integer otherDuration=0;		//其他时长
	
	
	
	private Integer outBoundSuccRate=0;		//呼出成功率(%):（呼出成功数量/呼出数量） *100 
	private Integer inBoundSuccRate=0;		//应答率(%):（应答数量/呼入数量） *100
	private Integer totalCallingSuccRate=0; //成功率(%):（成功总量/通话总量） *100
	
	public Date getRecordDate() {
		return recordDate;
	}
	public void setRecordDate(Date recordDate) {
		this.recordDate = recordDate;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getAgentId() {
		return agentId;
	}
	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	public Integer getOutBoundCount() {
		return outBoundCount;
	}
	public void setOutBoundCount(Integer outBoundCount) {
		this.outBoundCount = outBoundCount;
	}
	public Integer getOutBoundSuccCount() {
		return outBoundSuccCount;
	}
	public void setOutBoundSuccCount(Integer outBoundSuccCount) {
		this.outBoundSuccCount = outBoundSuccCount;
	}
	public Integer getInBoundCount() {
		return inBoundCount;
	}
	public void setInBoundCount(Integer inBoundCount) {
		this.inBoundCount = inBoundCount;
	}
	public Integer getInBoundSuccCount() {
		return inBoundSuccCount;
	}
	public void setInBoundSuccCount(Integer inBoundSuccCount) {
		this.inBoundSuccCount = inBoundSuccCount;
	}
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
	public Integer getInBoundDuration() {
		return inBoundDuration;
	}
	public void setInBoundDuration(Integer inBoundDuration) {
		this.inBoundDuration = inBoundDuration;
	}
	public Integer getOutBoundDuration() {
		return outBoundDuration;
	}
	public void setOutBoundDuration(Integer outBoundDuration) {
		this.outBoundDuration = outBoundDuration;
	}
	public Integer getTotalCallingDuration() {
		return totalCallingDuration;
	}
	public void setTotalCallingDuration(Integer totalCallingDuration) {
		this.totalCallingDuration = totalCallingDuration;
	}
	public Integer getDialingDuration() {
		return dialingDuration;
	}
	public void setDialingDuration(Integer dialingDuration) {
		this.dialingDuration = dialingDuration;
	}
	public Integer getReadyDuration() {
		return readyDuration;
	}
	public void setReadyDuration(Integer readyDuration) {
		this.readyDuration = readyDuration;
	}
	public Integer getBreakDuration() {
		return breakDuration;
	}
	public void setBreakDuration(Integer breakDuration) {
		this.breakDuration = breakDuration;
	}
	public Integer getHoldDuration() {
		return holdDuration;
	}
	public void setHoldDuration(Integer holdDuration) {
		this.holdDuration = holdDuration;
	}
	public Integer getMeetingDuration() {
		return meetingDuration;
	}
	public void setMeetingDuration(Integer meetingDuration) {
		this.meetingDuration = meetingDuration;
	}
	public Integer getTrainingDuration() {
		return trainingDuration;
	}
	public void setTrainingDuration(Integer trainingDuration) {
		this.trainingDuration = trainingDuration;
	}
	public Integer getAfterTreatmentDuration() {
		return afterTreatmentDuration;
	}
	public void setAfterTreatmentDuration(Integer afterTreatmentDuration) {
		this.afterTreatmentDuration = afterTreatmentDuration;
	}
	public Integer getOtherDuration() {
		return otherDuration;
	}
	public void setOtherDuration(Integer otherDuration) {
		this.otherDuration = otherDuration;
	}
	public Integer getOutBoundSuccRate() {
		return outBoundSuccRate;
	}
	public void setOutBoundSuccRate(Integer outBoundSuccRate) {
		this.outBoundSuccRate = outBoundSuccRate;
	}
	public Integer getInBoundSuccRate() {
		return inBoundSuccRate;
	}
	public void setInBoundSuccRate(Integer inBoundSuccRate) {
		this.inBoundSuccRate = inBoundSuccRate;
	}
	public Integer getTotalCallingSuccRate() {
		return totalCallingSuccRate;
	}
	public void setTotalCallingSuccRate(Integer totalCallingSuccRate) {
		this.totalCallingSuccRate = totalCallingSuccRate;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Integer getInBoundDurationSec() {
		return inBoundDurationSec;
	}
	public void setInBoundDurationSec(Integer inBoundDurationSec) {
		this.inBoundDurationSec = inBoundDurationSec;
	}
	public Integer getOutBoundDurationSec() {
		return outBoundDurationSec;
	}
	public void setOutBoundDurationSec(Integer outBoundDurationSec) {
		this.outBoundDurationSec = outBoundDurationSec;
	}
	public Integer getTotalCallDurationSec() {
		return totalCallDurationSec;
	}
	public void setTotalCallDurationSec(Integer totalCallDurationSec) {
		this.totalCallDurationSec = totalCallDurationSec;
	}
	public Integer getDialingDurationSec() {
		return dialingDurationSec;
	}
	public void setDialingDurationSec(Integer dialingDurationSec) {
		this.dialingDurationSec = dialingDurationSec;
	}
	public Integer getReadyDurationSec() {
		return readyDurationSec;
	}
	public void setReadyDurationSec(Integer readyDurationSec) {
		this.readyDurationSec = readyDurationSec;
	}
	public Integer getBreakDurationSec() {
		return breakDurationSec;
	}
	public void setBreakDurationSec(Integer breakDurationSec) {
		this.breakDurationSec = breakDurationSec;
	}
	public Integer getHoldDurationSec() {
		return holdDurationSec;
	}
	public void setHoldDurationSec(Integer holdDurationSec) {
		this.holdDurationSec = holdDurationSec;
	}
	public Integer getMeetingDurationSec() {
		return meetingDurationSec;
	}
	public void setMeetingDurationSec(Integer meetingDurationSec) {
		this.meetingDurationSec = meetingDurationSec;
	}
	public Integer getTrainingDurationSec() {
		return trainingDurationSec;
	}
	public void setTrainingDurationSec(Integer trainingDurationSec) {
		this.trainingDurationSec = trainingDurationSec;
	}
	public Integer getAfterDurationSec() {
		return afterDurationSec;
	}
	public void setAfterDurationSec(Integer afterDurationSec) {
		this.afterDurationSec = afterDurationSec;
	}
	public Integer getOtherDurationSec() {
		return otherDurationSec;
	}
	public void setOtherDurationSec(Integer otherDurationSec) {
		this.otherDurationSec = otherDurationSec;
	}
	
	

}
