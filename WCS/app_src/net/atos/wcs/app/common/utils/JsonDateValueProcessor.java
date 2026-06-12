package net.atos.wcs.app.common.utils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonValueProcessor;

public class JsonDateValueProcessor implements JsonValueProcessor {  
    private String format ="yyyy-MM-dd HH:mm:ss";  
      
    public JsonDateValueProcessor() {  
        super();  
    }  
      
    public JsonDateValueProcessor(String format) {  
        super();  
        this.format = format;  
    }  
  
    @Override  
    public Object processArrayValue(Object paramObject,  
            JsonConfig paramJsonConfig) {  
        return process(paramObject);  
    }  
  
    @Override  
    public Object processObjectValue(String paramString, Object paramObject,  
            JsonConfig paramJsonConfig) {  
        return process(paramObject);  
    }  
      
      
    private Object process(Object value){ 
    	SimpleDateFormat sdf = new SimpleDateFormat(format,Locale.CHINA);    
        if(value instanceof Date){    
           return sdf.format(value);  
        } else if(value instanceof java.sql.Date){
        	 return sdf.format(value); 
        }else if(value instanceof java.sql.Timestamp){
        	return sdf.format(value);
        }
        return value == null ? "" : value.toString();    
    }  
    
    public static void main(String[] args) {
    	String format = "yyyy-MM-dd HH:mm:ss";
    	Timestamp value = new Timestamp(new Date().getTime());
    	java.sql.Date value1 = new java.sql.Date(new Date().getTime());
    	
    	 SimpleDateFormat sdf = new SimpleDateFormat(format,Locale.CHINA);    
         String s = sdf.format(value);
         String s1 =sdf.format(value1);
         System.out.println(s);
         System.out.println(s1);
	}
  
}  

