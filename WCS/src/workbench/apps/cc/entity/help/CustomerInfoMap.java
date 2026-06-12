/**
 * 
 */
package workbench.apps.cc.entity.help;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.Customer;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public class CustomerInfoMap {

	Map infoMap = new HashMap(0);

	public CustomerInfoMap() {
		
	}

	public CustomerInfoMap(List list) {
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map custInfoMap = (Map) iter.next();
			CustomerInfo custInfo = new CustomerInfo(custInfoMap);
			infoMap.put(custInfo.getCompositKey(), custInfo);
		}
	}
	
	public CustomerInfo getCustomerInfo(String compositeKey) {
		Assert.notNull(compositeKey);
		return (CustomerInfo) infoMap.get(compositeKey);
	}
	
	public CustomerInfo getCustomerInfo(String custnbr, String custbank) {
		String compKey = CustomerInfo.createCompositeKey(custnbr, custbank);
		return (CustomerInfo) infoMap.get(compKey);
	}

	public void addCustomerInfo(Customer customer) {
		Assert.notNull(customer);
		CustomerInfo CustomerInfo = new CustomerInfo(customer);
		infoMap.put(CustomerInfo.getCompositKey(), CustomerInfo);
	}

	public void clear() {
		infoMap.clear();
	}

	public List toList() {
		return new ArrayList(infoMap.values());
	}

}
