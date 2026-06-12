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
public class RMResult implements Serializable{

	private String seq;
	private String key;
	private String value;
	private RMRow row;
	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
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
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	
	
	
}

