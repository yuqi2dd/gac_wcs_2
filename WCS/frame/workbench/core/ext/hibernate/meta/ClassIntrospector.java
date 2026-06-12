package workbench.core.ext.hibernate.meta;

import java.beans.PropertyDescriptor;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import workbench.core.java.util.GenericBean;

public class ClassIntrospector implements MetaConstants{
	Pattern ignorePropertyPattern;
	//GenericBean objectProp = new GenericBean(Object.class,false);
	
	protected String getEntityName(Class clazz){
		String className = clazz.getName();
		int pos = className.lastIndexOf('.');
		if(pos >= 0)
			className = className.substring(pos+1);
		return className;
	}
	
	protected String getTypeName(Class clazz){
		if(clazz == String.class)
			return TYPE_STRING;
		if(clazz == int.class)
			return TYPE_INT;
		if(clazz == double.class || clazz == float.class)
			return TYPE_NUMBER;
		if(Number.class.isAssignableFrom(clazz))
			return TYPE_NUMBER;
		return "";
	}
	
	public void setIgnorePropertyPattern(String pattern){
		this.ignorePropertyPattern = Pattern.compile(pattern);
	}
	
	public void setIgnoreProperties(String[] methods){
		String pattern = StringUtils.join(methods,"|");
		setIgnorePropertyPattern(pattern);
	}
	
	public boolean isIgnored(PropertyDescriptor prop){
		if(prop.getReadMethod() == null)
			return true;
		
		//@FIXME just for workbench
		if(prop.getName().equals("id") || prop.getName().equals("relations"))
			return true;
		
		if(ignorePropertyPattern != null){
			if(ignorePropertyPattern.matcher(prop.getName()).matches())
				return true;
		}
		
		Class clazz = prop.getReadMethod().getReturnType();
		if(Collection.class.isAssignableFrom(clazz) || Map.class.isAssignableFrom(clazz))
			return true;
		
		if(prop.getName().equals(CLASS_NAME) || prop.getName().startsWith("_"))
			return true;
		
		return false;
	}
	
	public DsMetaElement introspect(Class clazz){
		DsMetaElement dsMeta = new DsMetaElement(getEntityName(clazz));
		dsMeta.setEntityClass(clazz);
		
		addFields(dsMeta,clazz);
	
		return dsMeta;
	}		
	
	void addField(Element fields, PropertyDescriptor prop){
		String name = prop.getName();
		String type = getTypeName(prop.getPropertyType());
		boolean updatable = prop.getWriteMethod() != null; 
		
		Element field = fields.addElement(FIELD_NAME);
		field.addAttribute(NAME_NAME,name);
		field.addElement(TYPE_NAME).setText(type);
		field.addElement(ADDABLE_NAME).setText(TRUE_VALUE);
		field.addElement(UPDATABLE_NAME).setText(updatable ? TRUE_VALUE : FALSE_VALUE);
		field.addElement(LISTABLE_NAME).setText(TRUE_VALUE);
		field.addElement(VIEWABLE_NAME).setText(TRUE_VALUE);	
		field.addElement(NULLABLE_NAME).setText(TRUE_VALUE);		
		field.addElement(MAX_LENGTH_NAME).setText("");
	}
	
	public void addFields(DsMetaElement dsMeta, Class clazz){
		GenericBean bean = new GenericBean(clazz,false);
		PropertyDescriptor[] props = bean.getPropertyDescriptors();
	
		Element entityClass = dsMeta.getMetaElement().element(ENTITY_CLASS_NAME);
		if(entityClass == null)
			dsMeta.getMetaElement().addElement(ENTITY_CLASS_NAME).setText(clazz.getName());

		Element fields = dsMeta.getFields();
		
		int i,n=props.length;
		for(i=0;i<n;i++){
			PropertyDescriptor prop = props[i];
			if(isIgnored(prop))
				continue;
			if(dsMeta.hasField(prop.getName()))
				continue;
			addField(fields, prop);
		}		
	}	
}
