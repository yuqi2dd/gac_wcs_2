package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.HashMap;

import workbench.functions.reui.ISortAble;
import workbench.functions.reui.IStatusModifiable;

public class Table implements ISortAble, IStatusModifiable, Serializable{

	private static final long serialVersionUID = 4438888959296326112L;
	private String seq;
	private String key;
	private String name;
	private HashMap conditionDefMap;
	private transient RuleSet rule;
	private String status;
	
	/*
	 * List rowList
	 * 		|
	 * 		+ Row
	 * 			|
	 * 			+ String rowNum
	 * 			|
	 * 			+ Map conditionCellMap
	 * 			|		|
	 * 			|		+ KEY: String
	 * 			|		|
	 * 			|		+ VALUE: ConditionCell
	 * 			|
	 * 			+ Map resultCellMap
	 * 					|
	 * 					+ KEY: String
	 * 					|
	 * 					+ VALUE: ResultCell
	 */
	private HashMap rowMap;

	
	public HashMap getRowMap() {
		return rowMap;
	}
	public void setRowMap(HashMap rowMap) {
		this.rowMap = rowMap;
	}
	public RuleSet getRule() {
		return rule;
	}
	public void setRule(RuleSet rule) {
		this.rule = rule;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	/**
	 * @return Returns the name.
	 */
	public String getName() {
		return name;
	}
	/**
	 * @param name The name to set.
	 */
	public void setName(String name) {
		this.name = name;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public HashMap getConditionDefMap() {
		return conditionDefMap;
	}
	public void setConditionDefMap(HashMap conditionDefMap) {
		this.conditionDefMap = conditionDefMap;
	}

	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	
}
