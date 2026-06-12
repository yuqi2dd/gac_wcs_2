package workbench.apps.cc.functions.cases.services;

import workbench.app.cc.entities.generated.CollectionResult;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class CollectionResultHandler extends EntityDao{
/**
 * Collection Result Handler
 * @author Helen Jin
 * Created on Nov 28, 2008
 */
	private static final long serialVersionUID = 1L;

	public CollectionResultHandler() {
		setEntityClass(CollectionResult.class);
	}

	static CollectionResultHandler _instance;

	public static CollectionResultHandler getInstance() {
		if (BeanLoader.containsBean(CollectionResultHandler.class))
			return (CollectionResultHandler) BeanLoader.getBean(CollectionResultHandler.class);
		else {
			_instance = new CollectionResultHandler();
			_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
			_instance.setJdbcTemplate(JdbcTemplateEx.getInstance());
			return _instance;
		}
	}
	
}
