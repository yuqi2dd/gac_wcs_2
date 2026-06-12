package workbench.core.web;

import workbench.exceptions.Debug;

public class WebEventResult {
	String method;
	String url;
	
	public WebEventResult(String method, String url){
		this.method = method;
		this.url = url;
	}
	
	public WebEventResult(){}
	
	public String getDispatchMethod(){
		return method;
	}
	
	public void setMethod(String method){
		Debug.check(method);
		this.method = method;
	}
	
	public String getUrl(){
		return url;
	}
	
	public void setUrl(String url){
		Debug.check(url);
		this.url = url;
	}
}
