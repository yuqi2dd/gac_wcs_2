package net.atos.wcs.entity.waiveOff;

import java.sql.Timestamp;

public class WaiveOffCancel {
	private String id;
	private String waiveoffId;
	private String caseId;
	private String cancelUser;
	private Timestamp cancelTime;
	private String cancelReason;
	private String procInstId;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getWaiveoffId() {
		return waiveoffId;
	}
	public void setWaiveoffId(String waiveoffId) {
		this.waiveoffId = waiveoffId;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getCancelUser() {
		return cancelUser;
	}
	public void setCancelUser(String cancelUser) {
		this.cancelUser = cancelUser;
	}
	public Timestamp getCancelTime() {
		return cancelTime;
	}
	public void setCancelTime(Timestamp cancelTime) {
		this.cancelTime = cancelTime;
	}
	public String getCancelReason() {
		return cancelReason;
	}
	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}
	public String getProcInstId() {
		return procInstId;
	}
	public void setProcInstId(String procInstId) {
		this.procInstId = procInstId;
	}
	
	
}
