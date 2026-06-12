package net.atos.wcs.customerInfo.web;

import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.address.CustomerCMSAddress;
import net.atos.wcs.entity.address.CustomerWCSAddress;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.cms.GacContract;
import net.atos.wcs.entity.defautlMailingAddress.DefaultMailingAddress;
import net.atos.wcs.entity.defautlSMS.DefaultSMS;
import net.atos.wcs.entity.email.CustomerCMSEmail;
import net.atos.wcs.entity.email.CustomerWCSEmail;
import net.atos.wcs.entity.phone.CustomerCMSPhone;
import net.atos.wcs.entity.phone.CustomerWCSPhone;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.webservice.callBpAlterWebService.BpInfo;
import net.atos.wcs.webservice.callBpAlterWebService.CallBpAlterWebService;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.functions.quartznew.SchedulerService;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.StringUtils;

public class SMECustomerInfoWebAction extends DaoWebAction{
	
	public Object actConfirmClose(){

		this.setTransientVar("type", "saved");
		return success();
	}
	public Object actCustomerInfoView(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		String contractNo = request("contractNo").stringValue();
		String contractId = request("contractId").stringValue();
		//根据caseid和合同号查询汇总信息
		SqlBuilder hql = SQL.begin().sql("from ContractSum where caseId=?",caseId);
		if(contractNo!=null&&contractNo.trim()!=""){
			hql.sql(" and contractNo=?",contractNo);
		}
		if(contractId!=null&&contractId.trim()!=""){
			hql.sql(" and contractId=?",contractId);
		}
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql.end());
		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, taskCategory.getCaseTypeId());
		
		Position position = (Position)HibernateTemplateEx.getInstance().get(Position.class, this.getPositionId());
		Position parentPosition = position.getParentPosition();
		if(parentPosition != null){
			List userList = PositionHandler.getInstance().findUsersByPosition(parentPosition.getPositionId());
			this.setTransientVar("userList", userList);
		}
		
		GacContract contract = (GacContract)HibernateTemplateEx.getInstance().get(GacContract.class, caseSum.getContractId());
		//String applicationNumber = contract.getProposalNbr()!=""?"Br-A899399001":contract.getProposalNbr();
		String applicationNumber = contract.getProposalNbr();
		contractId = contract.getContractId()+"";
		this.setTransientVar("contractId", contractId);
		
		//------------------------------------------
		//借款人联系电话
		SQL hqlbPhones = SQL.begin().sql(" select application_number, identification_code, applicant_name, address_code, phone_seq_id, phone_number, phone_type from app_b_address_ph_vw")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bPhones = JdbcTemplateEx.getInstance().find(hqlbPhones);
		List<CustomerCMSPhone> phoneList = new ArrayList<CustomerCMSPhone>();
		if (bPhones != null && bPhones.size() > 0) {
			for (int i = 0; i < bPhones.size(); i++) {
				Map map = (Map) bPhones.get(i);
				CustomerCMSPhone phone = new CustomerCMSPhone();
				phone.setBpRole("Borrower");
				phone.setPhoneType(map.get("PHONE_TYPE") + "");
				phone.setPhoneNo(map.get("PHONE_NUMBER") + "");
				phone.setMsgSource("CMS");
				phone.setPhoneSeq(map.get("PHONE_SEQ_ID") + "");
				phoneList.add(phone);
			}
		}
		//借款人紧急联系人电话
		SQL hqlbPersonnals = SQL.begin().sql(" select  application_number, identification_code, applicant_name, line_id, name, address, land_phone, relationship, mobile from app_b_personnal_ref_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bPersonnals = JdbcTemplateEx.getInstance().find(hqlbPersonnals);
		if (bPersonnals != null && bPersonnals.size() > 0) {
			for (int i = 0; i < bPersonnals.size(); i++) {
				Map map = (Map) bPersonnals.get(i);
				CustomerCMSPhone phone = new CustomerCMSPhone();
				phone.setBpRole("Borrower");
				String land_phone = (String)map.get("land_phone");
				String mobile = (String)map.get("mobile");
				phone.setBpName(map.get("name")+ "");
				phone.setPhoneType((land_phone!=null&&!"".equals(land_phone))?"家庭电话 Family Phone":(mobile!=null&&!"".equals(mobile))?"手机 Mobile Phone":"");
				phone.setPhoneNo((land_phone!=null&&!"".equals(land_phone))?land_phone:(mobile!=null&&!"".equals(mobile))?mobile:"");
				phone.setMsgSource("CMS");
				phone.setPhoneSeq(map.get("PHONE_SEQ_ID") + "");
				phoneList.add(phone);
			}
		}
		//担保人联系电话
		SQL hqlgPhones = SQL.begin().sql(" select application_number, identification_code, applicant_name, address_code, phone_seq_id, phone_number, phone_type from app_g_address_ph_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gPhones = JdbcTemplateEx.getInstance().find(hqlgPhones);
		if (gPhones != null && gPhones.size() > 0) {
			for (int i = 0; i < gPhones.size(); i++) {
				Map map = (Map) gPhones.get(i);
				CustomerCMSPhone phone = new CustomerCMSPhone();
				phone.setBpRole("Guarantor");
				phone.setPhoneType(map.get("PHONE_TYPE") + "");
				phone.setPhoneNo(map.get("PHONE_NUMBER") + "");
				phone.setMsgSource("CMS");
				phone.setPhoneSeq(map.get("PHONE_SEQ_ID") + "");
				phoneList.add(phone);
			}
		}
		//担保人紧急联系人电话
		SQL hqlgPersonnals = SQL.begin().sql(" select application_number, identification_code, applicant_name, line_id, name, relationship, mobile from app_g_personnal_ref_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gPersonnals = JdbcTemplateEx.getInstance().find(hqlgPersonnals);
		if (gPersonnals != null && gPersonnals.size() > 0) {
			for (int i = 0; i < gPersonnals.size(); i++) {
				Map map = (Map) gPersonnals.get(i);
				CustomerCMSPhone phone = new CustomerCMSPhone();
				phone.setBpRole("Guarantor");
				String land_phone = (String)map.get("land_phone");
				String mobile = (String)map.get("mobile");
				phone.setBpName(map.get("name")+ "");
				phone.setPhoneType((land_phone!=null&&!"".equals(land_phone))?"家庭电话 Family Phone":(mobile!=null&&!"".equals(mobile))?"手机 Mobile Phone":"");
				phone.setPhoneNo((land_phone!=null&&!"".equals(land_phone))?land_phone:(mobile!=null&&!"".equals(mobile))?mobile:"");
				phone.setMsgSource("CMS");
				phone.setPhoneSeq(map.get("PHONE_SEQ_ID") + "");
				phoneList.add(phone);
			}
		}
		//借款人地址信息
		SQL hqlbCompanyAddress = SQL.begin().sql(" select company.registration_no,company.representative_name,")
				.sql(" address.application_number,address.identification_code,address.address_code,")
				.sql(" address.applicant_name,address.address,address.province,address.city,address.property_type ")
				.sql(" from app_b_company_vw company left join app_b_address_vw address")
				.sql(" on company.application_number = address.application_number")
				.sql(" WHERE company.application_number = ?",applicationNumber).end();
		List<?> bcompanyAddress = JdbcTemplateEx.getInstance().find(hqlbCompanyAddress);
		List<CustomerCMSAddress> addressList=new ArrayList<CustomerCMSAddress>();
		if (bcompanyAddress != null && bcompanyAddress.size() > 0) {
			for (int i = 0; i < bcompanyAddress.size(); i++) {
				Map map = (Map) bcompanyAddress.get(i);
				CustomerCMSAddress address = new CustomerCMSAddress();
				address.setBpName(map.get("REPRESENTATIVE_NAME") + "");
				address.setBpRole("Borrower");
				address.setAddressType(map.get("PROPERTY_TYPE") + "");
				address.setAddressDetail(map.get("PROVINCE")+ "" + map.get("CITY") + map.get("ADDRESS") + "");
				address.setMsgSource("CMS");
				addressList.add(address);
			}
		}
		//担保人地址信息
		SQL hqlgIndividualsAddresses = SQL.begin().sql(" select  applicant.name_chinese,")
				.sql(" address.application_number,address.identification_code, address.applicant_name,")
				.sql(" address.address_code, address.address, address.province, address.city, address.property_type")
				.sql(" from app_g_individual_vw applicant,app_g_address_vw address")
				.sql(" WHERE applicant.application_number = address.application_number and address.identification_code = applicant.identification_code")
				.sql(" and address.application_number = ?",applicationNumber).end();
		List<?> gIndividualsAddresses = JdbcTemplateEx.getInstance().find(hqlgIndividualsAddresses);
		if (gIndividualsAddresses != null && gIndividualsAddresses.size() > 0) {
			for (int i = 0; i < gIndividualsAddresses.size(); i++) {
				Map map = (Map) gIndividualsAddresses.get(i);
				CustomerCMSAddress address = new CustomerCMSAddress();
				address.setBpName(map.get("NAME_CHINESE") + "");
				address.setBpRole("Guarantor");
				address.setAddressType(map.get("PROPERTY_TYPE") + "");
				address.setAddressDetail(map.get("PROVINCE")+ "" + map.get("CITY") + map.get("ADDRESS") + "");
				address.setMsgSource("CMS");
				addressList.add(address);
			}
		}
		
		//获取合同相关邮件信息
		SQL sqlStr3 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_EMAIL_INFO bcce where bcce.contract_id='"+contractId+"'").end();
		List listStr3 = JdbcTemplateEx.getInstance().find(sqlStr3);
		List<CustomerCMSEmail> emailList=new ArrayList<CustomerCMSEmail>();
		if(listStr3!=null&&listStr3.size()>0){
			for(int i=0;i<listStr3.size();i++){
			Map map=(Map) listStr3.get(i);
			CustomerCMSEmail email=new CustomerCMSEmail();
			email.setContractId(map.get("contract_id")+"");
			email.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			email.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			email.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			email.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			email.setEmailAddress(map.get("EMAIL_ADDRESS")+"");
			email.setMsgSource(map.get("MSG_SOURCE")+"");
			email.setEmailSeq(map.get("EMAIL_SEQ")+"");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
					+contractId+"' and bccpv.business_partner_id='"+email.getBpId()+"' and bccpv.business_partner_role_cde='"+email.getBpRoleCde()
					+"' and bccpv.EMAIL_SEQ='"+email.getEmailSeq()
					+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						email.setValidateInfo("");
					}else{
						email.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				email.setValidateInfo("");
			}
			emailList.add(email);
			}
		}
				
		//------------------------------------------
				
		//获取WCS与合同相关电话信息
		SQL sqlStr4 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.contract_id='"+contractId+"'")
				.sql(" and bwcpi.case_id=?",caseId).end();
		List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
		List<CustomerWCSPhone> wcsPhoneList=new ArrayList<CustomerWCSPhone>();
		if(listStr4!=null&&listStr4.size()>0){
			for(int i=0;i<listStr4.size();i++){
			Map map=(Map) listStr4.get(i);
			CustomerWCSPhone phone=new CustomerWCSPhone();
			phone.setId(map.get("id")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")==null?" ":map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
				phone.setStatus("0");
			}else{
				phone.setStatus(map.get("STATUS")+"");
			}
			
			phone.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+phone.getId()
					+"' and bccpv.PHONE_TYPE_CDE='"+phone.getPhoneTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						phone.setValidateInfo("");
					}else{
						phone.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				phone.setValidateInfo("");
			}
			wcsPhoneList.add(phone);
			}
		}
		
		//获取WCS与合同相关地址信息
		SQL sqlStr5 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.contract_id='"+contractId+"'")
				.sql(" and bwcpi.case_id=?",caseId).end();
		List listStr5 = JdbcTemplateEx.getInstance().find(sqlStr5);
		List<CustomerWCSAddress> wcsAddressList=new ArrayList<CustomerWCSAddress>();
		if(listStr5!=null&&listStr5.size()>0){
			for(int i=0;i<listStr5.size();i++){
			Map map=(Map) listStr5.get(i);
			CustomerWCSAddress wcsAddress=new CustomerWCSAddress();
			wcsAddress.setId(map.get("id")+"");
			wcsAddress.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
			wcsAddress.setContractId(map.get("contract_id")+"");
			wcsAddress.setBpName(map.get("BUSINESS_PARTNER_NAME") == null ? " " : map.get("BUSINESS_PARTNER_NAME") + "");
			wcsAddress.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsAddress.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsAddress.setCityCde(map.get("CITY_CDE")+"");
			wcsAddress.setCityDsc(map.get("CITY_DSC")+"");
			wcsAddress.setStateCde(map.get("STATE_CDE")+"");
			wcsAddress.setStateDsc(map.get("STATE_DSC")+"");
			wcsAddress.setAddressType(map.get("ADDRESS_TYPE")+"");
			wcsAddress.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
			if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
				wcsAddress.setStatus("0");
			}else{
				wcsAddress.setStatus(map.get("STATUS")+"");
			}
			wcsAddress.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsAddress.getId()
					+"' and bccpv.ADDRESS_TYPE_CDE='"+wcsAddress.getAddressTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsAddress.setValidateInfo("");
					}else{
						wcsAddress.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				wcsAddress.setValidateInfo("");
			}
			wcsAddressList.add(wcsAddress);
			}
		}
		
		
		//获取WCS与合同相关邮寄地址信息
		SQL sqlStr6 = SQL.begin().sql("select * from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.contract_id='"+contractId+"'")
				.sql(" and bwcpi.case_id=?",caseId).end();
		List listStr6 = JdbcTemplateEx.getInstance().find(sqlStr6);
		List<CustomerWCSEmail> wcsEmailList=new ArrayList<CustomerWCSEmail>();
		if(listStr6!=null&&listStr6.size()>0){
			for(int i=0;i<listStr6.size();i++){
			Map map=(Map) listStr6.get(i);
			CustomerWCSEmail wcsEmail=new CustomerWCSEmail();
			wcsEmail.setId(map.get("id")+"");
			wcsEmail.setEmailTypeCde(map.get("EMAIL_TYPE_CDE")+"");
			wcsEmail.setContractId(map.get("contract_id")+"");
			wcsEmail.setBpName(map.get("BUSINESS_PARTNER_NAME") == null? " " : map.get("BUSINESS_PARTNER_NAME")+"");
			wcsEmail.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsEmail.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsEmail.setEmailDetail(map.get("EMAIL_DETAIL")+"");
			if("".equals(map.get("STATUS")+"")||map.get("STATUS")==null){
				wcsEmail.setStatus("0");
			}else{
				wcsEmail.setStatus(map.get("STATUS")+"");
			}
			wcsEmail.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsEmail.getId()
					+"' and bccpv.EMAIL_TYPE_CDE='"+wcsEmail.getEmailTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsEmail.setValidateInfo("");
					}else{
						wcsEmail.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				wcsEmail.setValidateInfo("");
			}
			wcsEmailList.add(wcsEmail);
			}
		}
		//获取与合同相关默认短信号码信息
		SQL defaultSMSSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+
				"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='00003' and bccpi.PHONE_TYPE_CDE='00003'  and bccpi.IS_SMS_DEFAULT='Y' ")
				.sql(" and bccpi.case_id=?",caseId).end();
		List mobileDefaultList = JdbcTemplateEx.getInstance().find(defaultSMSSql);
		//读取当事人的姓名
		String roletype = "00003";
		SQL sqlbp = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' ")
				.sql(" and bccpi.case_id=?",caseId).end();
		List bpList = JdbcTemplateEx.getInstance().find(sqlbp);
		String borName="";
		if(bpList==null||bpList.size()==0){
			borName=" ";
		}else{
		Map map=(Map) bpList.get(0);
		borName=(map.get("BUSINESS_PARTNER_NAME")==null ? " " : map.get("BUSINESS_PARTNER_NAME")+"");
		}
		DefaultSMS defaultSMS=new DefaultSMS();
		defaultSMS.setContractId(contractId.toString());
		defaultSMS.setBpName(borName);
		defaultSMS.setBpRoleCde("00003");
		defaultSMS.setBpRole("borrower");
		defaultSMS.setDefaultTypeCde("00003");
		if(mobileDefaultList!=null&&mobileDefaultList.size()>0){
			for(int i=0;i<mobileDefaultList.size();i++){
				Map map=(Map) mobileDefaultList.get(i);
				defaultSMS.setIsDefault(map.get("IS_SMS_DEFAULT")+"");
				defaultSMS.setDefaultPhoneNo(map.get("DEFAUTL_PHONE_NO")+"");
			}
		}else{
			defaultSMS.setDefaultPhoneNo("");
			defaultSMS.setIsDefault("");
		}
		
		
		//获取与合同相关默认短信号码信息
		SQL defaultAddressSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+
				"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='00003' and bccpi.ADDRESS_TYPE_CDE='00001'  and bccpi.IS_MAILING_DEFAULT='Y' ")
				.sql(" and bccpi.case_id=?",caseId).end();
		List addressDefaultList = JdbcTemplateEx.getInstance().find(defaultAddressSql);
		
		DefaultMailingAddress defaultMailingAddress=new DefaultMailingAddress();
		defaultMailingAddress.setContractId(contractId.toString());
		defaultMailingAddress.setBpName(borName);
		defaultMailingAddress.setBpRoleCde("00003");
		defaultMailingAddress.setBpRole("borrower");
		defaultMailingAddress.setDefaultTypeCde("00003");
		if(addressDefaultList!=null&&addressDefaultList.size()>0){
			for(int i=0;i<addressDefaultList.size();i++){
				Map map=(Map) addressDefaultList.get(i);
				defaultMailingAddress.setIsMailingDefault(map.get("IS_MAILING_DEFAULT")+"");
				defaultMailingAddress.setDefaultAddressDetail(map.get("DEFAUTL_ADDRESS_DETAIL")+"");
			}
		}else{
			defaultMailingAddress.setIsMailingDefault("");
			defaultMailingAddress.setDefaultAddressDetail("");
		}
		this.setTransientVar("defaultMailingAddress", defaultMailingAddress);
		this.setTransientVar("defaultSMS", defaultSMS);
		this.setTransientVar("wcsEmailList", wcsEmailList);
		this.setTransientVar("wcsAddressList", wcsAddressList);
		this.setTransientVar("wcsPhoneList", wcsPhoneList);
		this.setTransientVar("phoneList", phoneList);
		this.setTransientVar("addressList", addressList);
		this.setTransientVar("emailList", emailList);
		this.setTransientVar("caseType", caseType);
		this.setTransientVar("taskCategory",taskCategory);
		this.setTransientVar("taskAssignee", task.getUserId());
		this.setTransientVar("type", "presaved");
		
		return finish();
	}
	//新增电话
	public Object actCustomerInfoAdd(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		//读取当事人的姓名
		String roleType = "00003";
		String borName = this.getBpName("BD_WCS_CUSTOMER_PHONE_INFO", contractId, caseId,roleType);
		this.setTransientVar("bpName", borName);
		this.initSelectVal("", "","",borName,"");
		return finish();
		
	}
	//新增地址
	public Object actCustomerInfoAddressAdd(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		//读取当事人的姓名
		String roleType = "00003";
		String borName = this.getBpName("BD_WCS_CUSTOMER_ADDRESS_INFO", contractId,caseId, roleType);
		this.setTransientVar("bpName", borName);
		this.initSelectVal("", "","",borName,"");
	//	this.initSelectStateVal("");
		return finish();
		
	}
	
	//新增邮箱地址
	public Object actCustomerInfoEmailAdd(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		//读取当事人的姓名
		String roleType = "00003";
		String borName = this.getBpName("BD_WCS_CUSTOMER_ADDRESS_INFO", contractId,caseId, roleType);
		this.setTransientVar("bpName", borName);
		this.initSelectVal("", "","",borName,"");
		return finish();
		
	}
	//删除WCS电话信息及其关联信息
	public Object actCustomerInfoPhoneDel(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String phoneTypeCde = request("phoneTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		//删除对应得电话信息
		String sql1="delete from BD_WCS_CUSTOMER_PHONE_INFO t where t.id='"+id+"'";
		JdbcTemplateEx.getInstance().execute(sql1);
		//删除其有效性关联信息
		String sql2="delete from BD_CMS_CUSTOMER_VALIDATE t where t.id='"+id+"' and t.PHONE_TYPE_CDE='"+phoneTypeCde+"'";
		JdbcTemplateEx.getInstance().execute(sql2);	
		return actCustomerInfoView();	
	}
	
	//删除WCS地址信息及其关联信息
	public Object actCustomerInfoAddressDel(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String addressTypeCde = request("addressTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		//删除对应得电话信息
		String sql1="delete from BD_WCS_CUSTOMER_ADDRESS_INFO t where t.id='"+id+"'";
		JdbcTemplateEx.getInstance().execute(sql1);
		//删除其有效性关联信息
		String sql2="delete from BD_CMS_CUSTOMER_VALIDATE t where t.id='"+id+"' and t.ADDRESS_TYPE_CDE='"+addressTypeCde+"'";
		JdbcTemplateEx.getInstance().execute(sql2);	
		return actCustomerInfoView();	
	}
	//删除WCS邮箱信息及其关联信息
	public Object actCustomerInfoEmailDel(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String emailTypeCde = request("emailTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		//删除对应得电话信息
		String sql1="delete from BD_WCS_CUSTOMER_EMAIL_INFO t where t.id='"+id+"'";
		JdbcTemplateEx.getInstance().execute(sql1);
		//删除其有效性关联信息
		String sql2="delete from BD_CMS_CUSTOMER_VALIDATE t where t.id='"+id+"' and t.EMAIL_TYPE_CDE='"+emailTypeCde+"'";
		JdbcTemplateEx.getInstance().execute(sql2);	
		return actCustomerInfoView();	
	}
	//同步WCS电话信息至CMS
	public Object actCustomerInfoPhoneSyn(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String userId = (String) this.getRequest().getSession().getAttribute("username");
		SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.id="+id).end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSPhone phone=new CustomerWCSPhone();
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			phone.setId(map.get("id")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setCountryCode(map.get("COUNTRY_CODE")+"");
			phone.setAreaCode(map.get("AREA_CODE")+"");
			phone.setOtherPhoneNbr(map.get("OTHER_PHONE_NBR")+"");
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			phone.setComment(map.get("DESCRIPTION")+"");
			phone.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+phone.getId()
					+"' and bccpv.PHONE_TYPE_CDE='"+phone.getPhoneTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						phone.setValidateInfo("");
					}else{
						phone.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				phone.setValidateInfo("");
			}
			}
			}
			
		
		//调用接口同步至CMS
		SQL sqlContract= SQL.begin().sql("select bps.external_contract_nbr from contract bps where bps.CONTRACT_ID="+contractId).end();
		List listContract = JdbcTemplateEx.getInstance().find(sqlContract);
		String contractNo="";
		if(listContract!=null&listContract.size()>0){
			Map map=(Map) listContract.get(0);
			contractNo=map.get("external_contract_nbr")+"";	
		}
		SQL sqlTotal = SQL.begin().sql("select bps.REQUEST_NO from BD_CUSTOMERINFO_SYS_STAT bps where bps.CONTRACT_ID='"+contractNo+"'").end();
		List listTotal = JdbcTemplateEx.getInstance().find(sqlTotal);
		String requestNo;
		if(listTotal==null||listTotal.size()==0){
			requestNo="0";
		}else{
			Map map=(Map) listTotal.get(0);
			requestNo=map.get("REQUEST_NO")+"";	
		}	
		int seqNo=Integer.parseInt(requestNo)+1;
	
		String note="contact telephone modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		Date bizDate = SchedulerService.getBizDate("0001");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,phone.getBpRoleCde(),
				phone.getBpName(),"1",phone.getPhoneTypeCde(),phone.getAreaCode(),
				phone.getPhoneNo(),phone.getCountryCode(),"","","","","","","",userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), phone.getComment());
		*/
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(phone.getBpRoleCde());
		bpInfo.setBpName(phone.getBpName());
		bpInfo.setOperationType("1");
		bpInfo.setPhoneType(phone.getPhoneTypeCde());
		bpInfo.setAreacode(StringUtils.replaceNull(phone.getAreaCode()));
		bpInfo.setPhoneNumber(phone.getPhoneNo());
		bpInfo.setCountryCode(StringUtils.replaceNull(phone.getCountryCode()));
		//
		bpInfo.setAddress("");
		bpInfo.setStateCode("");
		bpInfo.setCityCode("");
		bpInfo.setPostcode("");
		bpInfo.setAddressType("");
		bpInfo.setAddressDefault("");
		bpInfo.setEmailAddress("");
		//
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(phone.getComment()));
		//封装BpInfo
		CallBpAlterWebService callInterface=new CallBpAlterWebService();
		try {
			bpInfo=	callInterface.callInterface(bpInfo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			setTransientVar("returnInfo", new BpInfo());
			setTransientVar("returnBack", e);
			return finish();
		}
	//	bpInfo.setResult("1");//测试数据
		//其合同请求次数加1
		if(listTotal==null||listTotal.size()==0){
			String sqlStr2 = "insert into  BD_CUSTOMERINFO_SYS_STAT (CONTRACT_ID,REQUEST_NO) values ('"+contractNo+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
			
				String sqlStr2 = "update  BD_CUSTOMERINFO_SYS_STAT set  REQUEST_NO ='"+seqNo+"' where CONTRACT_ID ='"+contractNo+"'";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}	
		//更新其同步状态
		if("1".equals(bpInfo.getResult())){
		 String sqlStatus = "update  BD_WCS_CUSTOMER_PHONE_INFO bccpv set  bccpv.status ='2' where bccpv.id="+phone.getId();
		 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}else{
			 String sqlStatus = "update  BD_WCS_CUSTOMER_PHONE_INFO bccpv set  bccpv.status ='1' where bccpv.id="+phone.getId();
			 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}
	
		return actCustomerInfoView();	
	}
	
	//同步WCS地址信息至CMS
	public Object actCustomerInfoAddressSyn(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String addressTypeCde = request("addressTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String userId = (String) this.getRequest().getSession().getAttribute("username");
		SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String dateTime=dateformat.format(new Date());
		//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.id="+id).end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSAddress wcsAddress=new CustomerWCSAddress();
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			wcsAddress.setId(map.get("id")+"");
			wcsAddress.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
			wcsAddress.setContractId(map.get("contract_id")+"");
			wcsAddress.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			wcsAddress.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsAddress.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsAddress.setAddressType(map.get("ADDRESS_TYPE")+"");
			wcsAddress.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
			wcsAddress.setCityCde(map.get("CITY_CDE")+"");
			wcsAddress.setStateCde(map.get("STATE_CDE")+"");
			wcsAddress.setCityDsc(map.get("STATE_DSC")+"");
			wcsAddress.setStateDsc(map.get("CITY_DSC")+"");
			wcsAddress.setPostCode(map.get("POST_CDE")+"");
			wcsAddress.setComment(map.get("DESCRIPTION")+"");
			wcsAddress.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsAddress.getId()
					+"' and bccpv.ADDRESS_TYPE_CDE='"+wcsAddress.getAddressTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsAddress.setValidateInfo("");
					}else{
						wcsAddress.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				wcsAddress.setValidateInfo("");
			}
			}
			}
			
		
		//调用接口同步至CMS
		
		SQL sqlContract= SQL.begin().sql("select bps.external_contract_nbr from contract bps where bps.CONTRACT_ID="+contractId).end();
		List listContract = JdbcTemplateEx.getInstance().find(sqlContract);
		String contractNo="";
		if(listContract!=null&listContract.size()>0){
			Map map=(Map) listContract.get(0);
			contractNo=map.get("external_contract_nbr")+"";	
		}
		SQL sqlTotal = SQL.begin().sql("select bps.REQUEST_NO from BD_CUSTOMERINFO_SYS_STAT bps where bps.CONTRACT_ID='"+contractNo+"'").end();
		List listTotal = JdbcTemplateEx.getInstance().find(sqlTotal);
		String requestNo;
		if(listTotal==null||listTotal.size()==0){
			requestNo="0";
		}else{
			Map map=(Map) listTotal.get(0);
			requestNo=map.get("REQUEST_NO")+"";	
		}	
		int seqNo=Integer.parseInt(requestNo)+1;
		Date bizDate = SchedulerService.getBizDate("0001");
		String note="contact address modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,wcsAddress.getBpRoleCde(),
				wcsAddress.getBpName(),"2","","",
				"","",wcsAddress.getAddressDetail(),wcsAddress.getStateCde(),wcsAddress.getCityCde(),
				wcsAddress.getPostCode(),wcsAddress.getAddressTypeCde(),"1","",userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), 
				wcsAddress.getComment());
		*/		
		//封装BpInfo
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(wcsAddress.getBpRoleCde());
		bpInfo.setBpName(wcsAddress.getBpName());
		bpInfo.setOperationType("2");
		//
		bpInfo.setPhoneType("");
		bpInfo.setAreacode("");
		bpInfo.setPhoneNumber("");
		bpInfo.setCountryCode("");
		//
		bpInfo.setAddress(wcsAddress.getAddressDetail());
		bpInfo.setStateCode(wcsAddress.getStateCde());
		bpInfo.setCityCode(wcsAddress.getCityCde());
		bpInfo.setPostcode(StringUtils.replaceNull(wcsAddress.getPostCode()));
		bpInfo.setAddressType(wcsAddress.getAddressTypeCde());
		bpInfo.setAddressDefault("1");
		bpInfo.setEmailAddress("");
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(wcsAddress.getComment()));
		
		CallBpAlterWebService callInterface=new CallBpAlterWebService();
		try {
			bpInfo=	callInterface.callInterface(bpInfo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			setTransientVar("returnInfo", new BpInfo());
			setTransientVar("returnBack", e);
			return finish();
		}
	//	bpInfo.setResult("1");//测试数据
		//其合同请求次数加1
		if(listTotal==null||listTotal.size()==0){
			String sqlStr2 = "insert into  BD_CUSTOMERINFO_SYS_STAT (CONTRACT_ID,REQUEST_NO) values ('"+contractNo+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
			
				String sqlStr2 = "update  BD_CUSTOMERINFO_SYS_STAT set  REQUEST_NO ='"+seqNo+"' where CONTRACT_ID ='"+contractNo+"'";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}	
		
		
		//更新其同步状态
		if("1".equals(bpInfo.getResult())){
		 String sqlStatus = "update  BD_WCS_CUSTOMER_ADDRESS_INFO bccpv set  bccpv.status ='2' where bccpv.id="+wcsAddress.getId();
		 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}else{
			 String sqlStatus = "update  BD_WCS_CUSTOMER_ADDRESS_INFO bccpv set  bccpv.status ='1' where bccpv.id="+wcsAddress.getId();
			 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}
		return actCustomerInfoView();	
	}
	//同步WCS邮箱信息至CMS
	public Object actCustomerInfoEmailSyn(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String userId = (String) this.getRequest().getSession().getAttribute("username");
		SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String dateTime=dateformat.format(new Date());
		//查询BD_WCS_CUSTOMER_PHONE_INFO相关信息
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.id="+id).end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSEmail wcsEmail=new CustomerWCSEmail();
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			wcsEmail.setId(map.get("id")+"");
			wcsEmail.setEmailTypeCde(map.get("EMAIL_TYPE_CDE")+"");
			wcsEmail.setContractId(map.get("contract_id")+"");
			wcsEmail.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			wcsEmail.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsEmail.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsEmail.setEmailDetail(map.get("EMAIL_DETAIL")+"");
			wcsEmail.setComment(map.get("DESCRIPTION")+"");
			wcsEmail.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsEmail.getId()
					+"' and bccpv.EMAIL_TYPE_CDE='"+wcsEmail.getEmailTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsEmail.setValidateInfo("");
					}else{
						wcsEmail.setValidateInfo(map2.get("is_validate")+"");
					}
				}
			}else{
				wcsEmail.setValidateInfo("");
			}
			}
			}
			
		
		//调用接口同步至CMS
		SQL sqlContract= SQL.begin().sql("select bps.external_contract_nbr from contract bps where bps.CONTRACT_ID="+contractId).end();
		List listContract = JdbcTemplateEx.getInstance().find(sqlContract);
		String contractNo="";
		if(listContract!=null&listContract.size()>0){
			Map map=(Map) listContract.get(0);
			contractNo=map.get("external_contract_nbr")+"";	
		}
		SQL sqlTotal = SQL.begin().sql("select bps.REQUEST_NO from BD_CUSTOMERINFO_SYS_STAT bps where bps.CONTRACT_ID='"+contractNo+"'").end();
		List listTotal = JdbcTemplateEx.getInstance().find(sqlTotal);
		String requestNo;
		if(listTotal==null||listTotal.size()==0){
			requestNo="0";
		}else{
			Map map=(Map) listTotal.get(0);
			requestNo=map.get("REQUEST_NO")+"";	
		}	
		int seqNo=Integer.parseInt(requestNo)+1;
		
		String note="contact email modification";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		Date bizDate = SchedulerService.getBizDate("0001");
		/*
		BpInfo bpInfo=new BpInfo(seqNo+"",contractNo,note,wcsEmail.getBpRoleCde(),
				wcsEmail.getBpName(),"3","","",
				"","","","","",
				"","","",wcsEmail.getEmailDetail(),userId,userId,
				formatterDate.format(bizDate).toString(), formatterTime.format(currentTime).toLowerCase(), 
				wcsEmail.getComment());
		*/		
		//封装BpInfo
		BpInfo bpInfo = new BpInfo();
		bpInfo.setRequestNo(Integer.toString(seqNo));
		bpInfo.setContractNo(contractNo);
		bpInfo.setNote(note);
		bpInfo.setBpRole(wcsEmail.getBpRoleCde());
		bpInfo.setBpName(wcsEmail.getBpName());
		bpInfo.setOperationType("3");
		//
		bpInfo.setPhoneType("");
		bpInfo.setAreacode("");
		bpInfo.setPhoneNumber("");
		bpInfo.setCountryCode("");
		bpInfo.setAddress("");
		bpInfo.setStateCode("");
		bpInfo.setCityCode("");
		bpInfo.setPostcode("");
		bpInfo.setAddressType("");
		bpInfo.setAddressDefault("");
		//
		bpInfo.setEmailAddress(StringUtils.replaceNull(wcsEmail.getEmailDetail()));
		bpInfo.setRequestUser(userId);
		bpInfo.setRequestUserID(userId);
		bpInfo.setRequestDate(formatterDate.format(bizDate).toString());
		bpInfo.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		bpInfo.setComment(StringUtils.replaceNull(wcsEmail.getComment()));	
		CallBpAlterWebService callInterface=new CallBpAlterWebService();
		try {
			bpInfo=	callInterface.callInterface(bpInfo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			setTransientVar("returnInfo", new BpInfo());
			setTransientVar("returnBack", e);
			return finish();
		}
		//bpInfo.setResult("1");//测试数据
		//其合同请求次数加1
		if(listTotal==null||listTotal.size()==0){
			String sqlStr2 = "insert into  BD_CUSTOMERINFO_SYS_STAT (CONTRACT_ID,REQUEST_NO) values ('"+contractNo+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
			
				String sqlStr2 = "update  BD_CUSTOMERINFO_SYS_STAT set  REQUEST_NO ='"+seqNo+"' where CONTRACT_ID ='"+contractNo+"'";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}	
		//更新其同步状态
		if("1".equals(bpInfo.getResult())){
		 String sqlStatus = "update  BD_WCS_CUSTOMER_EMAIL_INFO bccpv set  bccpv.status ='2' where bccpv.id="+wcsEmail.getId();
		 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}else{
			 String sqlStatus = "update  BD_WCS_CUSTOMER_EMAIL_INFO bccpv set  bccpv.status ='1' where bccpv.id="+wcsEmail.getId();
			 JdbcTemplateEx.getInstance().execute(sqlStatus);
		}
		
		return actCustomerInfoView();	
	}
	//编辑WCS地址信息
	public Object actCustomerInfoWCSPAddressEdit(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.id='"+id+"'")
				.sql(" and bwcpi.case_id = ?",caseId).end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSAddress wcsAddress=new CustomerWCSAddress();
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			wcsAddress.setId(map.get("id")+"");
			wcsAddress.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
			wcsAddress.setContractId(map.get("contract_id")+"");
			wcsAddress.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			wcsAddress.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsAddress.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsAddress.setAddressType(map.get("ADDRESS_TYPE")+"");
			wcsAddress.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
			wcsAddress.setCityCde(map.get("CITY_CDE")+"");
			wcsAddress.setStateCde(map.get("STATE_CDE")+"");
			wcsAddress.setCityDsc(map.get("STATE_DSC")+"");
			wcsAddress.setStateDsc(map.get("CITY_DSC")+"");
			wcsAddress.setPostCode(map.get("POST_CDE")+"");
			wcsAddress.setMsgSource("WCS");
			//读取当事人的姓名
			String roleType = "00003";
			String borName = this.getBpName("BD_WCS_CUSTOMER_ADDRESS_INFO", contractId, caseId,roleType);
			this.setTransientVar("bpName", borName);
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsAddress.getId()
					+"' and bccpv.ADDRESS_TYPE_CDE='"+wcsAddress.getAddressTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsAddress.setValidateInfo("");
						initSelectVal(wcsAddress.getBpRoleCde(),"","",borName,wcsAddress.getAddressTypeCde());
					}else{
						wcsAddress.setValidateInfo(map2.get("is_validate")+"");
						initSelectVal(wcsAddress.getBpRoleCde(),"",wcsAddress.getValidateInfo(),borName,wcsAddress.getAddressTypeCde());
					}
				}
			}else{
				wcsAddress.setValidateInfo("");
				initSelectVal(wcsAddress.getBpRoleCde(),"","",wcsAddress.getBpName(),wcsAddress.getAddressTypeCde());
			}
			}
		}
		this.setTransientVar("cityCode", wcsAddress.getCityCde());
		this.setTransientVar("stateCode", wcsAddress.getStateCde());
		this.setTransientVar("wcsAddress", wcsAddress);
		return finish();	
		
	}
	
	//编辑WCS地址信息
	public Object actCustomerInfoWCSEmailEdit(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String emailTypeCde = request("emailTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.id='"+id+"'").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSEmail wcsEmail=new CustomerWCSEmail();
		//读取当事人的姓名
		String roleType = "00003";
		String borName = this.getBpName("BD_WCS_CUSTOMER_ADDRESS_INFO", contractId,caseId, roleType);
		this.setTransientVar("bpName", borName);
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			wcsEmail.setId(map.get("id")+"");
			wcsEmail.setEmailTypeCde(map.get("EMAIL_TYPE_CDE")+"");
			wcsEmail.setContractId(map.get("contract_id")+"");
			wcsEmail.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			wcsEmail.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			wcsEmail.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			wcsEmail.setEmailDetail(map.get("EMAIL_DETAIL")+"");
			wcsEmail.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+wcsEmail.getId()
					+"' and bccpv.EMAIL_TYPE_CDE='"+wcsEmail.getEmailTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						wcsEmail.setValidateInfo("");
						initSelectVal(wcsEmail.getBpRoleCde(),"","",borName,"");
					}else{
						wcsEmail.setValidateInfo(map2.get("is_validate")+"");
						initSelectVal(wcsEmail.getBpRoleCde(),"",wcsEmail.getValidateInfo(),borName,"");
					}
				}
			}else{
				wcsEmail.setValidateInfo("");
				initSelectVal(wcsEmail.getBpRoleCde(),"","",wcsEmail.getBpName(),"");
			}
			}
		} 
		this.setTransientVar("wcsEmail", wcsEmail);
		return finish();	
		
	}
	//编辑WCS电话信息
	public Object actCustomerInfoWCSPhoneEdit(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String id = request("id").stringValue();
		String phoneTypeCde = request("phoneTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		//读取当事人的姓名
		String roleType = "00003";
		String borName = this.getBpName("BD_WCS_CUSTOMER_PHONE_INFO", contractId,caseId, roleType);
		this.setTransientVar("bpName", borName);
		SQL sqlStr = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.id='"+id+"'").end();
		List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
		CustomerWCSPhone phone=new CustomerWCSPhone();
		if(listStr!=null&&listStr.size()>0){
			for(int i=0;i<listStr.size();i++){
			Map map=(Map) listStr.get(i);
			phone.setId(map.get("id")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setCountryCode((String)map.get("COUNTRY_CODE"));
			phone.setAreaCode((String)map.get("AREA_CODE"));
			phone.setOtherPhoneNbr((String)map.get("OTHER_PHONE_NBR"));
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			phone.setMsgSource("WCS");
			SQL sql2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.id='"+phone.getId()
					+"' and bccpv.PHONE_TYPE_CDE='"+phone.getPhoneTypeCde()+"'").end();
			List list2 = JdbcTemplateEx.getInstance().find(sql2);
			if(list2!=null&&list2.size()>0){
				for(int j=0;j<list2.size();j++){
					Map map2=(Map) list2.get(j);
					if("".equals(map2.get("is_validate")+"")||map2.get("is_validate")==null){
						phone.setValidateInfo("");
						initSelectVal(phone.getBpRoleCde(),phone.getPhoneTypeCde(),"",borName,"");
					}else{
						phone.setValidateInfo(map2.get("is_validate")+"");
						initSelectVal(phone.getBpRoleCde(),phone.getPhoneTypeCde(),phone.getValidateInfo(),borName,"");
					}
				}
			}else{
				phone.setValidateInfo("");
				initSelectVal(phone.getBpRoleCde(),phone.getPhoneTypeCde(),"",borName,"");
			}
			}
		}
		this.setTransientVar("phone", phone);
		return finish();	
	}
	//编辑CMS电话有效性
	public Object actCustomerInfoCMSEdit() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String phoneSeq=request("phoneSeq").stringValue();
		String bpId=request("bpId").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		String phoneTypeCde=request("phoneTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
				+"' and bccp.phone_type_cde='"+phoneTypeCde+"' and bccp.phone_seq='"+phoneSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		CustomerCMSPhone phone=new CustomerCMSPhone();
		if(listStr1!=null&&listStr1.size()>0){
			for(int i=0;i<listStr1.size();i++){
			Map map=(Map) listStr1.get(i);
			phone.setContractId(map.get("contract_id")+"");
			phone.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			phone.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			phone.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			phone.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			phone.setPhoneType(map.get("PHONE_TYPE")+"");
			phone.setPhoneNo(map.get("PHONE_NBR")+"");
			phone.setMsgSource(map.get("MSG_SOURCE")+"");
			phone.setPhoneTypeCde(map.get("PHONE_TYPE_CDE")+"");
			phone.setPhoneSeq(map.get("PHONE_SEQ")+"");
			}
		}
		
		
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.phone_type_cde='"+phoneTypeCde+"' and bccpv.phone_seq='"+phoneSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			for(int i=0;i<listStr2.size();i++){
				Map map=(Map) listStr2.get(i);
				phone.setValidateInfo(map.get("is_validate")+"");
				initSelectVal("","",map.get("is_validate")+"","","");
			}
		}else{
			phone.setValidateInfo("");
			initSelectVal("","","","","");
		}
		this.setTransientVar("phone", phone);
		return finish();
	}
	
	//编辑CMS地址有效性
	public Object actCustomerInfoCMSAddressEdit() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String addressSeq=request("addressSeq").stringValue();
		String bpId=request("bpId").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		String addressTypeCde=request("addressTypeCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
				+"' and bccp.address_type_cde='"+addressTypeCde+"' and bccp.address_seq='"+addressSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		CustomerCMSAddress address=new CustomerCMSAddress();
		if(listStr1!=null&&listStr1.size()>0){
			for(int i=0;i<listStr1.size();i++){
			Map map=(Map) listStr1.get(i);
			address.setContractId(map.get("CONTRACT_ID")+"");
			address.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			address.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			address.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			address.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			address.setAddressType(map.get("ADDRESS_TYPE")+"");
			address.setAddressDetail(map.get("ADDRESS_DETAIL")+"");
			address.setPostCode(map.get("POST_CDE")+"");
			address.setMsgSource(map.get("MSG_SOURCE")+"");
			address.setAddressTypeCde(map.get("ADDRESS_TYPE_CDE")+"");
			address.setCityCde(map.get("CITY_CDE")+"");
			address.setCityDsc(map.get("CITY_DSC")+"");
			address.setStateCde(map.get("STATE_CDE")+"");
			address.setStateDsc(map.get("STATE_DSC")+"");
			address.setAddressSeq(map.get("ADDRESS_SEQ")+"");
			}
		}
		
		
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.address_type_cde='"+addressTypeCde+"' and bccpv.address_seq='"+addressSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			for(int i=0;i<listStr2.size();i++){
				Map map=(Map) listStr2.get(i);
				address.setValidateInfo(map.get("is_validate")+"");
				initSelectVal("","",map.get("is_validate")+"","","");
			}
		}else{
			address.setValidateInfo("");
			initSelectVal("","","","","");
		}
		this.setTransientVar("address", address);
		return finish();
	}
	
	//编辑CMS邮件地址有效性
	public Object actCustomerInfoCMSEmailEdit() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String emailSeq=request("emailSeq").stringValue();
		String bpId=request("bpId").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		SQL sqlStr1 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_EMAIL_INFO bccp where bccp.contract_id='"
				+contractId+"' and bccp.business_partner_id='"
				+bpId+"' and bccp.business_partner_role_cde='"+bpRoleCde
			     +"' and bccp.email_seq='"+emailSeq+"'").end();
		List listStr1 = JdbcTemplateEx.getInstance().find(sqlStr1);
		CustomerCMSEmail email=new CustomerCMSEmail();
		if(listStr1!=null&&listStr1.size()>0){
			for(int i=0;i<listStr1.size();i++){
			Map map=(Map) listStr1.get(i);
			email.setContractId(map.get("contract_id")+"");
			email.setBpId(map.get("BUSINESS_PARTNER_ID")+"");
			email.setBpName(map.get("BUSINESS_PARTNER_NAME")+"");
			email.setBpRole(map.get("BUSINESS_PARTNER_ROLE")+"");
			email.setBpRoleCde(map.get("BUSINESS_PARTNER_ROLE_CDE")+"");
			email.setEmailAddress(map.get("EMAIL_ADDRESS")+"");
			email.setMsgSource(map.get("MSG_SOURCE")+"");
			email.setEmailSeq(map.get("EMAIL_SEQ")+"");
			}
		}
		
		
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.email_seq='"+emailSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			for(int i=0;i<listStr2.size();i++){
				Map map=(Map) listStr2.get(i);
				email.setValidateInfo(map.get("is_validate")+"");
				initSelectVal("","",map.get("is_validate")+"","","");
			}
		}else{
			email.setValidateInfo("");
			initSelectVal("","","","","");
		}
		this.setTransientVar("email", email);
		return finish();
	}
	
	
	public Object actCustomerInfoCMSEmailEditSave() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String bpId=request("bpId").stringValue();
		String isValid=request("isValid").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		String emailSeq=request("emailSeq").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.email_seq='"+emailSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			 String sql1 = "update  BD_CMS_CUSTOMER_VALIDATE bccpv set  IS_VALIDATE ='"+isValid+"' where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.email_seq='"+emailSeq
				+"'";
			 JdbcTemplateEx.getInstance().execute(sql1);
		}else{
			 String sql2 = "insert into  BD_CMS_CUSTOMER_VALIDATE (CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,IS_VALIDATE,email_SEQ) " +
			 		"values ('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+isValid+"','"+emailSeq+"') ";
			 JdbcTemplateEx.getInstance().execute(sql2);
		}
		return finish();
	}
	public Object actCustomerInfoCMSEditSave() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String bpId=request("bpId").stringValue();
		String isValid=request("isValid").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		String phoneTypeCde=request("phoneTypeCde").stringValue();
		String phoneSeq=request("phoneSeq").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.phone_type_cde='"+phoneTypeCde+"' and bccpv.phone_seq='"+phoneSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			 String sql1 = "update  BD_CMS_CUSTOMER_VALIDATE bccpv set  IS_VALIDATE ='"+isValid+"' where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.phone_seq='"+phoneSeq
				+"' and bccpv.phone_type_cde='"+phoneTypeCde+"'";
			 JdbcTemplateEx.getInstance().execute(sql1);
		}else{
			 String sql2 = "insert into  BD_CMS_CUSTOMER_VALIDATE (CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,phone_type_cde,IS_VALIDATE,PHONE_SEQ) " +
			 		"values ('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+phoneTypeCde+"','"+isValid+"','"+phoneSeq+"') ";
			 JdbcTemplateEx.getInstance().execute(sql2);
		}
		return finish();
	}
	
	
	public Object actCustomerInfoCMSAddressEditSave() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String bpId=request("bpId").stringValue();
		String isValid=request("isValid").stringValue();
		String bpRoleCde=request("bpRoleCde").stringValue();
		String addressTypeCde=request("addressTypeCde").stringValue();
		String addressSeq=request("addressSeq").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		SQL sqlStr2 = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpv where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.address_type_cde='"+addressTypeCde+"' and bccpv.address_seq='"+addressSeq+"'").end();
		List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
		if(listStr2!=null&&listStr2.size()>0){
			 String sql1 = "update  BD_CMS_CUSTOMER_VALIDATE bccpv set  IS_VALIDATE ='"+isValid+"' where bccpv.contract_id='"
				+contractId+"' and bccpv.business_partner_id='"+bpId+"' and bccpv.business_partner_role_cde='"+bpRoleCde
				+"' and bccpv.address_seq='"+addressSeq
				+"' and bccpv.address_type_cde='"+addressTypeCde+"'";
			 JdbcTemplateEx.getInstance().execute(sql1);
		}else{
			 String sql2 = "insert into  BD_CMS_CUSTOMER_VALIDATE (CONTRACT_ID,BUSINESS_PARTNER_ID,BUSINESS_PARTNER_ROLE_CDE,address_type_cde,IS_VALIDATE,address_SEQ) " +
			 		"values ('"+contractId+"','"+bpId+"','"+bpRoleCde+"','"+addressTypeCde+"','"+isValid+"','"+addressSeq+"') ";
			 JdbcTemplateEx.getInstance().execute(sql2);
		}
		return finish();
	}
	
	
	//保存电话编辑或新增数据
	public Object actCustomerInfoAddSave() throws Exception{
		
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String role=(String) this.getRequest().getParameter("role");
		role=URLDecoder.decode(role,"utf-8"); 
		String idStr=(String) this.getRequest().getParameter("id");
		String name=(String) this.getRequest().getParameter("name");
		name=URLDecoder.decode(name,"utf-8"); 
		String phoneType=(String) this.getRequest().getParameter("phoneType");
		phoneType=URLDecoder.decode(phoneType,"utf-8");
		String areaNo=(String) this.getRequest().getParameter("areaNo");
		areaNo=URLDecoder.decode(areaNo,"utf-8");
		String telphoneNo=(String) this.getRequest().getParameter("telphoneNo");
		telphoneNo=URLDecoder.decode(telphoneNo,"utf-8");
		String otherPhoneNo=(String) this.getRequest().getParameter("otherPhoneNo");
		otherPhoneNo=URLDecoder.decode(otherPhoneNo,"utf-8");
		String isValid=(String) this.getRequest().getParameter("isValid");
		isValid=URLDecoder.decode(isValid,"utf-8");
		String roleDsc=(String) this.getRequest().getParameter("roleDsc");
		roleDsc=URLDecoder.decode(roleDsc,"utf-8");
		roleDsc = roleDsc.trim();
		
		String phoneTypeDsc=(String) this.getRequest().getParameter("phoneTypeDsc");
		phoneTypeDsc=URLDecoder.decode(phoneTypeDsc,"utf-8");
		String countryNo=(String) this.getRequest().getParameter("countryNo");
		countryNo=URLDecoder.decode(countryNo,"utf-8");
		String userId = (String) this.getRequest().getSession().getAttribute("username");
		SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String dateTime=dateformat.format(new Date());
		
		//若idStr为空值则新增，若idStr非空则更新
		if (idStr == null || "".equals(idStr)) {
			int i = roleDsc.indexOf(" ");
			if (i > 0) {
				roleDsc = roleDsc.substring(0, i);
			}

			String sqlStr = "insert into  BD_WCS_CUSTOMER_PHONE_INFO "
					+ "(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID,"
					+ "PHONE_TYPE,PHONE_NBR,PHONE_TYPE_CDE,OTHER_PHONE_NBR,AREA_CODE,COUNTRY_CODE,UPDATED_BY,UPDATE_TIME,CASE_ID) "
					+ "values (SEQ_BD_WCS_CUSTOMER_PHONE_INFO.nextval,'"
					+ name
					+ "','"
					+ role
					+ "','"
					+ roleDsc
					+ "','"
					+ contractId
					+ "','"
					+ phoneTypeDsc
					+ "','"
					+ telphoneNo
					+ "','"
					+ phoneType
					+ "','"
					+ otherPhoneNo
					+ "','"
					+ areaNo
					+ "','"
					+ countryNo
					+ "','"
					+ userId
					+ "','"
					+ dateTime
					+ "','" + caseId + "') ";

			JdbcTemplateEx.getInstance().execute(sqlStr);

			// 获取WCS与合同相关电话信息
			SQL sqlStr4 = SQL
					.begin()
					.sql("select max(bwcpi.id) as id from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.contract_id='"
							+ contractId + "'")
							.sql(" and bwcpi.case_id = ?",caseId).end();
			String id = "";
			List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
			if (listStr4 != null && listStr4.size() > 0) {
				for (int j = 0; j < listStr4.size(); j++) {
					Map map = (Map) listStr4.get(j);
					id = (map.get("id") + "");

				}
			}
			// 存储WCS电话信息有效性
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE "
					+ "(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,PHONE_TYPE_CDE,IS_VALIDATE,CASE_ID) "
					+ "values ('" + id + "','" + role + "','" + contractId
					+ "','" + phoneType + "','" + isValid + "','" + caseId + "') ";

			JdbcTemplateEx.getInstance().execute(sqlStr1);
			return this.actCustomerInfoView();
		} else {
			idStr = URLDecoder.decode(idStr, "utf8");
			int i = roleDsc.indexOf(" ");
			if (i > 0) {
				roleDsc = roleDsc.substring(0, i);
			}

			String sqlStr = "update BD_WCS_CUSTOMER_PHONE_INFO set "
					+ "BUSINESS_PARTNER_NAME='"
					+ name
					+ "',BUSINESS_PARTNER_ROLE_CDE='"
					+ role
					+ "',BUSINESS_PARTNER_ROLE='"
					+ roleDsc
					+ "',CONTRACT_ID='"
					+ contractId
					+ "',"
					+ "PHONE_TYPE='"
					+ phoneTypeDsc
					+ "',PHONE_NBR='"
					+ telphoneNo
					+ "',PHONE_TYPE_CDE='"
					+ phoneType
					+ "',OTHER_PHONE_NBR='"
					+ otherPhoneNo
					+ "',AREA_CODE='"
					+ areaNo
					+ "',COUNTRY_CODE='"
					+ countryNo
					+ "',UPDATED_BY='"
					+ userId
					+ "',UPDATE_TIME='"
					+ dateTime
					+ "' " + " where id=" + idStr;

			JdbcTemplateEx.getInstance().execute(sqlStr);

			// 获取WCS与合同相关电话信息
			SQL sqlStr2 = SQL
					.begin()
					.sql("select PHONE_TYPE_CDE  from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.id="
							+ idStr).end();
			String phoneTypeCde = "";
			List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
			if (listStr2 != null && listStr2.size() > 0) {
				for (int j = 0; j < listStr2.size(); j++) {
					Map map = (Map) listStr2.get(j);
					phoneTypeCde = (map.get("PHONE_TYPE_CDE") + "");

				}
			}
			// 存储WCS电话信息有效性
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE set "
					+ "BUSINESS_PARTNER_ROLE_CDE='" + role + "',CONTRACT_ID='"
					+ contractId + "',PHONE_TYPE_CDE='" + phoneType
					+ "',IS_VALIDATE='" + isValid + "' " + " where id= "
					+ idStr + " and PHONE_TYPE_CDE='" + phoneTypeCde + "'";

			JdbcTemplateEx.getInstance().execute(sqlStr3);
			return this.actCustomerInfoView();
			
		}
	}
	
	//保存地址编辑或新增数据
	public Object actCustomerInfoAddressAddSave() throws Exception{
		
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String role=(String) this.getRequest().getParameter("role");
		role=URLDecoder.decode(role,"utf8"); 
		String idStr=(String) this.getRequest().getParameter("id");
		String name=(String) this.getRequest().getParameter("name");
		name=URLDecoder.decode(name,"utf8"); 
		String addressDetail=(String) this.getRequest().getParameter("addressDetail");
		addressDetail=URLDecoder.decode(addressDetail,"utf8"); 
		String addressType=(String) this.getRequest().getParameter("addressType");
		addressType=URLDecoder.decode(addressType,"utf8");
		String stateName=(String) this.getRequest().getParameter("stateName");
		stateName=URLDecoder.decode(stateName,"utf8");
		String cityName=(String) this.getRequest().getParameter("cityName");
		cityName=URLDecoder.decode(cityName,"utf8");
		String cityCde=(String) this.getRequest().getParameter("cityCde");
		cityCde=URLDecoder.decode(cityCde,"utf8");
		String stateCde=(String) this.getRequest().getParameter("stateCde");
		stateCde=URLDecoder.decode(stateCde,"utf8");
		String postCode=(String) this.getRequest().getParameter("postCode");
		postCode=URLDecoder.decode(postCode,"utf8");
		String isValid=(String) this.getRequest().getParameter("isValid");
		isValid=URLDecoder.decode(isValid,"utf8");
		String roleDsc=(String) this.getRequest().getParameter("roleDsc");
		roleDsc=URLDecoder.decode(roleDsc,"utf8");
		String addressTypeDsc=(String) this.getRequest().getParameter("addressTypeDsc");
		addressTypeDsc=URLDecoder.decode(addressTypeDsc,"utf8");
		postCode = StringUtils.replaceNull(postCode);
		if("00003".equals(role)){
			SQL sqlCase = SQL
					.begin()
					.sql("select ccs.business_partner_nme from cm_case_sum ccs where ccs.contract_id='"
							+ contractId + "'")
					.sql(" and ccs.case_id = ?", caseId).end();
			List caseList = JdbcTemplateEx.getInstance().find(sqlCase);
			if (caseList == null || caseList.size() == 0) {
				name = " ";
			} else {
				Map map = (Map) caseList.get(0);
				name = map.get("business_partner_nme") + "";
			}
		}
		//若idStr为空值则新增，若idStr非空则更新
		if (idStr == null || "".equals(idStr)) {
			int i = roleDsc.indexOf(" ");
			if (i > 0) {
				roleDsc = roleDsc.substring(0, i);
			}
			String userId = (String) this.getRequest().getSession()
					.getAttribute("username");
			SimpleDateFormat dateformat = new SimpleDateFormat(
					"yyyy-MM-dd HH:mm:ss");
			String dateTime = dateformat.format(new Date());

			String sqlStr = "insert into  BD_WCS_CUSTOMER_ADDRESS_INFO "
					+ "(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID,"
					+ "ADDRESS_TYPE,ADDRESS_DETAIL,ADDRESS_TYPE_CDE,STATE_DSC,CITY_DSC,POST_CDE,UPDATED_BY,UPDATE_TIME,STATE_CDE,CITY_CDE,CASE_ID) "
					+ "values (SEQ_WCS_CUSTOMER_ADDRESS_INFO.nextval,'"
					+ name
					+ "','"
					+ role
					+ "','"
					+ roleDsc
					+ "','"
					+ contractId
					+ "','"
					+ addressTypeDsc
					+ "','"
					+ addressDetail
					+ "','"
					+ addressType
					+ "','"
					+ stateName
					+ "','"
					+ cityName
					+ "','"
					+ postCode
					+ "','"
					+ userId
					+ "','"
					+ dateTime
					+ "','"
					+ stateCde
					+ "','"
					+ cityCde
					+ "','"
					+ caseId
					+ "') ";

			JdbcTemplateEx.getInstance().execute(sqlStr);

			// 获取WCS与合同相关地址信息
			SQL sqlStr4 = SQL
					.begin()
					.sql("select max(bwcpi.id) as id from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.contract_id='"
							+ contractId + "'").sql(" and bwcpi.case_id = ?",caseId).end();
			String id = "";
			List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
			if (listStr4 != null && listStr4.size() > 0) {
				for (int j = 0; j < listStr4.size(); j++) {
					Map map = (Map) listStr4.get(j);
					id = (map.get("id") + "");

				}
			}
			// 存储WCS电话信息有效性
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE "
					+ "(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,ADDRESS_TYPE_CDE,IS_VALIDATE,CASE_ID) "
					+ "values ('" + id + "','" + role + "','" + contractId
					+ "','" + addressType + "','" + isValid + "','" + caseId + "') ";

			JdbcTemplateEx.getInstance().execute(sqlStr1);
			return this.actCustomerInfoView();

		}
		else{
			idStr=URLDecoder.decode(idStr,"utf8"); 
			int i=roleDsc.indexOf(" ");
			if(i>0){
				roleDsc=roleDsc.substring(0,i);
			}

			
		
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());

			String sqlStr = "update BD_WCS_CUSTOMER_ADDRESS_INFO set " +
					"BUSINESS_PARTNER_NAME='"+name+"',BUSINESS_PARTNER_ROLE_CDE='"+role+"',BUSINESS_PARTNER_ROLE='"+roleDsc+"',CONTRACT_ID='"+contractId+"'," +
					"ADDRESS_TYPE='"+addressTypeDsc+"',ADDRESS_DETAIL='"+addressDetail+"',ADDRESS_TYPE_CDE='"+addressType+"',POST_CDE='"
					+postCode+"',STATE_DSC='"+stateName+"',STATE_CDE='"+stateCde+"',CITY_DSC='"+cityName+"',CITY_CDE='"+cityCde+"',UPDATED_BY='"+userId+"',UPDATE_TIME='"+dateTime+"' " +
					" where id="+idStr;
			
			JdbcTemplateEx.getInstance().execute(sqlStr);
			
			//获取WCS与合同相关地址信息
			SQL sqlStr2 = SQL.begin().sql("select ADDRESS_TYPE_CDE  from BD_WCS_CUSTOMER_ADDRESS_INFO bwcpi where bwcpi.id="+idStr).end();
			String addressTypeCde="";
			List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
			if(listStr2!=null&&listStr2.size()>0){
				for(int j=0;j<listStr2.size();j++){
				Map map=(Map) listStr2.get(j);
				addressTypeCde=(map.get("ADDRESS_TYPE_CDE")+"");
			
				}
			}
			//存储WCS电话信息有效性
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE set " +
			"BUSINESS_PARTNER_ROLE_CDE='"+role+"',CONTRACT_ID='"+contractId+"',ADDRESS_TYPE_CDE='"+addressTypeCde+"',IS_VALIDATE='"+isValid+"' " +
			" where id= "+idStr+" and ADDRESS_TYPE_CDE='"+addressTypeCde+"'" ;

			JdbcTemplateEx.getInstance().execute(sqlStr3);
			return this.actCustomerInfoView();
			
		}
	}
	
	
	//保存邮箱编辑或新增数据
	public Object actCustomerInfoEmailAddSave() throws Exception{
		
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String role=(String) this.getRequest().getParameter("role");
		role=URLDecoder.decode(role,"utf8"); 
		String idStr=(String) this.getRequest().getParameter("id");
		String name=(String) this.getRequest().getParameter("name");
		name=URLDecoder.decode(name,"utf8"); 
		String emailDetail=(String) this.getRequest().getParameter("emailDetail");
		emailDetail=URLDecoder.decode(emailDetail,"utf8"); 
		
		String isValid=(String) this.getRequest().getParameter("isValid");
		isValid=URLDecoder.decode(isValid,"utf8");
		String roleDsc=(String) this.getRequest().getParameter("roleDsc");
		roleDsc=URLDecoder.decode(roleDsc,"utf8");
		String emailTypeCde="00001";
		if("00003".equals(role)){
			SQL sqlCase = SQL.begin().sql("select ccs.business_partner_nme from cm_case_sum ccs where ccs.contract_id='"+contractId+"'")
					.sql(" and ccs.case_id = ?",caseId).end();
			List caseList = JdbcTemplateEx.getInstance().find(sqlCase);
			if(caseList==null||caseList.size()==0){
				name=" ";
			}else{
			Map map=(Map) caseList.get(0);
			name=map.get("business_partner_nme")+"";
			}
		}
		//若idStr为空值则新增，若idStr非空则更新
		if(idStr==null||"".equals(idStr)){
			int i=roleDsc.indexOf(" ");
			if(i>0){
				roleDsc=roleDsc.substring(0,i);
			}
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());
			
			String sqlStr = "insert into  BD_WCS_CUSTOMER_EMAIL_INFO " +
					"(id,BUSINESS_PARTNER_NAME,BUSINESS_PARTNER_ROLE_CDE,BUSINESS_PARTNER_ROLE,CONTRACT_ID," +
					"EMAIL_DETAIL,EMAIL_TYPE_CDE,UPDATED_BY,UPDATE_TIME,CASE_ID) " +
					"values (SEQ_WCS_CUSTOMER_EMAIL_INFO.nextval,'"+name+"','"+role+"','"+roleDsc+"','"+contractId+
					"','"+emailDetail+"','"+emailTypeCde+"','"+userId+"','"+dateTime+"','"+caseId+"') ";
			
			JdbcTemplateEx.getInstance().execute(sqlStr);
			
			//获取WCS与合同相关邮箱信息
			SQL sqlStr4 = SQL.begin().sql("select max(bwcpi.id) as id from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.contract_id='"+contractId+"'")
					.sql(" and bwcpi.case_id = ?",caseId).end();
			String id="";
			List listStr4 = JdbcTemplateEx.getInstance().find(sqlStr4);
			if(listStr4!=null&&listStr4.size()>0){
				for(int j=0;j<listStr4.size();j++){
				Map map=(Map) listStr4.get(j);
				id=(map.get("id")+"");
			
				}
			}
			//存储WCS邮箱信息有效性
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE " +
			"(id,BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,EMAIL_TYPE_CDE,IS_VALIDATE,CASE_ID) " +
			"values ('"+id+"','"+role+"','"+contractId+"','"+emailTypeCde+"','"+isValid+"','"+caseId+"') ";
	
			JdbcTemplateEx.getInstance().execute(sqlStr1);
			return this.actCustomerInfoView();
		}else{
			idStr=URLDecoder.decode(idStr,"utf8"); 
			int i=roleDsc.indexOf(" ");
			if(i>0){
				roleDsc=roleDsc.substring(0,i);
			}

			
		
			String userId = (String) this.getRequest().getSession().getAttribute("username");
			SimpleDateFormat dateformat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dateTime=dateformat.format(new Date());

			String sqlStr = "update BD_WCS_CUSTOMER_EMAIL_INFO set " +
					"BUSINESS_PARTNER_NAME='"+name+"',BUSINESS_PARTNER_ROLE_CDE='"+role+"',BUSINESS_PARTNER_ROLE='"+roleDsc+"',CONTRACT_ID='"+contractId+"'," +
					"EMAIL_TYPE_CDE='"+emailTypeCde+"',EMAIL_DETAIL='"+emailDetail+"',UPDATED_BY='"+userId+"',UPDATE_TIME='"+dateTime+"' " +
					" where id="+idStr;
			
			JdbcTemplateEx.getInstance().execute(sqlStr);
			
			//获取WCS与合同相关邮箱信息
			SQL sqlStr2 = SQL.begin().sql("select EMAIL_TYPE_CDE  from BD_WCS_CUSTOMER_EMAIL_INFO bwcpi where bwcpi.id="+idStr).end();
			List listStr2 = JdbcTemplateEx.getInstance().find(sqlStr2);
			if(listStr2!=null&&listStr2.size()>0){
				for(int j=0;j<listStr2.size();j++){
				Map map=(Map) listStr2.get(j);
				emailTypeCde=(map.get("EMAIL_TYPE_CDE")+"");
			
				}
			}
			//存储WCS电话信息有效性
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE set " +
			"BUSINESS_PARTNER_ROLE_CDE='"+role+"',CONTRACT_ID='"+contractId+"',EMAIL_TYPE_CDE='"+emailTypeCde+"',IS_VALIDATE='"+isValid+"' " +
			" where id= "+idStr+" and EMAIL_TYPE_CDE='"+emailTypeCde+"'" ;

			JdbcTemplateEx.getInstance().execute(sqlStr3);
			return this.actCustomerInfoView();
			
		}
	}
	public Object actAddrDefaultSet(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		
		//读取当事人的信息
		String roletype = "00003";

		SQL sqlSMS = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccai where bccai.CONTRACT_ID='"+contractId+"' and bccai.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"'").end();
		List addressList = JdbcTemplateEx.getInstance().find(sqlSMS);
		String borName="";
		if(addressList==null||addressList.size()==0){
			borName=" ";
		}else{
		Map map=(Map) addressList.get(0);
		borName=map.get("BUSINESS_PARTNER_NAME")+"";
		}

		
		//读取当事人WCS中维护的信息
		SQL sqlWCS = SQL.begin().sql("select * from BD_WCS_CUSTOMER_ADDRESS_INFO bwcai where bwcai.CONTRACT_ID='"+contractId+"' and bwcai.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' ").end();
		List addressWcs= JdbcTemplateEx.getInstance().find(sqlWCS);
		this.setTransientVar("addressList", addressList);
		this.setTransientVar("borName", borName);
		this.setTransientVar("addressWcs", addressWcs);
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);

		return finish();
	}
	
	//设置默认邮寄地址
	public Object actSMSDefaultSet(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		
		//读取当事人的信息
		String roletype = "00003";
		String phonetype = "00003";
		SQL sqlSMS = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' ").end();
		List mobileList = JdbcTemplateEx.getInstance().find(sqlSMS);
		String borName="";
		if(mobileList==null||mobileList.size()==0){
			borName=" ";
		}else{
		Map map=(Map) mobileList.get(0);
		borName=map.get("BUSINESS_PARTNER_NAME")+"";
		}

		
		//读取当事人WCS中维护的信息
		SQL sqlWCS = SQL.begin().sql("select * from BD_WCS_CUSTOMER_PHONE_INFO bwcpi where bwcpi.CONTRACT_ID='"+contractId+"' and bwcpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bwcpi.PHONE_TYPE_CDE='"+phonetype+"' ").end();
		List mobileWcs= JdbcTemplateEx.getInstance().find(sqlWCS);
		this.setTransientVar("mobileList", mobileList);
		this.setTransientVar("borName", borName);
		this.setTransientVar("mobileWcs", mobileWcs);
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);

		return finish();
	}
	//设置保存默认邮寄地址
	public Object actSMSDefaultSetSave(){
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String phoneNo = request("phoneNo").stringValue();
		this.setTransientVar("contractId", contractId);
		//读取当事人的信息
		String roletype = "00003";
		String phonetype = "00003";
		SQL sqlSMS = SQL.begin().sql("select * from BD_CMS_CUSTOMER_PHONE_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' ")
				.end();
		List mobileList = JdbcTemplateEx.getInstance().find(sqlSMS);
		String borName="";
		if (mobileList == null || mobileList.size() == 0) {
			borName = " ";
		} else {
			Map map = (Map) mobileList.get(0);
			borName = map.get("BUSINESS_PARTNER_NAME") + "";
		}

		
		//导入默认手机号码1.先判断是否已经存在默认手机号码，若存在则更新，若不存在则插入新数据
		SQL defaultSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
				+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' and bccpi.IS_SMS_DEFAULT='Y' ").sql(" and bccpi.case_id = ?",caseId).end();
		List mobileDefaultList = JdbcTemplateEx.getInstance().find(defaultSql);
		if(mobileDefaultList!=null&&mobileDefaultList.size()>0){
			//更新
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE bccpi set " +
			"bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"',bccpi.CONTRACT_ID='"+contractId+"',bccpi.PHONE_TYPE_CDE='"+phonetype +"',bccpi.DEFAUTL_PHONE_NO='"+phoneNo +
			"' where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
				+"' and bccpi.PHONE_TYPE_CDE='"+phonetype+"' and bccpi.IS_SMS_DEFAULT='Y' and bccpi.case_id ='"+caseId+"'" ;

			JdbcTemplateEx.getInstance().execute(sqlStr3);
		}else{
			//导入新数据
			//存储WCS邮箱信息有效性
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE " +
			"(BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,PHONE_TYPE_CDE,IS_SMS_DEFAULT,DEFAUTL_PHONE_NO,CASE_ID) " +
			"values ('"+roletype+"','"+contractId+"','"+phonetype+"','Y','"+phoneNo+"','"+caseId+"') ";

			JdbcTemplateEx.getInstance().execute(sqlStr1);
		}
		
		
	

		return actCustomerInfoView();
	}
	public Object actLoadProvince() throws Exception{
		//this.initSelectStateVal(stateCde);
		//this.initSelectCityVal(stateCde, "");
		String json=initSelectStateVal("");
		this.setTransientVar("ajaxString", json);
		return finish();
	}
	public Object actLoadProvinceByCde() throws Exception{
		String stateCde = request("stateCde").stringValue();
		String json=initSelectStateVal(stateCde);
		this.setTransientVar("ajaxString", json);
		return finish();
	}
	public Object actLoadCityByCde() throws Exception{
		String stateCde = request("stateCde").stringValue();
		String cityCde = request("cityCde").stringValue();
		String json=initSelectCityVal(stateCde,cityCde);
		this.setTransientVar("ajaxString", json);
		return finish();
	}
	public Object actLoadCity() throws Exception{
		String stateCde = request("stateCde").stringValue();
		String json=initSelectCityVal(stateCde,"");
		this.setTransientVar("ajaxString", json);
		return finish();
	}
	/*public Object actAddCityNull() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
	//	String stateCde=(String) this.getRequest().getParameter("stateCde");
		this.setTransientVar("taskId", taskId);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		
		//读取当事人的姓名
		String roletype = "00003";
		SQL sqlbp = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' ").end();
		List bpList = JdbcTemplateEx.getInstance().find(sqlbp);
		String borName="";
		if(bpList==null||bpList.size()==0){
			borName=" ";
		}else{
		Map map=(Map) bpList.get(0);
		borName=map.get("BUSINESS_PARTNER_NAME")+"";
		}
		this.setTransientVar("bpName", borName);
		this.initSelectVal("", "","",borName,"");
		
		this.initSelectStateVal("");
		
		return finish();
	}*/
	//设置保存默认邮寄地址
	public Object actMailingDefaultSetSave() throws Exception{
		String contractId = request("contractId").stringValue();
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String addressdefault=(String) this.getRequest().getParameter("addressdefault");
		addressdefault=URLDecoder.decode(addressdefault,"utf8"); 
		this.setTransientVar("contractId", contractId);
		//读取当事人的信息
		String roletype = "00003";
		String addressType = "00001";
		SQL sqlDefault = SQL.begin().sql("select * from BD_CMS_CUSTOMER_ADDRESS_INFO bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"' and bccpi.ADDRESS_TYPE_CDE='"+addressType+"' ")
				.end();
		List defaultAddressList = JdbcTemplateEx.getInstance().find(sqlDefault);
		String borName="";
		if (defaultAddressList == null || defaultAddressList.size() == 0) {
			borName = " ";
		} else {
			Map map = (Map) defaultAddressList.get(0);
			borName = map.get("BUSINESS_PARTNER_NAME") + "";
		}

		
		//导入默认邮寄地址1.先判断是否已经存在默认邮寄地址，若存在则更新，若不存在则插入新数据
		SQL defaultSql = SQL.begin().sql("select * from BD_CMS_CUSTOMER_VALIDATE bccpi where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
				+"' and bccpi.ADDRESS_TYPE_CDE='"+addressType+"' and bccpi.IS_MAILING_DEFAULT='Y' ").end();
		List addressDefaultList = JdbcTemplateEx.getInstance().find(defaultSql);
		if(addressDefaultList!=null&&addressDefaultList.size()>0){
			//更新
			String sqlStr3 = "update   BD_CMS_CUSTOMER_VALIDATE bccpi set " +
			"bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype+"',bccpi.CONTRACT_ID='"+contractId+"',bccpi.ADDRESS_TYPE_CDE='"+addressType +"',bccpi.DEFAUTL_ADDRESS_DETAIL='"+addressdefault +
			"' where bccpi.CONTRACT_ID='"+contractId+"' and bccpi.BUSINESS_PARTNER_ROLE_CDE='"+roletype
				+"' and bccpi.ADDRESS_TYPE_CDE='"+addressType+"' and bccpi.IS_MAILING_DEFAULT='Y' and bccpi.case_id ='"+caseId+"'" ;

			JdbcTemplateEx.getInstance().execute(sqlStr3);
		}else{
			//导入新数据
			//存储WCS邮箱信息有效性
			String sqlStr1 = "insert into  BD_CMS_CUSTOMER_VALIDATE " +
			"(BUSINESS_PARTNER_ROLE_CDE,CONTRACT_ID,ADDRESS_TYPE_CDE,IS_MAILING_DEFAULT,DEFAUTL_ADDRESS_DETAIL,CASE_ID) " +
			"values ('"+roletype+"','"+contractId+"','"+addressType+"','Y','"+addressdefault+"','"+caseId+"') ";

			JdbcTemplateEx.getInstance().execute(sqlStr1);
		}
		
		
	

		return actCustomerInfoView();
	}
	
	
	public void initSelectVal(String role ,String phoneType,String isValid,String borName,String addressType){
		List roleMapList=new ArrayList();		
		//PBOC 贷款人角色录入
			Map roleMap = new HashMap();
			roleMap.put("id", "00003");
			roleMap.put("value","Borrower"+" "+borName);
			if("00003".equals(role)){
				roleMap.put("selected","selected");
			}else{
			roleMap.put("selected","");
			}
			roleMapList.add(roleMap);
			Map roleMap1 = new HashMap();
			roleMap1.put("id", "00004");
			roleMap1.put("value","Co.Borrower");
			if("00004".equals(role)){
				roleMap1.put("selected","selected");
			}else{
				roleMap1.put("selected","");
			}
			roleMapList.add(roleMap1);
			Map roleMap2 = new HashMap();
			roleMap2.put("id", "00005");
			roleMap2.put("value","Guarantor");
			if("00005".equals(role)){
				roleMap2.put("selected","selected");
			}else{
				roleMap2.put("selected","");
			}
			roleMapList.add(roleMap2);
			
			Map roleMap3 = new HashMap();
			roleMap3.put("id", "00000");
			roleMap3.put("value","others");
			if("00000".equals(role)){
				roleMap3.put("selected","selected");
			}else{
				roleMap3.put("selected","");
			}
			roleMapList.add(roleMap3);
			
			setTransientVar("roleList", roleMapList);		
		//电话类型录入
			List idTypeMapList=new ArrayList();
			Map idTypeMap = new HashMap();
			idTypeMap.put("id", "00001");
			idTypeMap.put("value","单位电话 Office Phone");
			if("00001".equals(phoneType)){
				idTypeMap.put("selected","selected");
			}else{
				idTypeMap.put("selected","");
			}
			idTypeMapList.add(idTypeMap);
			Map idTypeMap1 = new HashMap();
			idTypeMap1.put("id", "00002");
			idTypeMap1.put("value","家庭电话 Family Phone");
			if("00002".equals(phoneType)){
				idTypeMap1.put("selected","selected");
			}else{
				idTypeMap1.put("selected","");
			}
			idTypeMapList.add(idTypeMap1);
			Map idTypeMap2 = new HashMap();
			idTypeMap2.put("id", "00003");
			idTypeMap2.put("value","手机 Mobile Phone");
			if("00003".equals(phoneType)){
				idTypeMap2.put("selected","selected");
			}else{
				idTypeMap2.put("selected","");
			}
			idTypeMapList.add(idTypeMap2);
			Map idTypeMap3 = new HashMap();
			idTypeMap3.put("id", "00004");
			idTypeMap3.put("value","传真 Fax");
			if("00004".equals(phoneType)){
				idTypeMap3.put("selected","selected");
			}else{
				idTypeMap3.put("selected","");
			}
			idTypeMapList.add(idTypeMap3);
			Map idTypeMap4 = new HashMap();
			idTypeMap4.put("id", "00005");
			idTypeMap4.put("value","白天电话 Day Time Phone");
			if("00005".equals(phoneType)){
				idTypeMap4.put("selected","selected");
			}else{
				idTypeMap4.put("selected","");
			}
			idTypeMapList.add(idTypeMap4);
			Map idTypeMap5 = new HashMap();
			idTypeMap5.put("id", "00007");
			idTypeMap5.put("value","传真 Fax (Settlements)");
			if("00007".equals(phoneType)){
				idTypeMap5.put("selected","selected");
			}else{
				idTypeMap5.put("selected","");
			}
			
			Map idTypeMap6 = new HashMap();
			idTypeMap6.put("id", "00008");
			idTypeMap6.put("value","Collection");
			if("00008".equals(phoneType)){
				idTypeMap6.put("selected","selected");
			}else{
				idTypeMap6.put("selected","");
			}
			
			idTypeMapList.add(idTypeMap6);
			Map idTypeMap7 = new HashMap();
			idTypeMap7.put("id", "00009");
			idTypeMap7.put("value","其他联系电话 Other Phone");
			if("00009".equals(phoneType)){
				idTypeMap7.put("selected","selected");
			}else{
				idTypeMap7.put("selected","");
			}
			idTypeMapList.add(idTypeMap7);
			setTransientVar("phoneTypeList", idTypeMapList);
			//地址类型录入
			List addressTypeMapList=new ArrayList();
			Map addressTypeMap = new HashMap();
			addressTypeMap.put("id", "00001");
			addressTypeMap.put("value","邮寄地址 Mailing");
			if("00001".equals(addressType)){
				addressTypeMap.put("selected","selected");
			}else{
				addressTypeMap.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap);
			Map addressTypeMap1 = new HashMap();
			addressTypeMap1.put("id", "00002");
			addressTypeMap1.put("value","家庭地址 Home");
			if("00002".equals(addressType)){
				addressTypeMap1.put("selected","selected");
			}else{
				addressTypeMap1.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap1);
			Map addressTypeMap2 = new HashMap();
			addressTypeMap2.put("id", "00003");
			addressTypeMap2.put("value","办公室地址 Office");
			if("00003".equals(addressType)){
				addressTypeMap2.put("selected","selected");
			}else{
				addressTypeMap2.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap2);
			Map addressTypeMap3 = new HashMap();
			addressTypeMap3.put("id", "00004");
			addressTypeMap3.put("value","会计师地址 Account Address");
			if("00004".equals(addressType)){
				addressTypeMap3.put("selected","selected");
			}else{
				addressTypeMap3.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap3);
			Map addressTypeMap4 = new HashMap();
			addressTypeMap4.put("id", "00005");
			addressTypeMap4.put("value","电传地址 SWIFT");
			if("00005".equals(addressType)){
				addressTypeMap4.put("selected","selected");
			}else{
				addressTypeMap4.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap4);
			Map addressTypeMap5 = new HashMap();
			addressTypeMap5.put("id", "00006");
			addressTypeMap5.put("value","户口地址 Hukou");
			if("00006".equals(addressType)){
				addressTypeMap5.put("selected","selected");
			}else{
				addressTypeMap5.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap5);
			Map addressTypeMap6 = new HashMap();
			addressTypeMap6.put("id", "00007");
			addressTypeMap6.put("value","其他 Other");
			if("00007".equals(addressType)){
				addressTypeMap6.put("selected","selected");
			}else{
				addressTypeMap6.put("selected","");
			}
			addressTypeMapList.add(addressTypeMap6);
			setTransientVar("addressTypeList", addressTypeMapList);
			//信息有效类型录入
			List validList=new ArrayList();
			Map validTypeMap = new HashMap();
			validTypeMap.put("id", "Y");
			validTypeMap.put("value","Y");
			if("Y".equals(isValid)){
				validTypeMap.put("selected","selected");
			}else{
				validTypeMap.put("selected","");
			}
			validList.add(validTypeMap);
			Map validTypeMap1 = new HashMap();
			validTypeMap1.put("id", "N");
			validTypeMap1.put("value","N");
			if("N".equals(isValid)){
				validTypeMap1.put("selected","selected");
			}else{
				validTypeMap1.put("selected","");
			}
			validList.add(validTypeMap1);
			setTransientVar("validList", validList);
	}
	//初始化省份
	public String initSelectStateVal(String stateCde){
		SQL stateSql = SQL.begin().sql("select state_cde,state_nme,f_getFirstOrFullSpell(state_nme) PY from state_code order by f_getFirstOrFullSpell(state_nme) ").end();
		List stateList = JdbcTemplateEx.getInstance().find(stateSql);
		String json = "[";
		if(stateList!=null&&stateList.size()>0){
			for(int i=0;i<stateList.size();i++){
				Map map=(Map) stateList.get(i);
				  if(i == 0){
						if(stateCde.equals(map.get("state_cde"))){
							json += "{selected:'selected',stateCde:'"+map.get("state_cde")+"',py:'"+map.get("PY")+"',stateNme:'"+map.get("state_nme")+"'}";
						}else{
							json += "{selected:'',stateCde:'"+map.get("state_cde")+"',py:'"+map.get("PY")+"',stateNme:'"+map.get("state_nme")+"'}";
						}
				  }else{
					  if(stateCde.equals(map.get("state_cde"))){
					    json += ",{selected:'selected',stateCde:'"+map.get("state_cde")+"',py:'"+map.get("PY")+"',stateNme:'"+map.get("state_nme")+"'}";
					  }else{
						  json += ",{selected:'',stateCde:'"+map.get("state_cde")+"',py:'"+map.get("PY")+"',stateNme:'"+map.get("state_nme")+"'}"; 
					  }
			 }
			}
		}
		json += "]";
		return json;
		
	}
	//初始化城市
	public String initSelectCityVal(String stateCde,String cityCde){
		SQL citySql = SQL.begin().sql("select city_cde, city_nme,f_getFirstOrFullSpell(city_nme) PY from city_code cc where cc.state_cde= "+stateCde).end();
		List cityList = JdbcTemplateEx.getInstance().find(citySql);
		String json = "[";
		if(cityList!=null&&cityList.size()>0){
			for(int i=0;i<cityList.size();i++){
				Map map=(Map) cityList.get(i);
				  if(i == 0){
					  if(cityCde.equals(map.get("city_cde"))){
					    json += "{selected:'selected',cityCde:'"+map.get("city_cde")+"',py:'"+map.get("PY")+"',cityNme:'"+map.get("city_nme")+"'}";
					  }else{
						  json += "{selected:'',cityCde:'"+map.get("city_cde")+"',py:'"+map.get("PY")+"',cityNme:'"+map.get("city_nme")+"'}";  
					  }
				  }else{
					  if(cityCde.equals(map.get("city_cde"))){
					    json += ",{selected:'selected',cityCde:'"+map.get("city_cde")+"',py:'"+map.get("PY")+"',cityNme:'"+map.get("city_nme")+"'}";
					  }else{
						 json += ",{selected:'',cityCde:'"+map.get("city_cde")+"',py:'"+map.get("PY")+"',cityNme:'"+map.get("city_nme")+"'}";
					  }
			 }
			}
		}
		json += "]";
		return json;
	}
	
	private String getBpName(String tableName,String contractId,String caseId,String roleType){
		SQL sqlbp = SQL.begin().sql("select * from ").sql(tableName)
				.sql("  bccpi where bccpi.CONTRACT_ID='").sql(contractId)
				.sql("' and bccpi.BUSINESS_PARTNER_ROLE_CDE='").sql(roleType)
				.sql("' ").sql(" and bccpi.case_id = ?", caseId).end();
		List bpList = JdbcTemplateEx.getInstance().find(sqlbp);
		String borName = "";
		if (bpList == null || bpList.size() == 0) {
			borName = " ";
		} else {
			Map map = (Map) bpList.get(0);
			borName = map.get("BUSINESS_PARTNER_NAME") + "";
		}
		return borName;
	}

}
