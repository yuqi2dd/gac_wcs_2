package workbench.core.model.ds;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.layout.LayoutParser;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.global.exceptions.Exceptions;

public class DataSourceMetaLoader {
	boolean useCache = true;

	Map cache = new Hashtable();

	ResourceBundle bundle = null;

	public DataSourceMeta loadByName(String name) {
		//String nameKey=name+LocaleContextHolder.getLocale();
		String nameKey = WebContextLocaleUtils.postFixLocale(name);
		if (useCache) {
			DataSourceMeta dsMeta = (DataSourceMeta) cache.get(nameKey);
			if (dsMeta != null)
				return dsMeta;
		}

		bundle = ResourceBundle.getBundle("workbench_strings",
				LocaleContextHolder.getLocale());
		String path = "/resource/MetaData/" + name + "new.xml";
		Element node = Dom4jUtils.loadFromClassPath(path);
		DataSourceMeta meta = load(node, bundle);
		meta.setName(name);
		if (meta.getShowName() == null)
			meta.setShowName(name);
		if (meta.isUseCache()) {
			cache.put(nameKey, meta);
		}
		return meta;
	}

	public DataSourceMeta load(Element root) {
		// Locale locale = LocaleContextHolder.getLocale();
		bundle = ResourceBundle.getBundle("workbench_strings",
				LocaleContextHolder.getLocale());
		return load(root, bundle);
	}

	public DataSourceMeta load(Element root, ResourceBundle bundle) {
		DataSourceMeta dsMeta = new DataSourceMeta();
		String metaShowName = root.attributeValue("showName");

		String showNameKey = root.attributeValue("showNameKey");
		if (showNameKey != null && bundle != null) {
			metaShowName = bundle.getString(showNameKey);
		}
		dsMeta.setShowName(metaShowName);

		String cacheable = root.attributeValue("cacheable", "true");
		dsMeta.setUseCache(!"false".equals(cacheable));
 
		
		String readOnly = root.attributeValue("readOnly", "false");
		dsMeta.setUseCache(!"false".equals(readOnly));

		
		Element pkField = root.element("pkField");
		if (pkField != null) {
			Element pkNullable=root.element("pkNullable");
			
			dsMeta.setPkField(pkField.getText());
			dsMeta.setPkNullable(pkNullable==null?false:("true".equals(pkNullable.getText())?true:false));
		}
		
        String entityClass =root.elementTextTrim("entityClass");
        
        if(entityClass!=null)
        	dsMeta.setEntityclass(entityClass);
		String dsNameField = root.elementTextTrim("nameField");
		if (dsNameField == null)
			dsNameField = dsMeta.getPkField();
		dsMeta.setNameField(dsNameField);

		String orderField = root.elementTextTrim("orderField");
		String defaultOrder = root.elementTextTrim("defaultOrder");
		if (defaultOrder == null)
			defaultOrder = "desc";
		dsMeta.setOrderField(orderField);
		// edited by renjh 2006-04-20
		// defaultOrderValue==false is desc;defaultOrderValue==true is asc;
		dsMeta.setDefaultOrder(!"desc".equals(defaultOrder));
		// end by renjh

		Element fields = root.element("fields");
		List children = fields.elements();
		int i, n = children.size();
		for (i = 0; i < n; i++) {
			Element field = (Element) children.get(i);

			String name = field.attributeValue("name");
			String showName = field.attributeValue("showName");
			// System.out.println("name :"+name+" showName:"+showName);
			if (showName == null)
				showName = name;
			String baseName = field.attributeValue("baseName", name);

			String visible = field.elementTextTrim("visible");
			String listable = field.elementTextTrim("listable");
			String viewable = field.elementTextTrim("viewable");
			String editable = field.elementTextTrim("editable");
			String addable = field.elementTextTrim("addable");
			String nullable = field.elementTextTrim("nullable");
			String orderable = field.elementTextTrim("orderable");
			String queriable = field.elementTextTrim("queriable");
			String i18n = field.elementTextTrim("i18n");
			String enumName = field.elementTextTrim("enum");
			String type = field.elementTextTrim("type");
			String maxLength = field.elementTextTrim("maxLength");
			String minLength = field.elementTextTrim("minLength");
			String updatable = field.elementTextTrim("updatable");
			String idField = field.elementTextTrim("idField");
			String nameField = field.elementTextTrim("nameField");
			String isCompositeId = field.elementTextTrim("isCompositeId");
			if (nameField == null)
				nameField = idField;
			String dataType = field.elementTextTrim("dataType");
			if (dataType == null)
				dataType = type;
			int max=0;
			int min=0;
			if("Range".equals(dataType)){
				Element e=field.element("dataType");
			    String maxStr=e.attributeValue("max");
			    String minStr=e.attributeValue("min");
			    if(maxStr!=null)
			    	max=Integer.valueOf(maxStr).intValue();
			    if(minStr!=null)
			    	min=Integer.valueOf(minStr).intValue();
			}
			String showForEdit = field.elementTextTrim("showForEdit");

			showNameKey = field.attributeValue("showNameKey");
			if (showNameKey != null && bundle != null) {
				showName = bundle.getString(showNameKey);
			}

			FieldMeta fieldMeta = new FieldMeta();
			fieldMeta.setName(name);
			fieldMeta.setShowName(showName);
			fieldMeta.setBaseName(baseName);
			fieldMeta.setEnumName(enumName);
			fieldMeta.setVisible(!"false".equals(visible));
			fieldMeta.setListable(!"false".equals(listable));
			fieldMeta.setViewable(!"false".equals(viewable));
			fieldMeta.setEditable(!"false".equals(editable));
			fieldMeta.setAddable(!"false".equals(addable));
			fieldMeta.setNullable(!"false".equals(nullable));
			fieldMeta.setUpdatable(!"false".equals(updatable));
			fieldMeta.setOrderable(!"false".equals(orderable));
			fieldMeta.setQueriable("true".equals(queriable));//must declared as queriable =true
			fieldMeta.setI18n("true".equals(i18n));//must declared as queriable =true
			fieldMeta.setIdField(idField);
			fieldMeta.setNameField(nameField);
			fieldMeta.setType(type);
			fieldMeta.setDataType(dataType);
			fieldMeta.setCompositeId("true".equals(isCompositeId));
			if("Range".equals(dataType)){
				fieldMeta.setMaxRange(max);
				fieldMeta.setMinRange(min);
			}
			fieldMeta.setShowForEdit(fieldMeta.isViewable()
					&& !"false".equals(showForEdit));

			if (maxLength != null && maxLength.length() > 0) {
				fieldMeta.setMaxLength(Integer.parseInt(maxLength));
			}
			if (minLength != null && minLength.length() > 0) {
				fieldMeta.setMinLength(Integer.parseInt(minLength));
			}

			String selector = field.attributeValue("selector");
			if (selector != null) {
				String[] selectors = StringUtils.split(selector, ",");
				fieldMeta.setSelectors(Arrays.asList(selectors));
			}
			dsMeta.addField(fieldMeta);
		}

		//
		this.parseSearchField(root.element("search"),dsMeta);
		return dsMeta;
	}
	private void parseSearchField(Element element, DataSourceMeta dsMeta){
		if(element == null)
			return;
		List children = element.elements();
		int i, n = children.size();
		for (i = 0; i < n; i++) {
			Element fieldElement = (Element) children.get(i);

			String fieldKey = fieldElement.attributeValue("key");
			String express = fieldElement.attributeValue("express");
			FieldMeta field = dsMeta.getField(fieldKey);
			dsMeta.getSearchFieldsmap().put(field, express);
		}
	}
	SQL parseFilter(Element relation) {
		Element filter = relation.element("filter");
		if (filter == null)
			return null;
		String text = filter.attributeValue("text");
		if (text == null)
			throw Exceptions.code("ds.err_filter_no_text_attribute").param(
					filter);

		List ret = new ArrayList();
		Iterator it = filter.elementIterator();
		while (it.hasNext()) {
			Element arg = (Element) it.next();
			if (!arg.getName().equals("arg"))
				throw Exceptions.code("ds.err_not_arg_node").param(arg);
			ret.add(arg.getTextTrim());
		}
		return new SQL(text, ret);
	}

}
