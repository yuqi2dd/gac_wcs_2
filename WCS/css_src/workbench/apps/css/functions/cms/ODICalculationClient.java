package workbench.apps.css.functions.cms;

import java.rmi.RemoteException;
import java.sql.Time;
import java.util.Date;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.dom4j.DocumentException;

import workbench.core.services.BeanLoader;
/**
 *@author wang shuguan
 *CMS实时接口 逾期计算
 */
public class ODICalculationClient {
	private ODICalculation_ServiceLocator serviceLocator;
	
	static ODICalculationClient _instance=new ODICalculationClient();
	public static ODICalculationClient getInstance() {
		if(BeanLoader.containsBean(ODICalculationClient.class))
    		return (ODICalculationClient)BeanLoader.getBean(ODICalculationClient.class);
    	else {
    		return _instance;
    	}
	}
	
	public List queryODICalc(String contractNo, Date odiCalcDate, String oderField, String order, int rowNumber, Time requestTime, String userId) throws ServiceException, RemoteException, DocumentException{
		ODICalculationSoap11BindingStub bindingStub = this.getBindingStub();
		bindingStub.setTimeout(10 * 1000);
		String inputStr = CmsXmlHandler.getInstance().generateRequest(contractNo, odiCalcDate, oderField, order, rowNumber, requestTime, userId);
		String responseXml = bindingStub.ODICalculation(inputStr);
//		System.out.println("ODI请求xml: " + inputStr);
//		System.out.println("ODI返回xml：" + responseXml);
		return CmsXmlHandler.getInstance().readXml(responseXml);
	}
	
	public void setServiceLocator(ODICalculation_ServiceLocator serviceLocator) {
		this.serviceLocator = serviceLocator;
	}
	public ODICalculationSoap11BindingStub getBindingStub() throws ServiceException{
		return (ODICalculationSoap11BindingStub)this.serviceLocator.getODICalculationHttpSoap11Endpoint();
	}

}
