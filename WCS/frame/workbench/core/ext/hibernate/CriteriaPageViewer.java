package workbench.core.ext.hibernate;

import java.sql.SQLException;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.DetachedCriteria;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.model.view.IPageViewer;
import workbench.exceptions.Debug;

public class CriteriaPageViewer extends AbstractHibernateDao implements IPageViewer{
	private static final long serialVersionUID = 2823530741081400633L;
	
	DetachedCriteria count;
	DetachedCriteria query;
	
	public CriteriaPageViewer(SessionFactory sessionFactory, DetachedCriteria count,DetachedCriteria query){
		setSessionFactory(sessionFactory);
		Debug.check(sessionFactory);
		Debug.check(count);
		Debug.check(query);
		Debug.check(count != query);
		
		this.count = count;
		this.query = query;
	}
	
	public List getAll() {
		return listPage(1,Integer.MAX_VALUE);
	}

	public int getTotalCount() {
		
		final DetachedCriteria criteria = count;
		Object o = getHibernateTemplate().execute(new HibernateCallback(){
			public Object doInHibernate(Session session) throws HibernateException, SQLException{
				Criteria executableCriteria = criteria.getExecutableCriteria(session);
				return executableCriteria.uniqueResult();
			}			
		});
		return ((Number)o).intValue();
	}

	public List listPage(final int startPos, final int maxCount) {
		return getHibernateTemplateEx().findPart(query,startPos,maxCount);
	}
	public List listPage(final int startPos, final int maxCount,boolean readOnly) {
		return getHibernateTemplateEx().findPart(query,startPos,maxCount,readOnly);
	}
	public Object getOne(int pos){
		List ret = listPage(pos,1);
		if(ret == null || ret.isEmpty())
			return null;
		return ret.get(0);
	}
}
