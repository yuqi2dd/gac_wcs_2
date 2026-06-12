package workbench.core.services;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-24
 */
public interface IEntityManager {
	public Object get(String entityName, Object id);
	public Object save(Object entity);
	public void saveOrUpdate(Object entity);
	public void delete(Object entity);
	
	public void guard(Object entity, IEntityCallback callback);
	
	public Object reloadEntity(Object entity);
	
	public Object readEntity(ObjectInputStream is) throws IOException, ClassNotFoundException;
	public void writeEntity(ObjectOutputStream os,Object entity) throws IOException;
	public List readEntityList(ObjectInputStream is) throws IOException, ClassNotFoundException;	
	public void writeEntityList(ObjectOutputStream os, List list)throws IOException;
	public void evictEntity(Object entity);
	
//	public List getListbyHQL(String hqlStr,Object[] args,int startIndex,int length);
}
