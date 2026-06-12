package workbench.functions.common.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.core.web.WebContext;
import workbench.functions.content.services.EditAuthEntity;

public class CheckEditWebAction extends WebContext{
    public static Map userEditMap=null;
    public static Map exceptMethodMap=new HashMap();
    public Map exceptMethod=null;
	public CheckEditWebAction() {
	  super();
	  //afterInit();
	}
   private synchronized static void init(){
	 if(userEditMap==null){
		 userEditMap=new HashMap();
	 }else
		 return ;
	 String sql=SQLMapService.getSQLByName("getEditAuth");
	 List list= JdbcTemplateEx.getInstance().queryForList(sql);
	 Iterator it=list.iterator();
    EnumMeta em= EnumLoader.getInstance().loadByName("methodTonumber");

	 while(it.hasNext()){
		 Map map=(Map)it.next();
		 String userId=(String)map.get("user_id");
		 if(userEditMap.containsKey(userId)){
			 EditAuthEntity tmp=(EditAuthEntity)userEditMap.get(userId);
			 String auth=map.get("auth").toString();
			 tmp.addItem((String)map.get("model_url"),em.getItemValue(auth));
		 }else{
			 EditAuthEntity eae=new EditAuthEntity(userId);
		     String auth=map.get("auth").toString();
			 eae.addItem((String)map.get("model_url"),em.getItemValue(auth));
			 userEditMap.put(userId,eae);
         } 
	 }
	}
   public static boolean checkOk(String userId,String modelName,String name){
	 if(userEditMap==null){
		 init();
	 }
	 EditAuthEntity tmp=(EditAuthEntity)userEditMap.get(userId);
	 if(tmp==null){
		 return true;
	 }
	 Map authMap=(Map) tmp.getMap().get(modelName);
	 if(authMap==null||authMap.containsKey("All")){
		 return true;
	 }
	 if(!exceptMethodMap.isEmpty()){
		 if(exceptMethodMap.containsKey(name+".0"))
		    return true;
		 else if(
				( exceptMethodMap.containsKey(name+".1")
				 &&!exceptMethodMap.containsKey(modelName+"."+name) //所有的name方法都可以过做，但是除了modelName的name不能做
				)||(exceptMethodMap.containsKey(name+"."+name+".0"))
		  ){
			 return true;
		   }
		 }
	 return authMap.containsKey(name);
   }
   public synchronized static void clearUserEditMap(){
	   if(userEditMap!=null)
	   {
		   userEditMap.clear();
	  
	       userEditMap=null;
	   }
   }
public static Map getExceptMethodMap() {
	return exceptMethodMap;
}
public void setExceptMethodMap(Map exceptMethodMap1) {
	exceptMethodMap.putAll(exceptMethodMap1);
}
public static void addMethodItemtoMap(Map map){
	exceptMethodMap.putAll(map);
}
public Map getExceptMethod() {
	return exceptMethod;
}
public void setExceptMethod(Map exceptMethod) {
	
	this.exceptMethod = exceptMethod;
	
}
   
}
