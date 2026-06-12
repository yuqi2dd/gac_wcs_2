/*
 * Created on Dec 4, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.bean;

import java.util.HashMap;

import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.functions.reui.IStatusModifiable;

/**
 * 该类用以描述一个规则集的全部信息
 * 
 * @author Ivan Yang
 *
 */
public class RuleSet implements IStatusModifiable,java.io.Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 9049843328234264188L;
	private String status;
	private HashMap entityMap;
	private HashMap attributeMap;
	private HashMap resultDefMap;
	
	private RuleSetTypeInfo ruleSetTypeInfo;
	private RuleSetInfo ruleSetInfo;
	private RuleSetDef ruleSetDef;
	private RuleSetContent ruleSetContent;

	/**
	 * @return Returns the ruleSetInfo.
	 */
	public RuleSetInfo getRuleSetInfo() {
		return ruleSetInfo;
	}

	/**
	 * @param ruleSetInfo The ruleSetInfo to set.
	 */
	public void setRuleSetInfo(RuleSetInfo ruleSetInfo) {
		this.ruleSetInfo = ruleSetInfo;
	}

	/**
	 * @return Returns the ruleSetTypeInfo.
	 */
	public RuleSetTypeInfo getRuleSetTypeInfo() {
		return ruleSetTypeInfo;
	}

	/**
	 * @param ruleSetTypeInfo The ruleSetTypeInfo to set.
	 */
	public void setRuleSetTypeInfo(RuleSetTypeInfo ruleSetTypeInfo) {
		this.ruleSetTypeInfo = ruleSetTypeInfo;
	}

	/**
	 * @param ruleSetContent The ruleSetContent to set.
	 */
	public void setRuleSetContent(RuleSetContent ruleSetContent) {
		this.ruleSetContent = ruleSetContent;
	}

	/**
	 * @param ruleSetDef The ruleSetDef to set.
	 */
	public void setRuleSetDef(RuleSetDef ruleSetDef) {
		this.ruleSetDef = ruleSetDef;
	}

	/**
	 * @return Returns the attributeMap.
	 */
	public HashMap getAttributeMap() {
		return attributeMap;
	}

	/**
	 * @param attributeMap The attributeMap to set.
	 */
	public void setAttributeMap(HashMap attributeMap) {
		this.attributeMap = attributeMap;
	}

	/**
	 * @return Returns the entityMap.
	 */
	public HashMap getEntityMap() {
		return entityMap;
	}

	/**
	 * @param entityMap The entityMap to set.
	 */
	public void setEntityMap(HashMap entityMap) {
		this.entityMap = entityMap;
	}

	/**
	 * @return Returns the resultDefMap.
	 */
	public HashMap getResultDefMap() {
		return resultDefMap;
	}

	/**
	 * @param resultDefMap The resultDefMap to set.
	 */
	public void setResultDefMap(HashMap resultDefMap) {
		this.resultDefMap = resultDefMap;
	}

	/**
	 * @return Returns the tableMap.
	 */
	public HashMap getTableMap() {
		return getRuleSetContent().getTables();
	}

	/**
	 * @param tableMap The tableMap to set.
	 */
	public void setTableMap(HashMap tableMap) {
		getRuleSetContent().setTables(tableMap);
	}

	/**
	 * @return Returns the pkg.
	 */
	public String getPkg() {
		return getRuleSetDef().getPkg();
	}

	/**
	 * @return Returns the ruleSetContent.
	 */
	public RuleSetContent getRuleSetContent() {
		return ruleSetContent;
	}

	/**
	 * @return Returns the ruleSetDef.
	 */
	public RuleSetDef getRuleSetDef() {
		return ruleSetDef;
	}

	/**
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * @param status The status to set.
	 */
	public void setStatus(String status) {
		this.status = status;
	}
	
}
