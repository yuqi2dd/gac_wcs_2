/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.entities.generated;

import java.io.Serializable;
import java.sql.Timestamp;


/**
 * @author Ivan Yang
 *
 */
public class RuleSetInfo implements Serializable{

	private String seq;//规则集主健 由sequence
	private String deployMethod;
	private Timestamp deployTime;
	private Timestamp preDeployTime;
	private String modifyUser;//最后修改的操作员
	private Timestamp modifyTime;//最后修改时间
	private String approveUser;//最后审批的操作员
	private Timestamp approveTime;//最后审批时间
	private RuleSetTypeInfo ruleSetType;//规则集所对应的规则种类的ID
	
	

	/**
	 * @return Returns the deployTime.
	 */
	public Timestamp getDeployTime() {
		return deployTime;
	}
	/**
	 * @param deployTime The deployTime to set.
	 */
	public void setDeployTime(Timestamp deployTime) {
		this.deployTime = deployTime;
	}
	/**
	 * @return Returns the preDeployTime.
	 */
	public Timestamp getPreDeployTime() {
		return preDeployTime;
	}
	/**
	 * @param preDeployTime The preDeployTime to set.
	 */
	public void setPreDeployTime(Timestamp preDeployTime) {
		this.preDeployTime = preDeployTime;
	}
	/**
	 * @return Returns the deployMethod.
	 */
	public String getDeployMethod() {
		return deployMethod;
	}
	/**
	 * @param deployMethod The deployMethod to set.
	 */
	public void setDeployMethod(String deployMethod) {
		this.deployMethod = deployMethod;
	}
	public Timestamp getApproveTime() {
		return approveTime;
	}
	public void setApproveTime(Timestamp approveTime) {
		this.approveTime = approveTime;
	}
	public String getApproveUser() {
		if(approveUser == null) return "";
		return approveUser;
	}
	public void setApproveUser(String approveUser) {
		this.approveUser = approveUser;
	}
	public Timestamp getModifyTime() {
		return modifyTime;
	}
	public void setModifyTime(Timestamp modifyTime) {
		this.modifyTime = modifyTime;
	}
	public String getModifyUser() {
		return modifyUser;
	}
	public void setModifyUser(String modifyUser) {
		this.modifyUser = modifyUser;
	}
	public RuleSetTypeInfo getRuleSetType() {
		return ruleSetType;
	}
	public void setRuleSetType(RuleSetTypeInfo ruleSetType) {
		this.ruleSetType = ruleSetType;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	
	
	
}

