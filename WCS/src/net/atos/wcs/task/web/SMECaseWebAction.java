package net.atos.wcs.task.web;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.app.task.service.CaseService;
import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.docexport.SMEContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.cms.GacContract;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.payment.DDPaymentInfoStr;
import net.atos.wcs.entity.phone.SMEAddress;
import net.atos.wcs.entity.phone.SMEEmployer;
import net.atos.wcs.entity.phone.SMEIndividual;
import net.atos.wcs.entity.phone.SMEPhone;
import net.atos.wcs.entity.phone.SMEUrgentContactPerson;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.sms.CaseSumSms;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;
import net.atos.wcs.entity.tabPage.TabPage;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoff.WriteoffsHis;
import net.atos.wcs.operateTab.OperateLinkHandler;
import net.atos.wcs.operateTab.TabPageLinkHandler;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.helper.TaskHelper;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.Position;
import workbench.functions.content.services.ContentManager;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;



public class SMECaseWebAction extends DaoWebAction{
    private final static Map MAP_WRITE_OFF_FLAG_2_DSC = new HashMap(){{
    	put("Y","已核销");
    	put("W","待核销");
    	put("B","正在申请核销");
    	put("E","CMS核销不通过");
      }}; 
	
      private final static Map MAP_REPOSSESSION_FLAG_2_DSC = new HashMap(){{
      	put("N","未收车");
      	put("Y","已收车");
      	put("P","已放车");
        }};
      
	public Object actViewCaseInfo(){
		this.setTransientVar("MAP_WRITE_OFF_FLAG_2_DSC", MAP_WRITE_OFF_FLAG_2_DSC);
		this.setTransientVar("MAP_REPOSSESSION_FLAG_2_DSC", MAP_REPOSSESSION_FLAG_2_DSC);
		
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String taskId = request("taskId").stringValue();
		CaseSumNew caseMain = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		//根据caseid和合同号查询汇总信息
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
				.sql(" and contractNo=?",contractNo).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
		this.setTransientVar("caseMain", caseMain);
		this.setTransientVar("caseSum", caseSum);
		this.setTransientVar("contractNo", caseSum.getContractNo());
		String contractId=caseSum.getContractId().toString();
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractId", contractId);
		String currRentalId=caseSum.getCurrRentalId()==null?"":(caseSum.getCurrRentalId()+"");
		// parallel task
		SqlBuilder tasklistbuilder= SQL.begin().sql("select task_category_name taskCategory,p.position_name position,user_id userid from th_ru_task task,sm_position p where case_id=? and task.position_id=p.position_id", caseId)
					.sql(" and task.closed_time is null");
		if(taskId != null && !"".equals(taskId)){
			tasklistbuilder.sql(" and task.task_Id!=?",taskId);
		}
		List<?> taskList = JdbcTemplateEx.getInstance().find(tasklistbuilder.end());
		this.setTransientVar("taskList", taskList);

		this.setTransientVar("parallelCount", taskList.size());
		//outsourcing flag
		String outsourcingFlag = CaseService.getInstance().getOutsourceFlag(caseId);
		this.setTransientVar("outsourcingFlag", outsourcingFlag);
		
		//GAC_CONTRACT_COMPAY?
		GacContract contract = (GacContract)HibernateTemplateEx.getInstance().get(GacContract.class, caseSum.getContractId());
		String applicationNumber = contract.getProposalNbr();
		//-----------------SME客户START
		//基本信息APP_APPLICATION_VW
		SQL hqlGeneral = SQL.begin().sql("SELECT APPLICATION_NUMBER, FINANCIAL_ADVISOR, APP_TYPE, PROVINCE, CITY, DEALER, SHOWROOM FROM APP_APPLICATION_VW WHERE APPLICATION_NUMBER = ?",applicationNumber).end();
		List<?> objGeneral = JdbcTemplateEx.getInstance().find(hqlGeneral);
		this.setTransientVar("objGeneral", objGeneral);
		
		SQL sqlContactSum = SQL.begin().sql("select count(*) as contractSum, sum(case when overdue_dd > 0 then 1 else 0 end ) as notOverdue from cm_contract_sum where case_id=?", caseId).end();
		Map<?, ?> contractMap = JdbcTemplateEx.getInstance().findFirst(sqlContactSum);
		this.setTransientVar("contractSum", contractMap.get("contractSum"));
		this.setTransientVar("notOverdue",  contractMap.get("notOverdue"));
		
		//借款人信息
		SQL hqlbCompanyAddress = SQL.begin().sql(" select company.application_number, company.identification_code, company.registration_no,")
				.sql(" company.business_licence_exp_date,company.company_name_chinese,")
				.sql(" company.parent_company,company.industry_type,company.representative_name,")
				.sql(" company.establishied_in,")
				.sql(" company.representative_id_card,company.unified_credit_id,")
				.sql(" company.national_tax_id,company.local_tax_id,")
				.sql(" address.applicant_name,address.address,address.province,address.city,address.property_type ")
				.sql(" from app_b_company_vw company left join app_b_address_vw address")
				.sql(" on company.application_number = address.application_number")
				.sql(" WHERE company.application_number = ?",applicationNumber).end();
		List<?> bcompanyAddress = JdbcTemplateEx.getInstance().find(hqlbCompanyAddress);
		this.setTransientVar("bcompanyAddress", bcompanyAddress);
		SQL hqlbPhones = SQL.begin().sql(" select application_number, identification_code, applicant_name, address_code, phone_seq_id, phone_number, phone_type from app_b_address_ph_vw")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bPhones = JdbcTemplateEx.getInstance().find(hqlbPhones);
		List<SMEPhone> bphoneList = new ArrayList<SMEPhone>();
		if (bPhones != null && bPhones.size() > 0) {
			for (int i = 0; i < bPhones.size(); i++) {
				Map map = (Map) bPhones.get(i);
				SMEPhone phone = new SMEPhone();
				phone.setApplication_number(map.get("application_number")+"");
				phone.setIdentification_code(map.get("identification_code")+"");
				phone.setApplicant_name(map.get("applicant_name")+"");
				phone.setAddress_code(map.get("address_code")+"");
				phone.setPhone_seq_id(map.get("phone_seq_id")+"");
				phone.setPhone_number(map.get("phone_number")+"");
				phone.setPhone_type(map.get("phone_type")+"");
				if(!bphoneList.contains(phone)){
					bphoneList.add(phone);
				}
			}
		}
		this.setTransientVar("bPhones", bphoneList);
		/**
		SQL hqlbBank = SQL.begin().sql(" select application_number, identification_code, applicant_name, line_id, bank_name, account_name, account_type, account_number, direct_debit from app_b_bank_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bBanks = JdbcTemplateEx.getInstance().find(hqlbBank);
		this.setTransientVar("bBanks", bBanks);
		**/
		/*SQL hqlbAccountants = SQL.begin().sql(" select application_number, identification_code, applicant_name, line_id, accountant_name, phone from app_b_accountant_ref_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bAccountants = JdbcTemplateEx.getInstance().find(hqlbAccountants);
		this.setTransientVar("bAccountants", bAccountants);*/
		SQL hqlbPersonnals = SQL.begin().sql(" select  application_number, identification_code, applicant_name, line_id, name, address, land_phone, relationship, mobile from app_b_personnal_ref_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> bPersonnals = JdbcTemplateEx.getInstance().find(hqlbPersonnals);
		List<SMEUrgentContactPerson> bPersonnalList = new ArrayList<SMEUrgentContactPerson>();
		if (bPersonnals != null && bPersonnals.size() > 0) {
			for (int i = 0; i < bPersonnals.size(); i++) {
				Map map = (Map) bPersonnals.get(i);
				SMEUrgentContactPerson urgentContactPerson = new SMEUrgentContactPerson();
				urgentContactPerson.setApplication_number(map.get("application_number")+"");
				urgentContactPerson.setIdentification_code(map.get("identification_code")+"");
				urgentContactPerson.setApplicant_name(map.get("applicant_name")+"");
				urgentContactPerson.setLine_id(map.get("line_id")+"");
				urgentContactPerson.setName(map.get("name")+"");
				urgentContactPerson.setAddress((String) (map.get("address")==null?" ":map.get("address")));
				urgentContactPerson.setLand_phone( (String) (map.get("land_phone")==null?" ":map.get("land_phone")));
				urgentContactPerson.setRelationship(map.get("relationship")+"");
				urgentContactPerson.setMobile(map.get("mobile")+"");
				if(!bPersonnalList.contains(urgentContactPerson)){
					bPersonnalList.add(urgentContactPerson);
				}
			}
		}
		this.setTransientVar("bPersonnals", bPersonnalList);
		
		//担保人信息
		SQL hqlgIndividuals = SQL.begin().sql("select case when appt.applicant_type='C' and appt.main_applicant is null then 'C' when appt.guarantor_type ='I' then 'I' end as ttype, agi.application_number, agi.identification_code, name_chinese, date_of_birth, relationship, id_card_type, gender, id_card_expiry_date, permanent_id_card, house_owner, occupation, id_number from app_g_individual_vw agi left join APPLICANT_TYPE appt on appt.application_number =agi.application_number and appt.identification_code= agi.identification_code ")
				.sql(" WHERE agi.application_number = ?",applicationNumber).end();
		List<?> gIndividuals = JdbcTemplateEx.getInstance().find(hqlgIndividuals);
		List<SMEIndividual> gIndividualList = new ArrayList<SMEIndividual>();
		if (gIndividuals != null && gIndividuals.size() > 0) {
			for (int i = 0; i < gIndividuals.size(); i++) {
				Map map = (Map) gIndividuals.get(i);
				SMEIndividual individual = new SMEIndividual();
				individual.setApplication_number(map.get("application_number")==null?"":map.get("application_number").toString());
				individual.setIdentification_code(map.get("identification_code")==null?"":map.get("identification_code").toString());
				individual.setName_chinese(map.get("name_chinese")==null?"":map.get("name_chinese").toString());
				individual.setDate_of_birth(map.get("date_of_birth")==null?null:(Date)map.get("date_of_birth"));
				individual.setRelationship(map.get("relationship")==null?"":map.get("relationship").toString());
				individual.setId_card_type(map.get("id_card_type")==null?"":map.get("id_card_type").toString());
				individual.setGender(map.get("gender")==null?"":map.get("gender").toString());
				individual.setId_card_expiry_date(map.get("id_card_expiry_date")==null?null:(Date)map.get("id_card_expiry_date"));
				individual.setPermanent_id_card(map.get("permanent_id_card")==null?"":map.get("permanent_id_card").toString());
				individual.setHouse_owner(map.get("house_owner")==null?"":map.get("house_owner").toString());
				individual.setOccupation(map.get("occupation")==null?"":map.get("occupation").toString());
				individual.setId_number(map.get("id_number")==null?"":map.get("id_number").toString());
				individual.setTtype(map.get("ttype")==null?"":map.get("ttype").toString());
				if(!gIndividualList.contains(individual)){
					gIndividualList.add(individual);
				}
			}
		}
		gIndividuals.clear();
		this.setTransientVar("gIndividuals", gIndividualList);
		Map<String,Integer> gSize = new HashMap();
		Map<String,Integer> gcSize = new HashMap();
		
		SQL hqlgAddresses = SQL.begin().sql(" select applicant_name, application_number, identification_code, applicant_name, address_code, address, province, city, property_type from app_g_address_vw")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gAddresses = JdbcTemplateEx.getInstance().find(hqlgAddresses);
		Map<String ,List<SMEAddress>> gAddresssMap = new HashMap();
		//List<SMEAddress> gAddressesList = new ArrayList<SMEAddress>();
		if (gAddresses != null && gAddresses.size() > 0) {
			for (int i = 0; i < gAddresses.size(); i++) {
				Map map = (Map) gAddresses.get(i);
				SMEAddress address = new SMEAddress();
				address.setApplicant_name(  map.get("applicant_name")==null?"":map.get("applicant_name").toString());
				address.setApplication_number(map.get("application_number")==null?"":map.get("application_number").toString());
				address.setIdentification_code(map.get("identification_code")==null?"":map.get("identification_code").toString());
				address.setAddress_code(map.get("address_code")==null?"":map.get("address_code").toString());
				address.setAddress(map.get("address")==null?"":map.get("address").toString());
				address.setProvince(map.get("province")==null?"":map.get("province").toString());
				address.setCity(map.get("city")==null?"":map.get("city").toString());
				address.setProperty_type(map.get("property_type")==null?"":map.get("property_type").toString());
				String key =  address.getApplication_number()+"_" +address.getIdentification_code();
				List<SMEAddress> gAddressesList = gAddresssMap.get(key);
				if(gAddressesList==null){
					gAddressesList = new ArrayList<SMEAddress>();
					gAddresssMap.put(key, gAddressesList);
				}
				if(!gAddressesList.contains(address)){
					gSize.put(key, gSize.get(key)==null?1: gSize.get(key)+1);
					gcSize.put(key, gcSize.get(key)==null?1: gcSize.get(key)+1);
					gAddressesList.add(address);
				}
			}
		}
		gAddresses.clear();
		this.setTransientVar("gAddresssMap", gAddresssMap);
		SQL hqlgPhones = SQL.begin().sql(" select application_number, identification_code, applicant_name, address_code, phone_seq_id, phone_number, phone_type from app_g_address_ph_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gPhones = JdbcTemplateEx.getInstance().find(hqlgPhones);
		Map<String,List<SMEPhone>> gPhonesMap = new HashMap();
		//List<SMEPhone> gPhoneList = new ArrayList<SMEPhone>();
		if (gPhones != null && gPhones.size() > 0) {
			for (int i = 0; i < gPhones.size(); i++) {
				Map map = (Map) gPhones.get(i);
				SMEPhone phone = new SMEPhone();
				phone.setApplication_number(map.get("application_number")==null?"":map.get("application_number").toString());
				phone.setIdentification_code(map.get("identification_code")==null?"":map.get("identification_code").toString());
				phone.setApplicant_name(map.get("applicant_name")==null?"":map.get("applicant_name").toString());
				phone.setAddress_code(map.get("address_code")==null?"":map.get("address_code").toString());
				phone.setPhone_seq_id(map.get("phone_seq_id")==null?"":map.get("phone_seq_id").toString());
				phone.setPhone_number(map.get("phone_number")==null?"":map.get("phone_number").toString());
				phone.setPhone_type(map.get("phone_type")==null?"":map.get("phone_type").toString());
				String key = phone.getApplication_number()+"_" +phone.getIdentification_code();
				List<SMEPhone> gPhoneList  = gPhonesMap.get(key);
				if(gPhoneList==null){
					 gPhoneList = new ArrayList<SMEPhone>();
					 gPhonesMap.put(key, gPhoneList);
				}
				if(!gPhoneList.contains(phone)){
					gSize.put(key, gSize.get(key)==null?1: gSize.get(key)+1);
					gcSize.put(key, gcSize.get(key)==null?1: gcSize.get(key)+1);
					gPhoneList.add(phone);
				}
			}
		}
		gPhones.clear();
		this.setTransientVar("gPhonesMap", gPhonesMap);
		
		SQL hqlgEmployers = SQL.begin().sql(" select application_number, identification_code, applicant_name, employee_line_id, company_name, phone_number, address, position, city from app_g_employer_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gEmployers = JdbcTemplateEx.getInstance().find(hqlgEmployers);
		Map<String,List<SMEEmployer>>gEmployersMap = new HashMap();
		if (gEmployers != null && gEmployers.size() > 0) {
			for (int i = 0; i < gEmployers.size(); i++) {
				Map map = (Map) gEmployers.get(i);
				SMEEmployer e = new SMEEmployer();
				e.setApplication_number(map.get("application_number")==null?"":map.get("application_number").toString());
				e.setIdentification_code(map.get("identification_code")==null?"":map.get("identification_code").toString());
				e.setApplicant_name(map.get("applicant_name")==null?"":map.get("applicant_name").toString());
				e.setEmployee_line_id(map.get("employee_line_id")==null?"":map.get("employee_line_id").toString());
				e.setCompany_name(map.get("company_name")==null?"":map.get("company_name").toString());
				e.setCity(map.get("city")==null?"":map.get("city").toString());
				e.setPhone_number(map.get("phone_number")==null?"":map.get("phone_number").toString());
				e.setAddress(map.get("address")==null?"":map.get("address").toString());
				e.setPosition(map.get("position")==null?"":map.get("position").toString());
				String key = e.getApplication_number()+"_" +e.getIdentification_code();
				List<SMEEmployer> gEList  = gEmployersMap.get(key);
				if(gEList==null){
					gEList = new ArrayList<SMEEmployer>();
					gEmployersMap.put(key, gEList);
				}
				if(!gEList.contains(e)){
					gSize.put(key, gSize.get(key)==null?1: gSize.get(key)+1);
					gEList.add(e);
				}
			}
		}
		gEmployers.clear();
		this.setTransientVar("gEmployersMap", gEmployersMap);
		
		SQL hqlgPersonnals = SQL.begin().sql(" select applicant_name, application_number, identification_code, applicant_name, line_id, name, relationship, mobile from app_g_personnal_ref_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> gPersonnals = JdbcTemplateEx.getInstance().find(hqlgPersonnals);
		Map<String ,List<SMEUrgentContactPerson> > gPersonnalsMap = new HashMap();
	//	List<SMEUrgentContactPerson> gPersonnalList = new ArrayList<SMEUrgentContactPerson>();
		if (gPersonnals != null && gPersonnals.size() > 0) {
			for (int i = 0; i < gPersonnals.size(); i++) {
				Map map = (Map) gPersonnals.get(i);
				SMEUrgentContactPerson urgentContactPerson = new SMEUrgentContactPerson();
				urgentContactPerson.setApplicant_name(map.get("applicant_name")==null?"":map.get("applicant_name").toString());
				urgentContactPerson.setApplication_number(map.get("application_number")==null?"":map.get("application_number").toString());
				urgentContactPerson.setIdentification_code(map.get("identification_code")==null?"":map.get("identification_code").toString());
				urgentContactPerson.setApplicant_name(map.get("applicant_name")==null?"":map.get("applicant_name").toString());
				urgentContactPerson.setLine_id(map.get("line_id")==null?"":map.get("line_id").toString());
				urgentContactPerson.setName(map.get("name")==null?"":map.get("name").toString());
				urgentContactPerson.setRelationship(map.get("relationship")==null?"":map.get("relationship").toString());
				urgentContactPerson.setMobile(map.get("mobile")==null?"":map.get("mobile").toString());
				String key =  urgentContactPerson.getApplication_number()+"_" +urgentContactPerson.getIdentification_code();
				List<SMEUrgentContactPerson> gPersonnalList =  gPersonnalsMap.get(key);
				if(gPersonnalList==null){
					gPersonnalList = new ArrayList<SMEUrgentContactPerson>();
					gPersonnalsMap.put(key, gPersonnalList);
				}
				if(!gPersonnalList.contains(urgentContactPerson)){
					gSize.put(key, gSize.get(key)==null?1: gSize.get(key)+1);
					gcSize.put(key, gcSize.get(key)==null?1: gcSize.get(key)+1);
					gPersonnalList.add(urgentContactPerson);
				}
			}
		}
		gPersonnals.clear();
		this.setTransientVar("gPersonnalsMap", gPersonnalsMap);
		this.setTransientVar("gSize", gSize);
		this.setTransientVar("gcSize", gcSize);
		SQL csql = SQL.begin().sql("select t.name,t.application_number||'_'||t.identification_code as id ,'G' as ttype  from APPLICANT_TYPE t where t.guarantor_type ='C' and t.application_number = ? ",applicationNumber)
				              .sql(" union select t.name,t.application_number||'_'||t.identification_code as id ,'C' as ttype from APPLICANT_TYPE t where t.applicant_type='C' and t.main_applicant is null and t.application_number = ?",applicationNumber).end();
		List<?> compList = JdbcTemplateEx.getInstance().find(csql);
		this.setTransientVar("compList", compList);
		
		//资产和金融条款
		SQL hqlAssetFinancialTerms = SQL.begin().sql(" select application_number, identification_code, asset_condition, make_manufacturer, model, vin_number, product_group, product_type, term_month, vehicle_price, down_payment_pct from app_asset_financial_terms_vw ")
				.sql(" WHERE application_number = ?",applicationNumber).end();
		List<?> assetFinancialTerms = JdbcTemplateEx.getInstance().find(hqlAssetFinancialTerms);
		this.setTransientVar("assetFinancialTerms",assetFinancialTerms);
		
		//-----------------SME客户END
		
		SQL sqlIntRate = SQL.begin()
				.sql("select actual_rte ir from FINANCIAL_AGREEMENT ")
				.sql("where contract_id=?", caseSum.getContractId()).end();
		Map<String, Object> irfm = JdbcTemplateEx.getInstance().findFirst(
				sqlIntRate);
		this.setTransientVar("creditRate",irfm==null?"": irfm.get("ir"));
		
		// 还款账号信息
		SQL sqlAccount = SQL
				.begin()
				.sql("select * from (select bm.business_partner_nme pname, bb.account_nbr accountNbr,bb.execution_dte executeDte,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_primary_id) as bank ,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_secondary_id) as branch ")
				.sql(",row_number() over(partition by account_nbr order by bb.execution_dte desc) my_rank ")
				.sql("from cm_contract_sum ccs ")
				.sql("inner join bp_main bm on ccs.business_partner_id=bm.business_partner_id ")
				.sql("left join bp_bank bb on ccs.business_partner_id=bb.business_partner_id ")
				.sql("where ccs.case_id=?", caseId)
				.sql("and bb.account_nbr is not null ) where  my_rank = 1 order by executeDte ")
				.end();
		List<?> account = JdbcTemplateEx.getInstance().find(sqlAccount);
		if (!account.isEmpty())
			this.setTransientVar("account", account);
		
		// display straw buyer info
		SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseId).end();
		StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);
		this.setTransientVar("Straw", sb);
		
		//  display fraud flag and clientGroup flag
		SQL sqlfraud = SQL.begin().sql("select t1.case_id,t3.CLIENT_GROUP_NAME from cm_case_sum t1 ")
                .sql("left join CT_SENSITIVE_CLIENT_GROUP t3 on t1.CLIENT_GROUP_CODE=t3.CLIENT_GROUP_ID ") 
                .sql("where t1.contract_id=?",contractId)
                .end(); 
		String fraudName ="";
		String clientGroupName ="";
		List fraud = JdbcTemplateEx.getInstance().find(sqlfraud);
		
		Map fraudmap = new HashMap();
		
		if (fraud==null || fraud.size()==0){
			fraudName="";
			clientGroupName ="";
		}else{
			fraudmap =(Map) fraud.get(0);
			String fraudID = caseSum.getFraudCode();
			if(fraudID !=null && !"".equals(fraudID) ){
				SQL sqlfraud2 = SQL.begin().sql("select FRAUD_NAME from CT_FRAUD where order_id is not null  and fraud_id in ")
		                .sql(" (select column_value from table ( split (?))) ",fraudID) 
		                .end(); 
				List fraudList = JdbcTemplateEx.getInstance().find(sqlfraud2);
				String fraudNames = "";
				if(fraudList != null && fraudList.size() > 0){
					for(int i =0;i<fraudList.size();i++){
						if(i>0){fraudNames+=";";}
						fraudNames+=(String) ((Map) fraudList.get(i)).get("FRAUD_NAME");
					}
					fraudmap.put("FRAUD_NAME", fraudNames);
				}
			}
		}
		
		this.setTransientVar("fraudmap", fraudmap);

		
		//display customer basic info
		SQL sqlCus = SQL.begin().sql("select * from CUSTOMER_VIEW cv where cv.CONTRACT_ID =?",contractId).end();
		List cuList = JdbcTemplateEx.getInstance().find(sqlCus);
		String proposalNbr="";
		String businessPartnerNme="";
		String nidNbr="";
		String gender="";
		String idType="";
		String unit = "";
	    if (cuList==null || cuList.size()==0){
	    	 proposalNbr="";
	    }else{
	    	Map map =(Map) cuList.get(0);
	    	proposalNbr=map.get("PROPOSAL_NBR")+"";
	    	businessPartnerNme=map.get("business_partner_nme")+"";
	    	nidNbr=map.get("nid_nbr")+"";
	    	gender=map.get("gender_sts")+"";
	    	idType=map.get("id_type_cde")+"";
	    	unit = map.get("UNIT_NAME")+"";
	    }
		
		this.setTransientVar("proposalNbr",proposalNbr);
		this.setTransientVar("businessPartnerNme",businessPartnerNme);
		this.setTransientVar("nidNbr",nidNbr);
		this.setTransientVar("gender",gender);
		this.setTransientVar("unit",StringUtils.replaceNull(unit));
		
		SQL sqlDealer = SQL.begin().sql("SELECT bd.* FROM contract t join BD_DEALER bd on t.bp_dealer_id = bd.dealer_id where t.contract_id=?",contractId).end();
		List dealerList = JdbcTemplateEx.getInstance().find(sqlDealer);
		String dealerName = "";
		String dealerAddr = "";
		String dealerPhone="";
		String dealerContractPhone="";
		String isHelpCollection="";
		String dealerContractName="";
		  if (dealerList==null || dealerList.size()==0){
//		    	 proposalNbr="";
		    }else{
		    	Map map =(Map) dealerList.get(0);
		    	dealerName=(String) (map.get("dealer_name")==null?"":map.get("dealer_name"));
		    	dealerAddr=(String)(map.get("dealer_addr")==null?"":map.get("dealer_addr"));
		    	dealerPhone=(String)(map.get("dealer_phone")==null?"":map.get("dealer_phone"));
		    	dealerContractPhone=(String)(map.get("dealer_contact_phone")==null?"":map.get("dealer_contact_phone"));
		    	isHelpCollection=(String)(map.get("is_help_collection")==null?"":map.get("is_help_collection"));
		    	dealerContractName=(String)(map.get("dealer_contact_name")==null?"":map.get("dealer_contact_name"));
		    }
		

			this.setTransientVar("dealerName",dealerName);
			this.setTransientVar("dealerAddr",dealerAddr);
			this.setTransientVar("dealerPhone",dealerPhone);
			this.setTransientVar("dealerContractPhone",dealerContractPhone);
			this.setTransientVar("isHelpCollection",isHelpCollection);
			this.setTransientVar("dealerContractName", dealerContractName);
		
//		if(idType != null && !"".equals(idType)){
//			String theIDType = (String) JdbcTemplateEx.getInstance().queryForObject( "select id_card_dsc from id_card_type where id_card_cde=?", new Object[] {idType}, java.lang.String.class);
//			this.setTransientVar("idType", theIDType);
//		}
        //催收工本费
		
		//overdue date
	
		String overdueDate="";
		SQL sqlod= SQL.begin().sql("select min(rental_id) as rental_id, min(to_char(due_dte,'yyyy-MM-dd')) as overdue_date from REPAYMENT_PLAN t ")
				 .sql("where contract_id=?",contractId)
				 .sql("and ( t.settle_amt<t.rental_amt or (t.settle_amt is null and t.rental_amt>0))")
				 .end();
		Map oddate=JdbcTemplateEx.getInstance().findFirst(sqlod);
		if (oddate==null){
			overdueDate="";
		}else{
		//	overdueDate=(Date)oddate.get("overdue_date");
			overdueDate=(String) (oddate.get("overdue_date")==null?"":oddate.get("overdue_date"));
		}

		this.setTransientVar("overdueDate",overdueDate);
		
   	 SQL sqlfee = SQL.begin().sql("select t.*,t1.charge_dsc from ctr_charge_receivable t ")
             .sql("left join CHARGE_TYPE_CODE t1 on t.charge_cde=t1.charge_cde ")
             .sql("where t.contract_id=?",contractId)
             .end();
		
		List feeList = JdbcTemplateEx.getInstance().find(sqlfee);
		Double collectionFee =0.0;	//催收工本费
 	    if (feeList==null || feeList.size()==0){ 
 	    	collectionFee=null;
 	    }
 	    else{
 	    	for(int i=0;i<feeList.size();i++){
 	    		Map map2=(Map) feeList.get(i);
 	    		if (map2.get("charge_cde").toString().equals("00121")){
 	    			Double chargeAmt = 	((java.math.BigDecimal)(map2.get("charge_amt")== null ? 0 : map2.get("charge_amt"))).doubleValue();
 	    			collectionFee=collectionFee+chargeAmt;
 	    		}
 	    }
 	    }
 	   this.setTransientVar("collectionFee",collectionFee);
 	   
 	   //当期还款计划
 	  
 	   Integer previousRental =caseSum.getCurrRentalId();
 	   if (previousRental != null){
 		  previousRental=previousRental-1;
 	   }
		SQL sqlcurr = SQL.begin().sql("select * from REPAYMENT_PLAN t where t.contract_id=?",contractId)
                .sql( "and t.rental_id=?",currRentalId)
                .end();

        Map Mapcurr =JdbcTemplateEx.getInstance().findFirst(sqlcurr);
  	    this.setTransientVar("Mapcurr",Mapcurr); 	 
  	    
		SQL sqlcurr1 = SQL.begin().sql("select * from REPAYMENT_PLAN t where t.contract_id=?",contractId)
                .sql( "and t.rental_id=?",previousRental)
                .end();

        Map Mapcurr1 =JdbcTemplateEx.getInstance().findFirst(sqlcurr1);
  	    this.setTransientVar("Mapcurr1",Mapcurr1); 
		//current rental overdue days
  	    int days=0;
		Date curr1= DateUtils.getBusinessDate("0001");
		Date due_date=null;
		if (Mapcurr1==null){
			days=0;
		}else{
			String settleAmt=Mapcurr1.get("settle_amt")==null?"":Mapcurr1.get("settle_amt")+"";
			due_date=(Date)Mapcurr1.get("DUE_DTE");
			try {
				if(settleAmt==null||"".equals(settleAmt)){
				 days=this.daysBetween(due_date,curr1);
				}else{
					days=0;
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (days<0){
				days=0;
			}
		}

		this.setTransientVar("days",days); 	
  	    //获取车辆描述
		  
  	    //诉讼费
  	    BigDecimal litiFee=new BigDecimal(0);
        litiFee= new ContentMapGenerator(caseId).getLitiFee();
        this.setTransientVar("litiFee", litiFee);
        
        //停车费即收车费
//        SQL repossEntryhql = SQL.begin().sql("from RepossEntry where caseId=?",caseId)
//				.sql(" and contractNo=?",contractNo).end();
		RepossEntry reposs =  RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
				//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(repossEntryhql);
        //RepossEntry reposs = (RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
        this.setTransientVar("reposs", reposs);
  	    
		//display collection script
		String taskCategoryId = request("taskTypeId").stringValue();
		String templateType = "1004";
		
		//预收次月应收利息
		BigDecimal preInterest = TaskHelper.getContractPreInterest(caseSum);
		this.setTransientVar("preInterest", preInterest);
		
		//5%提前还款手续费 改为提前还款补偿金
		BigDecimal eTCharge = TaskHelper.getContractEtCharge(caseSum);// 00016 Early Payout Charges
		this.setTransientVar("eTCharge",eTCharge);

		//补偿金参考
		BigDecimal EtChargeReference = TaskHelper.getContractEtCharge_Refer(caseSum);// 00016 Early Payout Charges
		this.setTransientVar("EtChargeReference",EtChargeReference);

		//获取补偿金费率 和 补偿金参考费率
		this.setTransientVar("eTChargeRate",caseSum.getEtChargeRate());
		this.setTransientVar("eTChargeReferRate",caseSum.getEtChargeReferRate());
		
		//停车费
		BigDecimal parkingFee = new BigDecimal(0);
		if(reposs!=null&&reposs.getParkingFee()!=null){
			parkingFee = new BigDecimal(Double.toString(reposs.getParkingFee()));
		}
		//待分配金额额
		BigDecimal unallocatedAmt =TaskHelper.getContractUnallocatedAmt(caseSum);
		this.setTransientVar("unallocatedAmt", unallocatedAmt);
		//除未偿催收工本费与收车费的其他费用
		BigDecimal otherFee = new BigDecimal(0);
		BigDecimal OdChargeAmt=new BigDecimal(0);
		BigDecimal RespossFeeAmt=new BigDecimal(0);
		BigDecimal OdCollFeeAmt=new BigDecimal(0);
		if(caseSum.getOdChargeAmt()!=null)
			OdChargeAmt=caseSum.getOdChargeAmt();
		if(caseSum.getRespossFeeAmt()!=null)
			RespossFeeAmt=caseSum.getRespossFeeAmt();
		if(caseSum.getOdCollFeeAmt()!=null)
			OdCollFeeAmt=caseSum.getOdCollFeeAmt();
		otherFee=OdChargeAmt.subtract(RespossFeeAmt).subtract(OdCollFeeAmt);
		otherFee=otherFee.setScale(2, BigDecimal.ROUND_HALF_UP);
		this.setTransientVar("otherFee", otherFee);
		
		BigDecimal LegalFeeAmt = new BigDecimal(0);
		if(caseSum.getLegalFeeAmt()!=null)
			LegalFeeAmt=caseSum.getLegalFeeAmt();
		
		//当天E.T结清金额
		BigDecimal ETAmt =TaskHelper.getContractEtAmt(caseSum);
		this.setTransientVar("ETAmt",ETAmt);
		
		SQL sqlScript = SQL.begin().sql("select t.CONTENT_TEMPLATE_NAME,t.CONTENT_TEMPLATE_DOCUMENT from TM_CONTENT_TEMPLATE t left join TMP_TASK_AUTH t2 on t.content_template_id = t2.template_id where t2.task_category_id =? and t2.content_type_id =?",taskCategoryId,templateType).end();
		List scriptList = JdbcTemplateEx.getInstance().find(sqlScript);
		List newScriptList = null;
		
		if(scriptList!=null && scriptList.size()>0){
			newScriptList = new ArrayList();
			for (int i = 0; i < scriptList.size(); i++) {
				Map map = (Map) scriptList.get(i);
				ContentTemplate ct = new ContentTemplate();
				ct.setContentTemplateName(map.get("CONTENT_TEMPLATE_NAME")+"");
				String content = map.get("CONTENT_TEMPLATE_DOCUMENT")+"";
				if(content!=null && !"".equals(content)){
					CaseSumSms caseSumSms =(CaseSumSms)EntityManager.get(CaseSumSms.class,requestCaseId());
					content=ContentManager.getInstance().generateMultil(content,caseSumSms,null);
				}
				ct.setContentTemplateDocument(content);
				newScriptList.add(ct);
			}
		}
		this.setTransientVar("scriptList", newScriptList);

		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("isCaseView", request("isCaseView") == null ? null : request("isCaseView").stringValue());
		return success();
	}
	
	public Object actViewCollectHS(){
		String caseId = request("caseId").stringValue();
		Map linkManMap = EnumLoader.getInstance().loadByName("DefaultContactPerson").getDataMap();
		this.setTransientVar("linkManMap", linkManMap);
		
		String userid= request("userid").stringValue();
		String actionCode= request("actionCode").stringValue();
		String memo= request("memo").stringValue();
		String collectionDate1= request("collectionDate1").stringValue();
		String collectionDate2= request("collectionDate2").stringValue();
		
		StringBuilder conditionBuilder=new StringBuilder();
		//用户ID
		if(userid!=null&&!("".equals(userid))){
			conditionBuilder.append(" and o.COLLECTION_USER like '%").append(userid.trim()).append("%' ");
			this.setTransientVar("userid", userid);
		}
		//催收代码
		if(actionCode!=null&&!("".equals(actionCode))){
			conditionBuilder.append(" and o.COLLECTION_CODE_NAME like '%").append(actionCode.trim()).append("%' ");
			this.setTransientVar("actionCode", actionCode);
		}
		//备注
		if(memo!=null&&!("".equals(memo))){
			conditionBuilder.append(" and o.COLLECTION_COMMENT like '%").append(memo.trim()).append("%' ");
			this.setTransientVar("memo", memo);
		}
		//催收时间
		if(collectionDate2!=null&&!("".equals(collectionDate2))&&(collectionDate1==null||collectionDate1.equals(""))){
			conditionBuilder.append(" and o.create_Datetime <= ").append("to_date('"+collectionDate2+"','YYYY-MM-DD')");
			this.setTransientVar("collectionDate2", collectionDate2);
		}
		if(collectionDate1!=null&&!("".equals(collectionDate1))&&(collectionDate2==null||collectionDate2.equals(""))){
			conditionBuilder.append(" and o.create_Datetime >= ").append("to_date('"+collectionDate1+"','YYYY-MM-DD')");
			this.setTransientVar("collectionDate1", collectionDate1);
		}
		if(collectionDate1!=null&&!("".equals(collectionDate1))&&collectionDate2!=null&&!("".equals(collectionDate2))){
			conditionBuilder.append(" and o.create_Datetime between ").append("to_date('"+collectionDate1+"','YYYY-MM-DD')").append(" and ").append("to_date('"+collectionDate2+"','YYYY-MM-DD')");
			this.setTransientVar("collectionDate2", collectionDate2);
			this.setTransientVar("collectionDate1", collectionDate1);
		}
		
		String conditionStr=conditionBuilder.toString();
		SQL sqlColl = SQL.begin().sql("select * from bd_Cust_Collection o where o.case_Id=?",caseId)
				.sql(conditionStr)
				.sql(" order by o.create_Datetime desc").end();
		List<CustCollection> collectionList = JdbcTemplateEx.getInstance().find(sqlColl);
		this.setTransientVar("collectionList", collectionList);
		
		Position p =(Position)HibernateTemplateEx.getInstance().get(Position.class, getPositionId());
		
		if(!"Y".equals(p.getIsOutsource())){
			SQL sql = SQL.begin().sql("SELECT tt.USER_ID,tt.create_type,tt.HANDLER,TT.TASK_CATEGORY_ID,TT.TASK_CATEGORY_NAME,SP.POSITION_NAME,TT.CREATE_TIME,TT.CLOSED_TIME,tt.IS_ENTRUSTMENT,be.VALID,be.NEWUSER_ID,tt.follow_up_ps FROM TH_RU_TASK tt LEFT JOIN SM_POSITION sp ON tt.POSITION_ID=SP.POSITION_ID LEFT JOIN BD_CASE_ENTRUSTMENT be ON tt.TASK_ID = be.TASK_ID WHERE TT.CASE_ID = ? order by tt.CREATE_TIME desc",caseId).end();
			List taskList = JdbcTemplateEx.getInstance().find(sql);
			this.setTransientVar("taskList", taskList);
			this.setTransientVar("Power", "Y");
		}
		else if("Y".equals(p.getIsOutsource())){
			this.setTransientVar("Power", "N");
		}
		
		//获取外包/重分配列表
		SQL sqlOut = SQL.begin().sql("select CT.TASK_CATEGORY_ID, CT.TASK_CATEGORY_NAME,CT.CREATE_TYPE,CT.CREATE_TIME,prh.overdue_dd,PRH.REASIGN_TO,PRH.REASIGN_BY,prh.reasign_time,prh.operation_type from th_ru_task ct,PS_REASIGN_HISTORY prh where CT.TASK_ID=PRH.TASK_ID and CT.CASE_ID=? order by prh.reasign_time desc",caseId).end();
		List outList = JdbcTemplateEx.getInstance().find(sqlOut);
		if(outList==null || outList.size()==0){
			this.setTransientVar("isOut", "N");
		}else{
			this.setTransientVar("isOut", "Y");
			this.setTransientVar("outList", outList);
		}
		//获取memo列表  
		SQL sqlMemo = SQL.begin().sql("select o from CaseMemo o where o.caseId = ? order by o.createTime desc",caseId).end();
		List memoList = HibernateTemplateEx.getInstance().findByHQL(sqlMemo);
		//修改， 拿出最新的一条备注
		if(memoList!=null && memoList.size()>0)
		   this.setTransientVar("lastMemo", memoList.get(0));
//		this.setTransientVar("memoList", memoList);
		
		String hql = "from SysCollection sc where sc.caseId='"+ caseId +"'";
		List<SysCollection> syCollectionList =  HibernateTemplateEx.getInstance().find(hql);
		this.setTransientVar("syCollectionList", syCollectionList);
		return success();
	}
	
	public String getConditionSQL(String queryField, String queryValue){
		String conditionClause=" ";
		if(queryField!=null){
			conditionClause+="and o."+queryField+" like '%"+queryValue +"%'";
		}
		return conditionClause;
	}
	
	//repayment info after write off
	public Object actViewWriteoffinfo(){
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		
		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.caseId = ?",caseId)
				.sql(" and contractno=?",contractNo).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		if(wfList!=null && wfList.size()>0){
			Writeoffs wf = (Writeoffs)wfList.get(0);
			this.setTransientVar("writeoffs", wf);
			SQL sqlfa = SQL.begin().sql("select f.ACTUAL_RTE*1.5 as INTEREST_RTE from FINANCIAL_AGREEMENT f where f.CONTRACT_ID=?",wf.getContractId()).end();
			List faList = JdbcTemplateEx.getInstance().find(sqlfa);
			if(faList!=null && faList.size()>0){
				this.setTransientVar("interest_rte", faList.get(0));
			}
		}
		SQL sqlrepay = SQL.begin().sql("select o from RepayEntryWriteOff o where o.caseId = ? order by o.entryTime desc",caseId).end();
		List repayList = HibernateTemplateEx.getInstance().findByHQL(sqlrepay);
		Map writeoffsHisMap = new HashMap();
		for(int i=0;i<repayList.size();i++){
			RepayEntryWriteOff rewo = (RepayEntryWriteOff)repayList.get(i);
			SQL sqlWriteoffsHis = SQL.begin().sql("from WriteoffsHis where waiveoffId = ?",rewo.getEntryId())
					.sql(" and contractno=?",contractNo).end();
			List whList = HibernateTemplateEx.getInstance().findByHQL(sqlWriteoffsHis);
			
			WriteoffsHis wh =null;
			if(whList!=null&&whList.size()!=0){
				wh = (WriteoffsHis) whList.get(0);
			}
			
			if(wh!=null && "Y".equals(wh.getStatus())){
				writeoffsHisMap.put(rewo.getEntryId(),wh);
			}else{
				writeoffsHisMap.put(rewo.getEntryId(),"N");
			}
		}
		this.setTransientVar("writeoffsHisMap", writeoffsHisMap);
		
		//诉讼费
  	    BigDecimal litiFee=new BigDecimal(0);
        litiFee= new SMEContentMapGenerator(caseId,contractNo).getLitiFee();
        this.setTransientVar("litiFee", litiFee);
        
        //停车费即收车费
//    	SQL repossEntryhql = SQL.begin().sql("from RepossEntry where caseId=?",caseId)
//				.sql(" and contractNo=?",contractNo).end();
		RepossEntry reposs = RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
		//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(repossEntryhql);
       // RepossEntry reposs = (RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
        this.setTransientVar("reposs", reposs);
        
		//获取write of info
        SQL sqlWF = SQL.begin().sql("select o from Interest o where o.caseId = ? order by o.wcsDate desc",caseId).end();
		this.makePager(sqlWF);
		this.setTransientVar("repayList", repayList);
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		return success();
	}
	
	public Object actDeleteWriteoffinfo(){
		String entryId = request("entryId").stringValue();
		SQL sqlDel = SQL.begin().sql("delete from BD_REPAY_ENTRY o where o.ENTRY_ID = '?' ",entryId).end();
		JdbcTemplateEx.getInstance().execute(sqlDel.toString());
		return actViewWriteoffinfo();
	}
	
	public Object actViewDDpayment() throws ParseException{
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String deductionResult = request("deductionResult").stringValue();
		String transactionCde = "";
		//根据caseid和合同号查询汇总信息
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
				.sql(" and contractNo=?",contractNo).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
		
		if(deductionResult != null && deductionResult.equals("failure")){
			transactionCde = "00002";
		}
		if(deductionResult != null && deductionResult.equals("success")){
			transactionCde = "00001";
		}
		if(caseSum!=null){
			 List<DDPaymentInfoStr> ddList = new ArrayList<DDPaymentInfoStr>(); 
			  SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");  
			  Long contractId=caseSum.getContractId();
			if("".equals(transactionCde)||"00001".equals(transactionCde)){
			SQL sqlreceivable = SQL.begin().sql("select  rp.receipt_dte,rp.receipt_amt,rp.drawer_nme,rp.bsb,rp.account_nbr,rp.receipt_sts, pmc.payment_dsc " +
					" from receivable_paid rp   " +
					" left join PAYMENT_MODE_CODE pmc on pmc.payment_mode_cde=rp.payment_mode_cde " +
					"  JOIN  CONTRACT_RECEIVABLE_PAID crp ON rp.RECEIPT_ID = crp.RECEIPT_ID  " +
					" WHERE  crp.CONTRACT_ID = ? AND   rp.RECEIPT_STS <> 'U'" +
					" order by rp.receipt_dte desc ",contractId).end();
		List receivableList = JdbcTemplateEx.getInstance().find(sqlreceivable);
		this.setTransientVar("receivableList", receivableList);
		if(receivableList!=null&&receivableList.size()>0){
			for(int i=0;i<receivableList.size();i++){
				Map map=(Map)receivableList.get(i);
				DDPaymentInfoStr ddPaymentInfo=new DDPaymentInfoStr(
						formater.format(formater.parse(map.get("receipt_dte")+"")),
						map.get("receipt_amt")==null?"":map.get("receipt_amt")+"",	
						map.get("drawer_nme")==null?"":map.get("drawer_nme")+"",	
						map.get("bsb")==null?"":map.get("bsb")+"",	
						map.get("account_nbr")==null?"":map.get("account_nbr")+"",
						map.get("payment_dsc")==null?"":map.get("payment_dsc")+"",
						"",
						"",
						map.get("receipt_sts")==null?"":map.get("receipt_sts")+""
				);
				ddList.add(ddPaymentInfo);
			}
			
		}
			}
			//默认返回成功的付款流水
			if(transactionCde.equals("00002")){
				SQL sqlrepay = SQL.begin().sql("SELECT VALUE_DTE,PAYMENT_AMT,PAYER_NME,payer_bank_cde,PAYER_ACCOUNT_NBR,TRANSACTION_STS_CDE,sts_reason,error_dsc FROM GIRO_FORMAT WHERE CONTRACT_NBR=? and TRANSACTION_STS_CDE=? order by VALUE_DTE desc",contractNo,transactionCde).end();
				List ddPaymentList = JdbcTemplateEx.getInstance().find(sqlrepay);
				this.setTransientVar("ddPaymentList", ddPaymentList);
				if(ddPaymentList!=null&&ddPaymentList.size()>0){
					for(int i=0;i<ddPaymentList.size();i++){
						Map map=(Map)ddPaymentList.get(i);
						DDPaymentInfoStr ddPaymentInfo=new DDPaymentInfoStr(
								formater.format(formater.parse(map.get("VALUE_DTE")+"")),
								map.get("PAYMENT_AMT")==null?"":map.get("PAYMENT_AMT")+"",	
								map.get("PAYER_NME")==null?"":map.get("PAYER_NME")+"",	
								map.get("payer_bank_cde")==null?"":map.get("payer_bank_cde")+"",	
								map.get("PAYER_ACCOUNT_NBR")==null?"":map.get("PAYER_ACCOUNT_NBR")+"",
								map.get("TRANSACTION_STS_CDE")==null?"":map.get("TRANSACTION_STS_CDE")+"",
								map.get("sts_reason")==null?"":map.get("sts_reason")+"",
								map.get("error_dsc")==null?"":map.get("error_dsc")+"",""
						);
						ddList.add(ddPaymentInfo);
					}
				}
			}
			 SortList<DDPaymentInfoStr> sortList = new SortList<DDPaymentInfoStr>();   
			//按userId排序   
			 sortList.Sort(ddList, "getValueDte", "desc");   
			 
			 
			this.setTransientVar("ddPaymentList", ddList);
			

		}
		String isCaseView = request("isCaseView").stringValue();
		this.setTransientVar("caseId", caseId);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("deductionResult", deductionResult);
		this.setTransientVar("isCaseView", isCaseView);
		return success();
	}
	
	
	public Object actCaseView(){
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		this.setTransientVar("isOutAssign", request("isOutAssign").stringValue());
		getCase(caseId,contractNo);
		return finish();
	}
	public static int daysBetween(Date smdate,Date bdate) throws ParseException     
	    {     
	        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");   
	        smdate=sdf.parse(sdf.format(smdate));   
	        bdate=sdf.parse(sdf.format(bdate));   
	        Calendar cal = Calendar.getInstance();     
	        cal.setTime(smdate);     
	        long time1 = cal.getTimeInMillis();                  
	        cal.setTime(bdate);     
	        long time2 = cal.getTimeInMillis();          
	        long between_days=(time2-time1)/(1000*3600*24);   
	            
	       return Integer.parseInt(String.valueOf(between_days));            
	    } 
	
	private void getCase(String caseId, String contractNo){
//		RuTask task = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskId);
//		if(task.getClosedTime() != null){
//			throw Exceptions.code("TASK_CLOSED_ERROR").param(caseId).param(taskId);
//		}
//		this.setTransientVar("task",task);
		
//		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, task.getTaskCategoryId());
//		this.setTransientVar("taskCategory", taskCategory);
//		Object result = this.getHttpSession().getAttribute("categoryCount");
//		this.setTransientVar("categoryCount",result);
//		
		//action code
		String enumName = WebContextLocaleUtils.postFixLocale("collectionCode");
		List collectionCodes = EnumLoader.getInstance().loadByName("List",enumName).getData();
		this.setTransientVar("collectionCodes", collectionCodes);
		
		List linkMan = EnumLoader.getInstance().loadByName("List", "DefaultContactPerson").getData();
		List linkMethod = EnumLoader.getInstance().loadByName("List", "DefaultContactType").getData();
		setTransientVar("linkMan",linkMan);
		setTransientVar("linkMethod",linkMethod);
		
		List<CaseOperate> operateList = OperateLinkHandler.getOperateList(this.getPositionId(),"1");
		this.setTransientVar("operateList", operateList);
		//tab页 TODO add by zat 获取SMEtab页
		List<TabPage> tabPageList = TabPageLinkHandler.getTabPageList(this.getPositionId(),"1");
		this.setTransientVar("tabPageList", tabPageList);
//		this.setTransientVar("taskId",taskId);
		this.setTransientVar("caseId",caseId);
		
		this.setTransientVar("contractNo", contractNo);
//		this.setTransientVar("contractId", contractId);
		
	}
	
	public class SortList<E>{    
		    public void Sort(List<E> list, final String method, final String sort){   
		       Collections.sort(list, new Comparator() {              
		            public int compare(Object a, Object b) {   
		                int ret = 0;   
		                try{   
		                    Method m1 = ((E)a).getClass().getMethod(method, null);   
		                    Method m2 = ((E)b).getClass().getMethod(method, null);   
		                    if(sort != null && "desc".equals(sort))//倒序   
		                        ret = m2.invoke(((E)b), null).toString().compareTo(m1.invoke(((E)a), null).toString());    
		                    else//正序   
		                        ret = m1.invoke(((E)a), null).toString().compareTo(m2.invoke(((E)b), null).toString());   
		                }catch(NoSuchMethodException ne){   
		                    System.out.println(ne);   
		                }catch(IllegalAccessException ie){   
		                    System.out.println(ie);   
		                }catch(InvocationTargetException it){   
		                    System.out.println(it);   
		                }   
		                return ret;   
		            }   
		         });   
		    }   
		}  
	
	public Object actSaveTelMemo() throws Exception{
		String contractId = request("contractId").stringValue();
		String telNbr = request("telNbr").stringValue();
		String memo = request("memo").stringValue();
		memo = java.net.URLDecoder.decode(memo,"UTF-8");
		String userId = this.getUserId();

		
		SQL sql = SQL.begin().sql("SELECT * FROM BD_TELNBR_MEMO WHERE CONTRACT_ID=?",contractId) 
				.sql(" and tel_Nbr=? ",telNbr).end();
		List oldRecord = JdbcTemplateEx.getInstance().find(sql);
		if(oldRecord.size()==0){
			sql = SQL.begin().sql("INSERT INTO BD_TELNBR_MEMO VALUES(?,?,?,?,?)",contractId,telNbr,memo,userId,DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID)).end();
			
		}else{
//			Map map = (Map)oldRecord.get(0);
			sql = SQL.begin().sql("UPDATE BD_TELNBR_MEMO SET MEMO=?,UPDATE_USER=?,UPDATE_TIME=? WHERE CONTRACT_ID=? AND TEL_NBR=?",memo,userId,DateUtils.getBusinessDate(CCaseConstants.BUSINESS_TIME_ID),contractId,telNbr).end();
		}
		try{
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("ajaxString", "电话备注保存成功");
		}catch(Exception e){
			e.printStackTrace();
			this.setTransientVar("ajaxString", "电话号码保存失败");
		}
		return finish();
	}
	
	
	
	/**
	 * 保存/删除备注
	 * @return
	 * @throws Exception 
	 */
	public Object actSavMemo() throws Exception{
		String result ="N";
		String caseId = request("caseId").stringValue();
		String memoContent = request("memoContent").stringValue();
		String flag = request("flag").stringValue();  //保存或删除
		
		SQL sqlMemo = SQL.begin().sql("select o from CaseMemo o where o.caseId = ? order by o.createTime desc",caseId).end();
		List memoList = HibernateTemplateEx.getInstance().findByHQL(sqlMemo);
		
		if(flag !=null && flag.equals("save"))
		{

			//修改， 拿出最新的一条备注
			CaseMemo caseMemo = null;
			if(memoList!=null && memoList.size()>0){
				caseMemo =(CaseMemo)memoList.get(0);
			}else{
				caseMemo = new CaseMemo();
				caseMemo.setCaseId(caseId);
			}
				
			Date Crdate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
			Crdate =DateUtils.getBusinessDate("0001");
			caseMemo.setCreateTime(Crdate);
			if(memoContent!=null)
			{
				try {
					  memoContent =java.net.URLDecoder.decode(memoContent,"UTF-8");
				} catch (Exception e) {
					Exception ex = new Exception("备注解码异常");
					ex.setStackTrace(e.getStackTrace());
				}
			}
			
			caseMemo.setMemoContent(memoContent);
			caseMemo.setUserId(this.getUserId());
			
			HibernateTemplateEx.getInstance().save(caseMemo);
			HibernateTemplateEx.getInstance().flush();
			result = "Y";
		}
		
		//删除备注
		if(flag !=null && flag.equals("del"))
		{
			if(memoList!=null && memoList.size()>0){
				CaseMemo caseMemo =(CaseMemo)memoList.get(0);
				
				HibernateTemplateEx.getInstance().delete(caseMemo);
				HibernateTemplateEx.getInstance().flush();
				result = "Y";
			}
				
		}

		this.setTransientVar("ajaxString", "Y");
		return finish();
	}


}
