/*
 * Created on May 24, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.bean;

import java.io.Serializable;

/**
 * @author Ivan Yang
 *
 */
public class OperatorParam implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2725172082955077415L;
	private String key;
	private String label;
	
	
	public OperatorParam(String key, String label) {
		super();
		this.key = key;
		this.label = label;
	}
	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public String getLabel() {
		return label;
	}
	public void setLabel(String label) {
		this.label = label;
	}
	
}
