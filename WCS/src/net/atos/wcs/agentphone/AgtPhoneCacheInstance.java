package net.atos.wcs.agentphone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jfree.util.Log;
/**
 * 外呼号码缓存
 */
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import net.atos.wcs.entity.agentphone.AgentPhone;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

public class AgtPhoneCacheInstance implements java.io.Serializable{

	static AgtPhoneCacheInstance _instance;
	
	private static CacheManager m ;
	private static Cache agtphoneMapCache;
	

	public static AgtPhoneCacheInstance getInstance(){
		if(_instance==null)
		{
			init();
			 _instance = new AgtPhoneCacheInstance();
		}
		return _instance;
	}
	
	//初始化,将外呼号码加载到缓存中
	public static void init() {
		m = CacheManager.create();
		if(!m.cacheExists("userCache")){
			m.addCache("userCache"); 
		}
		agtphoneMapCache = m.getCache("userCache");
	
//		List phoneList = new ArrayList();
//		SQL softPhone = SQL.begin().sql("select cpc.phone,cpc.category from sm_phone_category cpc,SM_AGENT_PHONE sap where cpc.phone = sap.phone_no and sap.is_valid = 'Y' order by cpc.category").end();
// 		List spList = HibernateTemplateEx.getInstance().findByHQL(softPhone);
// 		if(spList!=null && spList.size()>0){
// 			for(int i=0;i<spList.size();i++){
// 		 		AgentPhone ap = (AgentPhone)spList.get(i);
// 		 		phoneList.add(ap.getPhoneNo());
// 			}	  
// 		}
// 		Element  obj = new Element("agentPhone",phoneList); 
//	 	agtphoneMapCache.put(obj);
			HashMap phoneMap = new HashMap<String, ArrayList>();
			SQL softPhone = SQL.begin().sql("select cpc.phone,cpc.category from sm_phone_category cpc,SM_AGENT_PHONE sap where cpc.phone = sap.phone_no and sap.is_valid = 'Y' order by cpc.category").end();
			List spList = JdbcTemplateEx.getInstance().find(softPhone);
			if(spList!=null && spList.size()>0){
				String currentCt = "";
				ArrayList phoneList = new ArrayList();
				for(int i=0;i<spList.size();i++){
					Map pc = (Map) spList.get(i);
					
					if(i == 0){
						currentCt = (String) pc.get("category");
						phoneList.add((String) pc.get("phone"));
					}else{
						if(currentCt.equals( (String) pc.get("category"))){
							phoneList.add((String) pc.get("phone"));
						}else{
							phoneMap.put(currentCt, phoneList);
							currentCt = (String) pc.get("category");
							phoneList = new ArrayList();
							phoneList.add((String) pc.get("phone"));
						}
					}
						
					if(i == (spList.size() -1)){
						phoneMap.put(currentCt, phoneList);
					}
				}
			}
			Element  obj = new Element("agentPhone",phoneMap); 
			agtphoneMapCache.put(obj);
	}
	
	public static HashMap getAgtphoneMapCache() {
		Element  obj =agtphoneMapCache.get("agentPhone");
		if(obj == null || obj.getObjectValue() == null){
			AgtPhoneCacheInstance.init();
			obj =agtphoneMapCache.get("agentPhone");
			Log.error("===reload agtphoneMapCache====");
		}
		return (HashMap)obj.getObjectValue();
	}
	
	public synchronized static void updateAgtCache(){
		AgtPhoneCacheInstance.init();
	}
	
	public synchronized static void addAgtPhone(String phoneNo)
	{
		if(agtphoneMapCache.get("agentPhone")!=null){
			List list = (List)agtphoneMapCache.get("agentPhone").getObjectValue();
			if(!list.contains(phoneNo)){
				list.add(phoneNo);
				Element  obj = new Element("agentPhone",list); 
				agtphoneMapCache.put(obj);
			}	
		}
	}

	public synchronized static void removeAgtPhone(String phoneNo)
	{
		if(agtphoneMapCache.get("agentPhone")!=null){
			List list = (List)agtphoneMapCache.get("agentPhone").getObjectValue();
			if(list.contains(phoneNo)){
				list.remove(phoneNo);
				Element  obj = new Element("agentPhone",list); 
				agtphoneMapCache.put(obj);
			}	
		}
	}
	
}
