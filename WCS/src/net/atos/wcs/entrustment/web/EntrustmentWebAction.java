package net.atos.wcs.entrustment.web;

import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.FieldMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.WebConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.functions.channel.services.TemplateService;
import workbench.functions.content.services.ContentSQLManager;

public class EntrustmentWebAction extends DaoWebAction {
	
	String enumName;
	
	public String getEnumName() {
		return enumName;
	}

	public void setEnumName(String enumName) {
		this.enumName = enumName;
	}
	
	public Object actQuery() {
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
			condition = SQL.begin().sql(express,"1004").end();
		}
		
		String ctype = request("ctype").stringValue();
		if (ctype != null) {
			setTransientVar("ctype",ctype);
		}

		makePager(condition, true);
		return success();
	}
	
    public Object actUpdate(){
    	super.actUpdate();
    	if(enumName!=null)
		{
		    EnumLoader.getInstance().removeCache(enumName);
		    ContentTemplate ct=(ContentTemplate)getRequest().getAttribute(WebConstants.RECORD_NAME);
		    
		    TemplateService.updateTemplateMap(ct,true);
		    ContentSQLManager.getInstance().clearContentSQLMap();
		}
    	return success();
    }
    
    public Object actRemove(){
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

}
