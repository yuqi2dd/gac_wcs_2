package workbench.apps.css.functions.cms;

import java.rmi.RemoteException;
import java.util.Map;

import javax.xml.rpc.ServiceException;

import org.dom4j.DocumentException;

import workbench.core.services.BeanLoader;

public class ETCalculationClient {
	private ETCalculation_ServiceLocator serviceLocator;
	
	static ETCalculationClient _instance = new ETCalculationClient();
	public static ETCalculationClient getInstance(){
		if (BeanLoader.containsBean(ETCalculationClient.class)) {
			return (ETCalculationClient)BeanLoader.getBean(ETCalculationClient.class);
		}else{
			return _instance;
		}
	}
	
	public Map getETCalcResult(String contractNo, String clientDate, String queryTime, String userId) throws ServiceException, RemoteException, DocumentException{
		ETCalculationSoap11BindingStub bindingStub =  this.getBindingStub();
		String queryXml = CmsXmlHandler.getInstance().generateRequest(contractNo, clientDate, queryTime, userId);
//		System.out.println("ETCalculation请求报文" + queryXml);
		String responseXml = bindingStub.ETCalculation(queryXml);
//		System.out.println("ETCalculation返回报文" + responseXml);
		return CmsXmlHandler.getInstance().readXmlMap(responseXml);
	}
	
	public void setServiceLocator(ETCalculation_ServiceLocator serviceLocator){
		this.serviceLocator = serviceLocator;
	}
	
	public ETCalculationSoap11BindingStub getBindingStub() throws ServiceException{
		return (ETCalculationSoap11BindingStub) this.serviceLocator.getETCalculationHttpSoap11Endpoint();
	}

}
