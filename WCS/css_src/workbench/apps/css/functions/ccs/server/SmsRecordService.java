package workbench.apps.css.functions.ccs.server;

import org.dom4j.DocumentException;

public class SmsRecordService implements RecordQueryService {

	public String getResponseXml(String xmlStr) throws DocumentException {
		RecordRequest res = XmlHandler.getInstance().ReadRecordRequest(xmlStr);
		//根据请求信息，从数据库中查出response信息
//		return XmlHandler.getInstance().generateXml(res);
//		System.out.println(xmlStr);
		String smsStr = XmlHandler.getInstance().generateSmsXml(res);
		return smsStr;
	}

}
