package workbench.apps.css.functions.ccs.client;

import java.io.StringReader;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.rpc.ServiceException;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.tree.DefaultElement;

import workbench.core.services.BeanLoader;

public class CCSPhoneRecordService {
	private CCSCallListLocator serviceLocator;
	private String SYSTEM = "css";
	static CCSPhoneRecordService _instance = new CCSPhoneRecordService();
	public static CCSPhoneRecordService getInstance() {
		if(BeanLoader.containsBean(CCSPhoneRecordService.class))
    		return (CCSPhoneRecordService)BeanLoader.getBean(CCSPhoneRecordService.class);
    	else {
    		return _instance;
    	}
	}
	
	public List actQuery(String contractNo, int queryNumber) throws DocumentException, ServiceException, RemoteException {
		
		String responseXml = null;
		List<Map<?,?>> recordList = new ArrayList<Map<?,?>>();
		
		for (int pageIndex = 1; pageIndex < Integer.MAX_VALUE; pageIndex++) {
			CCSCallListSoap11BindingStub bindingStub = this.getBindingStub();
			bindingStub.setTimeout(10 * 1000);
		    responseXml = bindingStub.getCallList(genarateRequestXml(contractNo, pageIndex));
		    int listSize = recordList.size();
		    readXml(recordList, responseXml, queryNumber);
		    if (recordList.size() >= queryNumber || recordList.size() == listSize)
		    	break;
		}
        return recordList;	
	}
	
	public void readXml(List<Map<?,?>> recordList, String xmlStr, int queryNumber) throws DocumentException {
//		if(xmlStr.equals("")){
//			throw new RuntimeException("查询结果为空");
//		}
		if (!("").equals(xmlStr)) {
			Document document = null;
			SAXReader reader = new SAXReader();
			document = reader.read(new StringReader(xmlStr));
			Element root = document.getRootElement();
			Iterator iterator = root.elementIterator("ResultInfo");
			while (iterator.hasNext()) {
				Element phoneElement = (Element) iterator.next();
				int resultCode = Integer.parseInt(phoneElement.elementTextTrim("ResultCode"));
				String resultDesc = phoneElement.elementTextTrim("ResultDesc");
				int resultCount = Integer.parseInt(phoneElement.elementTextTrim("ResultCount"));
				int ResultTotal = Integer.parseInt(phoneElement.elementTextTrim("ResultTotal"));
				int pageIdx = Integer.parseInt(phoneElement.elementTextTrim("PageIdx"));
				int PageCount = Integer.parseInt(phoneElement.elementTextTrim("PageCount"));
				int pageTotal = Integer.parseInt(phoneElement.elementTextTrim("PageTotal"));
				String ContractNo = phoneElement.elementTextTrim("ContractNo");
				String AppId = phoneElement.elementTextTrim("AppId");
			}
			
				Iterator recordListIterator = root.elementIterator("RecordList");
				while (recordListIterator.hasNext()) {
					DefaultElement defaultElement = (DefaultElement) recordListIterator.next();
					for (Iterator iter = defaultElement.elements().iterator(); iter.hasNext();) {
						if (recordList.size() >= queryNumber) {
							break;
						}
						Element element = (Element) iter.next();
						Map map = new HashMap();
						for (Iterator iterator2 = element.elementIterator(); iterator2.hasNext();) {
							Element ele = (Element) iterator2.next();
							map.put(ele.getName(), ele.getData());
							//System.out.println(ele.getName()+":"+ele.getData());	
						}
						recordList.add(map);
					}
				}
		}
	}
	
	public String genarateRequestXml(String contractNo, int pageIndex){
		StringBuffer xmlStr = new StringBuffer();
		xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
		.append("<CallListRequest>")
		.append("<RequestInfo>")
		.append("<ContractNo>")
		.append(contractNo)
		.append("</ContractNo>")
		.append("<PageIdx>")
		.append(pageIndex)
		.append("</PageIdx>")
		.append("<System>")
		.append(SYSTEM)
		.append("</System>")
		.append("</RequestInfo>")
		.append("</CallListRequest>");
		return xmlStr.toString();
	}
	
	public void setServiceLocator(CCSCallListLocator serviceLocator) {
		this.serviceLocator = serviceLocator;
	}

	private CCSCallListSoap11BindingStub getBindingStub() throws ServiceException {
		return (CCSCallListSoap11BindingStub) this.serviceLocator.getCCSCallListHttpSoap11Endpoint();
	}

}
