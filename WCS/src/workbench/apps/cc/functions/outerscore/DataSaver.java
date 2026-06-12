package workbench.apps.cc.functions.outerscore;

import java.util.List;
import java.util.Map;

public interface DataSaver {
	
	public void init();
	
	public void save(List saved,Map customerInfo);
	
	public void close();
	
	public Map getCustomerInfo();

}
