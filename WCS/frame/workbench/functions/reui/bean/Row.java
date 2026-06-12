package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import workbench.functions.reui.ISortAble;

public class Row implements ISortAble,Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8596956998911613412L;
	private String seq;
	private Table table;
	private String key;
	private HashMap conditionCellMap;
	private HashMap resultCellMap;
	private String statusCode;
	
	public String getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}
	public HashMap getConditionCellMap() {
		return conditionCellMap;
	}
	public void setConditionCellMap(HashMap conditionCellMap) {
		this.conditionCellMap = conditionCellMap;
	}
	public HashMap getResultCellMap() {
		return resultCellMap;
	}
	public void setResultCellMap(HashMap map) {
		this.resultCellMap = map;
	}
	public Table getTable() {
		return table;
	}
	public void setTable(Table table) {
		this.table = table;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public String getSeq() {
		return seq;
	}
	public void setSeq(String seq) {
		this.seq = seq;
	}
	
}
