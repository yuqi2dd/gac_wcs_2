package workbench.functions.reui.bean;

import java.io.Serializable;

import workbench.functions.reui.ISortAble;

public class ConditionDef implements ISortAble, Serializable{

	private static final long serialVersionUID = 5913648969855528177L;
	
	private String seq;
	private String key;
	private Attribute attribute;
	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public Attribute getAttribute() {
		return attribute;
	}
	public void setAttribute(Attribute attribute) {
		this.attribute = attribute;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	
}
