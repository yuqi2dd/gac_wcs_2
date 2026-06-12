/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.entities.generated;

import java.io.Serializable;
import java.util.Set;


/**
 * @author Ivan Yang
 *
 */
public class RMTable implements Serializable{

	private String seq;
	private String sortSeq;
	private String tableName;
	private RuleSetInfo ruleSetInfo;
	private Set rows;
	private Set conditionDefs;
	
	
	public Set getConditionDefs() {
		return conditionDefs;
	}
	public void setConditionDefs(Set conditionDefs) {
		this.conditionDefs = conditionDefs;
	}
	public Set getRows() {
		return rows;
	}
	public void setRows(Set rows) {
		this.rows = rows;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	public RuleSetInfo getRuleSetInfo() {
		return ruleSetInfo;
	}
	public void setRuleSetInfo(RuleSetInfo ruleSetInfo) {
		this.ruleSetInfo = ruleSetInfo;
	}
	public String getSortSeq() {
		return sortSeq;
	}
	public void setSortSeq(String sortSeq) {
		this.sortSeq = sortSeq;
	}
	public String getTableName() {
		return tableName;
	}
	public void setTableName(String tableName) {
		this.tableName = tableName;
	}
	
	
	
}

