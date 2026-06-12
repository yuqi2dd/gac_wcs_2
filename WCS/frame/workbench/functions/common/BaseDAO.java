package workbench.functions.common;

import java.util.List;

import javax.sql.DataSource;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.AbstractHibernateDao;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

public class BaseDAO extends AbstractHibernateDao{
    
	public BaseDAO() {
	//	setHibernateTemplate(new HibernateTemplate((SessionFactory)getBean("sessionFactory")));
	}
	
	public Object getBean(String beanName){
		return WorkbenchContextLoaderServlet.getBean(beanName);
	}
	
	public JdbcTemplateEx getJdbcTemplate(){
		JdbcTemplateEx template = super.getJdbcTemplate();
		if(template != null)
			return template;
		template = new JdbcTemplateEx();
		template.setDataSource((DataSource)getBean("dataSource"));
		setJdbcTemplate(template);
		return super.getJdbcTemplate();
	}
	
	public JdbcTemplateEx createJdbcTemplate(){
		JdbcTemplateEx template = new JdbcTemplateEx();
		template.setDataSource((DataSource)WorkbenchContextLoaderServlet.getBean("dataSource"));
		return template;		
	}
	public static SQL getSQLByName(String name,List paras)
	{
		//SQLMapService ss=(SQLMapService)this.getBean("sqlMapService");
		//return ss.getSQL(name,paras);
		return SQLMapService.getSQL(name,paras);
	}
	public static  String getSQLByName(String name)
	{
		//SQLMapService ss=(SQLMapService)this.getBean("sqlMapService");
		//return ss.getSQLByName(name);
		return SQLMapService.getSQLByName(name);
	}
	public static void formatSQL(SQL sql)
	{
		SQLMapService.formatSQL(sql);
	}
	public static String formatSQL(String sql)
	{
		return SQLMapService.generalizeStr(sql);
	}
}
