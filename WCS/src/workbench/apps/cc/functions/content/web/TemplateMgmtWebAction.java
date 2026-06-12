package workbench.apps.cc.functions.content.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.content.service.TemplateProps;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.FieldMeta;
import workbench.core.web.DaoWebAction;
import workbench.functions.content.services.MetaForXMLContent;

public class TemplateMgmtWebAction extends DaoWebAction implements
		CCaseConstants {
    private DataSourceMeta custMeta=null;
    private  Map entityMap=new HashMap();
	public Object actGetEntityName(){
		String entityClass = request("entityClass").stringValue();
		setTransientVar("entityClass",entityClass);
		return success();
	}
	public Map getExtraProperty(String entityClassName){
		MetaForXMLContent dsMeta = MetaForXMLContent.loadMeta();
		
		if(dsMeta!=null)
		{ 
			//fieldsMap×é³É£º[fieldsName, fieldMap], fieldMap{[key=name],[key=showName],[key=type]
			Map fieldsMap = (Map)dsMeta.getFieldMetaMap().get(entityClassName);
			return fieldsMap;
		}
		return null;
	}
	public Object actGetSearchProperty() {
		String objName = request("entityName").stringValue();
		String prefix = new String();
		if (objName == null || "".equals(objName)) {
			objName = CCaseConstants.VAR_ACCOUNT;
			prefix = CCaseConstants.PREFIX_ACCOUNT;
		}

		Map extraMap=this.getExtraProperty(objName);
		
		List props = new ArrayList();
		Iterator it = extraMap.keySet().iterator();
		while (it.hasNext()) {
			String prop = (String) it.next();
			String showName = null;
			try {
				FieldMeta fdMeta = (FieldMeta)extraMap.get(prop);
				showName = fdMeta.getShowName();
			} catch (Exception e) {
				continue;
			}
			if (prefix != null && !"".equals(prefix)) {
				prop = prefix + prop;
			}
			TemplateProps tp = new TemplateProps();
			tp.setName(prop);
			tp.setShowName(prop+"="+showName);
			props.add(tp);
		}
	
		setTransientVar("props", props);
		String type=(String)request("type").stringValue();
		setTransientVar("type",type);
		return success();
	}
	public void addPropsToList(List props,DataSourceMeta dsMeta,String objName){
		
		if (objName == null || "".equals(objName)) {
			objName = CCaseConstants.VAR_ACCOUNT;
		}
		String prefix = CCaseConstants.PREFIX_ACCOUNT;
/*		if (!thisObj.containsKey(DS_META_NAME)) {
			dsMeta = DataSourceMeta.loadByName(objName);
			thisObj.put(DS_META_NAME, dsMeta);
		}
		getEntityDao().setEntityName(objName);*/
		
		Map fields = dsMeta.getFieldsMap();
		String metaShowName=dsMeta.getShowName();
		Iterator it = fields.keySet().iterator();
		while (it.hasNext()) {
			String prop = (String) it.next();
			String showName = null;
			try {
				FieldMeta fdMeta = (FieldMeta)fields.get(prop);
				showName = fdMeta.getShowName();
			} catch (Exception e) {
				continue;
			}
			if (prefix != null && !"".equals(prefix)) {
				prop = prefix + prop;
			}
			TemplateProps tp = new TemplateProps();
			tp.setName(prop);
			tp.setShowName(metaShowName+"="+showName);
			props.add(tp);
		}
	}
	
	public void addPropsToListNew(List props,DataSourceMeta dsMeta,String objName){
		Map fields = dsMeta.getFieldsMap();
		String metaShowName=dsMeta.getShowName();
		String prefix=(objName.substring(0, 1).toLowerCase()) + objName.substring(1) + ".";
		Iterator it = fields.keySet().iterator();
		while (it.hasNext()) {
			String prop = (String) it.next();
			String showName = null;
			try {
				FieldMeta fdMeta = (FieldMeta)fields.get(prop);
				showName = fdMeta.getShowName();
			} catch (Exception e) {
				continue;
			}
			TemplateProps tp = new TemplateProps();
			if(prefix.equalsIgnoreCase("caseSumSms."))
				tp.setName(prop);
			else
				tp.setName(prefix+prop);
			tp.setShowName(metaShowName+"="+showName);
			props.add(tp);
		}
	}
	public void addCustomerToList(List props){
		if(custMeta==null){
			custMeta=DataSourceMeta.loadByName("Customer");
		}
		
		String prefix="customer.";
        Map fields = custMeta.getFieldsMap();
		String metaShowName=custMeta.getShowName();
		Iterator it = fields.keySet().iterator();
		while (it.hasNext()) {
			String prop = (String) it.next();
			String showName = null;
			try {
				FieldMeta fdMeta = (FieldMeta)fields.get(prop);
				showName = fdMeta.getShowName();
			} catch (Exception e) {
				continue;
			}
			
			TemplateProps tp = new TemplateProps();
			tp.setName(prefix+prop);
			tp.setShowName(metaShowName+"="+showName);
			props.add(tp);
		}
	    
	}
	
	public Map getEntityMap() {
		return entityMap;
	}
	public void setEntityMap(Map entityMap) {
		this.entityMap = entityMap;
	}
	public Object actGetProperty() {
		String objName = request("entityName").stringValue();
		String type=request("type").stringValue("single");
		
		
		
		if (type.equals("repeat")&&(objName == null || "".equals(objName))) {
			objName = CCaseConstants.VAR_ACCOUNT;
		}else if(type.equals("single")&&(objName == null || "".equals(objName))){
			objName = CCaseConstants.VAR_CUSTOMER;
		}
		
		String key=objName+type;
		if(getEntityMap().containsKey(key))
			{
			    setTransientVar("props",this.getEntityMap().get(key));
			    
				setTransientVar("type",type);
				return success();
			}
		
		
		DataSourceMeta dsMeta=DataSourceMeta.loadByName(objName);
		List props=new ArrayList();
		
		//Modified by Huanghm@2012-1-13
		/*if(type.equals("repeat"))
			this.addPropsToList(props,dsMeta,objName);
		else
		    this.addCustomerToList(props);*/
		this.addPropsToListNew(props,dsMeta,objName);
		
		setTransientVar("props", props);
	    
		setTransientVar("type",type);
		
		getEntityMap().put(objName+type,props);
		return success();
	}
}
