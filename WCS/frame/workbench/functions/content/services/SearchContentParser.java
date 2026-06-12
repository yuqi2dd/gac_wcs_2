package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.dom4j.Element;

import workbench.exceptions.global.exceptions.Exceptions;

public class SearchContentParser extends IContentParser{
	Log logger = LogFactory.getLog(getClass());
	private SearchContent searchContent = new SearchContent();
	
	public SearchContent parseDoc(String content)
	{
		String entityClass ="";
		String showName="";
		List selectList = new ArrayList();
		Map whereMap = new HashMap();
		List orderByList =new ArrayList();
		List extraList = new ArrayList();
		
		String whereString = new String();
		//DataSourceMeta dsMeta;
		
		Element root = readDoc(content);
		entityClass = root.attributeValue("EntityClass");
		
		MetaForXMLContent meta = MetaForXMLContent.loadMeta();
		Map fieldsMap =(Map) meta.getSearchFieldMap().get(entityClass);
		
		showName =  meta.getSearchTableMap().get(entityClass).toString();
		Iterator it = root.elementIterator();
		while(it.hasNext())
		{
			Element childEle =(Element) it.next();
			String name = childEle.getName();
			if(name.equals("select"))
			{
				selectList = getSelectList(childEle,fieldsMap);
			}
			else if(name.equals("where"))
			{
				whereString = childEle.getTextTrim();
			}
			else if(name.equals("orderby"))
				orderByList = getOrderByList(childEle,fieldsMap);
			else if(name.equals("extra"))
				extraList = getExtraList(childEle,fieldsMap);
		}
		
		searchContent.setEntityClass(entityClass);
		searchContent.setShowName(showName);
		searchContent.setExtraList(extraList);
		searchContent.setOrderByList(orderByList);
		searchContent.setSelectList(selectList);
		searchContent.setShowName(showName);
//		searchContent.setWhereMap(whereMap);
		searchContent.setWhereString(whereString);
		
		return searchContent;
	}
	
	
	
	// Î´Íê´ýÐø
	private Map getWhereList(Element element,Map fieldsMap)
	{
		Element andEle = element.element("and");
		Element orEle = element.element("or");
		
		return null;
	}
	
	private List getSelectList(Element element,Map fieldsMap)
	{
		List fieldList = new ArrayList();
		Iterator it = element.elementIterator();
		while(it.hasNext())
		{
			Map fieldMap = new HashMap();
			Element fieldEle = (Element)it.next();
			String name = fieldEle.attributeValue("name");
		    Map map= ((Map)fieldsMap.get(name));
		    String showName =null;
		    if(map==null){
		    	throw Exceptions.code("search.variable_not_in_xmlContent").param(name);
		    }else{
		    	if(map.get("showName")==null){
		    		throw Exceptions.code("search.variable's_showName_not_in_xmlContent").param(name);
		    	}else{
		    		showName=map.get("showName").toString();
		    	}
		    }
		
			String isSelect = fieldEle.element("isSelect").getTextTrim();
			Element returnEle = fieldEle.element("isReturn");
			String isReturnId = returnEle.attributeValue("ID");
			String isReturn = returnEle.getTextTrim();
			String type = fieldEle.element("type").getText();
			fieldMap.put("name",name);
			fieldMap.put("showName",showName);
			fieldMap.put("isSelect",isSelect);
			fieldMap.put("isReturnId",isReturnId);
			fieldMap.put("isReturn",isReturn);
			fieldMap.put("type",type);
			fieldList.add(fieldMap);
		}
		return fieldList;
		
	}
	
	private List getOrderByList(Element element,Map fieldsMap)
	{
		List orderby = new ArrayList();
		Iterator orderByIt = element.elementIterator();
		while(orderByIt.hasNext())
		{
			Element orderByFieldEle = (Element)orderByIt.next();
			Map orderByMap = new HashMap();
			String seqId = orderByFieldEle.element("seq_id").getTextTrim();
			String fieldName = orderByFieldEle.element("orderby_fieldname").getTextTrim();
			String fieldShowName = (String)((Map)fieldsMap.get(fieldName)).get("showName");
			String type = orderByFieldEle.element("order_type").getTextTrim();
			orderByMap.put("seqId",seqId);
			orderByMap.put("fieldName",fieldName);
			orderByMap.put("showName",fieldShowName);
			orderByMap.put("orderbyType",type);
			orderby.add(orderByMap);
		}
		return orderby;
	}
	
	
	private List getExtraList(Element element,Map fieldsMap)
	{
		List extraList = new ArrayList();
		Iterator it = element.elementIterator();
		while(it.hasNext())
		{
			Map extraMap = new HashMap();
			Element extraField =(Element)it.next();
			String name = extraField.attributeValue("name");
			String fieldShowName=null;
			if(fieldsMap.get(name)!=null){
				fieldShowName=(String)((Map)fieldsMap.get(name)).get("showName");
			}else{
				fieldShowName=name;
			}
			
			String operation = extraField.attributeValue("operation");
			String  value = extraField.attributeValue("value");
			String type = extraField.attributeValue("type");
			extraMap.put("name",name);
			extraMap.put("showName",fieldShowName);
			extraMap.put("operation",operation);
			extraMap.put("value",value);
			extraMap.put("type",type);
			extraList.add(extraMap);
		}
		return extraList;
	}
	
	
}
