package workbench.functions.content.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import workbench.core.model.ds.DataSourceMeta;

public class EntitySearchContentParser extends ExportContentParser {

	public EntitySearchContent searchContent;

	public ITemplateContent parseDoc(String content) {
		String entityClass = "";
		String showName = "";
		List selectList = new ArrayList();
		Map whereMap = new HashMap();
		List orderByList = new ArrayList();
		List extraList = new ArrayList();
		DataSourceMeta dsMeta;

		Element root = this.readDoc(content);
		entityClass = root.attributeValue("EntityClass");
		showName = root.attributeValue("showName");
		dsMeta = DataSourceMeta.loadByName(entityClass);
		Iterator it = root.elementIterator();
		while (it.hasNext()) {
			Element childEle = (Element) it.next();
			String name = childEle.getName();
			if (name.equals("select")) {
				selectList = getSelectList(childEle);
			} else if (name.equals("where"))
				whereMap = getWhereList(childEle);
			else if (name.equals("orderby"))
				orderByList = getOrderByList(childEle);
			else if (name.equals("extra"))
				extraList = getExtraList(childEle);
		}

		searchContent.setDsMeta(dsMeta);
		searchContent.setEntityClass(entityClass);
		searchContent.setExtraList(extraList);
		searchContent.setOrderByList(orderByList);
		searchContent.setSelectList(selectList);
		searchContent.setShowName(showName);
		searchContent.setWhereMap(whereMap);

		return searchContent;
	}

	private Map getWhereList(Element element) {
		Iterator it = element.elementIterator();
		while (it.hasNext()) {

		}
		return null;
	}

	private List getSelectList(Element element) {
		List fieldList = new ArrayList();
		Iterator it = element.elementIterator();
		while (it.hasNext()) {
			Map fieldMap = new HashMap();
			Element fieldEle = (Element) it.next();
			String name = fieldEle.attributeValue("name");
			String showName = fieldEle.element("showName").getTextTrim();
			String isSelect = fieldEle.element("isSelect").getTextTrim();
			String type = fieldEle.element("type").getTextTrim();
			Element returnEle = fieldEle.element("isReturn");
			String isReturnId = returnEle.attributeValue("ID");
			String isReturn = returnEle.getTextTrim();
			
			fieldMap.put("name", name);
			fieldMap.put("showName", showName);
			fieldMap.put("isSelect", isSelect);
			fieldMap.put("isReturnId", isReturnId);
			fieldMap.put("isReturn", isReturn);
			fieldMap.put("type",type);
			fieldList.add(fieldMap);
		}
		return fieldList;

	}

	private List getOrderByList(Element element) {
		List orderby = new ArrayList();
		Iterator orderByIt = element.elementIterator();
		while (orderByIt.hasNext()) {
			Element ele = (Element) orderByIt.next();
			Map orderByMap = new HashMap();
			String seqId = ele.element("seq_id").getTextTrim();
			String fieldName = ele.element("orderby_fieldname").getTextTrim();
			String type = ele.element("orderby_type").getTextTrim();
			orderByMap.put("seqId", seqId);
			orderByMap.put("fieldName", fieldName);
			orderByMap.put("type", type);
			orderby.add(orderByMap);
		}
		return orderby;
	}

	private List getExtraList(Element element) {
		List extraList = new ArrayList();
		Iterator it = element.elementIterator();
		Map extraMap = new HashMap();
		while (it.hasNext()) {
			Element extraField = (Element) it.next();
			String name = extraField.attributeValue("name");
			String operation = extraField.attributeValue("operation");
			String value = extraField.attributeValue("value");
			String type = extraField.attributeValue("type");
			extraMap.put("name", name);
			extraMap.put("operation", operation);
			extraMap.put("value", value);
			extraMap.put("type", type);
			extraList.add(extraMap);
		}
		return extraList;
	}

}
