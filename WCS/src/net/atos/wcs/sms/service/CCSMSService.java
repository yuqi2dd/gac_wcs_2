package net.atos.wcs.sms.service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.sms.CaseSumSms;
import net.atos.wcs.entity.sms.DBChannelRecord;
import net.atos.wcs.entity.sms.DbSmsletterTmp;
import net.atos.wcs.entity.sms.MiddleSms;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import workbench.apps.css.entity.constants.CMSCodeTableConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.ContentConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.functions.channel.services.SMSContent;
import workbench.functions.content.services.ContentManager;
import workbench.utils.DateUtils;

/**
 * @author Administrator
 *
 */

public class CCSMSService{
	
	Logger logger = Logger.getLogger(CCSMSService.class );
	
	//发送短信
	public void sendSMS(final SMSContent smsInfo,final String positionId,final Map paras,final int type,String caseId){
		try {
			String userId = smsInfo.getOperator();
			
			String smsId = smsInfo.getContentTemplateId();
			String phNumber = smsInfo.getMobilephone();
			String smsContent = smsInfo.getSmsContent();
			if (type==1 && (smsId.trim().equals(null) || smsId.trim() == "")) {
				logger.info(caseId+"短信ID为空");
				throw new RuntimeException("短信ID为空");
			}
			if (phNumber.trim().equals(null) || (phNumber.trim() == "")
					|| !(phNumber.trim().matches("^1\\d{10}$"))) {
				logger.info(caseId+"手机号码错误");
				throw new RuntimeException("手机号码错误");
			}
			if (smsContent.trim().equals(null) || smsContent.trim() == "") {
				logger.info(caseId+"短信内容为空");
				throw new RuntimeException("短信内容为空");
			}
			if (strByteLength(smsContent.trim())>=1000) {
				logger.info(caseId+"短信内容不能大于1000个字符");
				throw new RuntimeException("短信内容不能大于1000个字符");
			}
			
			saveChannelRecord(smsInfo, userId, paras,caseId);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	//查询短信记录
	public static SQL getSmsRecord(String contractNo,String bpFullname,String phoneNo) {
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT B.RECORD_ID ,B.CASE_ID,B.SEND_TIME as SEND_TIME,B.BP_FULLNAME as BP_FULLNAME,B.TEMPLATE_ID as TEMPLATE_ID,B.TEMPLATE_NAME as TEMPLATE_NAME,B.SMS_PHONE as SMS_PHONE,B.USER_ID as USER_ID,B.SMS_RESULT as SMS_RESULT,C.CONTRACT_NO as CONTRACT_NO,decode(B.USER_ID,'system','自动','人工') as SEND_TYPE from BD_CHANNEL_RECORD B, CM_CASE_SUM C where C.CASE_ID=B.CASE_ID");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and C.CONTRACT_NO like ?","%"+contractNo.trim()+"%");
		}
		if(bpFullname!=null && !"".equals(bpFullname)){
			sb.sql(" and B.BP_FULLNAME like ?","%"+bpFullname.trim()+"%");
		}
		if(phoneNo!=null && !"".equals(phoneNo)){
			sb.sql(" and B.SMS_PHONE like ?","%"+phoneNo.trim()+"%");
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	
	public List getPhoneNbrsbyContract(Long contractId,String phoneTypeCde){
		SQL sql = SQL.begin().sql("SELECT brc.role_cde as ROLECODE,brc.role_dsc as ROLEDSC,cbp.business_partner_id as BPID,bpm.BUSINESS_PARTNER_NME as BPNAME,")
				.sql("bpp.phone_nbr as PHONENBR,'CMS' as infoSrc ")
				.sql(" FROM CONTRACT_BP cbp ")
				.sql(" LEFT JOIN BP_ROLE_CODE brc ON cbp.role_cde = brc.role_cde LEFT JOIN BP_MAIN bpm ON cbp.business_partner_id = bpm.business_partner_id")
				.sql(" LEFT JOIN BP_PHONE bpp ON cbp.business_partner_id = bpp.business_partner_id")
				.sql(" where cbp.CONTRACT_ID =?",contractId)
				.sql(" AND bpp.phone_type_cde=?",phoneTypeCde)
				.sql(" AND brc.role_cde in(?,?,?)",CMSCodeTableConstants.ROLE_CDE_BORROWER,CMSCodeTableConstants.ROLE_CDE_COBORROWER,CMSCodeTableConstants.ROLE_CDE_GUARANTOR) 
				.sql(" order by brc.role_dsc").end();
		
		return JdbcTemplateEx.getInstance().find(sql);
	}
	
	//短信发送方法(自动发送短信)
	public boolean actAutoSendSMS(DbSmsletterTmp dst,String phoneNumber,String bpName,String bpRoleCde,String bpRoleDsc,String caseId)
	{
		try {
			Map<String,Object> paras = new HashMap<String,Object>();
			paras.put("bpRoleCde",bpRoleCde);
			paras.put("bpRoleDsc",bpRoleDsc);
			paras.put("bpId", dst.getBusinessPartnerId()+"");
			paras.put("bpName", bpName);
			paras.put("phoneNbr", phoneNumber);		
			paras.put("sendType", "M");
		
			SMSContent sms = new SMSContent();
			sms.setContentTypeId(ContentConstants.CONTENT_TYPE_SMS);
			sms.setMobilephone(phoneNumber);
			sms.setOperator("system");
			sms.setContentTemplateId(dst.getContentTemplateId());
			HibernateTemplateEx hibernateTempalteEx = HibernateTemplateEx.getInstance();
			CaseSumSms casesum =(CaseSumSms)hibernateTempalteEx.get(CaseSumSms.class,dst.getCaseId());
			Map data = new HashMap();
			data.put("[[bussinessDate]]", DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S,"0001"));
			
			ContentTemplate ct =(ContentTemplate)hibernateTempalteEx.get(ContentTemplate.class,dst.getContentTemplateId());
			String smsContent=ContentManager.getInstance().generateMultil(ct.getContentTemplateDocument(),casesum,data);
			
			sms.setSmsContent(smsContent);
		
			sendSMS(sms, "",paras,1,caseId);
			return true;
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
	}
	
	//提醒短信(自动发送短信)
	public boolean actRemindSendSMS(String smsContent,String phoneNumber,String bpName,String caseId)
	{
		Map<String,Object> paras = new HashMap<String,Object>();
		paras.put("bpRoleCde","");
		paras.put("bpRoleDsc","");
		paras.put("bpId", "");
		paras.put("bpName", bpName);
		paras.put("phoneNbr", phoneNumber);
		paras.put("sendType", "M");
	
		SMSContent sms = new SMSContent();
		sms.setContentTypeId(ContentConstants.CONTENT_TYPE_SMS);
		sms.setMobilephone(phoneNumber);
		sms.setOperator("system");
		sms.setContentTemplateId("");
		sms.setSmsContent(smsContent);
		
		try {
			sendSMS(sms, "",paras,0,caseId);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	private int strByteLength(String str)
	{
		  byte b[]=str.getBytes();
		  return b.length;
	}
		
	public void saveChannelRecord(SMSContent smsinfo,String userId, Map paras,String caseId){ 
    	String sendflag = "YES";
    	String contentTemplateID = smsinfo.getContentTemplateId(); 
    	  	
    	ContentTemplate contentTemplate = (ContentTemplate)HibernateTemplateEx.getInstance().get(ContentTemplate.class,contentTemplateID);    	   	
    	
    	Timestamp sendTime = DateUtils.getBusinessTimestamp("0001");
    	
    	DBChannelRecord channelRecord = new DBChannelRecord();
    	channelRecord.setSmsResult(smsinfo.getSmsContent());
    	channelRecord.setSendTime(sendTime);
    	channelRecord.setBpRoleCde((String)(paras.get("bpRoleCde")));
    	channelRecord.setBpRoleDsc((String)(paras.get("bpRoleDsc")));
    	channelRecord.setBpFullname((String)(paras.get("bpName")));
    	
    	// CSS添加的用户是没有这个值的
    	if(StringUtils.isBlank((String)(paras.get("bpId")))) {
    		channelRecord.setBpId(null);
    	} else {
    		channelRecord.setBpId(Long.valueOf((String)(paras.get("bpId"))));
    	}
    	
    	channelRecord.setTemplateId(contentTemplateID);
    	if(contentTemplate!=null){
    		channelRecord.setTemplateName(contentTemplate.getContentTemplateName());
    	}
    	channelRecord.setSmsPhone(smsinfo.getMobilephone());
    	channelRecord.setSendFlag(sendflag);
    	
    	channelRecord.setUserId(userId);
    	channelRecord.setCaseId(caseId);
    	//channelRecord.setPositionId(positionid);
    	channelRecord.setSendType((String)(paras.get("sendType")));;
    //	Object obj = EntityManager.getInstance().save(channelRecord);
    	Object obj = HibernateTemplateEx.getInstance().save(channelRecord);
    	if(obj!=null){
    		MiddleSms middlesms = new MiddleSms();
	    	middlesms.setDbChannelRecordId(channelRecord.getRecordId());
	    	middlesms.setInsertTime(sendTime);
	    	middlesms.setSendContent(smsinfo.getSmsContent());
	    	middlesms.setSendNo(smsinfo.getMobilephone());
    		//EntityManager.getInstance().save(middlesms);
	    	HibernateTemplateEx.getInstance().save(middlesms);
    	}
    }

}
