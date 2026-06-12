package workbench.core.ext.hibernate.meta;

import java.util.Date;

import org.dom4j.Element;
import org.hibernate.EntityMode;
import org.hibernate.metadata.ClassMetadata;
import org.hibernate.type.Type;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class ClassMetaIntrospector implements MetaConstants{
	boolean overwrite;
//	Mapping mapping;
	
//	public void setMapping(Mapping mapping){
//		this.mapping = mapping;
//	}
	
	public String getEntityName(ClassMetadata classMeta){
		String entityName = classMeta.getEntityName();
		int pos = entityName.lastIndexOf('.');
		if(pos >= 0)
			entityName = entityName.substring(pos+1);
		return entityName;
	}
	
	public DsMetaElement introspect(ClassMetadata classMeta){
		String entityName = getEntityName(classMeta);
		DsMetaElement dsMeta = new DsMetaElement(entityName);
		
		Class clazz = classMeta.getMappedClass(EntityMode.POJO);
		dsMeta.setEntityClass(clazz);
		
		String pkField = classMeta.getIdentifierPropertyName();
		dsMeta.setPkField(pkField);
		
		addFields(dsMeta,classMeta);
		
		updateNullability(dsMeta,classMeta);
		
		return dsMeta;
	}
	
	String getTypeName(Type propType){
		Class clazz = propType.getReturnedClass();
		if(clazz == int.class || clazz == Integer.class || clazz == Long.class)
			return TYPE_INT;
		if(clazz == double.class || clazz == float.class 
				|| clazz == Double.class || clazz == Float.class)
			return TYPE_NUMBER;
		if(Date.class.isAssignableFrom(clazz))
			return TYPE_DATE;
		
		return "";
		
		/*
		if(mapping == null)
			return "";
		
		//sqlTypes does not accept null arg
		int[] types = propType.sqlTypes(mapping);
		if(types.length != 1){
			return "";
		}
		int type = types[0];
		switch(type){
		case Types.VARCHAR:
			return TYPE_STRING;
		case Types.BIGINT: case Types.INTEGER : 
			return TYPE_INT;
		case Types.DECIMAL : 
		case Types.DOUBLE : case Types.FLOAT:
			return TYPE_NUMBER;
		case Types.DATE: case Types.TIME: case Types.TIMESTAMP:
			return TYPE_DATE;
		}
		return "";*/
	}
	
	public void addFields(DsMetaElement dsMeta,ClassMetadata classMeta){
		String[] propNames = classMeta.getPropertyNames();
		int i,n=propNames.length;
		for(i=0;i<n;i++){
			String propName = propNames[i];
			if(propName.equals("id") || propName.equals("relations"))
				continue;
			if(dsMeta.hasField(propName))
				continue;			
			Type propType = classMeta.getPropertyType(propName);
			if(propType.isCollectionType())
				continue;
			
			String typeName = getTypeName(propType);
			Element field = dsMeta.addField(propName);
			field.addElement(TYPE_NAME).setText(typeName);
			field.addElement(VISIBLE_NAME).setText(TRUE_VALUE);
			field.addElement(ADDABLE_NAME).setText(TRUE_VALUE);
			field.addElement(UPDATABLE_NAME).setText(TRUE_VALUE);
			boolean listable = propType.isCollectionType();
			field.addElement(LISTABLE_NAME).setText(listable ? TRUE_VALUE : FALSE_VALUE);
			boolean viewable = propType.isCollectionType();
			field.addElement(VIEWABLE_NAME).setText(viewable ? TRUE_VALUE : FALSE_VALUE);
			field.addElement(NULLABLE_NAME).setText(TRUE_VALUE);			
			field.addElement(MAX_LENGTH_NAME).setText("");
		}
	}
	
	public void updateNullability(DsMetaElement dsMeta, ClassMetadata classMeta){
		boolean[] nullability = classMeta.getPropertyNullability();
		String[] propNames = classMeta.getPropertyNames();
		int i,n=propNames.length;
		for(i=0;i<n;i++){
			String propName = propNames[i];
			Element field = dsMeta.getField(propName);
			if(field == null)
				continue;
			Element nullable = field.element(NULLABLE_NAME);
			if(nullable == null)
				nullable = field.addElement(NULLABLE_NAME);
			nullable.setText(nullability[i] ? TRUE_VALUE : FALSE_VALUE);
		}
	}
}
