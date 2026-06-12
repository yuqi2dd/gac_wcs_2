package net.atos.wcs.webservice.callDDAccountWebService;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.namespace.QName;

import net.atos.wcs.batch.sms.SmsAutoRuleJob;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.webservice.client.CSCommonService;

import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.encoding.XMLType;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class CallDDAccountWebService {
	static Logger logger = Logger.getLogger(CallDDAccountWebService.class);
	/*public DDAccountInfo callInterface(DDAccountInfo ddAccountInfo) throws Exception{
	
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<XmlData>"
				+ "<Description>"
				+ "<Note>"+ddAccountInfo.getNote()+"</Note>"
				+ "</Description>"
				+ "<GetCurrentDDAccount>"
				+ "<requestNo>"+ddAccountInfo.getRequestNo()+"</requestNo>"
				+ "<contractNo>"+ddAccountInfo.getContractNo()+"</contractNo>"						
				+ "<requestUserID>"+ddAccountInfo.getRequestUserID()+"</requestUserID>"
				+ "<requestUser>"+ddAccountInfo.getRequestUser()+"</requestUser>"
				+ "<requestDate>"+ddAccountInfo.getRequestDate()+"</requestDate>"
				+ "<requestTime>"+ddAccountInfo.getRequestTime()+"</requestTime>"
				+ "<comment>"+ddAccountInfo.getComment()+"</comment>"
				+ "</GetCurrentDDAccount>"
				+ "</XmlData>"
				;   
		// 指出service所在URL
		System.out.println("request---"+data);
		logger.info("request---"+data);
		SQL sqlStr = SQL.begin().sql("select ssp.param_value from SM_SYSTEM_PARAM ssp where ssp.param_name='webservice_url'").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		String webServiceUrl="";
		if(listStr!=null||listStr.size()>0){
			Map map=(Map) listStr.get(0);
			webServiceUrl=map.get("param_value")+"";
		}
		 String url=webServiceUrl;  
   		 String namespace = "http://tempuri.org/";  
   		 String methodName = "CMS_CURRENT_DDACCOUNT";  
   		String soapActionURI = "http://tempuri.org/ICSCommonService/CMS_CURRENT_DDACCOUNT";  
		// 创建一个服务(service)调用(call)
		Service service = new Service();
		
		try {
			Call call = (Call) service.createCall();
			 call.setTargetEndpointAddress(new java.net.URL(url));  
		        call.setUseSOAPAction(true);  
//		        这个地方没设对就会出现Server was unable to read request的错误  
		        call.setSOAPActionURI(soapActionURI);  
//		              设置要调用的.net webService方法
		        call.setOperationName(new QName(namespace, methodName));  
		       
//		              设置该方法的参数，temp为.net webService中的参数名称
		        call.addParameter( "xmlString",  
		                org.apache.axis.encoding.XMLType.XSD_STRING,   
		                javax.xml.rpc.ParameterMode.IN);  
//		              设置该方法的返回值
		        call.setReturnType(XMLType.XSD_STRING);
		    //以下设置为SOAP1.2
		       
			call.setTimeout(100000);
			// Object 数组封装了参数，参数为"This is Test!",调用processService(String arg)
			String xmlResponse = (String) call.invoke(new Object[] {data});
			System.out.println("response---"+xmlResponse);
			logger.info("response---"+xmlResponse);
			ddAccountInfo=readStringXml(ddAccountInfo,xmlResponse);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw e;
			
		}// 通过service创建call对象
		
		
		return ddAccountInfo;

	}*/
	
	
	public DDAccountInfo callInterface(DDAccountInfo ddAccountInfo) throws Exception{
		
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<XmlData>"
				+ "<Description>"
				+ "<Note>"+ddAccountInfo.getNote()+"</Note>"
				+ "</Description>"
				+ "<GetCurrentDDAccount>"
				+ "<requestNo>"+ddAccountInfo.getRequestNo()+"</requestNo>"
				+ "<contractNo>"+ddAccountInfo.getContractNo()+"</contractNo>"						
				+ "<requestUserID>"+ddAccountInfo.getRequestUserID()+"</requestUserID>"
				+ "<requestUser>"+ddAccountInfo.getRequestUser()+"</requestUser>"
				+ "<requestDate>"+ddAccountInfo.getRequestDate()+"</requestDate>"
				+ "<requestTime>"+ddAccountInfo.getRequestTime()+"</requestTime>"
				+ "<comment>"+ddAccountInfo.getComment()+"</comment>"
				+ "</GetCurrentDDAccount>"
				+ "</XmlData>"
				;   
		// 指出service所在URL
		System.out.println("request---"+data);
		logger.info("request---"+data);
	
		// 创建一个服务(service)调用(call)
		
		try {
			CSCommonService webservice = new CSCommonService();
			String xmlResponse=	webservice.getBasicHttpBindingICSCommonService().cmsCURRENTDDACCOUNT(data);
			System.out.println("response---"+xmlResponse);
			logger.info("response---"+xmlResponse);
			ddAccountInfo=readStringXml(ddAccountInfo,xmlResponse);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw e;
			
		}// 通过service创建call对象
		
		
		return ddAccountInfo;

	}
	
	  public DDAccountInfo readStringXml(DDAccountInfo ddAccountInfo,String xml) {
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
	                    ddAccountInfo.setContractNo(contractNoElt.getText());
	                  //  System.out.println("子根节点：" + contractNoElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + contractNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultNoIter = subElt.elementIterator("requestNo"); // 获取Description节点下的子节点result
	                while (resultNoIter.hasNext()) {      
	                    Element requetNoElt = (Element) resultNoIter.next();
	                    ddAccountInfo.setRequestNo(requetNoElt.getText());
	                 //   System.out.println("子根节点：" + requetNoElt.getName()); // 拿到result节点的名称
	                   // System.out.println("子根节点：" + requetNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultIter = subElt.elementIterator("result"); // 获取Description节点下的子节点result
	                while (resultIter.hasNext()) {      
	                    Element resultElt = (Element) resultIter.next();
	                    ddAccountInfo.setResult(resultElt.getText());
	                  //  System.out.println("子根节点：" + resultElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + resultElt.getText()); // 拿到result节点的名称
	                }
	                Iterator messageIter = subElt.elementIterator("message"); // 获取Description节点下的子节点message
	                while (messageIter.hasNext()) {      
	                    Element messageElt = (Element) messageIter.next();
	                    ddAccountInfo.setMessage(messageElt.getText());
	                  //  System.out.println("子根节点：" + messageElt.getName()); // 拿message根节点的名称
	                  //  System.out.println("子根节点：" + messageElt.getText()); // 拿到message节点的名称
	                }
	            }
	            Iterator recordsIter = rootElt.elementIterator("Records"); // 获取根节点下的子节点PBOC_Path
	            while (recordsIter.hasNext()) {    
	            	 Element recordsElt = (Element) recordsIter.next();
	               //  System.out.println("子根节点：" + recordsElt.getName()); // 拿到根节点的名称
	               //  System.out.println("子根节点：" + recordsElt.getText()); // 拿到根节点的名称
	                 Iterator recordIter = recordsElt.elementIterator("Record"); 
	                 while (recordIter.hasNext()) { 
	                	 Element recordElt = (Element) recordIter.next();
	                	// System.out.println("子根节点：" + recordElt.getName()); // 拿到根节点的名称
	                   //  System.out.println("子根节点：" + recordElt.getText()); // 拿到根节点的名称
	                     Iterator bankNameIter = recordElt.elementIterator("bankName");
	                     while (bankNameIter.hasNext()) { 
	                    	 Element bankNameElt = (Element) bankNameIter.next();
	                    	  ddAccountInfo.setBankName(bankNameElt.getText());
	                    	// System.out.println("子根节点：" + bankNameElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + bankNameElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator branchNameIter = recordElt.elementIterator("branchName");
	                     while (branchNameIter.hasNext()) { 
	                    	 Element branchNameElt = (Element) branchNameIter.next();
	                    	  ddAccountInfo.setBranchName(branchNameElt.getText());
	                    	// System.out.println("子根节点：" + branchNameElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + branchNameElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator bankCodeIter = recordElt.elementIterator("bankCode");
	                     while (bankCodeIter.hasNext()) { 
	                    	 Element bankCodeElt = (Element) bankCodeIter.next();
	                    	  ddAccountInfo.setBankCode(bankCodeElt.getText());
	                    	 //System.out.println("子根节点：" + bankCodeElt.getName()); // 拿到根节点的名称
	                      //   System.out.println("子根节点：" + bankCodeElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator bsbCodeIter = recordElt.elementIterator("bsbCode");
	                     while (bsbCodeIter.hasNext()) { 
	                    	 Element bsbCodeElt = (Element) bsbCodeIter.next();
	                    	 ddAccountInfo.setBsbCode(bsbCodeElt.getText());
	                    	// System.out.println("子根节点：" + bsbCodeElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + bsbCodeElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator accountNoIter = recordElt.elementIterator("accountNo");
	                     while (accountNoIter.hasNext()) { 
	                    	 Element accountNoElt = (Element) accountNoIter.next();
	                    	 ddAccountInfo.setAccountNo(accountNoElt.getText());
	                    	// System.out.println("子根节点：" + accountNoElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + accountNoElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator accountNameIter = recordElt.elementIterator("accountName");
	                     while (accountNameIter.hasNext()) { 
	                    	 Element accountNameElt = (Element) accountNameIter.next();
	                    	 ddAccountInfo.setAccountName(accountNameElt.getText());
	                    	// System.out.println("子根节点：" + accountNameElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + accountNameElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator accountNameNativeIter = recordElt.elementIterator("accountNameNative");
	                     while (accountNameNativeIter.hasNext()) { 
	                    	 Element accountNameNativeElt = (Element) accountNameNativeIter.next();
	                    	 ddAccountInfo.setAccountNameNative(accountNameNativeElt.getText());
	                    //	 System.out.println("子根节点：" + accountNameNativeElt.getName()); // 拿到根节点的名称
	                      //   System.out.println("子根节点：" + accountNameNativeElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator agreementNoIter = recordElt.elementIterator("agreementNo");
	                     while (agreementNoIter.hasNext()) { 
	                    	 Element agreementNoElt = (Element) agreementNoIter.next();
	                    	 ddAccountInfo.setAgreementNo(agreementNoElt.getText());
	                    	 System.out.println("子根节点：" + agreementNoElt.getName()); // 拿到根节点的名称
	                         System.out.println("子根节点：" + agreementNoElt.getText()); // 拿到根节点的名称
	                     }
	                 }
	            }
	        } catch (DocumentException e) {
	           e.printStackTrace();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
			return ddAccountInfo;

	    }
}
