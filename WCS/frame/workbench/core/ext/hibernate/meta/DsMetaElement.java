package workbench.core.ext.hibernate.meta;

import java.io.File;
import java.util.Iterator;

import org.dom4j.Element;

import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;

public class DsMetaElement implements MetaConstants{
	Element dsMeta;
	
	public DsMetaElement(String entityName){
		dsMeta = Dom4jUtils.createElement(META_NAME);
		dsMeta.addAttribute(NAME_NAME,entityName);		
	}
	
	public DsMetaElement(Element dsMeta){
		Debug.check(dsMeta);
		this.dsMeta = dsMeta;
	}
	
	public String getName(){
		return dsMeta.attributeValue(NAME_NAME);
	}
	
	public String getVarName(){
		String name = getName();
		if(name == null)
			return null;
		int pos = name.lastIndexOf('.');
		if(pos > 0)
			name = name.substring(pos+1);
		return name.substring(0,1).toLowerCase() + name.substring(1);
	}
	
	public Element getMetaElement(){
		return dsMeta;
	}
	
	public Element getFields(){
		Element fields =  dsMeta.element(FIELDS_NAME);
		if(fields == null)
			fields = dsMeta.addElement(FIELDS_NAME);
		return fields;
	}
	
	public Element getRelations(){
		Element relations = dsMeta.element(RELATIONS_NAME);
		if(relations == null)
			relations = dsMeta.addElement(RELATIONS_NAME);
		return relations;
	}
	
	public void setEntityClass(Class clazz){
		String className = clazz.getName() == null ? "" : clazz.getName();
		makeElement(dsMeta,ENTITY_CLASS_NAME).setText(className);
	}
	
	public void setPkField(String pkField){
		makeElement(dsMeta,PK_FIELD_NAME).setText(pkField == null ? "" : pkField);
	}
	
	public Element getField(String fieldName){
		Element fields = getFields();
		Iterator it = fields.elementIterator();
		while(it.hasNext()){
			Element field = (Element)it.next();
			if(fieldName.equals(field.attributeValue(NAME_NAME)))
				return field;
		}
		return null;
	}
	
	public boolean hasField(String fieldName){
		return getField(fieldName) != null;
	}
	
	public Element addField(String fieldName){
		Debug.check(!hasField(fieldName));
		return getFields().addElement(FIELD_NAME).addAttribute(NAME_NAME,fieldName);
	}
	
	public Element makeField(String fieldName){
		Element field = getField(fieldName);
		if(field == null)
			field = addField(fieldName);
		return field;
	}
	
	Element makeElement(Element par, String childName){
		Element elm = par.element(childName);
		if(elm == null)
			elm = par.addElement(childName);
		return elm;
	}
	
	public Element getFieldSubAttr(String fieldName, String attrName){
		Element field = getField(fieldName);
		Element attr = field.element(attrName);
		if(attr == null)
			attr = field.addElement(attrName);
		return attr;
	}
	
	public void saveTo(File file){
		Dom4jUtils.saveTo(dsMeta,file);
	}
}