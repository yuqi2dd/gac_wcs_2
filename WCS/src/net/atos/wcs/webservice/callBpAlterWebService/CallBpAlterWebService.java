package net.atos.wcs.webservice.callBpAlterWebService;

import java.io.BufferedReader;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.namespace.QName;
import javax.xml.rpc.ServiceException;

import net.atos.wcs.entity.pboc.PbocQueryConditionInfo;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.webservice.callDDAccountWebService.CallDDAccountWebService;
import net.atos.wcs.webservice.client.CSCommonService;

import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.encoding.XMLType;
import org.apache.commons.httpclient.HttpClient;  
import org.apache.commons.httpclient.HttpStatus;  
import org.apache.commons.httpclient.methods.PostMethod;  
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
//import org.apache.commons.httpclient.methods.StringRequestEntity;  
//import org.apache.commons.httpclient.params.HttpConnectionManagerParams; 
public class CallBpAlterWebService {
	static Logger logger = Logger.getLogger(CallBpAlterWebService.class);
	public BpInfo callInterface(BpInfo bpInfo) throws Exception{
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<XmlData>"
				+ "<Description>"
				+ "<Note>"+bpInfo.getNote()+"</Note>"
				+ "</Description>"
				+ "<UpdateContact>"
				+ "<requestNo>"+bpInfo.getRequestNo()+"</requestNo>"
				+ "<contractNo>"+bpInfo.getContractNo()+"</contractNo>"
				+ "<bpRole>"+bpInfo.getBpRole()+"</bpRole>"
				+ "<bpName>"+bpInfo.getBpName()+"</bpName>"
				+ "<operationType>"+bpInfo.getOperationType()+"</operationType>"
				+ "<phoneType>"+bpInfo.getPhoneType()+"</phoneType>"
				+ "<areacode>"+bpInfo.getAreacode()+"</areacode>"
				+ "<phoneNumber>"+bpInfo.getPhoneNumber()+"</phoneNumber>"
				+ "<countryCode>"+bpInfo.getCountryCode()+"</countryCode>"
				+ "<address>"+bpInfo.getAddress()+"</address>"
				+ "<stateCode>"+bpInfo.getStateCode()+"</stateCode>"
				+ "<cityCode>"+bpInfo.getCityCode()+"</cityCode>"
				+ "<postCode>"+bpInfo.getPostcode()+"</postCode>"
				+ "<addressType>"+bpInfo.getAddressType()+"</addressType>"
				+ "<addressDefault>"+bpInfo.getAddressDefault()+"</addressDefault>"
				+ "<emailAddress>"+bpInfo.getEmailAddress()+"</emailAddress>"				
				+ "<requestUserID>"+bpInfo.getRequestUserID()+"</requestUserID>"
				+ "<requestUser>"+bpInfo.getRequestUser()+"</requestUser>"
				+ "<requestDate>"+bpInfo.getRequestDate()+"</requestDate>"
				+ "<requestTime>"+bpInfo.getRequestTime()+"</requestTime>"
				+ "<comment>"+bpInfo.getComment()+"</comment>"
				+ "</UpdateContact>"
				+ "</XmlData>"
				;   
		
		// 指出service所在URL
		System.out.println("request---"+data);
		logger.info("request---"+data);
		// 指出service所在URL
		
		
		try {
			CSCommonService webservice = new CSCommonService();
			String xmlResponse=	webservice.getBasicHttpBindingICSCommonService().cmsBPCONTACTALTER(data);
			System.out.println("response---"+xmlResponse);
			logger.info("response---"+xmlResponse);
			bpInfo=readStringXml(bpInfo,xmlResponse);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw e;
		}// 通过service创建call对象
		return bpInfo;

	}
	
	
	  public BpInfo readStringXml(BpInfo bpInfo,String xml) {
	        Document doc = null;
	        try {
	            // 读取并解析XML文档
	            // SAXReader就是一个管道，用一个流的方式，把xml文件读出来
	           // SAXReader reader = new SAXReader(); //User.hbm.xml表示你要解析的xml文档
	           // Document document = reader.read(new File("User.hbm.xml"));
	            // 下面的是通过解析xml字符串的
	            doc = DocumentHelper.parseText(xml); // 将字符串转为XML
	          Element rootElt = doc.getRootElement(); // 获取根节点
	           System.out.println("根节点：" + rootElt.getName()); // 拿到根节点的名称
	          
	           Iterator pathIter = rootElt.elementIterator("Description"); // 获取根节点下的子节点PBOC_Path
	            // 遍历PBOC_Path节点
	            while (pathIter.hasNext()) {      
	                Element subElt = (Element) pathIter.next();
	                System.out.println("子根节点：" + subElt.getName()); // 拿到根节点的名称
	                System.out.println("子根节点：" + subElt.getText()); // 拿到根节点的名称
	                Iterator contractNoIter = subElt.elementIterator("contractNo"); // 获取Description节点下的子节点result
	                while (contractNoIter.hasNext()) {      
	                    Element contractNoElt = (Element) contractNoIter.next();
	                    bpInfo.setContractNo(contractNoElt.getText());
	                  //  System.out.println("子根节点：" + contractNoElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + contractNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultNoIter = subElt.elementIterator("requestNo"); // 获取Description节点下的子节点result
	                while (resultNoIter.hasNext()) {      
	                    Element requetNoElt = (Element) resultNoIter.next();
	                    bpInfo.setRequestNo(requetNoElt.getText());
	                 //   System.out.println("子根节点：" + requetNoElt.getName()); // 拿到result节点的名称
	                   // System.out.println("子根节点：" + requetNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultIter = subElt.elementIterator("result"); // 获取Description节点下的子节点result
	                while (resultIter.hasNext()) {      
	                    Element resultElt = (Element) resultIter.next();
	                    bpInfo.setResult(resultElt.getText());
	                  //  System.out.println("子根节点：" + resultElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + resultElt.getText()); // 拿到result节点的名称
	                }
	                Iterator messageIter = subElt.elementIterator("message"); // 获取Description节点下的子节点message
	                while (messageIter.hasNext()) {      
	                    Element messageElt = (Element) messageIter.next();
	                    bpInfo.setMessage(messageElt.getText());
	                  //  System.out.println("子根节点：" + messageElt.getName()); // 拿message根节点的名称
	                  //  System.out.println("子根节点：" + messageElt.getText()); // 拿到message节点的名称
	                }
	            }
	        } catch (DocumentException e) {
	           e.printStackTrace();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
			return bpInfo;

	    }
}
	

