
package workbench.functions.channel.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import workbench.core.db.SQLMapService;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ContentTemplate;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * 
 *
 * Creation Date : Oct 15, 2006
 * @author : <a href="mailto:gtivan@gmail.com">Ivan Yang</a>
 * 
 */
public class TemplateService {

	private static HashMap templateMappingMap = new HashMap();
	
	private static HashMap templateMap = new HashMap();
	
	private static TemplateService service = new TemplateService();
	private static String VAR_ENUM_NAME="ctList";
	private TemplateService(){
		try {
			init();
		} catch (IOException e) {
			throw Exceptions.source(e);
		}
	}
	
	public static TemplateService getInstance(){
		return service;
	}
	
	public IContentTemplate getTemplate(IChannelBatchInfo batchInfo) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		return getTemplate(batchInfo.getTemplate(), batchInfo.getTemplateId());
	}
	
//	public IContentTemplate getTemplate(String templateType, String templateId) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
//		TemplateKey key = new TemplateKey(templateType, templateId);
//		IContentTemplate template = (IContentTemplate) templateMap.get(key);
//		if(template == null){
//			String cls = (String) templateMappingMap.get(templateType);
//			Debug.check(cls);
//			template = (IContentTemplate) Class.forName(cls).newInstance();
//			ContentTemplate contentTemplate = (ContentTemplate) EntityManager.get(ContentTemplate.class, templateId);
//			template.setContentTemplate(contentTemplate);
//			templateMap.put(key, template);
//		}
//		return template;
//	}
	
	public IContentTemplate getTemplate(String channelName,String templateId) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		ChannelEntity ce=ChannelService.getInstance().getChannelEntity(channelName);
		return this.getTemplate(ce,templateId);
	}
	public IContentTemplate getTemplate(String channelName,ContentTemplate ct) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		ChannelEntity ce=ChannelService.getInstance().getChannelEntity(channelName);
	    IContentTemplate ict=ce.getTemplate();
	    ict.setContentTemplate(ct);
	    return ict;
	}
	public IContentTemplate getTemplate(ChannelEntity ce,String templateId) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		TemplateKey key = new TemplateKey(ce.getChannelName(), templateId);
		IContentTemplate template = (IContentTemplate) templateMap.get(key);
		if(template == null){
			ContentTemplate contentTemplate = (ContentTemplate) EntityManager.get(ContentTemplate.class, templateId);
			template=ce.getTemplate();
			template.setContentTemplate(contentTemplate);
			templateMap.put(key, template);
		}
		return template;
	}
	
	public List getTemplate(BatchChannelEntity bce,List templateIdList) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		TemplateKey key =null;
		String templateId=null;
		String batchName="batch_"+bce.getChannelName();
		List templateList=new ArrayList(templateIdList.size());
		
		Iterator it=templateIdList.iterator();
		while(it.hasNext()){
		      templateId=(String)it.next();
		      key=new TemplateKey(batchName, templateId);
		      
		      IContentTemplate template = (IContentTemplate) templateMap.get(key);
				if(template == null){
					template=bce.getTemplate();
					ContentTemplate contentTemplate = (ContentTemplate) EntityManager.get(ContentTemplate.class, templateId);
					template.setContentTemplate(contentTemplate);
					templateMap.put(key, template);
				}
				templateList.add(template);
		   
		}
	  
		return templateList;
	}
	public IContentTemplate getBatchTemplate(BatchChannelEntity bce,String templateId) throws InstantiationException, IllegalAccessException, ClassNotFoundException{
		
		String batchName="batch_"+bce.getChannelName();
		 TemplateKey key =new TemplateKey(batchName, templateId);
		      
		 IContentTemplate template = (IContentTemplate) templateMap.get(key);
				if(template == null){
					template=bce.getTemplate();
					ContentTemplate contentTemplate = (ContentTemplate) EntityManager.get(ContentTemplate.class, templateId);
					template.setContentTemplate(contentTemplate);
					templateMap.put(key, template);
				}
		return template;
	}
	
	private void init() throws IOException{
			Properties properties = ChannelPropertieHelper.getProperties("/templateMapping.properties");
			templateMappingMap.putAll(properties);
	}
	public synchronized static boolean updateTemplateMap(ContentTemplate ct,boolean updateOrDelete){
		SQLMapService.removeOrderbyTemplate(ct.getContentTemplateId());
		List deleteKey=new ArrayList(1);
		Iterator it=templateMap.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry mapEntry=(Map.Entry)it.next();
			IContentTemplate value=(IContentTemplate)mapEntry.getValue();
			if(value.getContentTemplate()!=null&&value.getContentTemplate().getContentTemplateId().equals(ct.getContentTemplateId())){
				
				if(updateOrDelete)
				   {
					 value.setContentTemplate(ct);
				
				   }
				else
				   deleteKey.add(mapEntry.getKey());
			}
		}
		if(!updateOrDelete)
		for(int i=0;i<deleteKey.size();i++){
			templateMap.remove(deleteKey.get(i));
		}
		return true;
	}
	
	public static class TemplateKey{
		
		private String template;
		
		private String templateId;
		
		public TemplateKey(String template, String id) {
			super();
			this.template = template;
			templateId = id;
		}

		public String getTemplate() {
			return template;
		}

		public void setTemplate(String template) {
			this.template = template;
		}

		public String getTemplateId() {
			return templateId;
		}
		public void setTemplateId(String templateId) {
			this.templateId = templateId;
		}
		
		public boolean equals(Object anObject) {
			try {
				TemplateKey key = (TemplateKey) anObject;
				return key.getTemplate().equals(this.template) && key.getTemplateId().equals(this.templateId);
			} catch (Exception e) {
				e.printStackTrace();
				return false;
			}
		}
		
	    public int hashCode() {
	    	return this.template.hashCode();
	    }
	}
	
   public static String getTemplateDoc(String templateId){
	 return  EnumLoader.getInstance().loadByName(VAR_ENUM_NAME).getItemValue(templateId,"doc");
   }
}