/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.entities.generated;

import java.io.Serializable;


/**
 * @author Ivan Yang
 *
 */
public class RMCondition implements Serializable{

	private String seq;
	private String operator;
	private RMRow row;
	private RMConditionDef conditionDef;
	private String value;
	
	
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public RMConditionDef getConditionDef() {
		return conditionDef;
	}
	public void setConditionDef(RMConditionDef conditionDef) {
		this.conditionDef = conditionDef;
	}
	public String getOperator() {
		return operator;
	}
	public void setOperator(String operator) {
		this.operator = operator;
	}
	public RMRow getRow() {
		return row;
	}
	public void setRow(RMRow row) {
		this.row = row;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
}

