package workbench.functions.channel.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.dom4j.Element;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ClassUtils;

import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.global.exceptions.Exceptions;

public class ChannelPropertieHelper {

	public static Properties getProperties(String fileName){
		InputStream in = null;
		try {
			ClassPathResource classPathResource = new ClassPathResource(fileName);
			in = classPathResource.getInputStream();
			Properties properties = new Properties();
			properties.load(in);
			return properties;
		} catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		} finally {
			if(in != null)
				try {
					in.close();
				} catch (IOException e) {
					e.printStackTrace();
					throw Exceptions.source(e);
				}
		}
	}
	public static boolean parseXml(Map resultMap,String filePath,boolean isClassPath){
		//File file=new File(filePath);
		
		Element root=null;
		if(isClassPath)
			root=Dom4jUtils.loadFromClassPath(filePath);
		else
		     root=Dom4jUtils.load(filePath);
		List list=root.elements("channel");
		if(list==null){
			return true;
		}
		Iterator it=list.iterator();
		while(it.hasNext()){
			Element ch=(Element)it.next();
			String chName=ch.attributeValue("name");
			ChannelEntity ce=new ChannelEntity(chName);
			BatchChannelEntity be=new BatchChannelEntity(chName);
			parseAll(ce,be,ch);
			resultMap.put(chName,ce);
			resultMap.put(chName+".batch",be);
		}
		return true;
	}
	private static void parseAll(ChannelEntity ce,BatchChannelEntity be,Element root){
		parseSubItem(ce,be,root.element("subitem"));
		parseContent(ce,be,root.element("content"));
		parseTemplate(ce,be,root.element("template"));
		parseFilter(ce,be,root.element("filter"));
        parseAction(ce,be,root.element("action"));
        parseValidator(ce,be,root.element("validator"));
	}
	private static void parseSubItem(ChannelEntity ce,BatchChannelEntity be,Element subItem) {
		
		Element signle=subItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("class");
			if(className!=null){
				ce.setChannel(className);
			}
		}
		Element batch=subItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("class");
			if(className!=null){
				be.setChannel(className);
			}
		}
	
	}
	
	private static void parseContent(ChannelEntity ce,BatchChannelEntity be,Element contentItem) {
		
		Element signle=contentItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("class");
			if(className!=null){
				ce.setContent(className);
			}
		}
		Element batch=contentItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("class");
			if(className!=null){
				be.setContent(className);
			}
		}
		
	}
	
   private static void parseFilter(ChannelEntity ce,BatchChannelEntity be,Element contentItem) {
		
		Element signle=contentItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("class");
			if(className!=null){
				ce.setFilter(className);
			}
		}
		Element batch=contentItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("class");
			if(className!=null){
				be.setFilter(className);
			}
		}
		
	}
   
   private static void parseAction(ChannelEntity ce,BatchChannelEntity be,Element contentItem) {
		
		Element signle=contentItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("action_type_name");
			if(className!=null){
				ce.setActionTypeName(className);
			}
		}
		Element batch=contentItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("action_type_name");
			if(className!=null){
				be.setActionTypeName(className);
			}
		}
		
	}
   private static void parseTemplate(ChannelEntity ce,BatchChannelEntity be,Element contentItem) {
		
		Element signle=contentItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("class");
			if(className!=null){
				ce.setTemplate(className);
			}
		}
		Element batch=contentItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("class");
			if(className!=null){
				be.setTemplate(className);
			}
		}
		
	}
   private static void parseValidator(ChannelEntity ce,BatchChannelEntity be,Element contentItem) {
		
		Element signle=contentItem.element("signle");
		
		if(signle!=null){
			String className=signle.attributeValue("class");
			
			if(className!=null){
				ce.setValidator(className);
			}
		}
		Element batch=contentItem.element("batch");
		if(batch!=null){
			String className=batch.attributeValue("class");
			if(className!=null){
				be.setValidator(className);
			}
		}
		
	}
}
