package workbench.core.ext.hibernate;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.hibernate.Session;
import org.springframework.orm.hibernate3.HibernateCallback;

import workbench.core.web.WebContext;
import workbench.core.web.util.WebUtils;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class HibernateFilterInterceptor implements MethodInterceptor{
	List filters;
	HibernateTemplateEx hibernateTemplate;
	
	public void setFilters(List filters){
		this.filters = filters;
	}
	
	public void setHibernateTemplateEx(HibernateTemplateEx hibernateTemplate){
		this.hibernateTemplate = hibernateTemplate;
	}

	public Object invoke(final MethodInvocation invocation) throws Throwable {
		WebContext context = (WebContext)invocation.getThis();
		List sqls = WebUtils.evaluateSQLParams(filters,context);
		return 
		hibernateTemplate.executeWithFilters(sqls, new HibernateCallback(){
			public Object doInHibernate(Session session){
				try{
					return invocation.proceed();
				}catch(InvocationTargetException e){
					throw Exceptions.source(e.getTargetException());
				}catch(Throwable t){
					throw Exceptions.source(t);
				}
			}
		});
	}
	
}
