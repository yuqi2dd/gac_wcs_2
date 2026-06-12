package workbench.apps.cc.functions.job;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.util.Assert;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ActionType;
import workbench.utils.DateUtils;

public class SystemActionBaseWorker implements ISystemAction{
	
	protected ActionType sysActType;
	
	protected Timestamp currBusnTime;
	
	protected Date currBusnDate;

	public void doAction() throws Exception {
		// TODO Auto-generated method stub
	}

	public void init() throws Exception {
		this.sysActType = (ActionType)EntityManager.get(ActionType.class, "00000100");
		Assert.notNull(this.sysActType);
		this.currBusnTime = DateUtils.getBusinessTimestamp("0001");
		Assert.notNull(this.currBusnTime);
		this.currBusnDate = DateUtils.getBusinessDate("0001");
		Assert.notNull(this.currBusnDate);
	}
	
	protected void batchSave(final List list) {
		HibernateRunnable runnable = new HibernateRunnable(){
			public Object doInHibernate(Session session)
					throws HibernateException {
				for (Iterator iter = list.iterator(); iter.hasNext();) {
					Object entity = iter.next();
					HibernateTemplateEx.getInstance().save(entity);
				}
				return null;
			}};
		HibernateTemplateEx.getInstance().runInTransaction(runnable);
	}

	protected void batchUpdate(final List list) {
		HibernateRunnable runnable = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				for (Iterator iter = list.iterator(); iter.hasNext();) {
					Object entity = iter.next();
					HibernateTemplateEx.getInstance().update(entity);
				}
				return null;
			}};
		HibernateTemplateEx.getInstance().runInTransaction(runnable);
	}
	
	protected void batchSaveOrUpdate(final List<Object> list) {
		HibernateRunnable runnable = new HibernateRunnable() {
			public Object doInHibernate(Session session)
					throws HibernateException {
				for (Iterator<Object> iter = list.iterator(); iter.hasNext();) {
					Object entity = iter.next();
					HibernateTemplateEx.getInstance().saveOrUpdate(entity);
				}
				return null;
			}
		};
		HibernateTemplateEx.getInstance().runInTransaction(runnable);
	}

}
