package workbench.functions.reui.bean;

import java.io.Serializable;
import java.util.List;

public class Row4View implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -296870065650411171L;
	private Row row;
	private List conditionList;
	private List resultList;
	
	public Row4View(Row row) {
		super();
		this.row = row;
	}
	
	public Row getRow() {
		return row;
	}
	public void setRow(Row row) {
		this.row = row;
	}
	public List getConditionList() {
		return conditionList;
	}

	public void setConditionList(List conditionList) {
		this.conditionList = conditionList;
	}

	public List getResultList() {
		return resultList;
	}

	public void setResultList(List resultList) {
		this.resultList = resultList;
	}
	
	
	
}
