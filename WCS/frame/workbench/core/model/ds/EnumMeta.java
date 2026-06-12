package workbench.core.model.ds;

import java.util.*;

import javax.sql.DataSource;

import com.atos.batch.ApplicationInstance;
import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchHandler;
import org.apache.log4j.Logger;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.entities.generated.CutOver;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

public class EnumMeta  implements java.io.Serializable{
	private static Logger logger = Logger.getLogger(EnumMeta.class);
	String name;
	String type;
	List data;
	String sql;
	boolean useCache = false;
	Map itemDataMap=null;
	public String getName(){
		return name;
	}
	
	public void setName(String name){
		this.name = name;
	}
	
	public String getType(){
		return type;
	}
	
	public void setType(String type){
		this.type = type;
	}
	
	public String getSql(){
		return sql;
	}
	
	public void setSql(String sql){
		this.sql = sql;
	}
	
	public boolean isUseCache(){
		return useCache;
	}
	
	public void setUseCache(boolean useCache){
		this.useCache = useCache;
	}
	
	public String getItemValue(String id){
		if(id == null)
			return null;
		List data = getData();
		if(data == null || data.isEmpty())
			return null;
		int i,n=data.size();
		for(i=0;i<n;i++){
			Map item = (Map)data.get(i);
			Object itemId = item.get("id");
			if(id.equals(itemId)){
				Object obj=item.get("value");
			     if(obj!=null)
			    	 return obj.toString();
			     else
			        return null;
			}
		}
		return null;
	}
	public String getItemValue(String id,String ItemName){
		if(id == null||ItemName==null)
			return null;
		List data = getData();
		if(data == null || data.isEmpty())
			return null;
		int i,n=data.size();
		for(i=0;i<n;i++){
			Map item = (Map)data.get(i);
			Object itemId = item.get("id");
			if(id.equals(itemId))
				{
				     Object obj=item.get(ItemName);
				     if(obj!=null)
				    	 return obj.toString();
				     else
				        return null;
				}
		}
		return null;
	}
	public Map getItemValueMap(String id,String ItemName){
		if(id == null||ItemName==null)
			return null;
		List data = getData();
		if(data == null || data.isEmpty())
			return null;
		int i,n=data.size();
		Map map=new HashMap(3);
		for(i=0;i<n;i++){
			Map item = (Map)data.get(i);
			Object itemId = item.get("id");
			if(id.equals(itemId))
				{
				     Object obj=item.get(ItemName);
				     if(obj!=null)
				     {    
				    	  map.remove(obj);
				    	  map.put(obj,item);
				     }
				}
		}
		if(!map.isEmpty())
		  return map;
		return null;
	}
	public Object getItemValueObj(String id,String ItemName){
		if(id == null||ItemName==null)
			return null;
		List data = getData();
		if(data == null || data.isEmpty())
			return null;
		int i,n=data.size();
		for(i=0;i<n;i++){
			Map item = (Map)data.get(i);
			Object itemId = item.get("id");
			if(id.equals(itemId))
				{
				     //Object obj=item.get(ItemName);
				    return item.get(ItemName);
				}
		}
		return null;
	}
	class DataMap extends AbstractMap{

		public Set entrySet() {
			throw Exceptions.notAllowed();
		}

		public Object get(Object key){
			if(key == null)
				return null;
			return getItemValue(key.toString());
		}
	}
	private Map<String ,Object> _dataMap;
	public Map getDataMap(){
		if(_dataMap != null)
			return _dataMap;
		List data = getData();
		if(data==null){
			return new StringKeyHashMap();
		}
		Iterator it=data.iterator();
		_dataMap=new StringKeyHashMap();
		while(it.hasNext()){
			Map item = (Map)it.next();
			String id = ((String)item.get("id")).toString();
			//nonsense remove by Wang Tao 20110322
//			if(id.equals("WWFY"))
//				System.out.println(id+"HELLOWORLD");
			_dataMap.put(id,(String)item.get("value"));
		}
		return _dataMap;
	}
	
	public List getData(){

		if(data != null)
			return data;

		if("sql".equals(type)){
			JdbcTemplate jdbcTemplate = JdbcTemplateEx.getInstance();
			List ret = jdbcTemplate.queryForList(getSql());
			ret = (ret != null) ? ret : Collections.EMPTY_LIST;
			if(isUseCache()) {
				this.data = ret;
			}
			return ret;
		}
		else if("manual".equals(type)||"ResourceManual".equals(type)) 
		{
			return this.data;
		}

		throw Exceptions.code("ds.err_not_supported_enum_type").param(type);
	}

	public void setData(List data){
		this.data = data;
	}
	public Map getItemValueMapWithID2Value(){
		  if(itemDataMap!=null)
			  return itemDataMap;
		  List data=getData();
		  if(data==null){
			  return new HashMap(0);
		  }
		  Iterator it=data.iterator();
		  itemDataMap=new HashMap(data.size());
		  while(it.hasNext()){
				Map item = (Map)it.next();
				itemDataMap.put( item.get("id"),item);
		  }
		 
		  return itemDataMap;
	}
}

class StringKeyHashMap extends HashMap<String, Object>{
	public Object get(Object key) {
		return super.get(key.toString());
	}
	
}
