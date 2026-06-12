package net.atos.wcs.entity.tabPage;



/**
 * CtCaseTypeOperate entity. @author MyEclipse Persistence Tools
 */

public class TabPageLink  implements java.io.Serializable {
	
	private String id;
	private String caseTypeId;
    private String tabPageCode;
    private String position;
    private String type;
    private String taskCategoryId;
    private int pageOrder;
    private String isSME;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getCaseTypeId() {
		return caseTypeId;
	}
	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}
	public String getTabPageCode() {
		return tabPageCode;
	}
	public void setTabPageCode(String tabPageCode) {
		this.tabPageCode = tabPageCode;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getTaskCategoryId() {
		return taskCategoryId;
	}
	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}
	public int getPageOrder() {
		return pageOrder;
	}
	public void setPageOrder(int pageOrder) {
		this.pageOrder = pageOrder;
	}
	public String getIsSME() {
		return isSME;
	}
	public void setIsSME(String isSME) {
		this.isSME = isSME;
	}
}