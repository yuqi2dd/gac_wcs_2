package workbench.functions.cc.userPerformance.service;

public class UserActionClassify {
	private String actionCodeId;
	private int count=0;
	private String actionComment;
	private String actionCodeName;
	public String getActionComment() {
		return actionComment;
	}
	public void setActionComment(String actionComment) {
		this.actionComment = actionComment;
	}
	public String getActionCodeName() {
		return actionCodeName;
	}
	public void setActionCodeName(String actionCodeName) {
		this.actionCodeName = actionCodeName;
	}
	public String getActionCodeId() {
		return actionCodeId;
	}
	public void setActionCodeId(String actionCodeId) {
		this.actionCodeId = actionCodeId;
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	
	
}
