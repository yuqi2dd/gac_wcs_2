package workbench.core.ext.hibernate;

import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;

import workbench.core.db.SQL;
import workbench.core.model.view.IPageViewer;
import workbench.exceptions.Debug;

public class HqlPageViewer extends AbstractHibernateDao implements IPageViewer{
	private static final long serialVersionUID = 8063678695370114556L;
	
	SQL countSql;
	SQL dataSql;
	
	public HqlPageViewer(SessionFactory sessionFactory, SQL countSql, SQL dataSql){
		setSessionFactory(sessionFactory);
		Debug.check(sessionFactory);
		Debug.check(countSql);
		Debug.check(dataSql);
		
		this.countSql = countSql;
		this.dataSql = dataSql;
	}
	
	public HqlPageViewer(SessionFactory sessionFactory, Class clazz){
		setSessionFactory(sessionFactory);
		Debug.check(sessionFactory);
		Debug.check(clazz);
		
		this.countSql = new SQL("select count(*) from " + clazz.getName());
		this.dataSql = new SQL("from "+clazz.getName());
	}

	public List getAll() {
		return getHibernateTemplate().find(dataSql.getText(),dataSql.getParamsArray());
	}

	public int getTotalCount() {
	/*	SQL contSL=new SQL(countSql);
	    String text=contSL.getText();
	    int pos=text.lastIndexOf(" order by ");
	    if(pos!=-1)
	    {
	    	text=text.substring(0,pos);
	    	contSL.setText(text);
	    }
	    //long a=System.currentTimeMillis();
	    List list=getHibernateTemplateEx().findByHQL(contSL);
	    Number count=(Number)list.get(0);
	    //Number num1=(Number)count[0];
	   // System.out.println("getTotalCount:"+(System.currentTimeMillis()-a));
	    return count.intValue();
		//Number num = (Number)getHibernateTemplateEx().findOneByHql(contSL);
		//return num.intValue();
	   */ 
	    int totalCount = getHibernateTemplate().find(dataSql.getText(),dataSql.getParamsArray()).size();
	    return totalCount;
	}

	public List listPage(int startPos, int maxCount) {
		 long a=System.currentTimeMillis();
		List list=getHibernateTemplateEx().findPartByHql(dataSql,startPos,maxCount);
		//System.out.println("listpage:"+(System.currentTimeMillis()-a));
		return list;
		
	}
	public List listPage(int startPos, int maxCount,boolean readOnly) {
		return getHibernateTemplateEx().findPartByHql(dataSql,startPos,maxCount,readOnly);
	}
	
	public Object getOne(int pos){
		List ret = listPage(pos,1);
		if(ret == null || ret.isEmpty())
			return null;
		return ret.get(0);
	}	
}
