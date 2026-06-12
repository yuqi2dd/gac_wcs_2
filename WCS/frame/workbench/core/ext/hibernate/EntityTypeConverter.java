package workbench.core.ext.hibernate;

import java.io.Serializable;

import org.hibernate.SessionFactory;

import workbench.core.java.util.ITypeConverter;
import workbench.exceptions.global.exceptions.Exceptions;

public class EntityTypeConverter implements ITypeConverter{

	SessionFactory sessionFactory;
	
	public EntityTypeConverter(){}
	
	public EntityTypeConverter(SessionFactory sessionFactory){
		setSessionFactory(sessionFactory);
	}
	
	public void setSessionFactory(SessionFactory sessionFactory){
		this.sessionFactory = sessionFactory;
	}
	
	public boolean canHandle(String name, Class type) {
		return sessionFactory.getClassMetadata(type) != null;
	}

	public Object convert(String name, Class type, Object value) {
		if(value == null)
			return null;
		if(value instanceof String){
			String s = (String)value;
			if(s.length() <= 0)
				return null;
		}
		if(!(value instanceof Serializable))
			throw Exceptions.code("ds.err_not_entity_id").param(value);
		
		EntityDao dao = new EntityDao();
		dao.setSessionFactory(sessionFactory);
		dao.setEntityClass(type);
		return dao.getEntity((Serializable)value);
	}
}