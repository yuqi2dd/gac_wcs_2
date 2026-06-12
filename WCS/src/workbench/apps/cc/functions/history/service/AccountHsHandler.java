package workbench.apps.cc.functions.history.service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.hibernate3.HibernateTemplate;
import org.springframework.util.Assert;

import workbench.app.cc.entities.hs.AccountHS;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class AccountHsHandler extends EntityDao {
	public static String accountSqlStr=null;

static AccountHsHandler _instance=new AccountHsHandler();
	
	public static AccountHsHandler getInstance() {
		if(BeanLoader.containsBean(AccountHsHandler.class))
    		return (AccountHsHandler)BeanLoader.getBean(AccountHsHandler.class);
    	else {
    		_instance.setHibernateTemplate((HibernateTemplateEx) BeanLoader.getBean(HibernateTemplate.class));
    		_instance.setJdbcTemplate((JdbcTemplateEx) BeanLoader.getBean(JdbcTemplate.class));
    		return _instance;
    	}
	}
	
	public AccountHS find(String acctnbr,String acctbank) {
		Map params = new HashMap();
		params.put("acctbank", acctbank);
		params.put("acctnbr",acctnbr);
		SQL hql = SQL.begin().sql("from AccountHS accths where accths.acctnbr=:acctnbr and accths.acctbank=:acctbank").end();

		List list =  this.getHibernateTemplateEx().findByHQL(hql, params);
		Assert.notNull(list);
		if(list.size()>1) {
			throw Exceptions.code("Only one allowed! "+list.size()+" accountsHs with_acctnbr"+acctnbr+"_and_acctbank"+acctbank);
		}
		return (AccountHS) list.get(0);
		
	}
	
	/**
	 * 
	 * @param columnList
	 * @param caseId
	 * @return
	 */
	public static List getAccountInfoInMainPage(List columnList,String caseId){
		if(accountSqlStr==null){
		   initSqlStr(columnList);
		}
		String[] paras=new String[1];
		paras[0]=caseId;
		
		return HibernateTemplateEx.getInstance().find(accountSqlStr,paras);
	}
	private static void initSqlStr(List columnList){
		Iterator it=columnList.iterator();
		String result="";
		while(it.hasNext()){
			String columnStr=(String)it.next();
			result=result+",o."+columnStr;
		}
		if(result.startsWith(",")){
			result=result.substring(1);
		}
	   accountSqlStr="select "+result+" from AccountHS o where o.caseId=?";
	}
	
	
}
