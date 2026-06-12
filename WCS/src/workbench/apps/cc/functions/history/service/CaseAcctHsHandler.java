package workbench.apps.cc.functions.history.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.hibernate3.HibernateTemplate;

import workbench.app.cc.entities.hs.AccountHS;
import workbench.app.cc.entities.hs.CaseAcctHS;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class CaseAcctHsHandler extends EntityDao {

static CaseAcctHsHandler _instance=new CaseAcctHsHandler();
	
	public static CaseAcctHsHandler getInstance() {
		if(BeanLoader.containsBean(CaseAcctHsHandler.class))
    		return (CaseAcctHsHandler)BeanLoader.getBean(CaseAcctHsHandler.class);
    	else {
    		_instance.setHibernateTemplate((HibernateTemplateEx) BeanLoader.getBean(HibernateTemplate.class));
    		_instance.setJdbcTemplate((JdbcTemplateEx) BeanLoader.getBean(JdbcTemplate.class));
    		return _instance;
    	}
	}
	
	
	/**
	 * added by linhai
	 * @param accountHs
	 * @return
	 */
	public CaseAcctHS findCaseAcctHsByAccountHs(AccountHS accountHs){
		SQL sql = SQL.begin().sql("from CaseacctHS caseaccths where caseaccths.acct_entity_id=?",
	    accountHs.getAcctEntityId()).end();
		List  caseAcctHsList = HibernateTemplateEx.getInstance().findByHQL(sql);
		return (CaseAcctHS)caseAcctHsList.get(0);
	}
	
	
}
