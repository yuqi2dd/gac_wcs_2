package workbench.apps.css.functions.cms;

import java.rmi.RemoteException;
import java.sql.Time;
import java.util.Map;

import javax.xml.rpc.ServiceException;

import org.dom4j.DocumentException;

import workbench.core.services.BeanLoader;
/**
 *@author wang shuguan
 *与CMS工本费免除接口
 */
public class WaivePenaltyClient {
	private WaiveCollectionPenalty_ServiceLocator serviceLocator;

	static WaivePenaltyClient _instance=new WaivePenaltyClient();
	public static WaivePenaltyClient getInstance() {
		if(BeanLoader.containsBean("waivePenaltyClient"))
    		return (WaivePenaltyClient)BeanLoader.getBean("waivePenaltyClient");
    	else {
    		return _instance;
    	}
	}

	public Map waivePenalty(String contractNo, int rentalId, String chargeCode, Float waiveAMT, String reason, String proDate, String requestTime, String userId) throws ServiceException, RemoteException, DocumentException{
		WaiveCollectionPenaltySoap11BindingStub bindingStub = this.getBindingStub();
		bindingStub.setTimeout(10 * 1000);
		String inputStr = CmsXmlHandler.getInstance().generateRequest(contractNo, rentalId, chargeCode, waiveAMT, reason, proDate, requestTime, userId);
		String responseXml = bindingStub.waiveCollectionPenalty(inputStr);
//		System.out.println("请求XML: " + inputStr);
//		System.out.println("返回XML: " + responseXml);
		return CmsXmlHandler.getInstance().readXmlMap(responseXml);
	}
	
	public void setServiceLocator(WaiveCollectionPenalty_ServiceLocator serviceLocator) {
		this.serviceLocator = serviceLocator;
	}
	
	public WaiveCollectionPenaltySoap11BindingStub getBindingStub() throws ServiceException{
		return (WaiveCollectionPenaltySoap11BindingStub) this.serviceLocator.getWaiveCollectionPenaltyHttpSoap11Endpoint();
	}

}
