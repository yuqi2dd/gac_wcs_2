package workbench.apps.css.functions.ccs.server;

import org.dom4j.DocumentException;

public class MailRecordService {
	public String getResponseXml(String xmlStr) throws DocumentException{
		RecordRequest rec = XmlHandler.getInstance().ReadRecordRequest(xmlStr);
//		System.out.println("请求xml: " + xmlStr);
		String mailStr = XmlHandler.getInstance().generateMailXml(rec);
//		System.out.println("返回给CCS的xml: " + mailStr);
		return mailStr;
	}
}
