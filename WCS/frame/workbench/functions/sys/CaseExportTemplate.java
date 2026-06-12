package workbench.functions.sys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import workbench.core.model.ds.DataSourceMeta;
import workbench.core.xml.dom4j.Dom4jUtils;

public class CaseExportTemplate {
	Element export;
	
	public CaseExportTemplate(){
		export = Dom4jUtils.createElement("export");
	}
	
	public CaseExportTemplate(String text){
		export = Dom4jUtils.load(text);
	}
	public Map getAllExportFieldMap(){
	   if(export==null){
		   return null;
	   }
	  List elements= export.elements();
	  Map resultMap=new HashMap(elements.size());
	  Iterator it=elements.iterator();
	  while(it.hasNext()){
		 Element item=(Element)it.next();
		 String itemName=item.getName();
		 List list=this.getExportFieldsByName(itemName);
		 if(list!=null){
			 resultMap.put(itemName,list);
		 }
	  }
	  return resultMap;
	}
	DataSourceMeta getExportDsMeta(){
		return DataSourceMeta.loadByName("BasicExport");
	}
	private DataSourceMeta getExportDsMetaByName(String name){
		return DataSourceMeta.loadByName(name);
	}
/*	public List getExportFields(String type){
		List fields = Dom4jUtils.splitChildText(export,type);
		return getExportDsMeta().getFields(fields);
		
	}*/
/*	public List getCaseExportFields(){
		List caseFields = Dom4jUtils.splitChildText(export,"case");
		return getExportDsMeta().getFields(caseFields);
	}*/
	
/*	public List getCustomerExportFields(){
		List customerFields = Dom4jUtils.splitChildText(export,"customer");
		return getExportDsMeta().getFields(customerFields);
	}*/
	public List getExportFieldsByName(String name){
		List itemFields = Dom4jUtils.splitChildText(export,name);
		return this.getExportDsMetaByName(name).getFields(itemFields);
	}
	public List getExportFieldsListByName(String name){
		return Dom4jUtils.splitChildText(export,name);
	}
/*	public List getTransExportFields(){
		List transFields = Dom4jUtils.splitChildText(export,"caseTrans");
		return getExportDsMeta().getFields(transFields);
	}*/
	
	/*public List getTaskExportFields(){
		List taskFields = Dom4jUtils.splitChildText(export,"task");
		return getExportDsMeta().getFields(taskFields);
	}*/
	
/*	public List getActionExportFields(){
		List actionFields = Dom4jUtils.splitChildText(export,"action");
		return getExportDsMeta().getFields(actionFields);
	}*/
	
	public void setCaseExportFieldNames(List fieldNames){
		String fields = StringUtils.join(fieldNames.toArray(),",");
		Dom4jUtils.setChildText(export,"case",fields);
	}
	
	public String toXml(){
		return export.asXML();
	}
	

	public List getSelectedFields(List params,String split) {
		List list = new ArrayList();
		Iterator it = params.iterator();
		while (it.hasNext()) {
			String temp = (String) it.next();
			if (temp.startsWith(split)) {
				int i = temp.indexOf("_");
				list.add(temp.substring(i+1));
			}
		}
		return list;
	}
}
