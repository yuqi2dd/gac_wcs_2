package workbench.core.web;

import java.io.Serializable;
import java.util.Hashtable;
import java.util.Map;

import workbench.exceptions.Versions;

public class WebObjectManager implements Serializable{
	private static final long serialVersionUID = Versions.WEB_VERSION;
	
	Map objects = new Hashtable();
	
	public WebObject getObject(String objectName){
		Object obj = objects.get(objectName);
		if(obj == null){
			synchronized(objects){
				obj = objects.get(objectName);
				if(obj == null){
					obj = createObject(objectName);
					objects.put(objectName,obj);
				}
			}
		}
		return (WebObject)obj;
	}
	
	public void clear(){
		objects.clear();
	}
	
	protected Object createObject(String objectName){
		return new WebObject(objectName);
	}
}