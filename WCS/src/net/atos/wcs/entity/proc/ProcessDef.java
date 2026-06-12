package net.atos.wcs.entity.proc;

import java.util.HashSet;
import java.util.Set;

public class ProcessDef {
	private String procDefKey;
	private String procDefNameCn;
	private String procDefNameEn;
	private String procDefDesc;
	private String approveUrl;
	
	private Set nodeList = new HashSet(0);
	
	public String getProcDefKey() {
		return procDefKey;
	}
	public void setProcDefKey(String procDefKey) {
		this.procDefKey = procDefKey;
	}
	
	public String getProcDefNameCn() {
		return procDefNameCn;
	}
	public void setProcDefNameCn(String procDefNameCn) {
		this.procDefNameCn = procDefNameCn;
	}
	public String getProcDefNameEn() {
		return procDefNameEn;
	}
	public void setProcDefNameEn(String procDefNameEn) {
		this.procDefNameEn = procDefNameEn;
	}
	public String getProcDefDesc() {
		return procDefDesc;
	}
	public void setProcDefDesc(String procDefDesc) {
		this.procDefDesc = procDefDesc;
	}
	public Set getNodeList() {
		return nodeList;
	}
	
	public String getApproveUrl() {
		return approveUrl;
	}
	public void setApproveUrl(String approveUrl) {
		this.approveUrl = approveUrl;
	}
	public void setNodeList(Set nodeList) {
		this.nodeList = nodeList;
	}
}
