package workbench.apps.css.functions.eapp;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.tree.DefaultElement;

import workbench.core.services.BeanLoader;

public class EAPPQueryService {

	private CLMServiceForCssServiceLocator serviceLocator;
	private String SYSTEM = "CSS";
	
	static EAPPQueryService _instance=new EAPPQueryService();
	public static EAPPQueryService getInstance() {
		if(BeanLoader.containsBean(EAPPQueryService.class))
    		return (EAPPQueryService)BeanLoader.getBean(EAPPQueryService.class);
    	else {
    		return _instance;
    	}
	}

//	public static void main(String[] args) {
//		EAPPQueryService ea = new EAPPQueryService();
//		try {
//			StringBuffer xmlStr = new StringBuffer();
//			xmlStr.append("<?xml version=\"1.0\" encoding=\"utf-8\" ?>")
//					.append("<VinResponse>").append("<VinResultInfo>").append(
//							"<ResultCode>1</ResultCode>").append(
//							"<ResultDesc> success</ResultDesc>").append(
//							"<ResultCount>3</ResultCount>").append(
//							"</VinResultInfo>").append("<RecordList>").append(
//							"<date>2012-01-09 12:22:22</date>").append(
//							"<date>2012-01-10 10:20:10</date>").append(
//							"<date>2012-01-11 10:20:10</date>").append(
//							"</RecordList>").append("</VinResponse >");
//			SAXReader reader = new SAXReader();
//			Document doc = null;
//			doc = reader.read(new StringReader(xmlStr.toString()));
//			// doc = DocumentHelper.parseText(xmlStr.toString());
//			Element root = doc.getRootElement();
//			Iterator resultInfoIterator = root.elementIterator("VinResultInfo");
//
//			int resultCode = 0;
//			String resultDesc = null;
//			int resultCount = 0;
//			List daList = new ArrayList();
//
//			while (resultInfoIterator.hasNext()) {
//				Element recordEle = (Element) resultInfoIterator.next();
//				resultCode = Integer.parseInt(recordEle
//						.elementTextTrim("ResultCode")); // 拿到head节点下的子节点title值
//				resultDesc = recordEle.elementTextTrim("ResultDesc");
//				resultCount = Integer.parseInt(recordEle
//						.elementTextTrim("ResultCount"));
//				System.out.println("ResultCode:" + resultCode + "\r\n"
//						+ "ResultDesc: " + resultDesc + "\r\n" + "ResultCount:"
//						+ resultCount);
//			}
//
//			Iterator iter = root.elementIterator("RecordList");
//			while (iter.hasNext()) {
//				DefaultElement type = (DefaultElement) iter.next();
//				for (Iterator dateIterator = type.elements().iterator(); dateIterator
//						.hasNext();) {
//					Element element = (Element) dateIterator.next();
//					daList.add(element.getTextTrim());
//					System.out.println(element.getTextTrim());
//				}
//
//			}
//
//			if (resultCode != 1) {
//				throw new Exception("fail description:" + resultDesc);
//			} else if ((resultCode == 1) && (resultCount != daList.size())) {
//				throw new Exception("count not match");
//			} else {
//				for (Iterator it = daList.iterator(); it.hasNext();) {
//					Object object = (String) it.next();
//					System.out.println(object);
//
//				}
//			}
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//
//	}
//解析服务器返回xml
	public List getXmlFromEAPP(String vinNo) throws Exception {
		Document doc = null;
		int resultCode = 0;
		String resultDesc = null;
		int resultCount = 0;
		List dateList = new ArrayList();
		
		if (vinNo == "" || vinNo == null) {
			throw new RuntimeException("未输入车架号");
		}
        
		ServiceEAPPPLATSoapBindingStub bindingStub = this.getBindingStub();
		bindingStub.setTimeout(10*1000);
		System.out.println(generateXml(vinNo));
		
		String xmlStr = this.getBindingStub().getXML(generateXml(vinNo));
        if (xmlStr.trim().equals("")) {
			throw new Exception("查询失败");
		}else{
			SAXReader reader = new SAXReader();
			doc = reader.read(new StringReader(xmlStr));
			Element root = doc.getRootElement();
			Iterator resultInfoIterator = root.elementIterator("ResultInfo");
			while (resultInfoIterator.hasNext()) {
				Element recordEle = (Element) resultInfoIterator.next();
				resultCode = Integer.parseInt(recordEle
						.elementTextTrim("ResultCode"));
				resultDesc = recordEle.elementTextTrim("ResultDesc");
				resultCount = Integer.parseInt(recordEle
						.elementTextTrim("ResultCount"));
				
				//for test
				System.out.println("resultCode:" + resultCode);
				System.out.println("ResultDesc:" + resultDesc);
				System.out.println("ResultCount:" + resultCount);
			}

			Iterator iter = root.elementIterator("RecordList");
			while (iter.hasNext()) {
				DefaultElement defaultElement = (DefaultElement) iter.next();
				for (Iterator dateIterator = defaultElement.elements().iterator(); dateIterator
						.hasNext();) {
					Element element = (Element) dateIterator.next();
					dateList.add(element.getTextTrim());
				}
			}

			if (resultCode != 0) {
				return new ArrayList();
			} else if ((resultCode == 0) && (resultCount != dateList.size())) {
				throw new Exception("返回数目不匹配" );
			} else {
				return dateList;
			}
		}
			
	}

	/*
	 * 将发送信息封装成xml文件
	 */
	private String generateXml(String vinNo) {
		StringBuffer requestXml = new StringBuffer();
		requestXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>").append(
				"<Request>").append("<RequestInfo>").append("<VinNo>").append(
				vinNo).append("</VinNo>").append("<System>").append(SYSTEM)
				.append("</System>").append("</RequestInfo>").append(
						"</Request>");
		return requestXml.toString();
	}

	public void setServiceLocator(CLMServiceForCssServiceLocator serviceLocator) {
		this.serviceLocator = serviceLocator;
	}

	private ServiceEAPPPLATSoapBindingStub getBindingStub()
			throws ServiceException {
		return (ServiceEAPPPLATSoapBindingStub) this.serviceLocator
				.getServiceEAPPPLAT();
	}

}
