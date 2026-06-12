package workbench.core.web;

import java.util.regex.Pattern;

import workbench.core.web.util.WebUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class NavRule {
	Pattern fromPattern;
	String ruleKey;
	String viewName = IWebflow.VIEW_DEFAULT;
	String dispatchMethod;
	String url;
	
	public NavRule(){}

	public boolean matches(String fromURI){
		if(fromPattern == null)
			return true;
		if(fromURI == null)
			return false;
		return fromPattern.matcher(fromURI).matches();
	}
	
	public void setFromPattern(String from){
		this.fromPattern = Pattern.compile(from);
	}
	
	public void setRuleKey(String ruleKey){
		Debug.check(ruleKey);
		this.ruleKey = ruleKey;
	}
	
	public String getRuleKey(){
		return this.ruleKey;
	}
	
	public void setDispatchMethod(String dispatchMethod){
		Debug.check(dispatchMethod);
		if(!IWebflow.DISPATCH_METHOD_FORWARD.equals(dispatchMethod) &&
			!IWebflow.DISPATCH_METHOD_REDIRECT.equals(dispatchMethod))
			throw Exceptions.code("web.err_invalid_dispatch_method").param(dispatchMethod);
		
		this.dispatchMethod = dispatchMethod;
	}
	
	public void setUrl(String toUrl){
		Debug.check(toUrl);
		this.url = toUrl;
	}
	
	public String getViewName(){
		return viewName;
	}
	
	public void setViewName(String viewName){
		this.viewName = viewName;
	}
	
	public String getDispatchMethod(){
		return this.dispatchMethod;
	}
	
	public String getUrl(){
		return this.url;
	}
	
	public String buildUrl(WebContext context){
		if(this.url.indexOf("${") > 0)
			return (String)WebUtils.evaluateTemplate(this.url,context);
		return this.url;
	}
}