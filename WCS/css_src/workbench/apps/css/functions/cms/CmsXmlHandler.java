package workbench.apps.css.functions.cms;

import java.io.StringReader;
import java.sql.Time;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.tree.DefaultElement;

import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;
/**
 *@author Administrator
 *CMS实时接口请求和返回报文处理
 */
public class CmsXmlHandler {
	private String SYSTEM = "CSS";
	
	static CmsXmlHandler _instance=new CmsXmlHandler();
	public static CmsXmlHandler getInstance() {
		if(BeanLoader.containsBean(CmsXmlHandler.class))
    		return (CmsXmlHandler)BeanLoader.getBean(CmsXmlHandler.class);
    	else {
    		return _instance;
    	}
	}
	/*
	 * 根据传入参数，生成ODI请求报文
	 */
	public String generateRequest(String contractNo, Date odiCalcDate, String oderField, String order, int rowNumber, Time requestTime, String userId){
		StringBuffer stringBuffer = new StringBuffer();
		//确定字段后需要对传入参数进行校验
		if (contractNo == null || contractNo == "") {
			throw new RuntimeException("合同号为空");
		}
		if (odiCalcDate == null) {
			throw new RuntimeException("日期为空");
		}
		String date = DateUtils.format(odiCalcDate, "yyyy-MM-dd");
		stringBuffer.append("<ODICalculationRequest>")
		.append("<RequestInfo>")
		.append("<ContractNo>").append(contractNo).append("</ContractNo>")
		.append("<ODCalculateDate>").append(date).append("</ODCalculateDate>")
		.append("<OrderbyField>").append(oderField).append("</OrderbyField>")
		.append("<Order>").append(order).append("</Order>")
		.append("<RowNumber>").append(rowNumber).append("</RowNumber>")
		.append("<RequestTime>").append(requestTime).append("</RequestTime>")
		.append("<UserId>").append(userId).append("</UserId>")
		.append("<System>").append(SYSTEM).append("</System>")
		.append("</RequestInfo>")
		.append("</ODICalculationRequest>");
		return stringBuffer.toString();
	}
	
	/*
	 * 生成cms Transaction请求报文
	 */
	public String generateRequest(String contractNo, Date queryDate, Time queryTime, String userId){
		StringBuffer strBuffer = new StringBuffer();
		//TODO 校验参数
		strBuffer.append("<TransactionRequest>")
		.append("<RequestInfo>")
		.append("<ContractNo>").append(contractNo).append("</ContractNo>")
		.append("<QueryDate>").append(DateUtils.format(queryDate, "yyyy-MM-dd")).append("</QueryDate>")
		.append("<QueryTime>").append(queryTime).append("</QueryTime>")
		.append("<UserId>").append(userId).append("</UserId>")
		.append("<System>").append(SYSTEM).append("</System>")
		.append("</RequestInfo>")
		.append("</TransactionRequest>");
		return strBuffer.toString();
	}
	/*
	 * 生成cms ETCalculation请求报文
	 */
	public String generateRequest(String contractNo, String queryDate, String queryTime, String userId){
		StringBuffer strBuffer = new StringBuffer();
		//TODO 校验参数
		strBuffer.append("<ETCalculationRequest>")
		.append("<RequestInfo>")
		.append("<ContractNo>").append(contractNo).append("</ContractNo>")
		.append("<ClientDate>").append(queryDate).append("</ClientDate>")
		.append("<QueryTime>").append(queryTime).append("</QueryTime>")
		.append("<UserId>").append(userId).append("</UserId>")
		.append("<System>").append(SYSTEM).append("</System>")
		.append("</RequestInfo>")
		.append("</ETCalculationRequest>");
		return strBuffer.toString();
	}
	
	/*
	 * 生成cms waive请求报文
	 */
	public String generateRequest(String contractNo, int rentalId, String chargeCode, Float waiveAMT, String reason, String proDate, String requestTime, String userId){
		StringBuffer strBuffer = new StringBuffer();
		//TODO 校验参数
		strBuffer.append("<WaiveCollectionPenaltyRequest>")
		.append("<RequestInfo>")
		.append("<ContractNo>").append(contractNo).append("</ContractNo>")
		.append("<RentalID>").append(rentalId).append("</RentalID>")
		.append("<ChargeCode>").append(chargeCode).append("</ChargeCode>")
		.append("<WavieAmount>").append(waiveAMT).append("</WavieAmount>")
		.append("<WaivedReason>").append(reason).append("</WaivedReason>")
		.append("<PromiseDate>").append(proDate).append("</PromiseDate>")
		.append("<RequestTime>").append(requestTime).append("</RequestTime>")
		.append("<UserId>").append(userId).append("</UserId>")
		.append("<System>").append(SYSTEM).append("</System>")
		.append("</RequestInfo>")
		.append("</WaiveCollectionPenaltyRequest>");
		return strBuffer.toString();
	}
	/*
	 *解析返回报文
	 */
	public List<Map<?, ?>> readXml(String str, Date qDate) throws DocumentException{
		List list = new ArrayList();
		Document document = null;
		SAXReader reader = new SAXReader();
		document = reader.read(new StringReader(str));
		Element root = document.getRootElement();
		Iterator iterator = root.elementIterator("ResultInfo");
		while (iterator.hasNext()) {
			Element element = (Element) iterator.next();
			int resultCode = Integer.parseInt(element.elementTextTrim("ResultCode"));
			String resultDesc = element.elementTextTrim("ResultDesc");
			int resultCount = Integer.parseInt(element.elementTextTrim("ResultCount"));
		}

		Iterator iterator2 = root.elementIterator("RecordList");
		while (iterator2.hasNext()) {
			DefaultElement element = (DefaultElement) iterator2.next();
			String currDate = null;

			if (qDate == null) {
				currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
			}

			else {
				currDate = DateUtils.format(qDate, "yyyy-MM-dd");
			}

			for (Iterator iterator3 = element.elementIterator(); iterator3.hasNext();) {

				Element recordEle = (Element) iterator3.next();

				String receiptDate = (String) recordEle.elementTextTrim("ReceiptDate");

				if ("".equals(receiptDate) || receiptDate == null) {
					continue;
				}
				
				Date tempDate;
				try {
					tempDate = DateUtils.parse(receiptDate, "yyyy-MM-dd");
				} catch (ParseException e) {
					throw new RuntimeException("日期错误");
				}
                String formatReceipt = DateUtils.format(tempDate, "yyyy-MM-dd");
                
				if (!formatReceipt.trim().equals(currDate)) {
					continue;
				}
				Map map = new HashMap();

				for (Iterator iterator4 = recordEle.elementIterator(); iterator4.hasNext();) {
					Element ele = (Element) iterator4.next();
					map.put(ele.getName(), ele.getData());
				}
				list.add(map);
			}
		}
		return list;
	}

	public List<Map<?, ?>> readXml(String str) throws DocumentException{
		List list = new ArrayList();
		Document document = null;
		SAXReader reader = new SAXReader();
		document = reader.read(new StringReader(str));
		Element root = document.getRootElement();
		Iterator iterator = root.elementIterator("ResultInfo");
		while (iterator.hasNext()) {
			Element element = (Element) iterator.next();
			int resultCode = Integer.parseInt(element.elementTextTrim("ResultCode"));
			String resultDesc = element.elementTextTrim("ResultDesc");
			int resultCount = Integer.parseInt(element.elementTextTrim("ResultCount"));
		}
		
		Iterator iterator2 = root.elementIterator("RecordList");
		
		while (iterator2.hasNext()) {
			DefaultElement element = (DefaultElement) iterator2.next();
			for (Iterator iterator3 = element.elementIterator(); iterator3.hasNext();) {
				
				Element recordEle =  (Element) iterator3.next();
				Map map = new HashMap();
				
				for (Iterator iterator4 = recordEle.elementIterator(); iterator4.hasNext();) {
					Element ele = (Element) iterator4.next();
					map.put(ele.getName(), ele.getData());
				}
				list.add(map);
			}
		}
		return list;
	}
	
	public Map<?, ?> readXmlMap(String str) throws DocumentException{
		Map map = new HashMap();
		Document document = null;
		SAXReader reader = new SAXReader();
		document = reader.read(new StringReader(str));
		Element root = document.getRootElement();
//		Iterator iterator = root.elementIterator("ResultInfo");
//		while (iterator.hasNext()) {
//			Element element = (Element) iterator.next();
//			String resultCode = element.elementTextTrim("ResultCode");
//			String resultDesc = element.elementTextTrim("ResultDesc");
//			map.put("ResultCode", resultCode);
//			map.put("ResultDesc", resultDesc);
//		}
		
		for (Iterator iterator2 = root.elementIterator("ResultInfo"); iterator2.hasNext();) {
			DefaultElement element = (DefaultElement) iterator2.next();
			for (Iterator iterator = element.elementIterator(); iterator.hasNext();) {
				Element ele = (Element)iterator.next();
				map.put(ele.getName(), ele.getData());
			}
		}
		return map;
	}
	

}
