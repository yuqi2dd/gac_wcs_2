package net.atos.wcs.accountEvent.web;
/**
 * 会计事件缓存单例
 */
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jfree.util.Log;

import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;

public class AccEventCache implements java.io.Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	static AccEventCache _instance;
	
	private static CacheManager m ;
	private static Cache eventMapCache;
	
	private AccEventCache(){
		
	}

	public static AccEventCache getInstance(){
		if(_instance==null)
		{
			init();
			 _instance = new AccEventCache();
		}
		return _instance;
	}
	
	//初始化,将外呼号码加载到缓存中
	private static void init() {
		m = CacheManager.create();
		if(!m.cacheExists("userCache")){
			m.addCache("userCache"); 
		}
		eventMapCache = m.getCache("userCache");
	 	
 		if(eventMapCache.get("accountEventCode") ==null){
 			//过期或者没有放入元素
 			Map map = new HashMap();
 			SQL eventCode = SQL.begin().sql("select o  from AccountEventCode o ").end();
 	 		List spList = HibernateTemplateEx.getInstance().findByHQL(eventCode);
 	 		if(spList!=null && spList.size()>0){
 	 			for(int i=0;i<spList.size();i++){
 	 				AccountEventCode ac = (AccountEventCode)spList.get(i);
 	 		 		map.put(ac.getEventKey(), ac);
 	 			}	  
 	 		}
 	 		Element  obj = new Element("accountEventCode",map); 
 	 		eventMapCache.put(obj);
 		}
	}
	
	public AccountEventCode getAccEventCodeCache(String eventKey) {

		AccountEventCode result =null;
		if(eventMapCache == null){
			AccEventCache.init();
			Log.error("===reload eventMapCache====");
		}
		if(eventMapCache.get("accountEventCode") == null){
			AccEventCache.init();
			Log.error("===reload eventMapCache2====");
		}
		if(eventMapCache.get("accountEventCode").getValue() == null){
			AccEventCache.init();
			Log.error("===reload eventMapCache3====");
		}
		Map codemap =(Map)eventMapCache.get("accountEventCode").getValue();
		if(codemap !=null)
			result = (AccountEventCode)codemap.get(eventKey);
		
		return result;
	}
	
	public synchronized void addAccEvent(String eventKey, AccountEventCode ac)
	{
		if(eventMapCache == null){
			AccEventCache.init();
			Log.error("===reload eventMapCache====");
		}
		Map codemap =(Map)eventMapCache.get("accountEventCode").getValue();

	   if(codemap !=null){
		  codemap.put(eventKey, ac); 
 		}
	  
 		Element obj = new Element("accountEventCode",codemap);
 		eventMapCache.put(obj);
	}

	public synchronized void removeAccEvent(String eventKey)
	{
		if(eventMapCache == null){
			AccEventCache.init();
			Log.error("===reload eventMapCache====");
		}
		Map codemap =(Map)eventMapCache.get("accountEventCode").getValue();
		
		if(codemap !=null&&codemap.containsKey(eventKey)){
				codemap.remove(eventKey);
			}
	}
	
}
