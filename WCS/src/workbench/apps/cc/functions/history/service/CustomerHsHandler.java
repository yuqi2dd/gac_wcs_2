package workbench.apps.cc.functions.history.service;

import org.springframework.util.Assert;

import workbench.app.cc.entities.hs.CustomerHS;
import workbench.apps.cc.functions.cases.services.CustomerHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class CustomerHsHandler extends EntityDao {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public static CustomerHsHandler getInstance() {
		if (BeanLoader.containsBean(CustomerHandler.class))
			return (CustomerHsHandler) BeanLoader.getBean(CustomerHsHandler.class);
		else {
			CustomerHsHandler custhsHandler = new CustomerHsHandler();
			custhsHandler.setHibernateTemplate(HibernateTemplateEx.getInstance());
			custhsHandler.setJdbcTemplate(JdbcTemplateEx.getInstance());
			return custhsHandler;
		}
	}
	
	public CustomerHS findCustomerHs (String custnbr,String custbank) {
		Assert.notNull(custnbr);
		Assert.notNull(custbank);
		SQL sql = SQL.begin().sql(
				" from CustomerHS customerhs where customerhs.custnbr=? ", custnbr)
				.sql(" and customerhs.custbank=?",custbank)
				.end();
		return (CustomerHS) this.getHibernateTemplateEx().findOneByHql(sql);
	}
	
}
