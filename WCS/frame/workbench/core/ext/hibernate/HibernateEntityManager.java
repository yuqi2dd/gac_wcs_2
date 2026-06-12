package workbench.core.ext.hibernate;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.LockMode;
import org.hibernate.Query;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;


import workbench.core.services.IEntityCallback;
import workbench.core.services.IEntityManager;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-24
 */
public class HibernateEntityManager extends AbstractHibernateDao implements IEntityManager{

	private static final long serialVersionUID = 6870351915352601911L;
	
	
	PlatformTransactionManager ptm;

	public void setTransactionManager(PlatformTransactionManager ptm){
		this.ptm = ptm;
	}

	public Object get(String entityName, Object id){
		 return orm().get(entityName,(Serializable)id);
	}
	
	public void delete(Object entity){
		orm().delete(entity);
	}
	
	public Object save(Object entity){
		try {
			return orm().save(entity);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public void saveOrUpdate(Object entity){
		try {
			orm().saveOrUpdate(entity);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	public Object readEntity(ObjectInputStream is) throws IOException, ClassNotFoundException {
		return orm().readEntity(is);
	}

	public List readEntityList(ObjectInputStream is) throws IOException, ClassNotFoundException {
		return orm().readEntityList(is);
	}

	public Object reloadEntity(Object entity) {
		return orm().reloadEntity(entity);
	}

	public void writeEntity(ObjectOutputStream os, Object entity) throws IOException {
		orm().writeEntity(os,entity);		
	}

	public void writeEntityList(ObjectOutputStream os, List list) throws IOException {
		orm().writeEntityList(os,list);		
	}
	
	public void guard(final Object entity, final IEntityCallback callback){
		if(ptm == null){
			_guard(entity,callback);
		}else{
			TransactionTemplate tt = new TransactionTemplate(ptm);
			tt.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
			tt.execute(new TransactionCallback(){
			  public Object doInTransaction(TransactionStatus status){
				_guard(entity,callback);
				return null;
			  }
			});
		}
	}
	
	void _guard(final Object entity, final IEntityCallback callback){
		orm().execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException{
				session.lock(entity, LockMode.UPGRADE);
				callback.execute(entity,HibernateEntityManager.this);
				return null;
			}
		});		
	}

	public void evictEntity(Object entity) {
		orm().evictEntity(entity);
	}
	


}
