package net.atos.wcs.entity.appinfo;

import java.util.Date;

public class AppSensitiveHis {
	private String id;
	private String modleType;
	private String operateType;
	private String operator;
	private Date operateTime;
	private String content;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getModleType() {
		return modleType;
	}
	public void setModleType(String modleType) {
		this.modleType = modleType;
	}
	public String getOperateType() {
		return operateType;
	}
	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}
	public String getOperator() {
		return operator;
	}
	public void setOperator(String operator) {
		this.operator = operator;
	}
	public Date getOperateTime() {
		return operateTime;
	}
	public void setOperateTime(Date operateTime) {
		this.operateTime = operateTime;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	
	
}
