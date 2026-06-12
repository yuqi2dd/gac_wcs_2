package workbench.core.ext.hibernate;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.model.view.AbstractTablePageViewer;
import workbench.core.model.view.FilterItem;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.OrderItem;
import workbench.exceptions.Debug;

/**
 * 
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class EntityPageViewer extends AbstractTablePageViewer implements Serializable{
	private static final long serialVersionUID = -4934714067070839407L;

	transient IPageViewer viewer;
	transient EntityDao dao;
	SQL sql;
	
	public EntityPageViewer(EntityDao dao, SQL sql){
		Debug.check(dao);
		this.dao = dao;
		this.sql = sql;
	}
	
	 private void readObject(ObjectInputStream is)
     throws IOException, ClassNotFoundException{
		 is.defaultReadObject();
		 dao = (EntityDao)EntityDao.readDao(is);
	 }
	 
	 private void writeObject(ObjectOutputStream os)
     throws IOException	{
		 os.defaultWriteObject();
		 EntityDao.writeDao(os,dao);
	 }	
	
	protected void markChange(){
		viewer = null;
	}
	
	public SQL getCondition(boolean includeOrderby){
		SQL cond = sql;
		List filters = getFilters();
		if(filters != null && filters.size() > 0){
			SqlBuilder fc = SQL.begin();
			int i,n=filters.size();
			for(i=0;i<n;i++){
				FilterItem item = (FilterItem)filters.get(i);
				fc.sql(" o.").sql(item.getFilterField()).sql("=? ",item.getFilterValue());
				if(i != n-1)
					fc.sql(" and ");
			}
			if(cond == null){
				cond = fc.end();
			}else{
				cond = cond.extend().sql(" and ").sql(fc.end()).end();
			}
		}
		
		if(!includeOrderby)
			return cond;
		
		List orders = getOrders();
		if(orders != null && orders.size() > 0){
			SqlBuilder oc  = SQL.begin().sql(" order by ");
			int i,n=orders.size();
			for(i=0;i<n;i++){
				OrderItem item = (OrderItem)orders.get(i);
				oc.sql(" o.").sql(item.getOrderField()).sql(item.isAsc() ? " asc " : " desc ");
				if(i != n-1)
					oc.sql(",");
			}
			if(cond == null){
				cond = oc.end();
			}else{
				cond = cond.extend(oc.end());
			}
		}		
		return cond;
	}
	
	protected IPageViewer getViewer(){
		if(viewer != null)
			return viewer;
		
		viewer = dao.list(getCondition(true));
		return viewer;
	}
}
