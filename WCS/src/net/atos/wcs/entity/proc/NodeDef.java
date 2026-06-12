package net.atos.wcs.entity.proc;

public class NodeDef {
	private String nodeDefKey;
	private ProcessDef procDef;
	private String nodeDefNameCn;
	private String nodeDefNameEn;
	private Integer nodeSort;
	private String nodeDefDesc;
	private String nodePrivilege;
	
	public String getNodeDefKey() {
		return nodeDefKey;
	}
	public void setNodeDefKey(String nodeDefKey) {
		this.nodeDefKey = nodeDefKey;
	}
	
	public ProcessDef getProcDef() {
		return procDef;
	}
	public void setProcDef(ProcessDef procDef) {
		this.procDef = procDef;
	}
	
	public String getNodeDefNameCn() {
		return nodeDefNameCn;
	}
	public void setNodeDefNameCn(String nodeDefNameCn) {
		this.nodeDefNameCn = nodeDefNameCn;
	}
	public String getNodeDefNameEn() {
		return nodeDefNameEn;
	}
	public void setNodeDefNameEn(String nodeDefNameEn) {
		this.nodeDefNameEn = nodeDefNameEn;
	}
	public Integer getNodeSort() {
		return nodeSort;
	}
	public void setNodeSort(Integer nodeSort) {
		this.nodeSort = nodeSort;
	}
	public String getNodeDefDesc() {
		return nodeDefDesc;
	}
	public void setNodeDefDesc(String nodeDefDesc) {
		this.nodeDefDesc = nodeDefDesc;
	}
	public String getNodePrivilege() {
		return nodePrivilege;
	}
	public void setNodePrivilege(String nodePrivilege) {
		this.nodePrivilege = nodePrivilege;
	}
}
