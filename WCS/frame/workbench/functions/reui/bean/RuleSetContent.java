/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.HashMap;

/**
 * 用以描述规则集的内容，即决策表的组合；
 * 给对象将被序列化后持久化；
 * 
 * @author Ivan Yang
 *
 */
public class RuleSetContent implements Serializable, Cloneable{

	private static final long serialVersionUID = 2161325166862137463L;
	
	private HashMap tables;

	/**
	 * @return Returns the tables.
	 */
	public HashMap getTables() {
		return tables;
	}

	/**
	 * @param tables The tables to set.
	 */
	public void setTables(HashMap tables) {
		this.tables = tables;
	}

	
	
}

