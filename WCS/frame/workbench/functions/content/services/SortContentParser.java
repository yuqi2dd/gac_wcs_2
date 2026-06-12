package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;


public class SortContentParser extends  IContentParser {


	
	public SortContent sortContent = new SortContent();
	
	public ITemplateContent parseDoc(String content)
	{
		MetaForXMLContent meta = MetaForXMLContent.loadMeta();
		Map tablesMap = meta.getOrderByTableMap();
		List allTableList = meta.getOrderByTableList();
				
		
		List tableList = new ArrayList();
		
		Map sortMap = new HashMap();
		Element root = this.readDoc(content);
		// Element of table
		Iterator it = root.elementIterator();

		while(it.hasNext())
		{
			
			
			List fieldList = new ArrayList();
			Element tableEle = (Element)it.next();
			String tableName = tableEle.attributeValue("name");
			
		    allTableList.remove(tableName);			
		    Map  fieldsMap =(Map) meta.getOrderByFieldMap().get(tableName);
		    
		    List fieldsList = tableEle.elements("field");
			Iterator fieldIt = fieldsList.iterator();
			while(fieldIt.hasNext())
			{
				Map fieldMap = new HashMap();
				
				Element fieldEle =(Element) fieldIt.next();
				String name = fieldEle.attributeValue("name");
				String showName = ((Map)fieldsMap.get(name)).get("showName").toString();
				String sequence = fieldEle.attributeValue("sequence");
				String asc = fieldEle.attributeValue("asc");
				fieldMap.put("name",name);
				fieldMap.put("showName",showName);
				fieldMap.put("sequence",sequence);
				fieldMap.put("asc",asc);
				fieldList.add(fieldMap);						
			}
			
			tableList.add(tableName);
			sortMap.put(tableName,fieldList);
			
			
		}
		sortContent.setSortMap(sortMap);
		sortContent.setTableList(tableList);
		sortContent.setExclueTableList(allTableList);
		sortContent.setTablesMap(tablesMap);
		return (ITemplateContent)sortContent;
	}
	
}
