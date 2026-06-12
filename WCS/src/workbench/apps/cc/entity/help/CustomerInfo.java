/**
 * 
 */
package workbench.apps.cc.entity.help;

import java.util.Map;

import workbench.app.cc.entities.generated.Customer;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public class CustomerInfo {

	static String CUSTNBR = "custnbr";

	static String CUSTIDNBR = "custidnbr";

	static String CUSTBANK = "custbank";

	static String CUST_ENTITY_ID = "custEntityId";

	private String compositKey;

	private String custnbr;

	private String custidnbr;

	private String custbank;

	private String custEntityId;


	public String getCustbank() {
		return custbank;
	}

	public String getCustEntityId() {
		return custEntityId;
	}

	public String getCustidnbr() {
		return custidnbr;
	}

	public String getCustnbr() {
		return custnbr;
	}

	public void setCustbank(String custbank) {
		this.custbank = custbank;
	}

	public void setCustEntityId(String custEntityId) {
		this.custEntityId = custEntityId;
	}

	public void setCustidnbr(String custidnbr) {
		this.custidnbr = custidnbr;
	}

	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}

	public CustomerInfo(Map customerMap) {
		super();
		// TODO Auto-generated constructor stub
		this.custbank = (String) customerMap.get(CUSTBANK);
		this.custnbr = ((String) customerMap.get(CUSTNBR));
		this.custidnbr = ((String) customerMap.get(CUSTIDNBR));
		this.custEntityId = (String) customerMap.get(CUST_ENTITY_ID);
		this.compositKey = createCompositeKey(custnbr, custbank);
	}

	public CustomerInfo(Customer customer) {
		super();
		this.custbank = customer.getCustbank();
		this.custnbr = customer.getCustnbr();
		this.custidnbr = customer.getCustidnbr();
		this.custEntityId = customer.getCustEntityId();
		this.compositKey = createCompositeKey(custnbr, custbank);
	}

	public static String createCompositeKey(String custnbr, String custbank) {
		return custnbr.trim() + ":" + custbank.trim();
	}

	public String getCompositKey() {
		return compositKey;
	}

	public void setCompositKey(String compositKey) {
		this.compositKey = compositKey;
	}

	// public String toString() {
	// try {
	// // return BeanUtils.describe(this).toString();
	// } catch (IllegalAccessException e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// } catch (InvocationTargetException e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// } catch (NoSuchMethodException e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// return null;
	// }

}
