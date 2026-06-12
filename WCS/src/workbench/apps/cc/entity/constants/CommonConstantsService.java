package workbench.apps.cc.entity.constants;

import java.util.Properties;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.PropertiesFileUtil;


public  class CommonConstantsService{
	/**
	 * 从配置文件中获取定义
	 * @param name
	 * @return
	 */
	
	private static String filename="commonConfig.properties";
	private static Properties props;
	private static CommonConstantsService _instance=null;
	
    public  String value(String name){
    	String value=props.getProperty(name);
     
       if(value==null)
    	   {
    	       value=name;
    	       props.put(name,value);
    	   }
        return value.trim();
    }
	private String getFilename(){
		return filename;
	}
	private void initProp(){
		try{
		  props=PropertiesFileUtil.loadProperties(getFilename(),5);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	public CommonConstantsService(){
		initProp();
	}
    public static String getProperty(String name){
    	return props.getProperty(name);
    }
    public static CommonConstantsService getInstance(){
    	if(_instance==null){
    		 _instance=new CommonConstantsService();
    	}
    	return _instance;
    }
}
