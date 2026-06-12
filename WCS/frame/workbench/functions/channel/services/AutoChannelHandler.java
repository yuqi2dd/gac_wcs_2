package workbench.functions.channel.services;


import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.core.services.BeanLoader;
import workbench.entities.generated.AutoChannelStrategy;

public class AutoChannelHandler extends EntityDao{
	/**
	 * 
	 */
	private static final long serialVersionUID = 3217253469465779696L;
	private static AutoChannelHandler _instance= null;
	
   public static AutoChannelHandler getInstance(){
		if(BeanLoader.containsBean(AutoChannelHandler.class))
    		return (AutoChannelHandler)BeanLoader.getBean(AutoChannelHandler.class);
    	else {
    		//“Ï≥£¥¶¿Ì
    		_instance= new AutoChannelHandler();
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));

 	   }
	   return _instance;
   }
   public AutoChannelStrategy getAutoChannelStrategy(String taskTypeId){
	   SQL hql=SQL.begin()
	      .sql("from AutoChannelStrategy acs where acs.taskTypeId=? and acs.status='Y' and isvalid='Y'",taskTypeId).end();
	   Object acs = this.getHibernateTemplateEx().findOneByHql(hql);
	   if(acs==null)
		   return null;
	   else    
		   return (AutoChannelStrategy)acs;
    }
   public  static String getChannelStrValue(String taskTypeId,String itemName){
		EnumMeta em=EnumLoader.getInstance().loadByName("AutoChannelStr");
		return em.getItemValue(taskTypeId,itemName);
	}
   public  static Map getChannelStrValueMap(String taskTypeId,String itemName){
		EnumMeta em=EnumLoader.getInstance().loadByName("AutoChannelStr");
		return em.getItemValueMap(taskTypeId,itemName);
	}
   public static Object getChannelStrValueObj(String taskTypeId,String itemName){
		EnumMeta em=EnumLoader.getInstance().loadByName("AutoChannelStr");
		return em.getItemValueObj(taskTypeId,itemName);
	}
   public static Object getFilterStrValueObj(String taskTypeId,String itemName){
		EnumMeta em=EnumLoader.getInstance().loadByName("ChannelFilter");
		return em.getItemValueObj(taskTypeId,itemName);
	}
   public static Map getFilterMap(){
	   Map map=EnumLoader.getInstance().loadByName("ChannelFilter").getDataMap();
	   return map;
   }
   public static boolean isNeedCustomizeFilter(String channelType){
	   Map map=EnumLoader.getInstance().loadByName("ChannelFilter").getDataMap();
	   Map channelMap=(Map)map.get(channelType);
	   if(channelMap!=null){
		   return "Y".equals((String)channelMap.get("CUSTOM_FILTER"));
	   }
	   return false;
   }
   public static Map getCustomizedFilterMap(){
	   Map map=EnumLoader.getInstance().loadByName("CustomizedFilter").getDataMap();
	   return map;
   }
   public static String getCustInfoByCaseId(String caseId){
	    String sql=SQLMapService.getSQLByName("getCustInfoByCaseId");
	    sql.replaceFirst("\\?","'"+caseId+"'");
	   List list= JdbcTemplateEx.getInstance().queryForList(sql);
	   if(!list.isEmpty()){
		 return  ( (Map) list.get(0)).get("id").toString();
	   }
      return null;
   }
   public static String getCardInfoByCaseId(String caseId){
	    String sql=SQLMapService.getSQLByName("getCustInfoByCaseId");
	    sql.replaceFirst("\\?","'"+caseId+"'");
	   List list= JdbcTemplateEx.getInstance().queryForList(sql);
	   if(!list.isEmpty()){
		 return  ( (Map) list.get(0)).get("id").toString();
	   }
     return null;
  }
}
