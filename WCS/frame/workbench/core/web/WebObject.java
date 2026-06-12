package workbench.core.web;


import java.util.Hashtable;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import workbench.core.services.BeanLoader;
import workbench.exceptions.Debug;
import workbench.exceptions.Versions;

public class WebObject extends Hashtable implements WebConstants{
	private static final long serialVersionUID = Versions.WEB_VERSION;
	
	String objectName;
	
	public WebObject(){}
	
	public WebObject(String objectName){
		Debug.check(objectName);
		this.objectName = objectName;
	}
	
	public void setName(String objectName){
		this.objectName = objectName;
	}
	
	public String getName(){
		return this.objectName;
	}
	
	WebContext getWebContext(){
		WebContext context = (WebContext)BeanLoader.getBean(objectName+WEB_ACTION_POSTFIX);
		//Debug.check(context.isInited());
		return context;
	}
	
	public Object onRequest(HttpServletRequest request, HttpServletResponse response){
		WebContext action = getWebContext();
		String objectEvent = WebEngine.getInstance().getObjectEvent(request);
		action.setRequest(request);
		action.setResponse(response);
		action.setThisObj(this);
		action.setObjectEvent(objectEvent);
		
		return action.execute();
	}
	
	public Object get(Object key){
		return super.get(key);
	}
	
	public Object put(Object key, Object value){
		if(value == null){
			return super.remove(key);
		}else{
			return super.put(key,value);
		}
	}
	
	public Object remove(Object key){
		return super.remove(key);
	}
}