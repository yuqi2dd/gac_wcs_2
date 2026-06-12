package workbench.functions.reui.bean;

import java.io.Serializable;

import workbench.functions.reui.ISortAble;

public class ResultCell implements ISortAble,Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -6108945259264704999L;
	private ResultDef resultDef;
//	private String key;
	private String value;
	
	public ResultDef getResultDef() {
		return resultDef;
	}

	public void setResultDef(ResultDef resultDef) {
		this.resultDef = resultDef;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
	public String getSeq() {
		return getResultDef().getSeq();
	}
	public void setSeq(String seq) {
		throw new RuntimeException("Unimplement Method!");
	}
//	public void setKey(String key) {
//		this.key = key;
//	}
	public String getKey() {
		return getResultDef().getKey();
	}
	
}
