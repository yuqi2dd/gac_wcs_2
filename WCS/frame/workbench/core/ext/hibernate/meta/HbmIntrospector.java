package workbench.core.ext.hibernate.meta;

import java.io.InputStream;
import java.util.Iterator;

import org.dom4j.Element;
import org.xml.sax.InputSource;

import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.IoUtils;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class HbmIntrospector implements MetaConstants{
	String hbmPostfix = ".hbm.xml";
	
	public Element getClassDescriptor(Class clazz){
		String className = clazz.getName();
		String hbmName = "/"+className.replace('.','/') + ".hbm.xml";
		InputStream is = getClass().getResourceAsStream(hbmName);
		if(is == null)
			return null;
		try{
			InputSource source = new InputSource(is);
			source.setSystemId(hbmName);
			Element hbm = Dom4jUtils.load(source);
			if(hbm == null)
				return null;
			return hbm.element(CLASS_NAME);
		}finally{
			IoUtils.safeClose(is);
		}
	}
	
	public DsMetaElement introspect(Element clazz){
		Debug.check(clazz.getName().equals(CLASS_NAME));
		
		String entityName = clazz.attributeValue(NAME_NAME);
		
		DsMetaElement dsMeta = new DsMetaElement(entityName);
		
		Element id = clazz.element(ID_NAME);
		if(id == null){
			id = clazz.element(COMPOSITE_ID_NAME);
		}
		if(id == null)
			throw Exceptions.code("ds.err_class_no_id").param(clazz);
		
		dsMeta.setPkField(id.attributeValue(NAME_NAME));

		addFields(dsMeta,clazz);
		
		addRelations(dsMeta,clazz);
		
		return dsMeta;
	}
	
	public void addFields(DsMetaElement dsMeta, Element clazz){
		Iterator it = clazz.elementIterator();
		while(it.hasNext()){
			Element elm = (Element)it.next();
			if(elm.getName().equals(PROPERTY_NAME)){
				String name = elm.attributeValue(NAME_NAME);
				//@FIXME just for workbench 
				if(name.equals("id") || name.equals("relations"))
					continue;
				if(dsMeta.hasField(name))
					continue;
				String type = elm.attributeValue(TYPE_NAME,"");
				String insert = elm.attributeValue(INSERT_NAME, TRUE_VALUE);
				String update = elm.attributeValue(UPDATE_NAME,TRUE_VALUE);
				String notnull = elm.attributeValue(NOT_NULL_NAME,"");
				
				Element field = dsMeta.addField(name);
				field.addAttribute(NAME_NAME, name);
				field.addElement(TYPE_NAME).setText(type);
				field.addElement(VISIBLE_NAME).setText(TRUE_VALUE);
				field.addElement(ADDABLE_NAME).setText(insert);
				field.addElement(UPDATABLE_NAME).setText(update);
				field.addElement(LISTABLE_NAME).setText(TRUE_VALUE);
				field.addElement(VIEWABLE_NAME).setText(TRUE_VALUE);
				field.addElement(NULLABLE_NAME).setText("true".equals(notnull) ? FALSE_VALUE : TRUE_VALUE);
				field.addElement(MAX_LENGTH_NAME).setText("");
			}
		}
	}
	
	public void addRelations(DsMetaElement dsMeta, Element clazz){
		Iterator it = clazz.elementIterator();
		while(it.hasNext()){
			Element elm = (Element)it.next();
			if(elm.getName().equals(MANY_TO_ONE_NAME)){
				String name = elm.attributeValue(NAME_NAME);
				Element relations = dsMeta.getRelations();
				Element relation = relations.addElement(RELATION_NAME);
				relation.addAttribute(NAME_NAME,name)
				         .addAttribute(TYPE_NAME, TYPE_TO_ONE);
				String entityName = elm.attributeValue(CLASS_NAME);
				if(entityName == null)
					entityName = "";
				relation.addElement(RELATED_ENTITY_NAME).setText(entityName);
				// guess related field name
				relation.addElement(RELATED_FIELD_NAME).setText(ID_NAME);
				// set invisible initially
				//relation.addElement(VISIBLE_NAME).setText(FALSE_VALUE);
			}else if(elm.getName().equals(SET_NAME)){
				parseOneToMany(dsMeta,elm);
				parseManyToMany(dsMeta,elm);
			}
		}
	}
	
	void parseOneToMany(DsMetaElement dsMeta, Element set){
		if(set.element(ONE_TO_MANY_NAME) != null){
			Element elm  = set.element(ONE_TO_MANY_NAME);
			String entityName = elm.attributeValue(CLASS_NAME);
			String name = set.attributeValue(NAME_NAME);
			Element relation = dsMeta.getRelations().addElement(RELATION_NAME);
			relation.addAttribute(NAME_NAME, name).addAttribute(TYPE_NAME, TYPE_TO_MANY);
			relation.addElement(RELATED_ENTITY_NAME).setText(entityName);
			relation.addElement(RELATED_FIELD_NAME).setText(dsMeta.getVarName());
			//relation.addElement(VISIBLE_NAME).setText(FALSE_VALUE);
		}
	}
	
	void parseManyToMany(DsMetaElement dsMeta, Element set){
		if(set.element(MANY_TO_MANY_NAME) != null){
			Element elm  = set.element(MANY_TO_MANY_NAME);
			String entityName = elm.attributeValue(CLASS_NAME);
			String name = set.attributeValue(NAME_NAME);
			Element relation = dsMeta.getRelations().addElement(RELATION_NAME);
			relation.addAttribute(NAME_NAME, name)//.addAttribute(SHOW_NAME_NAME, "")
			       .addAttribute(TYPE_NAME, TYPE_TO_MAPPING);
			relation.addElement(RELATED_ENTITY_NAME).setText(entityName);
			relation.addElement(RELATED_FIELD_NAME).setText(ID_NAME);
			//relation.addElement(VISIBLE_NAME).setText(FALSE_VALUE);
		}		
	}
}
