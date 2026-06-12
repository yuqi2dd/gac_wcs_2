package workbench.apps.css.functions.ccs.server;

import java.io.StringReader;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;


public class XmlHandler {
	private int resultCode = -1;
	private String resultDesc = "fail to handle the request";
	
	private XmlHandler() {}

	private static XmlHandler _instance = null;

	public synchronized static XmlHandler getInstance() {
		if (_instance == null) {
			_instance = new XmlHandler();
		}
			return _instance;
	}
	
/**
 * 解析CCS的request请求文件
 */
	public RecordRequest ReadRecordRequest(String xmlStr){
		Document doc = null;
		SAXReader reader = new SAXReader();
		RecordRequest recReq = new RecordRequest();
//		System.out.println("请求xml：" + xmlStr);
		try {
			doc = reader.read(new StringReader(xmlStr));

			Element root = doc.getRootElement();
			Iterator requestIterator = root.elementIterator("RequestInfo");
			while (requestIterator.hasNext()) {
				Element recordEle = (Element) requestIterator.next();
				String contractNo = recordEle.elementTextTrim("ContractNo");
				String ccsUserId = recordEle.elementTextTrim("CcsUserId");
				String fromSystem = recordEle.elementTextTrim("System");
				recReq.setCcsUserId(ccsUserId);
				recReq.setContractNo(contractNo);
				recReq.setFromSystem(fromSystem);
			}
		} catch (DocumentException e) {		

		}
		return recReq;
		

	}
	
/**
 * 生成【催收记录】的response文件,根据请求数据从CSS中查出【催收记录】response数据，并拼接成xml串返回
 */
	public String generateCollecXml(RecordRequest rec){
		StringBuffer xmlStr = new StringBuffer();
		String contractNo = rec.getContractNo();
		this.resultCode = 0;
		this.resultDesc = "success";
		//从渠道催收日志表查数据 根据action_id区分短信、信函
		/*
		select 
		a.action_id, a.create_datetime, a.action_user, u.user_id, p.phase, a.cust_type, a.action_status_code, a.action_comment
		from cm_case_sum c, cm_action a, sm_position p, sm_user u 
		where c.contract_no = 'HP129330' and c.case_id = a.case_id and a.position_id = p.position_id and a.action_user = u.user_id
        */
		List<Map> list = null;
		try {
			String sqlStr = "SELECT a.action_id, a.create_datetime, a.action_user, u.user_id,p.phase,ca.CONTACT_PERSON,a.action_status_code,a.action_comment FROM cm_case_sum c,cm_cust_action ca,cm_action a LEFT JOIN sm_user u ON A.ACTION_USER = U.USER_ID LEFT JOIN sm_position p ON P.PARENT_POSITION_ID = a.POSITION_ID WHERE c.contract_no = ? AND c.case_id = a.case_id AND ca.action_id = a.action_id";
			SQL sql = SQL.begin().sql(sqlStr, contractNo).end();
			list = JdbcTemplateEx.getInstance().find(sql);
		} catch (Exception e) {
			throw new RuntimeException("sql or database error");
		}
		//拼xml串
		if (list.size() < 1) {
			xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
			.append("<CollecResponse>")
			.append("<ResultInfo>")
			.append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
			.append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
			.append("<ResultCount>").append(list.size()).append("</ResultCount>")
			.append("</ResultInfo>")
			.append("<RecordList>")
			.append("<Record>")
			.append("<CssId>").append("").append("</CssId>")
			.append("<CssTime>").append("").append("</CssTime>")
			.append("<CssUserId>").append("").append("</CssUserId>")
			.append("<CssUserName>").append("").append("</CssUserName>")
			.append("<CssUserRole>").append("").append("</CssUserRole>")
			.append("<CustType>").append("").append("</CustType>")
			.append("<CssStatus>").append("").append("</CssStatus>")
			.append("<CssRemark>").append("").append("</CssRemark>")
			.append("</Record>")
			.append("</RecordList>")
		    .append("</CollecResponse>");
		}else {
		     xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
		     .append("<CollecResponse>")
		     .append("<ResultInfo>")
		     .append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
		     .append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
		     .append("<ResultCount>").append(list.size()).append("</ResultCount>")
		     .append("</ResultInfo>")
		     .append("<RecordList>");
		
		     for (int i = 0; i < list.size(); i++) {
			    Map newMap = list.get(i);
			    xmlStr.append("<Record>")
			    .append("<CssId>").append(newMap.get("ACTION_ID") == null ? "":newMap.get("ACTION_ID")).append("</CssId>")
			    .append("<CssTime>").append(newMap.get("CREATE_DATETIME") == null ? "":newMap.get("CREATE_DATETIME")).append("</CssTime>")
			    .append("<CssUserId>").append(newMap.get("ACTION_USER") == null ? "":newMap.get("ACTION_USER")).append("</CssUserId>")
			    .append("<CssUserName>").append(newMap.get("USER_NAME_CN") == null ? "":newMap.get("USER_NAME_CN")).append("</CssUserName>")
			    .append("<CssUserRole>").append(newMap.get("PHASE") == null ? "":newMap.get("PHASE")).append("</CssUserRole>")
			    .append("<CustType>").append(newMap.get("CONTACT_PERSON") == null ? "":newMap.get("CONTACT_PERSON")).append("</CustType>")
			    .append("<CssStatus>").append(newMap.get("ACTION_STATUS_CODE") == null ? "":newMap.get("ACTION_STATUS_CODE")).append("</CssStatus>")
			    .append("<CssRemark>").append(newMap.get("ACTION_COMMENT") == null ? "":newMap.get("ACTION_COMMENT")).append("</CssRemark>")
			    .append("</Record>");
		    }
		xmlStr.append("</RecordList>")
		.append("</CollecResponse>");
		}
		return xmlStr.toString();
		
	}
	
/**
 *生成【短信记录】的response文件 
 */
	//sql
	/*
	 select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.sms_phone, tc.content_document
     from cm_case_sum c, cm_channel_record r, sm_user u, tm_content_entity e, tm_content tc
     where c.contract_no = ? and r.channel_type = 1 and c.case_id=r.case_id and r.user_id = u.user_id and r.action_id = e.entity_id and e.content_id = tc.content_id
	 */
	public String generateSmsXml(RecordRequest rec){
		this.resultCode = 0;
		this.resultDesc = "success";
		StringBuffer xmlStr = new StringBuffer();
		List<Map> list = null;
		//从数据库查出response内容
		try {
			SQL sql = SQL.begin().sql("select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.sms_phone, tc.content_document ")
			.sql("from cm_case_sum c, tm_content_entity e, tm_content tc, cm_channel_record r left join sm_user u on U.USER_ID = R.USER_ID ")
			.sql("where c.contract_no = ? ", rec.getContractNo())
			.sql("and r.channel_type = 1 and c.case_id=r.case_id and r.action_id = e.entity_id and e.content_id = tc.content_id")
			.end();
			list = JdbcTemplateEx.getInstance().find(sql);
		} catch (Exception e) {
			throw new RuntimeException("sql or database error");
		}
		 
		if (list.size() < 1) {
			xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
			.append("<SMSResponse>")
			.append("<ResultInfo>")
			.append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
			.append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
			.append("<ResultCount>").append(list.size()).append("</ResultCount>")
			.append("</ResultInfo>")
			.append("<RecordList>")
			.append("<Record>")
			.append("<CssMsgId>").append("").append("</CssMsgId>")
			.append("<CssMsgTime>").append("").append("</CssMsgTime>")
			.append("<CssUserId>").append("").append("</CssUserId>")
			.append("<CssUserName>").append("").append("</CssUserName>")
			.append("<CssMsgType>").append("").append("</CssMsgType>")
			.append("<CssCustName>").append("").append("</CssCustName>")
			.append("<CssCustNumber>").append("").append("</CssCustNumber>")
			.append("<CssMsgText>").append("").append("</CssMsgText>")
			.append("</Record>")
			.append("</RecordList>")
		    .append("</SMSResponse>");	
		} else {
			xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
		     .append("<SMSResponse>")
		     .append("<ResultInfo>")
		     .append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
		     .append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
		     .append("<ResultCount>").append(list.size()).append("</ResultCount>")
		     .append("</ResultInfo>")
		     .append("<RecordList>");
		
		     for (int i = 0; i < list.size(); i++) {
			    Map newMap = list.get(i);
			    xmlStr.append("<Record>")
			    .append("<CssMsgId>").append(newMap.get("seq")).append("</CssMsgId>")
			    .append("<CssMsgTime>").append(newMap.get("send_time") == null ? "":newMap.get("send_time")).append("</CssMsgTime>")
			    .append("<CssUserId>").append(newMap.get("user_id") == null ? "":newMap.get("user_id")).append("</CssUserId>")
			    .append("<CssUserName>").append(newMap.get("user_name_cn") == null ? "":newMap.get("user_name_cn")).append("</CssUserName>")
			    .append("<CssMsgType>").append(newMap.get("send_type") == null ? "":newMap.get("send_type")).append("</CssMsgType>")
			    .append("<CssCustName>").append(newMap.get("bp_fullname") == null ? "":newMap.get("bp_fullname")).append("</CssCustName>")
			    .append("<CssCustNumber>").append(newMap.get("sms_phone")==null ? "":newMap.get("sms_phone")).append("</CssCustNumber>")
			    .append("<CssMsgText>").append(newMap.get("content_document") == null ? "":newMap.get("content_document")).append("</CssMsgText>")
			    .append("</Record>");
		     }
		     xmlStr.append("</RecordList>")
				.append("</SMSResponse>");

		}
		return xmlStr.toString();
	} 
	
/**
 * 生成【信函记录】的response文件
 */
	//sql
	/*
	 select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.letter_addr, r.template_id, r.template_name, l.postal_code, l.country, l.province, l.city, l.address, l.receiver_name, l.receiver_title,l.borrower_name, l.borrower_title, l.od_due_date, l.total_od_amt, l.last_deduct_day, l.dateline 
     from cm_case_sum c, cm_channel_record r, sm_user u, cm_letter_content l
     where c.contract_no = ? and r.channel_type = 3 and c.case_id=r.case_id and r.user_id = u.user_id and r.action_id = l.action_id 
	 */
	public String generateMailXml(RecordRequest rec){
		this.resultCode = 0;
		this.resultDesc = "success";
		StringBuffer xmlStr = new StringBuffer();
		//从数据库查出response内容
		List<Map> list = null;
		try {
			SQL sql = SQL.begin().sql("select r.seq, r.send_time, r.user_id, u.user_name_cn, r.send_type, r.bp_fullname, r.letter_addr, r.template_id, r.template_name, l.postal_code, l.country, l.province, l.city, l.address, l.receiver_name, l.receiver_title,l.borrower_name, l.borrower_title, l.od_due_date, l.total_od_amt, l.last_deduct_day, l.dateline ")
			.sql("from cm_case_sum c, cm_letter_content l, cm_channel_record r LEFT JOIN sm_user u ON U.USER_ID = R.USER_ID ")
			.sql("where c.contract_no = ? ", rec.getContractNo())
			.sql("and r.channel_type = 3 and c.case_id=r.case_id and r.action_id = l.action_id")
			.end();
		    list = JdbcTemplateEx.getInstance().find(sql); 
		} catch (Exception e) {
			throw new RuntimeException("sql or database error");
		}
		
		if (list.size() < 1) {
			xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
			.append("<MailResponse>")
			.append("<ResultInfo>")
			.append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
			.append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
			.append("<ResultCount>").append(list.size()).append("</ResultCount>")
			.append("</ResultInfo>")
			.append("<RecordList>")
			.append("<Record>")
			.append("<CssMailId>").append("").append("</CssMailId>")
			.append("<CssMailTime>").append("").append("</CssMailTime>")
			.append("<CssUserId>").append("").append("</CssUserId>")
			.append("<CssUserName>").append("").append("</CssUserName>")
			.append("<CssMailType>").append("").append("</CssMailType>")
			.append("<CssMailWay>").append("").append("</CssMailWay>")
			.append("<CssCustName>").append("").append("</CssCustName>")
			.append("<CssCustMail>").append("").append("</CssCustMail>")
			.append("<CssMailTempId>").append("").append("</CssMailTempId>")
			.append("<CssMailTempName>").append("").append("</CssMailTempName>")
			.append("<CssMailKeys>").append("").append("</CssMailKeys>")
			.append("</Record>")
			.append("</RecordList>")
		    .append("</MailResponse>");	
		} else {
			xmlStr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
		     .append("<MailResponse>")
		     .append("<ResultInfo>")
		     .append("<ResultCode>").append(this.resultCode).append("</ResultCode>")
		     .append("<ResultDesc>").append(this.resultDesc).append("</ResultDesc>")
		     .append("<ResultCount>").append(list.size()).append("</ResultCount>")
		     .append("</ResultInfo>")
		     .append("<RecordList>");
		
		     for (int i = 0; i < list.size(); i++) {
			    Map newMap = list.get(i);
			    xmlStr.append("<Record>")
			    .append("<CssMailId>").append(newMap.get("seq")).append("</CssMailId>")
			    .append("<CssMailTime>").append(newMap.get("send_time") == null ? "":newMap.get("send_time")).append("</CssMailTime>")
			    .append("<CssUserId>").append(newMap.get("user_id") == null ? "":newMap.get("user_id")).append("</CssUserId>")
			    .append("<CssUserName>").append(newMap.get("user_name_cn") == null ? "":newMap.get("user_name_cn")).append("</CssUserName>")
			    .append("<CssMailType>").append(newMap.get("send_type") == null ? "":newMap.get("send_type")).append("</CssMailType>")
			    .append("<CssMailWay>").append("PAPER").append("</CssMailWay>")
			    .append("<CssCustName>").append(newMap.get("bp_fullname") == null ? "":newMap.get("bp_fullname")).append("</CssCustName>")
			    .append("<CssCustMail>").append(newMap.get("letter_addr") == null ? "":newMap.get("letter_addr")).append("</CssCustMail>")
			    .append("<CssMailTempId>").append(newMap.get("template_id") == null ? "":newMap.get("template_id")).append("</CssMailTempId>")
			    .append("<CssMailTempName>").append(newMap.get("template_name") == null ? "":newMap.get("template_name")).append("</CssMailTempName>")
			    .append("<CssMailKeys>").append(newMap.get("postal_code") + "||" + newMap.get("country") + "||" + newMap.get("city") + "||" + newMap.get("address") + "||" + newMap.get("receiver_name") + "||" + newMap.get("receiver_title") + "||" + newMap.get("borrower_name") + "||" + newMap.get("borrower_title") + "||" + newMap.get("od_due_date") + "||" + newMap.get("total_od_amt") + "||" + newMap.get("last_deduct_day") + "||" + newMap.get("dateline")).append("</CssMailKeys>")
			    .append("</Record>");
		     }
		     xmlStr.append("</RecordList>")
				.append("</MailResponse>");

		}
		return xmlStr.toString();
		
	}
}
