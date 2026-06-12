package workbench.functions.content.services;

import java.util.HashMap;
import java.util.Map;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class ContentSQLManager{
	private Map contentSQLMap=new HashMap();
	private Map contentColListMap=new HashMap();
   public static ContentSQLManager instance=null;
   public static ContentSQLManager getInstance(){
	  if(instance==null)
		  instance= new ContentSQLManager();
	  return instance;
   }

   public Map getContentSQLMap() {
		return contentSQLMap;
	}



	public void setContentSQLMap(Map contentSQLMap) {
		this.contentSQLMap = contentSQLMap;
	}
   public  void removeContentSQL(String name){
	   if(contentSQLMap.containsKey(name)){
		   contentSQLMap.remove(name);
	   }
	   if(this.contentColListMap.containsKey(name)){
		   this.contentColListMap.remove(name);
	   }
   }


//caseType:WCS or WAS;  name:templateId; channelType: sms or letter
public String getContentSQLByName(String caseType,String templateId,String channelType){
	String key=caseType+templateId+channelType;
	if(contentSQLMap.containsKey(key)){
		return contentSQLMap.get(key).toString();
	}else{
		 IContentSQL  ics=(IContentSQL)BeanLoader.getBean("ContentSQL"+caseType+channelType);
		 if(ics==null){
			throw Exceptions.code("no_property_contentSQL").param(key);
		 }
	     String result=ics.toSQLString(templateId);
	     contentSQLMap.put(key,result);
	     return result;
	}
}
public synchronized  void clearContentSQLMap(){
	if(contentSQLMap!=null) 
		contentSQLMap.clear();
	if(contentColListMap!=null)
		contentColListMap.clear();
	
}
public Map getContentColListByName(String caseType,String templateId,String channelType){
	String key=caseType+templateId+channelType;
	if(contentColListMap.containsKey(key)){
		return (Map)contentColListMap.get(key);
	}else{
		 IContentSQL  ics=(IContentSQL)BeanLoader.getBean("ContentSQL"+caseType+channelType);
		 if(ics==null){
			throw Exceptions.code("no_property_contentSQL").param(key);
		 }
	     Map result=ics.getColumnListMap(templateId);
	     contentColListMap.put(key,result);
	     return result;
	}
}
}
