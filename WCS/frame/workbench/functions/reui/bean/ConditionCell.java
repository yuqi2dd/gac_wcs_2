package workbench.functions.reui.bean;

import java.io.Serializable;

import workbench.functions.reui.BaseOperator;
import workbench.functions.reui.ISortAble;

public class ConditionCell implements ISortAble,Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -4588500974971692894L;
	private ConditionDef conditionDef;
	private BaseOperator operator;
	private String value;
	
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public ConditionDef getConditionDef() {
		return conditionDef;
	}
	public void setConditionDef(ConditionDef conditionDef) {
		this.conditionDef = conditionDef;
	}
	public BaseOperator getOperator() {
		return operator;
	}
	public void setOperator(BaseOperator operator) {
		this.operator = operator;
	}
	public String getSeq() {
		return getConditionDef().getSeq();
	}
	public void setSeq(String key) {
		throw new RuntimeException("Unimplement Method!");
	}
	public String getKey() {
		return getConditionDef().getKey();
	}

}
