package workbench.core.ext.hibernate;

import org.hibernate.Session;

public interface IEntityProcessor {
	public Object getResult();
	
	public boolean process(Object entity, Session session);
}
