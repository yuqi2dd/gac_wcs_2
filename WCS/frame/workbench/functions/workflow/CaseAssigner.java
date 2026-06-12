package workbench.functions.workflow;

import workbench.entities.generated.MyCase;
import workbench.functions.rule.IRuleManager;

public class CaseAssigner implements Assigner {
	protected IRuleManager ruleManager;
	public void doAssign(MyCase myCase) {
		// TODO Auto-generated method stub
	}
	public IRuleManager getRuleManager() {
		return ruleManager;
	}
	public void setRuleManager(IRuleManager ruleManager) {
		this.ruleManager = ruleManager;
	}
}