package workbench.apps.cc.functions.cases.services;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.Customer;
import workbench.apps.cc.entity.help.CustomerInfoMap;
import workbench.apps.cc.entity.help.CustomerMap;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

/**
 * @author alexng
 * @modified by xuning
 * 
 */
public class CustomerHandler extends EntityDao {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3859322531646284723L;

	// private static CustomerHandler instance=null;
	public static CustomerHandler getInstance() {
		if (BeanLoader.containsBean(CustomerHandler.class))
			return (CustomerHandler) BeanLoader.getBean(CustomerHandler.class);
		else {
			CustomerHandler custHandler = new CustomerHandler();
			custHandler.setHibernateTemplate(HibernateTemplateEx.getInstance());
			custHandler.setJdbcTemplate(JdbcTemplateEx.getInstance());
			return custHandler;
		}
	}

	/*public List findRelatedAccounts(String customId) {
		// String ql = "from CollectionRelatedAccount relatedAccount where
		// relatedAccount.customerNumber=?";
		SQL sql = SQL
				.begin()
				.sql(
						"from CollectionRelatedAccount relatedAccount where relatedAccount.customerNumber=?",
						customId).end();
		return this.getHibernateTemplateEx().findByHQL(sql);
	}*/

	public Customer findCustomer(String compositeKey) {
		String custnbr =this.splitCustnbr(compositeKey);
		String custbank=this.splitCustbank(compositeKey);
		return this.findCustomer(custnbr, custbank);
	}
	
	public Customer findCustomer (String custnbr,String custbank) {
		Assert.notNull(custnbr);
		Assert.notNull(custbank);
		SQL sql = SQL.begin().sql(
				" from Customer customer where customer.custnbr=? ", custnbr)
				.sql(" and customer.custbank=?",custbank)
				.end();
		return (Customer) this.getHibernateTemplateEx().findOneByHql(sql);
	}
	

	
	List findCustInfo() {
		SQL sql = SQL.begin().sql("select cust.CUST_ENTITY_ID as custEntityId,cust.CUSTBANK,cust.CUSTIDNBR,cust.CUSTNBR from cm_customer cust").end();
		return this.getJdbcTemplateEx().find(sql);
	}
	
	public CustomerInfoMap findCustomerInfoMap() {
		List list = this.findCustInfo();
		CustomerInfoMap infoMap = new CustomerInfoMap(list);
		return infoMap;
	}
	
	
	public String makeCustCompositeKey(String custnbr,String custbank) {
		return custnbr+":"+custbank;
	}
	
	public String splitCustnbr(String compositeKey) {
		return compositeKey.split(":")[0];
	}
	
	public String splitCustbank(String compositeKey) {
		return compositeKey.split(":")[1];
	}
	
	
	public List findUpdateCustomer(String updflag) {
		Assert.notNull(updflag);
		SQL sql = SQL.begin()
						.sql(" select customer.cust_Entity_Id as custEntityId,customer.custnbr,customer.custbank,customer.UPDATE_DATE as updateDate,customer.UPDATE_FLAG as updateFlag" +
						" from cm_customer customer " +
						" where customer.UPDATE_FLAG=?",updflag).end();
		return this.getJdbcTemplateEx().find(sql);
	}
	
	public List findUPdateCustomer(String updflag,Date updateDate) {
		Assert.notNull(updflag);
		Assert.notNull(updateDate);
		SQL sql = SQL.begin()
						.sql(" select customer.cust_Entity_Id as custEntityId,customer.custnbr,customer.custbank,customer.UPDATE_DATE as updateDate,customer.UPDATE_FLAG as updateFlag" +
						" from cm_customer customer " +
						" where customer.UPDATE_FLAG=?",updflag)
						.sql(" and customer.UPDATE_DATE=?",updateDate).end();
		return this.getJdbcTemplateEx().find(sql);
	}
    public Map findCustomerInfoByFieldList(List customerFieldList){
    	
    	if(customerFieldList==null){
    		return null;
    	}
    	String sql="select ";
          return null;
    }
   
}
