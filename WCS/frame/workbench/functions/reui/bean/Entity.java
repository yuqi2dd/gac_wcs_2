package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.List;

public class Entity implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 5903545035502210439L;
	private String note;
	private String cls;
	private List attrList;
	private String alias;
	
	public String getAlias() {
		return alias;
	}
	public void setAlias(String alias) {
		this.alias = alias;
	}
	public String getCls() {
		return cls;
	}
	public void setCls(String cls) {
		this.cls = cls;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public List getAttrList() {
		return attrList;
	}
	public void setAttrList(List attrList) {
		this.attrList = attrList;
	}
	
}
