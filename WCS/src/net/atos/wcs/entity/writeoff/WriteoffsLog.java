package net.atos.wcs.entity.writeoff;

import java.sql.Timestamp;

public class WriteoffsLog {

	private String id;
	
	private String caseId;
	private String waiveoffId;
	private String userId;
	private Timestamp operateTime;
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getWaiveoffId() {
		return waiveoffId;
	}
	public void setWaiveoffId(String waiveoffId) {
		this.waiveoffId = waiveoffId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public Timestamp getOperateTime() {
		return operateTime;
	}
	public void setOperateTime(Timestamp operateTime) {
		this.operateTime = operateTime;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	

}
