package workbench.functions.workflow.function;

import java.sql.Timestamp;

public class CustomActionArgs {
	private String actionType;
	private double amount;
	private Timestamp deadLine;
	
	
	public String getActionType() {
		return actionType;
	}
	public void setActionType(String actionType) {
		this.actionType = actionType;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public Timestamp getCommitDate() {
		return deadLine;
	}
	public void setCommitDate(Timestamp deadLine) {
		this.deadLine = deadLine;
	}
}
