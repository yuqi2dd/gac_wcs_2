package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.entities.generated.ContentTemplate;
/**
 * 
 * @author cn01350
 * content.hbm.xml--->TM_content,TM_content_entity
 * contentType.hbm.xml---> TM_Content_type
 * contentTemplate.hbm.xml--->TM_content_template
 */
public class ContentTemplateHandler extends EntityDao{

	public void ContentTemplateHandler() {
		setEntityClass(ContentTemplate.class);
	}


  
	public static ContentTemplateHandler getInstance() {
		  if(BeanLoader.containsBean(ContentTemplateHandler.class)){
				return (ContentTemplateHandler)BeanLoader.getBean(ContentTemplateHandler.class);
		   }else{
				return new ContentTemplateHandler();
			}
	}
	
	public List getTemplatesByContentType(String contentTypeId){
		SQL sql = ContentTemplateQuery.getTemplatesByContentType(contentTypeId);
		return getJdbcTemplate().find(sql);
	}
	public List getTemplateIdAndNamesByContentType(String contentTypeId){
		SQL sql = ContentTemplateQuery.getTemplateIdAndNameByContentType(contentTypeId);
		List list = getJdbcTemplateEx().find(sql);
	
		return list;
	}
	public String getDocumentByTemplateId(String templateId){
		SQL sql = ContentTemplateQuery.getDocumentByTemplateId(templateId);
		return getJdbcTemplateEx().getClobString(sql);
	}
	
	public List findContentByEntityID(String entityid,String entityType)
    {
    	//String[] parameters=new String[2];
    	//parameters[0]=entityid;
    	//parameters[1]=entityType;
    	SQL sql=ContentTemplateQuery.getDocByEntityID_EntityType(entityid,entityType);
    	return this.getHibernateTemplateEx().findByHQL(sql);
     //return contentServiceDAO.findByNamedQuery("findContentByEntityID",parameters);
    
    }
    public List findContentTemplatesByContentType(String contentTypeId)
    {
    	//String ql = "from ContentTemplate where contentType.contentTypeId = ?";
    	SQL sql=SQL.begin().sql("from ContentTemplate o where o.contentType.contentTypeId = ?",contentTypeId)
    	        .end();
//    	List paras=new ArrayList(1);
//    	paras.add(contentTypeId);
//    	SQL sql=new SQL(ql,paras);
    	return this.getHibernateTemplateEx().findByHQL(sql);
    	//return contentServiceDAO.findByHQL(ql,contentTypeId);
    }
    public List findCTByCTTypeID(String ctTypeId)
    {
    	/*
    	String[]para=new String[1];
    	para[0]=ctTypeId;
    	List typeIDList=new ArrayList();
    	List temp=contentServiceDAO.findByNamedQuery("getAllCCByCCTypeID",para);
      
    	Iterator it=temp.iterator();
    	while(it.hasNext())
    	{
    		 String[]ss=new String[2];
    		// Map map=(Map)it.next();
    		// ss[0]=(String)map.get("id");
    		 //ss[1]=(String)map.get("name");
    		 //ContentTemplate ct=(ContentTemplate)it.next();
    		 //ss[0]=ct.getId();
    		 //ss[1]=ct.getName();
    		 Object[] oo=(Object[])it.next();
    		 ss[0]=(String)oo[0];
    		 ss[1]=(String)oo[1];
    		 typeIDList.add(ss);
    	}
        
    	return typeIDList;*/
    	return null;
    }
    public String findCT_ContentByCTID(String ctId)
    {
    	/*
    	String[]para=new String[1];
    	para[0]=ctId;
    	return contentServiceDAO.findByNamedQuery_Str("getContentTemplateByID",para);*/
    	return null;
    }
    
	public List getTemplatesByRoleId(String contentTypeId, String roleId){
		SQL sql = ContentTemplateQuery.getTemplatesByRoleId(contentTypeId, roleId);
		List list = getJdbcTemplateEx().find(sql);
		return list;
	}
	
	public List getTemplatesByTaskTypeId(String contentTypeId, String taskTypeId){
		SQL sql = ContentTemplateQuery.getTemplatesByTaskType(contentTypeId, taskTypeId);
		List list = getJdbcTemplateEx().find(sql);
		return list;
	}

}
