package workbench.core.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.exceptions.Debug;

public class WebflowImpl implements IWebflow{
	
	Map pushRulesMap = new HashMap();
	Map pullRulesMap = new HashMap();
	
	IWebflow defaultFlow;
	
	public Map getPushRulesMap(){
		return pushRulesMap;
	}
	
	public Map getPullRulesMap(){
		return pullRulesMap;
	}
	
	public void setDefaultFlow(IWebflow defaultFlow){
		this.defaultFlow = defaultFlow;
	}
	
	public void setBaseFlow(WebflowImpl flow){
		if(flow != null){
			pushRulesMap.putAll(flow.getPushRulesMap());
			pullRulesMap.putAll(flow.getPullRulesMap());
		}
	}
	
	NavRule getNavRule(Map rulesMap, WebContext context, String viewName){
		List rules = (List)rulesMap.get(context.getObjectEvent());
		NavRule matchRule = null;
		if(rules != null){
			String referer = context.getReferer();
			int i,n=rules.size();
			for(i=0;i<n;i++){
				NavRule rule = (NavRule)rules.get(i);
				if(viewName.equals(rule.getViewName())){
					if(rule.matches(referer)){
						matchRule = rule;
						break;
					}
				}
			}
		}		
		return matchRule;
	}
	
	public void addNavRules(Map rulesMap, List navRules){
		if(navRules == null)
			return;
		
		int i,n=navRules.size();
		for(i=0;i<n;i++){
			NavRule rule = (NavRule)navRules.get(i);
			String ruleKey = rule.getRuleKey();
			Debug.check(ruleKey);
			List rules = (List)rulesMap.get(ruleKey);
			if(rules == null){
				rules = new ArrayList();
				rulesMap.put(ruleKey,rules);
			}
			rules.add(0,rule);
		}
	}
	
	public void setPushRules(List navRules){
		pushRulesMap.clear();
		addNavRules(pushRulesMap,navRules);
	}
	
	public void setPullRules(List pullRules){
		pullRulesMap.clear();
		addNavRules(pullRulesMap,pullRules);
	}
	
	boolean isPullRequest(WebContext context){
		String requestURI = context.getRequestURI();
		return requestURI.indexOf(WebConstants.WEB_ENGINE_PATH) < 0;
	}

	public Object getNextView(WebContext context, String dispatchMethod, String viewName) {
		Debug.check(context);
		Debug.check(dispatchMethod);
		Debug.check(viewName);
		
		if(viewName.equals(VIEW_DEFAULT)){
			if(isPullRequest(context)){
				String pullRule = context.getRequest().getParameter(WebConstants.VAR_PULL_RULE);
				if(pullRule == null){
					return null;
				}else{
					NavRule matchRule = getNavRule(pullRulesMap,context,pullRule);
					if(matchRule == null){
						if(defaultFlow != null)
							return defaultFlow.getNextView(context,dispatchMethod,viewName);
						return null;
					}else{
						return new WebEventResult(matchRule.getDispatchMethod(),matchRule.buildUrl(context));						
					}
				}
			}
		}
		
		NavRule matchRule = getNavRule(pushRulesMap,context,viewName);
		
		if(matchRule == null){
			if(defaultFlow != null)
				return defaultFlow.getNextView(context,dispatchMethod,viewName);
			return new WebEventResult(dispatchMethod,viewName);
		}
		
		return new WebEventResult(matchRule.getDispatchMethod(),matchRule.buildUrl(context));
	}	
}