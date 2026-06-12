package workbench.apps.css.functions.ccs.server;

import java.util.List;

public class RecordResponse {
	private int resultCode;
	private String resultDesc;
	private int resultCount;
	
//	private String cssId;
//	private String cssTime;
//	private String cssUserId;
//	private String cssUserName;
//	private String cssUserRole;
//	private String cssCustType;
//	private String cssStatus;
//	private String cssRemark;
	private List recordList;
	
	public int getResultCode() {
		return resultCode;
	}
	public void setResultCode(int resultCode) {
		this.resultCode = resultCode;
	}
	public String getResultDesc() {
		return resultDesc;
	}
	public void setResultDesc(String resultDesc) {
		this.resultDesc = resultDesc;
	}
	public int getResultCount() {
		return resultCount;
	}
	public void setResultCount(int resultCount) {
		this.resultCount = resultCount;
	}
//	public String getCssId() {
//		return cssId;
//	}
//	public void setCssId(String cssId) {
//		this.cssId = cssId;
//	}
//	public String getCssTime() {
//		return cssTime;
//	}
//	public void setCssTime(String cssTime) {
//		this.cssTime = cssTime;
//	}
//	public String getCssUserId() {
//		return cssUserId;
//	}
//	public void setCssUserId(String cssUserId) {
//		this.cssUserId = cssUserId;
//	}
//	public String getCssUserName() {
//		return cssUserName;
//	}
//	public void setCssUserName(String cssUserName) {
//		this.cssUserName = cssUserName;
//	}
//	public String getCssUserRole() {
//		return cssUserRole;
//	}
//	public void setCssUserRole(String cssUserRole) {
//		this.cssUserRole = cssUserRole;
//	}
//	public String getCssCustType() {
//		return cssCustType;
//	}
//	public void setCssCustType(String cssCustType) {
//		this.cssCustType = cssCustType;
//	}
//	public String getCssStatus() {
//		return cssStatus;
//	}
//	public void setCssStatus(String cssStatus) {
//		this.cssStatus = cssStatus;
//	}
//	public String getCssRemark() {
//		return cssRemark;
//	}
//	public void setCssRemark(String cssRemark) {
//		this.cssRemark = cssRemark;
//	}
	public List getRecordList() {
//		this.recordList.add(this.cssId);
//		this.recordList.add(this.cssTime);
//		this.recordList.add(this.cssUserId);
//		this.recordList.add(this.cssUserName);
//		this.recordList.add(this.cssUserRole);
//		this.recordList.add(this.cssCustType);
//		this.recordList.add(this.cssStatus);
//		this.recordList.add(this.cssRemark);
//		this.recordList.add(this.recordList);

		return this.recordList;
	}
	public void setRecordList(List recordList) {
		this.recordList = recordList;
	}

}
