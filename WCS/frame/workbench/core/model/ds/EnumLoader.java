package workbench.core.model.ds;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;

import org.dom4j.Element;
import org.xml.sax.InputSource;

import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.IoUtils;

public class EnumLoader   implements java.io.Serializable{
	static EnumLoader _instance = new EnumLoader();
   
	public static EnumLoader getInstance(){
		if(!m.cacheExists("userCache")){
			m.addCache("userCache");
		}
		cacheMap = m.getCache("userCache");

		return _instance;
	}
	
	boolean useCache = true;

	//缓存改造，加载到集群环境中
	private static CacheManager m = CacheManager.create(); ;
	private static Cache cacheMap = m.getCache("userCache");
//	Map cache = new Hashtable();	
	
	public synchronized void removeCache(String enumName){
		if(enumName!=null)
//		   cache.remove(enumName);
			cacheMap.remove(enumName);
	}
	
	public synchronized void clearCache(){
//		cache.clear();
		cacheMap.removeAll();
	}
	
	Element loadEnumFile(){
		InputStream is = this.getClass().getResourceAsStream("/resource/MetaData/ListEnum.xml");
		try{
			return Dom4jUtils.load(new InputSource(is));
		}finally{
			IoUtils.safeClose(is);
		}
	}
	
	
	public EnumMeta loadByName(String filename,String enumName){
		return loadByName(enumName);
		/*
		 String filepath="\\WEB-INF\\classes\\resource\\MetaData\\";
		 String rootpath=PerspectiveService.getPath();
		 String FileSuffix="Enum.xml";
		 File file=new File(rootpath+filepath,filename+FileSuffix);
		 //File file=new File("D:\\test1\\","ListEnum.xml");
		 
		if(!file.exists())
		{
			//System.out.println("it is not");
			throw Exceptions.code("ds.err_missing_meta").param(filename);
		}
		
		return load(file,enumName);*/
	}
	
	
	public EnumMeta loadByI18NName(String enumName){
		String enumNameI18N = WebContextLocaleUtils.postFixLocale(enumName);
		return loadByName(enumNameI18N);
	}
	
	public EnumMeta loadByName(String enumName){
		if(!m.cacheExists("userCache")){
			m.addCache("userCache");
		}
		cacheMap = m.getCache("userCache");
		if(useCache){
//			分布式缓存改造
//			EnumMeta enumMeta = (EnumMeta)cache.get(enumName);
			net.sf.ehcache.Element element = cacheMap.get(enumName);
			EnumMeta enumMeta = null;
			if(element != null){
				enumMeta = (EnumMeta) element.getValue();
				
				return enumMeta;
			}
		}
		EnumMeta enumMeta = new EnumMeta();
	
		
		Element root = loadEnumFile();
		
				
		Element enums = root.element("fields");
		
	    List items=enums.elements();
	    
	    
		int i,n=items.size();
		for(i=0;i<n;i++){
			Element field = (Element)items.get(i);
			
			String name = field.elementText("name");
			if(enumName!=null&&enumName.equals(name))
			{
				enumMeta.setName(name);
				String type = field.elementText("type");
				enumMeta.setType(type);
				String cacheable = field.attributeValue("cacheable","true");
				if(type!=null&&(type.equals("manual")||type.equals("ResourceManual")))
				{
					Element data = field.element("data");
					if(data != null)
					{
						List dataitems = data.elements();
						int j=0;
						n=dataitems.size();
						List d = new ArrayList(n);
						for(j=0;j<n;j++){
							Element item = (Element)dataitems.get(j);
							String id = item.attributeValue("id");
							String value = item.attributeValue("value");
							if(value == null)
								value = id;
							Map row = new HashMap(2);
							row.put("id",id);
							row.put("value",value);
							d.add(row);
					    }
						enumMeta.setData(d);
				    }//if(data != null)
				 }//if(type!=null&&type.equals("menual"))
				else{
					String sql = field.elementText("sql");
					enumMeta.setSql(sql);
					//enumMeta.getDataMap();
				}
				if("true".equals(cacheable)){
					enumMeta.setUseCache(useCache ? !"false".equals(cacheable) : "true".equals(cacheable));
					synchronized(cacheMap){
//						cache.put(enumName,enumMeta);
//						cacheMap = m.getCache("userCache");
						net.sf.ehcache.Element element = new net.sf.ehcache.Element(enumName,enumMeta);
						cacheMap.put(element);
					}
				}
				return enumMeta;
			}
			
			
			
		}
		throw Exceptions.code("ds.err_missing_enum").param(enumName);	
	}
	
}
