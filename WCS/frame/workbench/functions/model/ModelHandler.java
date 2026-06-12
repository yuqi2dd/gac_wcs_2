package workbench.functions.model;

import java.util.List;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class ModelHandler extends EntityDao {
	
	static ModelHandler _instance=new ModelHandler();
	
	public static ModelHandler getInstance() {
		if(BeanLoader.containsBean(ModelHandler.class))
    		return (ModelHandler)BeanLoader.getBean(ModelHandler.class);
    	else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
    		return _instance;
    	}
	}
	
	public List findAllModelEx(){
		String hql = " from ModelExclusion ";
		return this.getHibernateTemplateEx().find(hql);
	}
}
