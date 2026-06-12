package workbench.entities.constants;
/**
 * 
 * @author CN01350
 * 模板相关常量
 */
public interface ContentConstants {



String TEMPLATE_CUSTOMER_NAME= "[[customerName]]";
String TEMPLATE_CARD_TYPE = "[[cardType]]";


String CONTENT_TYPE_SMS="1003";// = "SMS";
String CONTENT_TYPE_MAIL="1001";// = "MAIL";
String CONTENT_TYPE_LETTER ="1002";//= "LETTER";
String CONTENT_TYPE_CASE_EXPORT="2011";//="CASE_EXPORT";//
String CONTENT_TYPE_BACTH_EXPORT="2013";//="BATCH_EXPORT";
String CONTENT_TYPE_CASE_SORT="2021";//="CASE_SORT";

String CONTENT_TYPE_CONDITIONS_BATCH_EXPORT="2012"; //= "BATCH_CONDITIONS";
String CONTENT_TYPE_NOTICE = "3001";
String DEFAULT_EMAIL_TITLE = "please repay in time";

String 	EXPORT_TYPE_TXT ="txt";
String 	EXPORT_TYPE_PDF ="pdf";
String 	EXPORT_TYPE_CSV ="xls";

String CONTENT_TEMPLATE_ID_STR="contentTemplateId";
String MAIL_CONTENT_OBJ="mailContent";
String SMS_CONTENT_OBJ="smsContent";
}
