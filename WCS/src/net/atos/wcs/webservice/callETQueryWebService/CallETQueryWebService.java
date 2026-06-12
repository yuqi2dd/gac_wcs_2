package net.atos.wcs.webservice.callETQueryWebService;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.namespace.QName;

import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.webservice.callDDAccountWebService.CallDDAccountWebService;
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

public class CallETQueryWebService {
	static Logger logger = Logger.getLogger(CallETQueryWebService.class);
	public ETQueryInfo callInterface(ETQueryInfo etQueryInfo) throws Exception{
		String data = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<XmlData>"
				+ "<Description>"
				+ "<Note>"+etQueryInfo.getNote()+"</Note>"
				+ "</Description>"
				+ "<GetETQuotationInfo>"
				+ "<requestNo>"+etQueryInfo.getRequestNo()+"</requestNo>"
				+ "<contractNo>"+etQueryInfo.getContractNo()+"</contractNo>"	
				+ "<clientDate>"+etQueryInfo.getClientDate()+"</clientDate>"
				+ "<cushionDays>"+etQueryInfo.getCushionDays()+"</cushionDays>"
				+ "<etChargePercent>"+etQueryInfo.getEtChargePercent()+"</etChargePercent>"
				+ "<etChargeWaive>"+etQueryInfo.getEtChargeWaive()+"</etChargeWaive>"
				+ "<etPenaltyWaive>"+etQueryInfo.getEtPenalty()+"</etPenaltyWaive>"
				+ "<insuranceClaim>"+etQueryInfo.getInsuranceClaim()+"</insuranceClaim>"
				+ "<requestUserID>"+etQueryInfo.getRequestUserID()+"</requestUserID>"
				+ "<requestUser>"+etQueryInfo.getRequestUser()+"</requestUser>"
				+ "<requestDate>"+etQueryInfo.getRequestDate()+"</requestDate>"
				+ "<requestTime>"+etQueryInfo.getRequestTime()+"</requestTime>"
				+ "<comment>"+etQueryInfo.getComment()+"</comment>"
				+ "</GetETQuotationInfo>"
				+ "</XmlData>"
				;   
		// 指出service所在URL
		System.out.println("request---"+data);
		logger.info("request---"+data);
		
		
		try {
			CSCommonService webservice = new CSCommonService();
			String xmlResponse=	webservice.getBasicHttpBindingICSCommonService().cmsETQUOTATION(data);
			System.out.println("response---"+xmlResponse);
			logger.info("response---"+xmlResponse);
			etQueryInfo=readStringXml(etQueryInfo,xmlResponse);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			throw e;
		}// 通过service创建call对象
		return etQueryInfo;

	}
	
	
	  public ETQueryInfo readStringXml(ETQueryInfo etQueryInfo,String xml) {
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
	                    etQueryInfo.setContractNo(contractNoElt.getText());
	                  //  System.out.println("子根节点：" + contractNoElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + contractNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultNoIter = subElt.elementIterator("requestNo"); // 获取Description节点下的子节点result
	                while (resultNoIter.hasNext()) {      
	                    Element requetNoElt = (Element) resultNoIter.next();
	                    etQueryInfo.setRequestNo(requetNoElt.getText());
	                 //   System.out.println("子根节点：" + requetNoElt.getName()); // 拿到result节点的名称
	                   // System.out.println("子根节点：" + requetNoElt.getText()); // 拿到result节点的名称
	                }
	                Iterator resultIter = subElt.elementIterator("result"); // 获取Description节点下的子节点result
	                while (resultIter.hasNext()) {      
	                    Element resultElt = (Element) resultIter.next();
	                    etQueryInfo.setResult(resultElt.getText());
	                  //  System.out.println("子根节点：" + resultElt.getName()); // 拿到result节点的名称
	                  //  System.out.println("子根节点：" + resultElt.getText()); // 拿到result节点的名称
	                }
	                Iterator messageIter = subElt.elementIterator("message"); // 获取Description节点下的子节点message
	                while (messageIter.hasNext()) {      
	                    Element messageElt = (Element) messageIter.next();
	                    etQueryInfo.setMessage(messageElt.getText());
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
	                	 System.out.println("子根节点：" + recordElt.getName()); // 拿到根节点的名称
	                     System.out.println("子根节点：" + recordElt.getText()); // 拿到根节点的名称
	                     Iterator principalOutstandingIter = recordElt.elementIterator("principalOutstanding");
	                     while (principalOutstandingIter.hasNext()) { 
	                    	 Element principalOutstandingElt = (Element) principalOutstandingIter.next();
	                    	 etQueryInfo.setPrincipalOutstanding(principalOutstandingElt.getText());
	                    	 // System.out.println("子根节点：" + principalOutstandingElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + principalOutstandingElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator overDueRentalsIter = recordElt.elementIterator("overDueRentals");
	                     while (overDueRentalsIter.hasNext()) { 
	                    	 Element overDueRentalsElt = (Element) overDueRentalsIter.next();
	                    	 etQueryInfo.setOverDueRentals(overDueRentalsElt.getText());
	                    	// System.out.println("子根节点：" + overDueRentalsElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + overDueRentalsElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator interestReceivablesIter = recordElt.elementIterator("interestReceivables");
	                     while (interestReceivablesIter.hasNext()) { 
	                    	 Element interestReceivablesElt = (Element) interestReceivablesIter.next();
	                    	 etQueryInfo.setInterestReceivables(interestReceivablesElt.getText());
	                    	 // System.out.println("子根节点：" + interestReceivablesElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + interestReceivablesElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator earlyPayoutChargesIter = recordElt.elementIterator("earlyPayoutCharges");
	                     while (earlyPayoutChargesIter.hasNext()) { 
	                    	 Element earlyPayoutChargesElt = (Element) earlyPayoutChargesIter.next();
	                    	 etQueryInfo.setEarlyPayoutCharges(earlyPayoutChargesElt.getText());
	                    	// System.out.println("子根节点：" + earlyPayoutChargesElt.getName()); // 拿到根节点的名称
	                       //  System.out.println("子根节点：" + earlyPayoutChargesElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator earlyPayoutAmountIter = recordElt.elementIterator("earlyPayoutAmount");
	                     while (earlyPayoutAmountIter.hasNext()) { 
	                    	 Element earlyPayoutAmountElt = (Element) earlyPayoutAmountIter.next();
	                    	 etQueryInfo.setEarlyPayoutAmount(earlyPayoutAmountElt.getText());
	                    	 // System.out.println("子根节点：" + earlyPayoutAmountElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + earlyPayoutAmountElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator outStandingOverDueInterestIter = recordElt.elementIterator("outStandingOverDueInterest");
	                     while (outStandingOverDueInterestIter.hasNext()) { 
	                    	 Element outStandingOverDueInterestElt = (Element) outStandingOverDueInterestIter.next();
	                    	 etQueryInfo.setOutStandingOverDueInterest(outStandingOverDueInterestElt.getText());
	                    	 // System.out.println("子根节点：" + outStandingOverDueInterestElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + outStandingOverDueInterestElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator accruedODIter = recordElt.elementIterator("accruedOD");
	                     while (accruedODIter.hasNext()) { 
	                    	 Element accruedODElt = (Element) accruedODIter.next();
	                    	 etQueryInfo.setAccruedOD(accruedODElt.getText());
	                    	// System.out.println("子根节点：" + accruedODElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + accruedODElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator sundryChargesIter = recordElt.elementIterator("sundryCharges");
	                     while (sundryChargesIter.hasNext()) { 
	                    	 Element sundryChargesElt = (Element) sundryChargesIter.next();
	                    	 etQueryInfo.setSundryCharges(sundryChargesElt.getText());
	                    	// System.out.println("子根节点：" + sundryChargesElt.getName()); // 拿到根节点的名称
	                       //  System.out.println("子根节点：" + sundryChargesElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator additionalChargesIter = recordElt.elementIterator("additionalCharges");
	                     while (additionalChargesIter.hasNext()) { 
	                    	 Element additionalChargesElt = (Element) additionalChargesIter.next();
	                    	 etQueryInfo.setAdditionalCharges(additionalChargesElt.getText());
	                    	 // System.out.println("子根节点：" + additionalChargesElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + additionalChargesElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator etPenaltyIter = recordElt.elementIterator("etPenalty");
	                     while (etPenaltyIter.hasNext()) { 
	                    	 Element etPenaltyElt = (Element) etPenaltyIter.next();
	                    	 etQueryInfo.setEtPenalty(etPenaltyElt.getText());
	                    	// System.out.println("子根节点：" + etPenaltyElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + etPenaltyElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator lessunAllocatedAmountIter = recordElt.elementIterator("lessunAllocatedAmount");
	                     while (lessunAllocatedAmountIter.hasNext()) { 
	                    	 Element lessunAllocatedAmountElt = (Element) lessunAllocatedAmountIter.next();
	                    	 etQueryInfo.setLessunAllocatedAmount(lessunAllocatedAmountElt.getText());
	                    	 //System.out.println("子根节点：" + lessunAllocatedAmountElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + lessunAllocatedAmountElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator netreceivableAmountIter = recordElt.elementIterator("netreceivableAmount");
	                     while (netreceivableAmountIter.hasNext()) { 
	                    	 Element netreceivableAmountElt = (Element) netreceivableAmountIter.next();
	                    	 etQueryInfo.setNetreceivableAmount(netreceivableAmountElt.getText());
	                    	 // System.out.println("子根节点：" + netreceivableAmountElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + netreceivableAmountElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator requestDateIter = recordElt.elementIterator("requestDate");
	                     while (requestDateIter.hasNext()) { 
	                    	 Element requestDateElt = (Element) requestDateIter.next();
	                    	 etQueryInfo.setRequestDate(requestDateElt.getText());
	                    //	 System.out.println("子根节点：" + requestDateElt.getName()); // 拿到根节点的名称
	                       //  System.out.println("子根节点：" + requestDateElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator clientDateIter = recordElt.elementIterator("clientDate");
	                     while (clientDateIter.hasNext()) { 
	                    	 Element clientDateElt = (Element) clientDateIter.next();
	                    	 etQueryInfo.setClientDate(clientDateElt.getText());
	                    	// System.out.println("子根节点：" + clientDateElt.getName()); // 拿到根节点的名称
	                       //  System.out.println("子根节点：" + clientDateElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator terminationDateIter = recordElt.elementIterator("terminationDate");
	                     while (terminationDateIter.hasNext()) { 
	                    	 Element terminationDateElt = (Element) terminationDateIter.next();
	                    	 etQueryInfo.setTerminationDate(terminationDateElt.getText());
	                    	// System.out.println("子根节点：" + terminationDateElt.getName()); // 拿到根节点的名称
	                        // System.out.println("子根节点：" + terminationDateElt.getText()); // 拿到根节点的名称
	                     }
	                     Iterator overDueInterestDateIter = recordElt.elementIterator("overDueInterestDate");
	                     while (overDueInterestDateIter.hasNext()) { 
	                    	 Element overDueInterestDateElt = (Element) overDueInterestDateIter.next();
	                    	 etQueryInfo.setOverDueInterestDate(overDueInterestDateElt.getText());
	                    	 // System.out.println("子根节点：" + overDueInterestDateElt.getName()); // 拿到根节点的名称
	                         //System.out.println("子根节点：" + overDueInterestDateElt.getText()); // 拿到根节点的名称
	                     }
	                 }
	            }
	        } catch (DocumentException e) {
	           e.printStackTrace();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
			return etQueryInfo;

	    }
}
