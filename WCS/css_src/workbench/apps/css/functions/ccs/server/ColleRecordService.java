package workbench.apps.css.functions.ccs.server;

import org.dom4j.DocumentException;

public class ColleRecordService implements RecordQueryService{
	
	public String getResponseXml(String xmlStr) throws DocumentException{
		RecordRequest res = XmlHandler.getInstance().ReadRecordRequest(xmlStr);
//		System.out.println("请求xml: " + xmlStr);
		String collecStr = XmlHandler.getInstance().generateCollecXml(res);
//		System.out.println("返回给CCS的xml: " + collecStr);
		return collecStr;
	}

}
