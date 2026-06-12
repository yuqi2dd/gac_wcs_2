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
 *CMS实时接口 交易信息查询
 */
public class TransactionQueryClient {
	private Transaction_ServiceLocator serviceLocator;
	
	static TransactionQueryClient _instance=new TransactionQueryClient();
	public static TransactionQueryClient getInstance() {
		if(BeanLoader.containsBean("transactionQueryClient"))
    		return (TransactionQueryClient)BeanLoader.getBean("transactionQueryClient");
    	else {
    		return _instance;
    	}
	}

	public List queryTransaction(String contractNo, Date qDate, Time requestTime, String userId) throws ServiceException, RemoteException, DocumentException{
		TransactionSoap11BindingStub bindingStub = this.getBindingStub();
		bindingStub.setTimeout(10 * 1000);
		String inputStr = CmsXmlHandler.getInstance().generateRequest(contractNo, qDate, requestTime, userId);
		String responseXml = bindingStub.transaction(inputStr);
//		System.out.println("transaction请求xml: " + inputStr);
//		System.out.println("transaction返回xml：" + responseXml);
		return CmsXmlHandler.getInstance().readXml(responseXml, qDate);
	}

	public void setServiceLocator(Transaction_ServiceLocator serviceLocator) {
		this.serviceLocator = serviceLocator;
	}
	public TransactionSoap11BindingStub getBindingStub() throws ServiceException{
		return (TransactionSoap11BindingStub)this.serviceLocator.getTransactionHttpSoap11Endpoint();
	}
}
