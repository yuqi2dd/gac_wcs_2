package workbench.functions.channel.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.EntityManager;
import workbench.entities.constants.ChannelConstants;
import workbench.entities.generated.AutoCollection;
import workbench.entities.generated.MyCase;
import workbench.exceptions.global.exceptions.Exceptions;

public class ChannelService implements IChannelService,ChannelConstants{

	protected Log logger = LogFactory.getLog(IChannelService.class);
	private static ChannelService channelService = null;
	private static HashMap channelMap = new HashMap();
	private String channelConfigFilePath="/ChannelConfig.xml";
/*	private static String VAR_CASE_ID="caseId";
	private static String VAR_TASK_ID="taskId";
	private static String VAR_TEMPLATE_ID="templateId";*/
	//private static HashMap batchChannelMap=new HashMap();
	private ChannelService(){
		try {
			initAll();
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}
	
	public static ChannelService getInstance(){
		if(channelService == null) channelService = new ChannelService();
		return channelService;
	}
	
	private void initAll() throws IOException, ClassNotFoundException, InstantiationException, IllegalAccessException{
		ChannelPropertieHelper
		.parseXml(channelMap,channelConfigFilePath,true);
		
	}
	
	
	
//	private IChannel getChannel(IContent content){
//		String contentTypeId=content.getContentTypeId();
//		ChannelEntity ice = (ChannelEntity) channelMap.get(contentTypeId);
//		return ice.getChannel();
//	}
	
	public boolean send(MyCase cs, IContentTemplate template, IValidator validator) {
		if(template.getContentTemplate()==null){
			throw Exceptions.code("channel.contenttemplate_is_null_in:").param(template.getClass());
		}
		IContent content = template.format(cs);
		return send(content, validator);
	}
    public boolean send(String channelName,IContent content){

    	ChannelEntity ce=this.getChannelEntity(channelName);
    	return ce.getChannel().send(content,ce.getValidator());

    }
	public String send(IContent content,boolean isNeedValidator) {
		String contentTypeId=content.getContentTypeId();
		ChannelEntity ice = (ChannelEntity) channelMap.get(contentTypeId);
		if(!isNeedValidator){
			boolean result= ice.getChannel().send(content,null);
			if(result)
				return null;
			return "false";
		}
		String checkResult=ice.getValidator().isSkip(content);
		if(checkResult!=null)
			return checkResult;
		else
		{
			boolean result=ice.getChannel().send(content,null);
			if(result)
				return null;
			return "false";
		}
	}
	public boolean send(IContent content,IValidator validator) {
		String contentTypeId=content.getContentTypeId();
		ChannelEntity ice = (ChannelEntity) channelMap.get(contentTypeId);
		return ice.getChannel().send(content,validator);
	}
	public void send(MyCase cs, IChannelBatchInfo batchInfo) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
		IContentTemplate template = TemplateService.getInstance().getTemplate(batchInfo);
		List list = template.format(cs, batchInfo);
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			IContent content = (IContent) iter.next();
			send(content, null);
		}
	}
    public void batchSend(List sendIContentList,String channelName){
    	IBatchChannel channel = null;
    	try{
        	  BatchChannelEntity bce=this.getBatchChannelEntity(channelName);
    	         channel=(IBatchChannel)bce.getChannel();
    	         channel.send(sendIContentList,bce.getValidator());
        }
        catch(Exception e){
        	logger.error("", e);
        	channel.clearUp();
        	throw Exceptions.source(e); 
        }
    }
	public boolean cancel(MyCase cs) {
		return false;
	}
	public ChannelEntity getChannelEntity(String name){
		
		return (ChannelEntity)channelMap.get(name);
	}

	public BatchChannelEntity getBatchChannelEntity(String name){
		return (BatchChannelEntity)channelMap.get(name+".batch");
	}
    public static  void main(String args[]){
    	ChannelService.getInstance();
    }
    public boolean autoSend(String contentTemplateId,String contentTypeId,MyCase cs){
    	try{
    		IContentTemplate ict=TemplateService.getInstance()
	    .getTemplate(contentTypeId,contentTemplateId);
	     IContent content=ict.format(cs);
	     ChannelEntity ce=this.getChannelEntity(contentTypeId);
	     //content.
	     ce.getChannel().send(content,ce.getValidator());
	     }catch(Exception e){
	    	 e.printStackTrace();
	    	 throw Exceptions.code("exception_in_auto_send").param(contentTemplateId+":"+contentTypeId);
	     }
	     return true;
    }
    public boolean send(String contentTemplateId,String contentTypeId,MyCase cs){
    	try{
    		IContentTemplate ict=TemplateService.getInstance()
	    .getTemplate(contentTypeId,contentTemplateId);
	     IContent content=ict.format(cs);
	     ChannelEntity ce=this.getChannelEntity(contentTypeId);
	     //content.
	     ce.getChannel().send(content,ce.getValidator());
	     }catch(Exception e){
	    	 e.printStackTrace();
	    	 throw Exceptions.code("exception_in_auto_send").param(contentTemplateId+":"+contentTypeId);
	     }
	     return true;
    }
    public boolean autoSend(AutoCollection ac,MyCase cs){
    	try{
    		IContentTemplate ict=TemplateService.getInstance()
	    .getTemplate(ac.getContentTypeId(),ac.getContentTemplateId());
	     IContent content=ict.format(cs);
	     ChannelEntity ce=this.getChannelEntity(ac.getChannelType());
	     //content.
	     ce.getChannel().send(content,ce.getValidator());
	     }catch(Exception e){
	    	 e.printStackTrace();
	    	 throw Exceptions.code("exception_in_auto_send").param(ac.getContentTemplateId()+":"+ac.getContentTypeId());
	     }
	     return true;
    }
    public boolean autoSendBatch(AutoCollection ac,MyCase cs){
    	try{
    		IContentTemplate ict=TemplateService.getInstance()
	    .getTemplate(ac.getContentTypeId(),ac.getContentTemplateId());
	     IContent content=ict.format(cs);
	     ChannelEntity ce=this.getChannelEntity(ac.getChannelType());
	     //content.
	     ce.getChannel().send(content,ce.getValidator());
	     }catch(Exception e){
	    	 e.printStackTrace();
	    	 throw Exceptions.code("channel.exception_in_auto_send").param(ac.getContentTemplateId()+":"+ac.getContentTypeId());
	     }
	     return true;
    }
    public String getActionTypeNameByChannelId(String channelType,boolean isbatch){
    	if(!isbatch){
    		ChannelEntity ce=this.getChannelEntity(channelType);
    		if(ce!=null){
    			return ce.getActionTypeName();
    		}
    	}
    	else{
    		BatchChannelEntity be=this.getBatchChannelEntity(channelType);
    		if(be!=null){
    			return be.getActionTypeName();
    		}
    	}
    	throw Exceptions.code("no proper Action type Name");
    	//return null;
    }
    //sendList [autoCollection]
    public List getIContentList_Batch(List sendList,String channeltype,String userId){
    	 BatchChannelEntity bce=getBatchChannelEntity(channeltype);
    	
    	Iterator it=sendList.iterator();
    	List icontentList=new ArrayList(sendList.size());
    	while(it.hasNext()){
    		AutoCollection ac=(AutoCollection)it.next();
    	    IContent ict=this.getBatchIContent(bce,ac.getContentTemplateId(),
    				this.getMyCaseById(ac.getCaseId()));
    	    ict.initParams(userId,
    	    		 ac.getTaskId(),ac.getCaseId(),null);
    		icontentList.add(ict);
    	}
   
	     return icontentList;
    }
    public List getIContentList_BatchNew(List dataList,String channeltype,String userId){
   	 BatchChannelEntity bce=getBatchChannelEntity(channeltype);
   	
   	Iterator it=dataList.iterator();
   	List icontentList=new ArrayList(dataList.size());
   	while(it.hasNext()){
   		Map ac=(Map)it.next();
   		String caseId=ac.get(VAR_CASE_ID).toString();
   		String templateId=ac.get(VAR_TEMPLATE_ID).toString();
   		String taskId=ac.get(VAR_TEMPLATE_ID).toString();
   	    IContent ict=getBatchIContent(bce,templateId,null);
   	    ict.initParams(userId,taskId,caseId,null);
   		icontentList.add(ict);
   	}
  
	     return icontentList;
   }
    public List getIContentList_BatchNew(List dataList,String channeltype,String templateId,String userId,Map colList){
      	 BatchChannelEntity bce=getBatchChannelEntity(channeltype);
      	
      	Iterator it=dataList.iterator();
      	List icontentList=new ArrayList(dataList.size());
      	while(it.hasNext()){
      		Map ac=(Map)it.next();
      		String caseId=ac.get(VAR_CASE_ID).toString();
      		//String templateId=ac.get(VAR_TEMPLATE_ID).toString();
      		String taskId=ac.get(VAR_TASK_ID).toString();
      	    IContent ict=getBatchIContent(bce,templateId,ac,colList);
      	    ict.initParams(userId,taskId,caseId,null);
      		icontentList.add(ict);
      	}
     
   	     return icontentList;
      }
    private IContent getBatchIContent(BatchChannelEntity bce,String templateId,Map cs,Map colList)
    {
    	IContentTemplate ict=null;
     	try{
     		ict=TemplateService.getInstance().getBatchTemplate(bce,templateId);
     		}catch(Exception e){
     		   e.printStackTrace();
     		}
     		return ict.format(cs,colList);
    }
    private IContent getBatchIContent(BatchChannelEntity bce,String templateId,MyCase cs)
    {
    	IContentTemplate ict=null;
     	try{
     		ict=TemplateService.getInstance().getBatchTemplate(bce,templateId);
     		}catch(Exception e){
     		   e.printStackTrace();
     		}
     		return ict.format(cs);
    }
    private MyCase getMyCaseById(String caseId){
    	return (MyCase)EntityManager.get(MyCase.class,caseId);
    }

	public static HashMap getChannelMap() {
		return channelMap;
	}
	
	public void flushChannelCache(String channelName) {
    	IBatchChannel channel = null;
    	try{
        	  BatchChannelEntity bce=this.getBatchChannelEntity(channelName);
    	         channel=(IBatchChannel)bce.getChannel();
    	         channel.flushCacheToFile();
        }
        catch(Exception e){
        	logger.error("", e);
        	channel.clearUp();
        	throw Exceptions.source(e); 
        }
	}
	
}
