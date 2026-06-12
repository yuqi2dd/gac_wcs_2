package workbench.core.ext.hibernate;

import org.hibernate.Session;

public abstract class EntityProcessor implements IEntityProcessor{
	public boolean process(Object entity, Session session){
		return process(entity);
	}
	
	public Object getResult(){
		return null;
	}
	
	public abstract boolean process(Object entity);
}
