package workbench.functions.reui.bean;

import java.io.Serializable;


public class StatusItem implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -7293316171284518985L;
	private String from;
	private String to;
	private String action;
	private boolean execute;
	
	
	public StatusItem(String from, String action, String to, boolean execute) {
		this.action = action;
		this.execute = execute;
		this.from = from;
		this.to = to;
	}
	
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public boolean isExecute() {
		return execute;
	}
	public void setExecute(boolean execute) {
		this.execute = execute;
	}
	public String getFrom() {
		return from;
	}
	public void setFrom(String from) {
		this.from = from;
	}
	public String getTo() {
		return to;
	}
	public void setTo(String to) {
		this.to = to;
	}
	
}
