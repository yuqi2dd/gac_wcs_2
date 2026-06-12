/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.entities.generated;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Set;


/**
 * @author Ivan Yang
 *
 */
public class RMRow implements Serializable{

	private String seq;
	private String sortSeq;
	private RMTable table;
	private Set conditions;
	private Set results;
	

	
	public Set getConditions() {
		return conditions;
	}
	public void setConditions(Set conditions) {
		this.conditions = conditions;
	}
	public Set getResults() {
		return results;
	}
	public void setResults(Set results) {
		this.results = results;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	public RMTable getTable() {
		return table;
	}
	public void setTable(RMTable table) {
		this.table = table;
	}
	public String getSortSeq() {
		return sortSeq;
	}
	public void setSortSeq(String sortSeq) {
		this.sortSeq = sortSeq;
	}
	
	
	
}

