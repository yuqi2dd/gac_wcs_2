package workbench.functions.content.web;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.web.DaoWebAction;
import workbench.functions.content.services.MetaForXMLContent;

public class EntityFieldWebAction extends DaoWebAction{



	
	/*
	 * 1. 页面会传进一个areaName参数，此参数 为页面中textArea的name/id,主要是为了将此值传到打开的子窗口中，方便子窗口添加完
	 * 后，可以将添加的值传递到父窗口的textArea中；另外是为了将textArea中的值显示在子窗口的已包含下拉列表中。
	 * 2. @areaName的值也是系统中对应的entity的名称，可以以此取到entity中的属性列表；
	 */
	public Object actGetFields()
	{
		List includeFields ;
		List excludeFields;
		
		String entityName = request("entityName").stringValue();
		String includes = request("includes").stringValue();
		String type = request("contentType").stringValue();
		Map entityFields = getEntityFields(entityName,type);
		if( !includes.equals(""))
		{
			includeFields = Arrays.asList(includes.split(","));
			excludeFields = getExcludeField(entityFields,includeFields);
		}
		else
		{
			includeFields = null;
			excludeFields = getExcludeField(entityFields,null);
		}
		setTransientVar("includeFields",includeFields);
		setTransientVar("excludeFields",excludeFields);
		int includeIndex=includeFields!=null?includeFields.size():0;
	
		setTransientVar("maxSelectCount",String.valueOf(entityFields.size()));
		setTransientVar("startIndex",String.valueOf(includeIndex+1));
		setTransientVar("entityName",entityName);
		setTransientVar("meta",entityFields);
		return success();


	}
	


	
	//根据entityName得到所有的field,在fieldMeta抽取name和showName
	private Map getEntityFields(String entityName, String type)
	{
		
		MetaForXMLContent content = MetaForXMLContent.loadMeta();
		if(type.equals("Search"))
		{
			Map fieldsMap = (Map)content.getSearchFieldMap().get(entityName);
			return fieldsMap;
		}
		else if(type.equals("OrderBy"))
		{
			Map fieldsMap = (Map)content.getOrderByFieldMap().get(entityName);
			return fieldsMap;
		}else if(type.equals("Export"))
		{
			Map fieldsMap = (Map)content.getExortFieldMap().get(entityName);
			return fieldsMap;
		}
		
		return null;
	}
	
	//将entity fields分为已包含和未包含两个list,并返回未包含的list
	/*
	 * @includeList xml中已经包含的字段列表，includeList中的元素为String
	 * @fieldsMap table表中所包含的字段列表，fieldsMap中的key为string, value为FieldMeta对象；
	 */
	private List getExcludeField(Map fieldsMap, List includeList)
	{
		Map newFieldsMap = new HashMap();
		newFieldsMap.putAll(fieldsMap);
		if (includeList != null)
		{	
			/*
		     * 挨个判断includeList中的元素在fieldsMap中是否有对应的值，如果有则将其放入includeMap中，然后将
		     * 其从fieldsMap中删除；
		     */
		    Iterator includeIt = includeList.iterator();
		    while(includeIt.hasNext())
		    {
		    	String field = includeIt.next().toString();
		    	if(newFieldsMap.containsKey(field))
		    	{
		    		//includeMap.put(field,fieldsMap.get(field));
		    		newFieldsMap.remove(field);
		    	}
		    }
		}
		
		List excludeFields = new ArrayList(newFieldsMap.keySet());
		return excludeFields;
	}
	
	public Object actGetTableList()
	{
		MetaForXMLContent content = MetaForXMLContent.loadMeta();
		String contentType = request("contentType").stringValue();
		List fieldsList = new ArrayList() ;
		Map fieldsMap = new HashMap();
		if(contentType.equals("Search"))
		{
			fieldsList = content.getSearchTableList();
			fieldsMap =  content.getSearchTableMap();

		}else if(contentType.equals("Export"))
		{
			fieldsList = content.getExportTableList();
			fieldsMap = content.getExportTableMap();
			
		}else if(contentType.equals("OrderBy"))
		{
			fieldsList = content.getOrderByTableList();
			fieldsMap = content.getOrderByTableMap();
		}
		setTransientVar("tableList",fieldsList);
		setTransientVar("tableMap",fieldsMap);
		return success();
	}
	
/*	private List getExcludeField(String entityName, List includeList,String type)
	{
		Map entityFields = getEntityFields(entityName,type);
		List excludeFields = getExcludeField(entityFields,includeList);
		return excludeFields;
	}*/
	
}
