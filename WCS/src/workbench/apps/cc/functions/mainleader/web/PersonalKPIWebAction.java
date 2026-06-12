package workbench.apps.cc.functions.mainleader.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.WebContext;

public class PersonalKPIWebAction  extends WebContext{
	public static Map userMap=new HashMap();
	public Object actGetPersonalKPI(){
	   String userId=getUserId();
	   
	   if(userId==null){
		   return success();  
	   }
	   String sql=(String)userMap.get(userId);
	   if(sql==null){
		   sql=SQLMapService.getSQLByName("personalKPI").replaceFirst("\\?","'"+userId+"'");
		   userMap.put(userId,sql);
	   }
	   List list= JdbcTemplateEx.getInstance().
	   queryForList(sql);
	   if(list.size()==1){
		  setTransientVar("kpi",list.get(0));
	   }
		return success();
	}

}
