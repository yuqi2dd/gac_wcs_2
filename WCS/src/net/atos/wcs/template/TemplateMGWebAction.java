package net.atos.wcs.template;


import java.util.List;
import java.util.Map;

import org.apache.ecs.xhtml.object;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.FieldMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.WebConstants;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.generated.ContentTemplate;
import workbench.functions.channel.services.TemplateService;
import workbench.functions.content.services.ContentSQLManager;
import workbench.functions.content.services.ExportContentParser;
import workbench.functions.content.services.ITemplateContent;
import workbench.functions.content.services.SearchContentParser;
import workbench.functions.content.services.SortContentParser;

public class TemplateMGWebAction extends DaoWebAction {
/*	String url;
	String defaultXSDFilePath="/resource/xmlxsd/EntitySearch.xsd";
	public void setUrl(String URL)
	{
		this.url=URL;
	}

	public String getUrl()
	{
		return this.url;
	}
*/
	String enumName;

	public String getEnumName() {
		return enumName;
	}

	public void setEnumName(String enumName) {
		this.enumName = enumName;
	}

	public Object actQuery() {
		String contentType = request("contentType").stringValue();
		boolean noRequery = request("noRequery").booleanValue(false);

		if (noRequery) {
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		}
		String fieldKey = request("sys_query_field").stringValue();
		String keyword = request("sys_query_value").stringValue();
		keyword = "%"+keyword+"%";

		SQL condition = null;

		if (fieldKey != null && !fieldKey.equals("")) {
			FieldMeta field = loadDsMeta().getField(fieldKey);
			Map<FieldMeta, String> searchFieldMap = loadDsMeta().getSearchFieldsmap();
			String express = searchFieldMap.get(field);
			condition = SQL.begin().sql(express,keyword).end();
		}else{
			String express = "o.contentType.contentTypeId = ?";
			condition = SQL.begin().sql(express,contentType).end();
		}

		String ctype = request("ctype").stringValue();
		if (ctype != null) {
			setTransientVar("ctype",ctype);
		}
		setTransientVar("contentType",contentType);

		makePager(condition, true);
		return success();
	}

	public Object actViewDetail() {
		String contentType = request("contentType").stringValue();
    	setTransientVar("contentType",contentType);
		return super.actViewDetail();
	}

    public Object actUpdate(){
    	super.actUpdate();
    	if(enumName!=null)
    		{
    		    EnumLoader.getInstance().removeCache(enumName);
    		    String disableFlag = request("disableFlag").stringValue();
    		    ContentTemplate ct=(ContentTemplate)getRequest().getAttribute(WebConstants.RECORD_NAME);
    		    ct.setDisableFlag(disableFlag);
    		    if(ct.getContentTemplateId()!=null){
    		    	String sql = "update CT_DATA_SELECTOR_ROW set ROW_RESULTNAME= '"+ ct.getContentTemplateName() +"' where ROW_RESULT='"+ ct.getContentTemplateId() +"'";
    		    	JdbcTemplateEx.getInstance().execute(sql);
    		    }

    		    TemplateService.updateTemplateMap(ct,true);
    		    ContentSQLManager.getInstance().clearContentSQLMap();
    		}
    	return success();
    }

    public Object actPreAdd() {
    	String contentType = request("contentType").stringValue();
    	setTransientVar("contentType",contentType);
    	return super.actPreAdd();
    }

    public Object actPreUpdate() {
    	String contentType = request("contentType").stringValue();
    	setTransientVar("contentType",contentType);
    	return super.actPreUpdate();
    }

    public Object actAdd(){
    	String contentType = request("contentType").stringValue();
    	setTransientVar("contentType",contentType);
		String templateId =request("contentTemplateId").stringValue();
		if(templateId!=null && !"".equals(templateId)){
			ContentTemplate ct=(ContentTemplate)HibernateTemplateEx.getInstance().get(ContentTemplate.class, templateId);
			if(ct!=null){
				Exception ex = new Exception("templateId is exist");
				getRequest().setAttribute("ex", ex);
				return forward("/base/error.jsp");
			}
		}
		return super.actAdd();
	}

    public Object actRemove(){
    	String templateId =request("contentTemplateId").stringValue();
		if(templateId!=null && !"".equals(templateId)){
			String hql ="from TmpTaskTypeAuth ta where ta.contentTemplateId ='"+ templateId +"'";
			List list = HibernateTemplateEx.getInstance().find(hql);
			if(list!=null && list.size()>0){
				Exception ex = new Exception("Template is used,can not be removed");
				getRequest().setAttribute("ex", ex);
				return forward("/base/error.jsp");
			}
		}
    	super.actRemove();
    	if(enumName!=null)
    	   {
    		EnumLoader.getInstance().removeCache(enumName);
    		//updated by Wang Xin 2008/12/22 for removing error message when delete template.
  		    //ContentTemplate ct=(ContentTemplate)getRequest().getAttribute(WebConstants.RECORD_NAME);
  		    //TemplateService.updateTemplateMap(ct,false);
  		    ContentSQLManager.getInstance().clearContentSQLMap();
    	   }
    	return success();
    }

	public Object actGetTemplateTree()
	{   List CTList;
//		Locale locale = LocaleContextHolder.getLocale();
//		if(Locale.US.equals(locale)) {
//			CTList = EnumLoader.getInstance().loadByName("List","contentTemplateEn").getData();
//		    setTransientVar("CTList",CTList);
//		}
//		else {
//			CTList = EnumLoader.getInstance().loadByName("List","contentTemplate").getData();
//		    setTransientVar("CTList",CTList);
//		}
	    String enumName = WebContextLocaleUtils.postFixLocale("contentTemplate");
	    CTList = EnumLoader.getInstance().loadByName("List","smsList").getData();
	    setTransientVar("CTList",CTList);
		return finish();
	}

	public Object actContentParse()
	{

			  //取得document内容
		    String contentId = request("contentTemplateId").stringValue();
		    String content = ((ContentTemplate)getEntityDao().getEntity(contentId)).getContentTemplateDocument();
	        String type = Dom4jUtils.load(content).getName();
			//根据template的类型调用不同的解析方法
	        ITemplateContent templateContent;
	        if(type =="EntitySearch")
	        {
	        	templateContent = new SearchContentParser().parseDoc(content);
	        	setTransientVar("templateContent",templateContent);
	        }
	        else if(type =="orderBy")
	        {
	        	templateContent = new SortContentParser().parseDoc(content);
	        	setTransientVar("templateContent",templateContent);
	        }else if(type == "export")
	        {
	        	templateContent = new ExportContentParser().parseDoc(content);
	        	setTransientVar("templateContent",templateContent);
	        }

	        return success();
	}


}
