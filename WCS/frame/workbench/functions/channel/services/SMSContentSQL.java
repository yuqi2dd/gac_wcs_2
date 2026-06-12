package workbench.functions.channel.services;


import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import mx4j.log.Logger;

import workbench.entities.constants.ChannelConstants;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.content.services.ContentManager;
import workbench.functions.content.services.ContentSQLHelper;
import workbench.functions.content.services.IContentSQL;

public class SMSContentSQL implements IContentSQL,ChannelConstants {
	//public static Map mappingMap=new HashMap();
	protected final Log logger = LogFactory.getLog(getClass());
	private  String objAlias=VAR_ALIAS_ID;
	private String name="smsContentSQL";
	private  String channelType="1003";
	//final static String prefix=SQLMapService.getSQLByName("smsContentSQL");
	public String basicClassName="CaseSum";
    
	public String getBasicClassName() {
		return basicClassName;
	}

       
	public String getChannelType() {
		return channelType;
	}


	public void setChannelType(String channelType) {
		this.channelType = channelType;
	}


	public void setBasicClassName(String basicClassName) {
		this.basicClassName = basicClassName;
	}


	
    
   
	

	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public String getObjAlias() {
		return objAlias;
	}


	public void setObjAlias(String objAlias) {
		this.objAlias = objAlias;
	}


	public String toSQLString(List paraList){
		StringBuffer sb=new StringBuffer();
		Iterator it=paraList.iterator();
		while(it.hasNext()){
			String col=(String)it.next();
			if(sb.length()>0){
				sb.append(',');
			}
			if(col.startsWith("[[")){
				sb.append(ContentManager.removeSubfix(col,objAlias));
			}else{
				sb.append(ContentManager.removeSubfix(col));
			}
		}
		return ContentSQLHelper.getInstance().toSQLString(name,sb.toString(),objAlias);
//		String selectStr=sb.toString();
//		
//		String fromStr=getFrom(selectStr);
//		
//		String whereStr=getWhere(fromStr);
//
//        return getSelect(selectStr)+" from " +fromStr+" where "+whereStr;
	}
	
	public String toSQLString(String templateId){
		try{
			BatchChannelEntity bce=ChannelService.getInstance().getBatchChannelEntity(channelType);
	       IContentTemplate ct=TemplateService.getInstance().getBatchTemplate(bce,templateId);
	       if(ct==null){
	    	   throw Exceptions.code("SMS doesn't exist in the TemplateService").param(templateId);
	       }
	       
	       String doc=ct.getContentTemplate().getContentTemplateDocument();
	       String sqlStr=formSQLStr(doc);
	      return  sqlStr.replaceAll(":contentTemplateId","'"+templateId+"'");
	      // return formSQLStr(doc);
		}catch(Exception e){
			logger.error("toSQLString_Error", e);
			throw Exceptions.code("toSQLString_error").param(templateId);
		}
	  }
	
	
	public String formSQLStr(String content){
	
		List paraList=ContentManager.getInstance().getAllParamNames(content);
		return toSQLString(paraList);
	}
	public Map getColumnListMap(String templateId){
		try{
			BatchChannelEntity bce=ChannelService.getInstance().getBatchChannelEntity(channelType);
	       IContentTemplate ct=TemplateService.getInstance().getBatchTemplate(bce,templateId);
	       if(ct==null){
	    	   throw Exceptions.code("SMS doesn't exist in the TemplateService").param(templateId);
	       }
	       String doc=ct.getContentTemplate().getContentTemplateDocument();
	       return ContentSQLHelper.getInstance().getColumnMap(name,doc);
		}catch(Exception e){
			e.printStackTrace();
			
			throw Exceptions.code("toSQLString_error").param(templateId);
		}
	
	}
	
}
