package workbench.core.ext.hibernate;

import java.io.Serializable;
import java.lang.ref.WeakReference;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-1
 */
public class EntityReference implements Serializable{
	private static final long serialVersionUID = -7520720399327314420L;
	
	EntityDao dao;
	Serializable id;
	transient WeakReference ref;
	
	public EntityReference(Object entity, EntityDao dao){
		this.ref = new WeakReference(entity);
		this.dao = dao;
		this.id = (Serializable)dao.orm().getEntityId(entity);
	}
	
	public Object getValue(){
		Object obj = ref.get();
		if(obj == null){
			obj = dao.getEntity(id);
			if(obj == null)
				return null;
			this.ref = new WeakReference(obj);
		}
		return obj;
	}
	
	public void clear(){
		this.ref.clear();
	}
}
