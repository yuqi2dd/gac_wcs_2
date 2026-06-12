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
public class RMConditionDef implements Serializable{

	private String seq;
	private String sortSeq;
	private String entityKey;
	private String attributeKey;
	private RMTable table;
	private Set conditions;
	
	
	public RMTable getTable() {
		return table;
	}
	public void setTable(RMTable table) {
		this.table = table;
	}
	public String getAttributeKey() {
		return attributeKey;
	}
	public void setAttributeKey(String attributeKey) {
		this.attributeKey = attributeKey;
	}
	public String getEntityKey() {
		return entityKey;
	}
	public void setEntityKey(String entityKey) {
		this.entityKey = entityKey;
	}
	public Set getConditions() {
		return conditions;
	}
	public void setConditions(Set conditions) {
		this.conditions = conditions;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	public String getSortSeq() {
		return sortSeq;
	}
	public void setSortSeq(String sortSeq) {
		this.sortSeq = sortSeq;
	}
	

	
	
	
}

