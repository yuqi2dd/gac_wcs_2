package workbench.core.ext.hibernate;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.orm.hibernate3.HibernateTemplate;
import org.springframework.orm.hibernate3.SessionFactoryUtils;
import org.springframework.orm.hibernate3.support.HibernateDaoSupport;

import workbench.core.services.BeanLoader;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public abstract class AbstractHibernateDao extends HibernateDaoSupport implements Serializable,BeanNameAware{
	transient JdbcTemplateEx jdbcTemplate;
	String beanName;
	String sessionFactoryName;
	String dataSourceName;
	
	Log log = LogFactory.getLog(AbstractHibernateDao.class);
	
	public AbstractHibernateDao(SessionFactory sessionFactory){
		setSessionFactory(sessionFactory);
	}
	
	public AbstractHibernateDao(){}
	
	public AbstractHibernateDao(DataSource dataSource){
		setDataSource(dataSource);
	}
	
	public static AbstractHibernateDao readDao(ObjectInputStream is) throws IOException, ClassNotFoundException{
		Object o = is.readObject();
		if(o instanceof String)
			return (AbstractHibernateDao)BeanLoader.getBean(o.toString());
		return (AbstractHibernateDao)o;
	}
	
	public static void writeDao(ObjectOutputStream os, AbstractHibernateDao dao) throws IOException{
		String beanName = dao.getBeanName();
		if(beanName != null){
			os.writeObject(beanName);
		}else{
			os.writeObject(dao);
		}
	}
	
	 private void readObject(ObjectInputStream is)
     throws IOException, ClassNotFoundException{
		 String hibernateTemplateName = (String)is.readObject();
		 String jdbcTemplateName = (String)is.readObject();
		 beanName = (String)is.readObject();
		 sessionFactoryName = (String)is.readObject();
		 dataSourceName = (String)is.readObject();
		 
		 if(hibernateTemplateName != null){
			 setHibernateTemplate((HibernateTemplate)BeanLoader.getBean(hibernateTemplateName));
		 }else if(sessionFactoryName != null){
			 setSessionFactory((SessionFactory)BeanLoader.getBean(sessionFactoryName));
		 }else{
			 setHibernateTemplate(HibernateTemplateEx.getInstance());
		 }
		 
		 if(jdbcTemplateName != null){
			 setJdbcTemplate((JdbcTemplateEx)BeanLoader.getBean(jdbcTemplateName));
		 }else if(dataSourceName != null){
			 setDataSource((DataSource)BeanLoader.getBean(dataSourceName));
		 }else if(getSessionFactory() != null){
			 setDataSource(getDataSource());
		 }else{
			 setJdbcTemplate(JdbcTemplateEx.getInstance());
		 }
	 }
	 
	 private void writeObject(ObjectOutputStream os)
     throws IOException	{
		 String hibernateTemplateName = getHibernateTemplateEx().getBeanName();
		 String jdbcTemplateName = getJdbcTemplate() == null ? null : getJdbcTemplate().getBeanName();
		 os.writeObject(hibernateTemplateName);
		 os.writeObject(jdbcTemplateName);
		 os.writeObject(beanName);
		 os.writeObject(sessionFactoryName);
		 os.writeObject(dataSourceName);
	 }
	 
	public String getBeanName(){
		return beanName;
	}
	
	public void setBeanName(String beanName){
		this.beanName = beanName;
	}
	
	/**Warning, this method may cause null pointer exception.
	 * @return
	 */
	public JdbcTemplateEx getJdbcTemplate(){
		return jdbcTemplate;
	}
	
	public void setJdbcTemplate(JdbcTemplateEx jdbcTemplate){
		this.jdbcTemplate = jdbcTemplate;
	}
	
	public void setDataSource(DataSource dataSource){
		Debug.check(dataSource);
		this.jdbcTemplate = createJdbcTemplate(dataSource);
	}
	
	public DataSource getDataSource(){
		SessionFactory sf = getSessionFactory();
		if(sf != null)
			return SessionFactoryUtils.getDataSource(sf);
		return getJdbcTemplate().getDataSource();
	}	
	
	protected JdbcTemplateEx createJdbcTemplate(DataSource dataSource){
		return new JdbcTemplateEx(dataSource);
	}
	
//	public HibernateTemplateEx getHibernateTemplateEx(){
//		return (HibernateTemplateEx)getHibernateTemplate();
//	}	
	public HibernateTemplateEx getHibernateTemplateEx(){
		HibernateTemplateEx htx=(HibernateTemplateEx)getHibernateTemplate();
		if(htx==null){
			htx=createHibernateTemplateEx((SessionFactory)BeanLoader.getBean(SessionFactory.class));
			setHibernateTemplate(htx);
		}
		return htx;
	}
	protected HibernateTemplateEx createHibernateTemplateEx(SessionFactory sessionFactory) {
		return new HibernateTemplateEx(sessionFactory);
	}
	protected HibernateTemplate createHibernateTemplate(SessionFactory sessionFactory) {
		return new HibernateTemplateEx(sessionFactory);
	}	
	
	public boolean isValid(){
		return getHibernateTemplate() != null || getJdbcTemplate() != null;
	}
	
	public void flushSession(){
		getHibernateTemplateEx().flushSession();
	}
	
	public HibernateTemplateEx orm(){
		return getHibernateTemplateEx();
	}
	
	public JdbcTemplateEx jdbc(){
		return getJdbcTemplate();
	}
	
}