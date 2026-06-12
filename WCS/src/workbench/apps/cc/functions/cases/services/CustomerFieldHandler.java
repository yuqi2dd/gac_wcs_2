/**
 * 
 */
package workbench.apps.cc.functions.cases.services;

import java.util.Iterator;
import java.util.List;

import workbench.app.cc.entities.generated.CustomerFieldId;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class CustomerFieldHandler extends EntityDao {
	
	static CustomerFieldHandler _instance=new CustomerFieldHandler();
	public static String custFieldSqlStr=null;
	
	public static CustomerFieldHandler getInstance() {
		if(BeanLoader.containsBean(CustomerFieldHandler.class))
    		return (CustomerFieldHandler)BeanLoader.getBean(CustomerFieldHandler.class);
    	else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
    		return _instance;
    	}
	}
	
	public  List getCustomerFieldList(List columnList,String custnbr,String banknbr){
		if(custFieldSqlStr==null){
		   initSqlStr(columnList);
		}
		CustomerFieldId id = new CustomerFieldId();
		id.setCustnbr(custnbr);
		id.setBanknbr(banknbr);
		String[] paras=new String[2];
		paras[0]=custnbr;
		paras[1]=banknbr;
		
		return HibernateTemplateEx.getInstance().find(custFieldSqlStr,paras);
	}
	
	private void initSqlStr(List columnList){
		Iterator it=columnList.iterator();
		String result="";
		while(it.hasNext()){
			String columnStr=(String)it.next();
			result=result+",o."+columnStr;
		}
		if(result.startsWith(",")){
			result=result.substring(1);
		}
		custFieldSqlStr="select "+result+" from CustomerField o where o.id.custnbr=? and o.id.banknbr=?";
	}
	
}
