/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.bean;

import java.util.HashSet;

/**
 * 用以描述规则集的定义；
 * 该对象映射到规则集定义的XML文件；
 * 
 * @author Ivan Yang
 *
 */
public class RuleSetDef implements java.io.Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2427608966733050442L;
	private String pkg;
	private HashSet entitys;
	private HashSet resultDefs;
	
	/**
	 * @return Returns the pkg.
	 */
	public String getPkg() {
		return pkg;
	}
	/**
	 * @param pkg The pkg to set.
	 */
	public void setPkg(String pkg) {
		this.pkg = pkg;
	}
	/**
	 * @return Returns the entitys.
	 */
	public HashSet getEntitys() {
		return entitys;
	}
	/**
	 * @param entitys The entitys to set.
	 */
	public void setEntitys(HashSet entitys) {
		this.entitys = entitys;
	}
	/**
	 * @return Returns the resultDefs.
	 */
	public HashSet getResultDefs() {
		return resultDefs;
	}
	/**
	 * @param resultDefs The resultDefs to set.
	 */
	public void setResultDefs(HashSet resultDefs) {
		this.resultDefs = resultDefs;
	}

	
	
	
}

