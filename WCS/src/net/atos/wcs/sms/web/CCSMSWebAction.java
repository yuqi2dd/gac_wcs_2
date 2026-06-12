package net.atos.wcs.sms.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.sms.CaseSumSms;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.sms.service.CCSMSService;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import workbench.apps.css.entity.constants.CMSCodeTableConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ContentConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.channel.services.SMSContent;
import workbench.functions.content.services.ContentManager;
import workbench.functions.content.services.ContentTemplateHandler;
import workbench.utils.DateUtils;

public class CCSMSWebAction extends DaoWebAction{

	String entityName = "";
	
	CCSMSService ccSMSService;

	public String getEntityName()

	{
		return entityName;
	}

	public CCSMSService getCcSMSService() {
		return ccSMSService;
	}

	public void setCcSMSService(CCSMSService ccSMSService) {
		this.ccSMSService = ccSMSService;
	}

	public void setEntityName(String eName) {
		this.entityName = eName;
	}
	
	//发送短信前弹出页面
	public Object actPreSendSMS()
	{
		String taskTypeId = request("taskTypeId").stringValue();
		String taskId = request("taskId").stringValue();
		
		List templateByTaskTypeId = ContentTemplateHandler.getInstance()
									.getTemplatesByTaskTypeId(ContentConstants.CONTENT_TYPE_SMS,taskTypeId);
		if(templateByTaskTypeId==null || templateByTaskTypeId.size()==0){
			setTransientVar("noTemplate", "Y");
		}else{
			//添加页面上次发送信息yuanjun 2010-6-23
			RuTask task = (RuTask) EntityManager.get(RuTask.class, taskId);
			CaseSumSms casesum =(CaseSumSms)EntityManager.get(CaseSumSms.class,task.getCaseId());
			if(casesum!=null){
				setTransientVar("contractNbr",casesum.getContractNo());
		        
				setTransientVar("templatelist",templateByTaskTypeId);
				String contentTemplateId=(String)((Map)templateByTaskTypeId.get(0)).get("contentTemplateId");
				List receiverList = ccSMSService.getPhoneNbrsbyContract(casesum.getContractId(), CMSCodeTableConstants.PHONE_TYPE_CDE_CELL);
				setTransientVar("receiverList",receiverList);
				if(receiverList!=null && receiverList.size()>0){  //modify by jayce 20120401无手机号，则不加载模板
					setChangeTemplate(casesum,contentTemplateId,(Map)receiverList.get(0));
				}
			}
		}
		return success();
	}

//	public Object actChangeTemplate(){
//		String templateId=request("contentTemplateId").stringValue();
//		if(templateId==null){
//			throw Exceptions.code("contentTempplateId_is_null");
//		}
//		this.setChangeTemplate(templateId);
//		return success();
//	}
//	public void setChangeTemplate(String templateId){
//		ContentTemplate ct =(ContentTemplate)EntityManager.get(ContentTemplate.class,templateId);
//		CaseSumSms casesum =(CaseSumSms)EntityManager.get(CaseSumSms.class,requestCaseId());
//		String smsContent=ContentManager.getInstance().generateMultil(ct.getContentTemplateDocument(),casesum,null);
//        setTransientVar("ajaxString",smsContent);
//	}
	
	public void actChangeUser(){
		String templateId=request("contentTemplateId").stringValue();
		String receiver =  request("receiver").stringValue();
		String[] paraArray = receiver.split(",");
		ContentTemplate ct =(ContentTemplate)EntityManager.get(ContentTemplate.class,templateId);
		CaseSumSms casesum =(CaseSumSms)EntityManager.get(CaseSumSms.class,requestCaseId());
		casesum.setBusinessPartnerNme(paraArray[3]);
		String hql ="SELECT decode(GENDER_STS,'M','先生','F','女士','') as GENDER_STS FROM BP_INDIVIDUAL where BUSINESS_PARTNER_ID=?";
		SQL sql = SQL.begin().sql(hql,paraArray[2]).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			Map map = (Map) list.get(0);
			casesum.setGenderSts(map.get("GENDER_STS")+"");
		}
		Map data = new HashMap();
		data.put("[[bussinessDate]]", DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S,"0001"));
		String smsContent=ContentManager.getInstance().generateMultil(ct.getContentTemplateDocument(),casesum,data);
        setTransientVar("ajaxString",smsContent);
	}
	
	//查询模板内容
	public void setChangeTemplate(CaseSumSms css,String templateId,Map paras){
		ContentTemplate ct =(ContentTemplate)EntityManager.get(ContentTemplate.class,templateId);
		Map data = new HashMap();
		data.put("[[bussinessDate]]", DateUtils.getBusinessDate(DateUtils.DATE_PATTERN_S,"0001"));
		String smsContent=ContentManager.getInstance().generateMultil(ct.getContentTemplateDocument(),css,data);
        setTransientVar("content",smsContent);
        setTransientVar("selectedPhoneNbr",paras.get("PHONENBR").toString());
        setTransientVar("selectedroleCode",paras.get("roleCode").toString());
        setTransientVar("selectedbpId",paras.get("bpId").toString());
        setTransientVar("selectedbpName",paras.get("bpName").toString());
	}
	
	//短信发送方法(人工发送短信)
	public Object actSendSMS()
	{
		String smsContent = request("smsContent").stringValue();
		final String caseId = request("caseId").stringValue();
		final String userId = this.getUserId();

		String receiver =  request("receiver").stringValue();
		
		String msgReceiver =  request("msgReceiver").stringValue();//选中radio的值
		String msgReceiverNum =  request("msgReceiverNum").stringValue();//输入的自定义手机号
		
		final Map<String,Object> paras = new HashMap<String,Object>();
		String[] paraArray = receiver.split(",");
		paras.put("bpRoleCde", paraArray[0]);
		paras.put("bpRoleDsc", paraArray[1]);
		paras.put("bpId", paraArray[2]);
		paras.put("bpName", paraArray[3]);
		paras.put("phoneNbr", paraArray[4]);		
		paras.put("sendType", "M");
		String mobilePhone = paraArray[4];
		
		if("1".equals(msgReceiver)){//页面手工输入手机号时
			paras.put("bpRoleCde", "10000");//10000为临时编号
			paras.put("bpRoleDsc", "customDsc");//
			paras.put("bpId", "00000000");//
			
			paras.put("bpName", "自定义用户");//
			paras.put("phoneNbr", msgReceiverNum);//
			
			paras.put("sendType", "M");//
			
			mobilePhone = msgReceiverNum;
		}
		
		final String templateName = request("templateName").stringValue();
	
		final SMSContent sms = new SMSContent();
		sms.setContentTypeId(ContentConstants.CONTENT_TYPE_SMS);
		sms.setMobilephone(mobilePhone);
		sms.setSmsContent(smsContent);
		sms.setOperator(this.getUserId());
		sms.setContentTemplateId(templateName);
		
		try{
			ccSMSService.sendSMS(sms, getPositionId(),paras,1,caseId);
		}
		catch (Exception e) {
			throw Exceptions.code("exception_in_sms_send").param(templateName).cause(e);
		}
		this.setTransientVar("type", "saved");
		return success();
	}	
}
