package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;


public class ExportContentParser extends IContentParser{

	public ExportContent exportContent = new ExportContent();

	
	
	//解析模板内容
	public  ITemplateContent parseDoc(String content)
	{
		List tableList = new ArrayList();
		Map exportMap = new HashMap();
		//Map dsMetaMap = new HashMap();

		Element rootElement = readDoc(content);
        
		Iterator it  = rootElement.elementIterator();
		//对于每个childElement, 解析出其文本信息，并找出对应的中文/英文解释
		while(it.hasNext())
		{
			List  fieldsList = new ArrayList();
			Element tableEle = (Element)it.next();
			String entityName = tableEle.getName();
			
			String field = tableEle.getTextTrim();
			fieldsList = Arrays.asList(field.replaceAll("\n","").replaceAll("\\s+","").split(","));
			
			exportMap.put(entityName,fieldsList);
			tableList.add(entityName);

		}
		
		MetaForXMLContent meta = MetaForXMLContent.loadMeta();
		Map tablesMap = meta.getExportTableMap();
		Map tableFieldsMap = meta.getExortFieldMap();
		List  allTableList = meta.getExportTableList();
		allTableList.removeAll(tableList);
		
		exportContent.setExportMap(exportMap);
		exportContent.setTableList(tableList);
		exportContent.setTablesMap(tablesMap);
		exportContent.setTableFieldsMap(tableFieldsMap);
		exportContent.setExcludeTableList(allTableList);
		
		
		return exportContent;
		
	}


	
}
