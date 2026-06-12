package com.atos.batch;


import net.atos.wcs.batch.GacBatchConstants;
import org.springframework.context.ApplicationContext;
import org.apache.log4j.Logger;
import workbench.core.ext.hibernate.JdbcTemplateEx;

/**
 * 短信发送到中间库
 * @author jiahui wang
 *
 */
public class SMSSenderUtil implements GacBatchConstants{
	private static Logger logger = Logger.getLogger(SMSSenderUtil.class);
	public  static void sendSMSMsg(String msg){
		ApplicationContext ctx=ApplicationInstance.getApplicationContextInstance();
		JdbcTemplateEx jdbcTemplate=(JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
		String tableName=getRemoteTableName("DWSMS.SMS_API_MT_DTL");
		//String seqName=getRemoteTableName("sms_seq.nextval");
		String[] phoneNos=PHONE_NOS.split(",");
		if(phoneNos!=null&&phoneNos.length>0){
			//sms_seq.nextval取的是同一词
		for(int i=0;i<phoneNos.length;i++){
			String middelSql = "insert into "+tableName+"(API_MT_DTL_SEQ,SMS_SUBJECT,MOBILE_PHONE,SOURCE_CODE, SMS_CONTENT) values(dwsms.sms_api_mt_dtl_s.nextval@sms_db_link,'wcsmsg_batch_remind', '"+phoneNos[i]+"','WCS','"+msg+"')";
			jdbcTemplate.execute(middelSql);
			logger.info("已发送短信成功：号码为>>>"+phoneNos[i]+">>短信内容>>"+msg);
		}
		}else{
			logger.info("无号码选择发送短信，请配置短息号码");
		}
	}


	   
    private static String getRemoteTableName(String tableName) {
			return tableName + "@" + SMS_DB_LINK;
		}
}
