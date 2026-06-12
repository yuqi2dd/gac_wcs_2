package net.atos.wcs.sms.help;


public class SelectorCondition {
	private String name;
	private String columnName;
	private String des;
	private String type;
	private boolean isNeed;
	private String[] operators;
	private String singleLength;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getColumnName() {
		return columnName;
	}
	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}
	public String getDes() {
		return des;
	}
	public void setDes(String des) {
		this.des = des;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String[] getOperators() {
		return operators;
	}
	public void setOperators(String[] operators) {
		this.operators = operators;
	}
	public boolean isNeed() {
		return isNeed;
	}
	public void setNeed(boolean isNeed) {
		this.isNeed = isNeed;
	}
	public String getSingleLength() {
		return singleLength;
	}
	public void setSingleLength(String singleLength) {
		this.singleLength = singleLength;
	}
	
}
