package workbench.functions.rule;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class RuleManager {
	private static IRuleManager ruleManagerImpl;
	
	public static  IRuleManager getInstance(){
		if(ruleManagerImpl == null) {
			ruleManagerImpl = (IRuleManager)BeanLoader.getBean("ruleManager");
		}
		if(ruleManagerImpl == null)
			throw Exceptions.code("rule.err_missing_ruleManager");
		return ruleManagerImpl;
	}

	public static IRuleManager getRuleManagerImpl() {
		return ruleManagerImpl;
	} 

	public static void setRuleManagerImpl(IRuleManager ruleManagerImpl) {
		RuleManager.ruleManagerImpl = ruleManagerImpl;
	}


	
}
