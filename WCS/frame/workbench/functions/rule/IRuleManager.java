package workbench.functions.rule;

import javax.rules.admin.RuleAdministrator;

public interface IRuleManager extends IRuleExecutor {
	public RuleAdministrator getRuleAdministrator();

	/**
	 * @param ruleSetName 规则集名称
	 * @param ruleContent 规则集drl内容
	 * @return boolean  success or failed.
	 */
	public boolean deploy(String ruleSetName,String drlContent);

	public void parseCheck(String drlContent) throws Exception;
}
