package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.dom4j.Element;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.xml.dom4j.Dom4jUtils;

public class MetaForXMLContentLoader {

	ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings",
			LocaleContextHolder.getLocale());
	
	private String metaName ="xmlContentMeta";
	
	//读取meta文件，生成MetaForXMLContent对象
	public MetaForXMLContent loadMeta()
	{
		MetaForXMLContent meta = new MetaForXMLContent();
		String path = "/resource/xmlxsd/" + metaName + ".xml";
		Element root = Dom4jUtils.loadFromClassPath(path);
		Element searchEle = root.element("Search");
		Element orderByEle = root.element("OrderBy");
		Element exportEle = root.element("Export");
		
		loadSearchOption(meta,searchEle);
		loadOrderByOption(meta,orderByEle);
		loadExportOption(meta,exportEle);
        return meta;
	}
	
	
	//解析查询模板的选项
	private void loadSearchOption(MetaForXMLContent meta, Element searchEle)
	{
		Map tableFieldMap = new HashMap();
		Map tableFieldList = new HashMap();
		List tableEleList  = searchEle.elements("table");
		Iterator it = tableEleList.iterator();
		Map tableMap = new HashMap();
		
		//对每一个table进行处理
		while(it.hasNext())
		{
			
			Element tableEle = (Element)it.next();
			String tableName = tableEle.attributeValue("name");
			String tableShowName = bundle.getString(tableName);			
			tableMap.put(tableName,tableShowName);
			
			meta.addSearchTableList(tableName);
			
			//type下的field处理
			List fieldsList = new ArrayList();
			Map fieldsMap = new HashMap();			
			List typeList  = tableEle.elements("type");
			Iterator typeIt = typeList.iterator();
			while(typeIt.hasNext())
			{
				Element typeEle =(Element)typeIt.next();
				String type = typeEle.attributeValue("name");
				Element fieldsEle = typeEle.element("fields");
				String fieldStr = fieldsEle.getText().replaceAll("\\n","").replaceAll("\\s++","").trim();
				String[] fields = fieldStr.split(",");
				int n = fields.length;
				for(int i=0; i < n; i++)
				{
					Map fieldMap = fieldProcess(type,fields[i].trim());
					fieldsList.add(fieldMap);
					fieldsMap.put((String)fieldMap.get("name"),fieldMap);
				}				
			}
			tableFieldMap.put(tableName,fieldsMap);	
			tableFieldList.put(tableName,fieldsList);
		}
		meta.setSearchTableMap(tableMap);
	    meta.setSearchFieldList(tableFieldList);
	    meta.setSearchFieldMap(tableFieldMap);
	}
	
	
	
//	解析排序模板的选项
	private void loadOrderByOption(MetaForXMLContent meta,Element orderByEle)
	{
	 
		Map metaMap = loadOption(orderByEle);
		meta.setOrderByTableList((List)metaMap.get("tableList"));
		meta.setOrderByFieldList((Map)metaMap.get("tableFieldList"));
		meta.setOrderByFieldMap((Map)metaMap.get("tableFieldMap"));
		meta.setOrderByTableMap((Map)metaMap.get("tablesMap"));
		
	}
	

	
//	解析导出模板的选项
	private void loadExportOption(MetaForXMLContent meta,Element exportEle)
	{
		Map metaMap = loadOption(exportEle);
		meta.setExportTableList((List)metaMap.get("tableList"));
		meta.setExportFieldList((Map)metaMap.get("tableFieldList"));
		meta.setExortFieldMap((Map)metaMap.get("tableFieldMap"));
		meta.setExportTableMap((Map)metaMap.get("tablesMap"));
	}
	
	private Map fieldProcess(String type, String field)
	{
		String fieldName = field.substring(field.lastIndexOf(".")+1);
		String fieldShowName = bundle.getString(fieldName);
		Map fieldMap = new HashMap();
		fieldMap.put("name",field);
		fieldMap.put("showName",fieldShowName);
		fieldMap.put("type",type);
		return fieldMap;
	}
	
	private Map fieldProcess(String field)
	{
		String fieldName = field.substring(field.lastIndexOf(".")+1);
		String fieldShowName = bundle.getString(fieldName);
		Map fieldMap = new HashMap();
		fieldMap.put("name",field);
		fieldMap.put("showName",fieldShowName);
		return fieldMap;
	}
	
	private Map loadOption(Element element)
	{
		Map tablesMap = new HashMap();	
		List tableList = new ArrayList();
		
		Map tableFieldMap = new HashMap();
		Map tableFieldList = new HashMap();
		List tableEleList = element.elements("table");
		Iterator tableIt = tableEleList.iterator();
		while(tableIt.hasNext())
		{
			List fieldsList = new ArrayList();
			Map fieldsMap = new HashMap();
			Element tableEle = (Element)tableIt.next();
			String tableName = tableEle.attributeValue("name");
			String tableShowName = bundle.getString(tableName);	
			tablesMap.put(tableName,tableShowName);
			//tablesMap.put("showName",tableShowName);
			tableList.add(tableName);
			
			//处理fields
			Element fieldsEle = tableEle.element("fields");
			String[] fields = fieldsEle.getText().replaceAll("\\n","").replaceAll("\\s++","").split(",");
			int n = fields.length;
			for(int i=0; i< n; i++)
			{
				Map fieldMap = fieldProcess(fields[i]);
				fieldsList.add(fieldMap);	
				fieldsMap.put((String)fieldMap.get("name"),fieldMap);
			}
			tableFieldMap.put(tableName,fieldsMap);
			tableFieldList.put(tableName,fieldsList);
		}
		
		Map metaMap = new HashMap();
		metaMap.put("tableList",tableList);
		metaMap.put("tablesMap",tablesMap);
		metaMap.put("tableFieldMap",tableFieldMap);
		metaMap.put("tableFieldList",tableFieldList);
		return metaMap;
		
	}
}
