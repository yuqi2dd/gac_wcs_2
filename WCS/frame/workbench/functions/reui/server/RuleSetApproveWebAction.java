package workbench.functions.reui.server;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

import org.dom4j.DocumentException;

import workbench.core.web.DaoWebAction;
import workbench.functions.reui.RuleSetHandler;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.functions.reui.helper.RuleSetHelper;

public class RuleSetApproveWebAction extends DaoWebAction {
	
	public Object actViewRules() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		getRequest().setAttribute("rules", RuleSetHandler.getInstance().getApproveRuleSetTypeInfos().iterator());
		return success();
	}
	
	public Object actViewRuleDetail() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String ruleKey = request("ruleKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user, true);
		getRequest().setAttribute("const", RuleSetHandler.getInstance().getConstant());
		getRequest().setAttribute("curRuleSetSeq", ruleSet.getRuleSetInfo().getSeq());
		getRequest().setAttribute("deployMethod", ruleSet.getRuleSetInfo().getDeployMethod());
		getRequest().setAttribute("deployTime", RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getDeployTime()));
		getRequest().setAttribute("modifyInfo", ruleSet.getRuleSetInfo().getModifyUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getModifyTime()));
		getRequest().setAttribute("approveInfo", ruleSet.getRuleSetInfo().getApproveUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getApproveTime()));
		getRequest().setAttribute("rules", RuleSetHandler.getRuleSetTypeInfos().iterator());
		getRequest().setAttribute("ruleKey", ruleKey);
		getRequest().setAttribute("ruleType", ruleSet.getRuleSetTypeInfo().getSeq());
		getRequest().setAttribute("note", ruleSet.getRuleSetTypeInfo().getRuleSetName());
		getRequest().setAttribute("description", ruleSet.getRuleSetTypeInfo().getDescription());
		getRequest().setAttribute("status", ruleSet.getStatus());
		getRequest().setAttribute("entities", RuleSetHandler.getInstance().getEntities(ruleSet).iterator());
		getRequest().setAttribute("results", RuleSetHandler.getInstance().getResultDefs(ruleSet).iterator());
		getRequest().setAttribute("tables", RuleSetHandler.getInstance().getTables(ruleSet).iterator());
		return success();
	}

	public Object actViewTable() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleKey = request("ruleKey").stringValue();
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user, true);
		Table table = RuleSetHandler.getInstance().getTable(ruleSet, tableName);
		getRequest().setAttribute("ruleKey", ruleKey);
		getRequest().setAttribute("ruleType", ruleType);
		getRequest().setAttribute("tableName", tableName);
		List results = RuleSetHandler.getInstance().getResultDefs(ruleSet);
		List condDefs = RuleSetHandler.getInstance().getConditionDefs(ruleSet, tableName);
		getRequest().setAttribute("colSize", String.valueOf(results.size() + condDefs.size() + 1));
		getRequest().setAttribute("tableNote", table.getName());
		getRequest().setAttribute("results", results.iterator());
		getRequest().setAttribute("condDefs", condDefs.iterator());
		getRequest().setAttribute("condInputs", RuleSetHandler.getInstance().getConditionInputs(condDefs, new HashMap()).iterator());
		getRequest().setAttribute("resultInputs", RuleSetHandler.getInstance().getResultInputs(results, new HashMap()).iterator());
		getRequest().setAttribute("rows", RuleSetHandler.getInstance().getRows(ruleSet, tableName, condDefs, results).iterator());
		return success();
	}
	

	public Object actApprove() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user, true);
		RuleSetHandler.getInstance().ruleSetApprove(ruleSet, user,ruleType);
		actViewRules();
		return success();
	}

	public Object actReject() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user, true);
		RuleSetHandler.getInstance().ruleSetReject(ruleSet,ruleType);
		actViewRules();
		return success();
	}

	public Object actViewScript() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user, true);
		String content = DroolsHelper.getDrl(ruleSet);
		String c2 = DroolsHelper.content4View(content);
		System.out.println(c2);
		
		logger.debug(c2);
		
		getRequest().setAttribute("content", c2);
		getRequest().setAttribute("result", DroolsHelper.check(content));
		return actViewRuleDetail();
	}
	
}
