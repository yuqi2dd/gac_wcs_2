package net.atos.wcs.webservice.callFeeWaiveWebService;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.Iterator;
import java.util.Properties;

import net.atos.wcs.webservice.client.CSCommonService;

import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
//import org.apache.commons.httpclient.methods.StringRequestEntity;  
//import org.apache.commons.httpclient.params.HttpConnectionManagerParams;

import workbench.functions.reui.operator.DateNotEqual;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

public class CallFeeWaiveWebService {
	static Logger logger = Logger.getLogger(CallFeeWaiveWebService.class);
	public FeeWaive callInterface(FeeWaive feeWaive) throws Exception{
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<XmlData>"
				+ "<Description>"
				+ "<Note>"+feeWaive.getNote()+"</Note>"
				+ "</Description>"
				+ "<UpdateWaiveInfo>"
				+ "<requestNo>"+feeWaive.getRequestNo()+"</requestNo>"
				+ "<contractNo>"+feeWaive.getContractNo()+"</contractNo>"
				+ "<feeType>"+feeWaive.getFeeType()+"</feeType>"
				+ "<waiveType>"+feeWaive.getWaiveType()+"</waiveType>"
				+ "<chargeCode>"+feeWaive.getChargeCode()+"</chargeCode>"
				+ "<chargeSeq>"+feeWaive.getChargeSeq()+"</chargeSeq>"
				+ "<waiveRental>"+feeWaive.getWaiveRental()+"</waiveRental>"
				+ "<ODIFromdte>"+feeWaive.getODIFromdte()+"</ODIFromdte>"
				+ "<ODITodte>"+feeWaive.getODITodte()+"</ODITodte>"
				+ "<waiveAmount>"+feeWaive.getWaiveAmount()+"</waiveAmount>"
				+ "<waivePercent>"+feeWaive.getWaivePercent()+"</waivePercent>"
				+ "<requestUserID>"+feeWaive.getRequestUserID()+"</requestUserID>"
				+ "<requestUser>"+feeWaive.getRequestUser()+"</requestUser>"
				+ "<requestDate>"+feeWaive.getRequestDate()+"</requestDate>"
				+ "<requestTime>"+feeWaive.getRequestTime()+"</requestTime>"
				+ "<comment>"+feeWaive.getComment()+"</comment>"
				+ "</UpdateWaiveInfo>"
				+ "</XmlData>"
				;   
		// 指出service所在URL
		System.out.println("request---"+data);
		logger.info("request---"+data);
		
		
		
		//生成报文文件
		Properties intefaceProperties = new Properties();
		intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		String filePath = intefaceProperties.getProperty("WAIVE_LOG_PATH");
		String seqNO=feeWaive.getChargeSeq();
		if(feeWaive.getWaiveRental()!=null&&!("".equals(feeWaive.getWaiveRental()))){
			seqNO=feeWaive.getWaiveRental();
		}
		String curMonth=DateUtils.getBusinessDate("yyyy-MM", "0001");
		String  requestFileName=filePath+"\\"+curMonth+"\\"+feeWaive.getContractNo()+"_"+feeWaive.getFeeType()+"_"+seqNO+"_request.xml";
		String  responseFileName=filePath+"\\"+curMonth+"\\"+feeWaive.getContractNo()+"_"+feeWaive.getFeeType()+"_"+seqNO+"_response.xml";
		File requestFile=new File(requestFileName);
		File responseFile=new File(responseFileName);
		this.saveFile(requestFile, data);
		
		try {
			CSCommonService webservice = new CSCommonService();
			String xmlResponse=	webservice.getBasicHttpBindingICSCommonService().cmsINTERESTCHARGEWAIVE(data);
			System.out.println("response---"+xmlResponse);
			logger.info("response---"+xmlResponse);
			feeWaive=readStringXml(feeWaive,xmlResponse);
			
			//生成报文文件
			this.saveFile(responseFile, xmlResponse);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw e;
		}// 通过service创建call对象
		
		
		
		
		
		return feeWaive;

	}
	
	
	  public FeeWaive readStringXml(FeeWaive feeWaive,String xml) {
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
	                    feeWaive.setContractNo(contractNoElt.getText());
	                  //  System.out.println("子根节点：" + contractNoElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + contractNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultNoIter = subElt.elementIterator("requestNo"); // 获取Description节点下的子节点result
	                while (resultNoIter.hasNext()) {      
	                    Element requetNoElt = (Element) resultNoIter.next();
	                    feeWaive.setRequestNo(requetNoElt.getText());
	                 //   System.out.println("子根节点：" + requetNoElt.getName()); // 拿到result节点的名称
	                   // System.out.println("子根节点：" + requetNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultIter = subElt.elementIterator("result"); // 获取Description节点下的子节点result
	                while (resultIter.hasNext()) {      
	                    Element resultElt = (Element) resultIter.next();
	                    feeWaive.setResult(resultElt.getText());
	                  //  System.out.println("子根节点：" + resultElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + resultElt.getText()); // 拿到result节点的名称
	                }
	                Iterator messageIter = subElt.elementIterator("message"); // 获取Description节点下的子节点message
	                while (messageIter.hasNext()) {      
	                    Element messageElt = (Element) messageIter.next();
	                    feeWaive.setMessage(messageElt.getText());
	                  //  System.out.println("子根节点：" + messageElt.getName()); // 拿message根节点的名称
	                  //  System.out.println("子根节点：" + messageElt.getText()); // 拿到message节点的名称
	                }
	            }
	        } catch (DocumentException e) {
	           e.printStackTrace();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
			return feeWaive;

	    }
	  
	  public void saveFile(File file,String content)throws Exception{
			FileWriter fw = null;
			BufferedWriter bw = null;
			if(!file.getParentFile().exists()){
				file.getParentFile().mkdirs();
			}
			if(!file.exists()){		//文件不存在
				file.createNewFile();
				fw = new FileWriter(file.getAbsoluteFile());
			    bw = new BufferedWriter(fw);
			    bw.write(content);
			    bw.close();
			    
			}
			else{
				fw = new FileWriter(file.getAbsoluteFile(),true);
				bw = new BufferedWriter(fw);
			    bw.write("\r\n"+"\r\n"+content);
			    bw.close();
			    fw.close();
			}
			/*bw.close();
		    fw.close();*/
		}
}
	

