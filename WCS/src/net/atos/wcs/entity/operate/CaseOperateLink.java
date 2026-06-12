package net.atos.wcs.entity.operate;



/**
 * CtCaseTypeOperate entity. @author MyEclipse Persistence Tools
 */

public class CaseOperateLink  implements java.io.Serializable {

	// Fields    
	private String id;
	private String caseTypeId;
	private String operateCode;
	private String position;
	private String type;
	private String taskCategoryId;
	private String isSME;
	private int operateOrder;
	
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
	public String getOperateCode() {
		return operateCode;
	}
	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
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
	public String getIsSME() {
		return isSME;
	}
	public void setIsSME(String isSME) {
		this.isSME = isSME;
	}
	public int getOperateOrder() {
		return operateOrder;
	}
	public void setOperateOrder(int operateOrder) {
		this.operateOrder = operateOrder;
	}
	
	
		

}