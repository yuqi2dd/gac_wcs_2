package workbench.functions.reui.server;

import java.io.IOException;

import org.dom4j.DocumentException;

import workbench.core.web.DaoWebAction;
import workbench.functions.reui.RuleSetHandler;

public class RuleEngineWebAction extends DaoWebAction {

	
	public Object actViewRules() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		getRequest().setAttribute("rules", RuleSetHandler.getRuleSetTypeInfos().iterator());
		return success();
	}
	
	public Object actReset() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		RuleSetHandler.removeEditRuleSet(ruleType);
		actViewRules();
		return success();
	}
	
}
