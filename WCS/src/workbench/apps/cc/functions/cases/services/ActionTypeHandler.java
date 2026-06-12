/**AM
 * Created on 2005-11-09
 * 
 */
package workbench.apps.cc.functions.cases.services;
/**
 * @author CN01417
 *
 */


import java.util.ArrayList;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;


public class ActionTypeHandler extends EntityDao
{

    /**
	 * 
	 */
	private static final long serialVersionUID = 3421908641352577768L;
	public static ActionTypeHandler getInstance(){
    	if(BeanLoader.containsBean(ActionTypeHandler.class))
    		return (ActionTypeHandler)BeanLoader.getBean(ActionTypeHandler.class);
    	else
    		return new ActionTypeHandler();
    }
	public List findByActionTypeId(final List ids)
	{
		if(ids==null || ids.isEmpty())
			return new ArrayList();
		String ql = " from ActionType actionType where actionType.actionTypeID in (:ids) order by actionType.displayOrder";

		SQL sql=SQL.begin().sql(ql).in(ids.toArray()).end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}
	public List findByActionTypeId(final String[] ids)
	{
		if(ids==null || ids.length==0)
			return new ArrayList();
		String ql = " from ActionType actionType where actionType.actionTypeID ";

		SQL sql=SQL.begin().sql(ql).in(ids).sql(" order by actionType.displayOrder").end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}
	/*
	public List findById(final List ids)
	{
		//this.getHibernateTemplateEx().findBySql()
		if(ids==null || ids.isEmpty())
			return new ArrayList();
		//final String ql = " from ActionType actionType where actionType.actionTypeID in (:ids) order by actionType.displayOrder";

		SQL sql=SQL.begin().sql(ql).in(ids.toArray()).end();
		
		return (List)getHibernateTemplate().execute(new HibernateCallback(){

			public Object doInHibernate(Session session) throws HibernateException, SQLException
			{
				List list = new ArrayList();
				Query query = session.createQuery(ql);
				query.setParameterList("ids",ids);
				for(Iterator it = query.iterate();it.hasNext();)
				{
					list.add(it.next());
				}
				return list;
			}});
	}
	*/
}
