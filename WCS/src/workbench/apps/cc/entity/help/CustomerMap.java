/**
 * 
 */
package workbench.apps.cc.entity.help;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import workbench.app.cc.entities.generated.Customer;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public class CustomerMap {

	Map infoMap = new HashMap(0);

	public CustomerMap() {
		
	}

	public CustomerMap(List list) {
		Customer customer = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			customer = (Customer) iter.next();
			infoMap.put(getCompositeKey(customer), customer);
		}
	}

	public Customer remove(String compositeKey){
		return (Customer) infoMap.remove(compositeKey);
	}

	public Customer remove(Customer customer) {
		return (Customer) infoMap.remove(getCompositeKey(customer));
	}
	
	public Customer get(String compositeKey) {
		return (Customer) infoMap.get(compositeKey);
	}
	
	public Customer get(Customer customer) {
		return (Customer) infoMap.get(getCompositeKey(customer));
	}
	
	public void add(Customer customer) {
		infoMap.put(getCompositeKey(customer), customer);
	}
	
	public void clear() {
		infoMap.clear();
	}

	public List toList() {
		return new LinkedList(infoMap.values());
	}
	
	public static String getCompositeKey(Customer customer) {
		return customer.getCustnbr().trim() + ":" + customer.getCustbank().trim();
	}
}
