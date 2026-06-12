package workbench.functions.workflow;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-4-12
 */
public class WfRuleResult extends WfResult{
	boolean passCheck;
	String nextStepId;
	String nextStepStatus;
	String ruleBean;
	
	public String getRuleBean() {
		return ruleBean;
	}

	public void setRuleBean(String ruleBean) {
		this.ruleBean = ruleBean;
	}

	public WfRuleResult(){
	}
	
	public boolean isPassCheck() {
		return passCheck;
	}

	public void setPassCheck(boolean passCheck) {
		this.passCheck = passCheck;
	}


	public String getNextStepId() {
		return nextStepId;
	}

	public void setNextStepId(String nextStepId) {
		this.nextStepId = nextStepId;
	}

	public String getNextStepStatus() {
		return nextStepStatus;
	}

	public void setNextStepStatus(String nextStepStatus) {
		this.nextStepStatus = nextStepStatus;
	}
}
