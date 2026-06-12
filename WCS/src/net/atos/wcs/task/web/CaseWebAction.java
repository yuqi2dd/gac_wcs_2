package net.atos.wcs.task.web;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.app.task.service.CaseService;
import net.atos.wcs.contract.web.ContractDetailWebAction;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.cms.GacBpMain;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.contractAsset.ContractAsset;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.payment.DDPaymentInfoStr;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryDetail;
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
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import org.apache.commons.codec.binary.Hex;
import org.json.JSONObject;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.Position;
import workbench.functions.content.services.ContentManager;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
import workbench.utils.HttpUtilByUrl;
import workbench.utils.HttpUtils;
import workbench.utils.StringUtils;



public class CaseWebAction extends DaoWebAction{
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
		String taskId = request("taskId").stringValue();

		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		Object obj = caseSum.getContract().getJntFncrBpId()==null ? null : HibernateTemplateEx.getInstance().get(GacBpMain.class, caseSum.getContract().getJntFncrBpId());
		GacBpMain bankBpMain = obj==null ? null : (GacBpMain)obj;
		SQL sqlAsset = SQL.begin().sql("SELECT JNT_FINC_SHRG_PCNT FROM CONTRACT_ASSET WHERE CONTRACT_ID = ?",caseSum.getContractId()).end();
		Map resultMap =JdbcTemplateEx.getInstance().findFirst(sqlAsset);

		this.dealAbsFlag(caseSum);
        this.setTransientVar("vpsShow", this.getVpsShowContent(caseSum));
		this.setTransientVar("caseSum", caseSum);
		this.setTransientVar("contractNo", caseSum.getContractNo());
		this.setTransientVar("jntBank", bankBpMain==null ? null : bankBpMain.getBusinessPartnerNme());
		this.setTransientVar("jntPcnt", resultMap==null ? "" : resultMap.get("JNT_FINC_SHRG_PCNT"));//联合贷 出资比例
		String contractId=caseSum.getContractId().toString();
		this.setTransientVar("contractId", contractId);
		getHttpSession().setAttribute("contractIdFilter", contractId);//修复垂直越权访问的漏洞，在后台保存合同id用于下一步对请求参数中合同id的校验  by wusj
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
		//OutsourceCase outsourceCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
		this.setTransientVar("outsourceFlag", CaseService.getInstance().getOutsourceFlag(caseId));
		//this.setTransientVar(contractId, caseSum.getContractId());
		
		SQL sqlPhone = SQL.begin().sql("select * from (select T1.business_partner_role_cde,t1.BUSINESS_PARTNER_ROLE,t1.BUSINESS_PARTNER_NAME,T1.PHONE_TYPE,")
				.sql(" T1.PHONE_TYPE_CDE,T1.PHONE_NBR,T1.AREA_CODE,t2.is_validate,t5.MEMO from BD_CMS_CUSTOMER_PHONE_INFO t1")
				.sql(" left join BD_CMS_CUSTOMER_VALIDATE t2 on t1.contract_id=t2.contract_id")
				.sql(" and t1.business_partner_id=t2.business_partner_id and t1.business_partner_role_cde=t2.business_partner_role_cde")
				.sql(" and t1.phone_type_cde=t2.phone_type_cde and t1.phone_seq=t2.phone_seq")
				.sql(" left join BD_TELNBR_MEMO t5 on t1.contract_id=t5.contract_id and t1.PHONE_NBR=t5.TEL_NBR ")
				.sql(" where t1.contract_id=?",contractId)
				.sql(" and (t2.is_validate='Y' or t2.is_validate is null)")
				.sql(" UNION ALL")
				.sql(" select T3.business_partner_role_cde,t3.BUSINESS_PARTNER_ROLE,t3.BUSINESS_PARTNER_NAME,T3.PHONE_TYPE,T3.PHONE_TYPE_CDE,")
				.sql(" T3.PHONE_NBR,T3.AREA_CODE,t4.is_validate,t6.MEMO from BD_WCS_CUSTOMER_PHONE_INFO t3")
				.sql(" left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID=t4.ID")
				.sql(" left join BD_TELNBR_MEMO t6 on t3.contract_id=t6.contract_id and t3.PHONE_NBR=t6.TEL_NBR")
				.sql(" where t3.contract_id=?",contractId)
				.sql(" and t3.business_partner_role!='others'")
				.sql(" and (t3.status!='2' or t3.status is null)")
				.sql(" and (t4.is_validate='Y' or t4.is_validate is null)) order by business_partner_role_cde asc")
                .end(); 
		List cusinfolist = JdbcTemplateEx.getInstance().find(sqlPhone);
		this.setTransientVar("cusinfolist", cusinfolist);
		
		// display Contact address infoR
		SQL sqlAdress = SQL.begin().sql("select * from (select T1.business_partner_role_cde,t1.BUSINESS_PARTNER_ROLE,t1.BUSINESS_PARTNER_NAME,T1.ADDRESS_TYPE,T1.ADDRESS_DETAIL,t2.is_validate from BD_CMS_CUSTOMER_ADDRESS_INFO t1")
				.sql(" left join BD_CMS_CUSTOMER_VALIDATE t2 on t1.contract_id=t2.contract_id")
				.sql(" and t1.business_partner_id=t2.business_partner_id and t1.business_partner_role_cde=t2.business_partner_role_cde") 
				.sql(" and t1.ADDRESS_TYPE_CDE=t2.ADDRESS_TYPE_CDE")
				.sql(" where t1.contract_id=? and (t2.is_validate='Y' or t2.is_validate is null)",contractId)
				.sql(" UNION ALL")
				.sql(" select T3.business_partner_role_cde,T3.BUSINESS_PARTNER_ROLE,t3.BUSINESS_PARTNER_NAME,T3.ADDRESS_TYPE,T3.ADDRESS_DETAIL,t4.is_validate from BD_WCS_CUSTOMER_ADDRESS_INFO t3")
				.sql(" left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID=t4.ID")
				.sql(" where t3.contract_id=?",contractId)
				.sql(" and t3.business_partner_role!='others'")
				.sql(" and (t3.status!='2' or t3.status is null)")
				.sql(" and (t4.is_validate='Y' or t4.is_validate is null)) order by business_partner_role_cde asc")
                .end(); 
		List addrinfolist = JdbcTemplateEx.getInstance().find(sqlAdress);
		
		SQL sqlCustomerStr = SQL.begin().sql("SELECT bc.ROLE_CDE,bc.ROLE_DSC,CS.CONTRACT_ID,cb.BUSINESS_PARTNER_ID,bm.BUSINESS_PARTNER_NME,bm.BUSINESS_PARTNER_NBR,lc.LOAN_CLASSIFICATION_DSC," +
				"oc.OCCUPATION_DSC,bi.gender_sts,(SELECT ID_CARD_DSC FROM ID_CARD_TYPE WHERE ID_CARD_CDE = bi.id_type_cde) AS ID_CARD_TYPE,bi.DOB_DTE,COMPANY.BUSINESS_PARTNER_NME as unit_name " +
				",(CASE " +
				"	WHEN bi.id_type_cde='00001' THEN '10' " +
				"	WHEN bi.id_type_cde='00003' THEN '2' " +
				"	WHEN bi.id_type_cde='00004' THEN '3' " +
				"	WHEN bi.id_type_cde='00005' THEN '5' " +
				"	WHEN bi.id_type_cde='00006' THEN '7' " +
				"	WHEN bi.id_type_cde='00007' THEN '6' " +
				"	ELSE '' " +
				"	END) AS id_type_cde " +
				"FROM CM_CASE_SUM cs " +
				"LEFT JOIN CONTRACT ct ON CS.CONTRACT_ID = CT.CONTRACT_ID " +
				"LEFT JOIN CONTRACT_BP cb ON CS.CONTRACT_ID = cb.CONTRACT_ID " +
				"LEFT JOIN BP_ROLE br ON cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID " +
				"LEFT JOIN BP_ROLE_CODE bc ON br.ROLE_CDE = bc.ROLE_CDE " +
				"LEFT JOIN BP_INDIVIDUAL bi ON cb.BUSINESS_PARTNER_ID=bi.BUSINESS_PARTNER_ID " +
				"LEFT JOIN OCCUPATION_CODE oc ON bi.OCCUPATION_CDE = oc.OCCUPATION_CDE " +
				"LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE = lc.LOAN_CLASSIFICATION_CDE " +
				"LEFT JOIN BP_MAIN bm ON cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID " +
				"left join bp_relationship relation on (bm.business_partner_id = relation.BP_SECONDARY_ID and relation.RELATIONSHIP_CDE = '00001') "+
                "left join bp_main company on company.business_partner_id = relation.BP_PRIMARY_ID " +
                "where 1=1 "+
                "and " +
				" CASE_ID = '"+ caseId +"' AND cb.ROLE_CDE in('00003','00004','00005')").end();
		List customerList = JdbcTemplateEx.getInstance().find(sqlCustomerStr);
//		this.setTransientVar("customerList", customerList);
		this.setTransientVar("addrinfolist", addrinfolist);	
	//为了实现催收主信息页面中，客户基本信息合并显示，遍历查询结果塞到一个map中，在页面中再根据map内容获取
		Map custInfoMap = new HashMap();
//		Map custMap = new HashMap();
		Map basicCustSize = new HashMap();
		Map basicCustMap = new HashMap();

		for(Iterator<?> it=customerList.iterator();it.hasNext();){
			Map custinfo = (Map)it.next();
			String key = ((String)custinfo.get("ROLE_CDE")+(String)custinfo.get("BUSINESS_PARTNER_NME")).toLowerCase();
			String [] basicCustArr = new String[9];
			basicCustArr[0] = (String)custinfo.get("ROLE_DSC");
			basicCustArr[1] = (String)custinfo.get("BUSINESS_PARTNER_NME");
			basicCustArr[2] = (String)custinfo.get("gender_sts");
			basicCustArr[3] = (String)custinfo.get("ID_CARD_TYPE");
			basicCustArr[4] = (String)custinfo.get("BUSINESS_PARTNER_NBR");
			basicCustArr[5] = (String)custinfo.get("OCCUPATION_DSC");
			basicCustArr[6] = (String)custinfo.get("unit_name");
			basicCustArr[7] = (String)custinfo.get("LOAN_CLASSIFICATION_DSC");
			basicCustArr[8] = (String)custinfo.get("id_type_cde");
			
			basicCustMap.put(key, basicCustArr);
		}

		//系统参数配置的角色对征信报告具有查看权限
		this.setTransientVar("viewCbis", "false");
		String cbisRoleIds = SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_PARAM_CBIS_ROLE);

		if(cbisRoleIds!=null){
			SQL sql = SQL.begin().sql("select role_id from SM_ROLE_POSITION where position_id =?",this.getPositionId()).end();
			List roleIdList = JdbcTemplateEx.getInstance().find(sql);

			if(roleIdList!=null && roleIdList.size()>0){
				for(int i=0; i<roleIdList.size(); i++){
					Map roleIdMap = (Map)roleIdList.get(i);
					if(cbisRoleIds.indexOf(roleIdMap.get("role_id")+"") != -1){
						this.setTransientVar("viewCbis", "true");
						break;
					}
				}
			}
		}
		
		for(Iterator<?> it=cusinfolist.iterator();it.hasNext();){
			Map custinfo = (Map)it.next();
			String key = ((String)custinfo.get("business_partner_role_cde")+(String)custinfo.get("BUSINESS_PARTNER_NAME")).toLowerCase();
			List custlist = new ArrayList();
			Integer custlistSize = 0;
			String [] custArr = new String[6];
			if(custInfoMap.containsKey(key)){
				custlist = (List)custInfoMap.get(key);
				custlistSize = (Integer)basicCustSize.get(key);
			}
			custArr[0] = (String) custinfo.get("PHONE_TYPE");
			custArr[1] = (String) custinfo.get("PHONE_TYPE_CDE");
			custArr[2] = (String) custinfo.get("PHONE_NBR");
			custArr[3] = (String) custinfo.get("AREA_CODE");
			custArr[4] = "1";//电话号码属性，用于页面输出判断
			custArr[5] = (String) custinfo.get("MEMO");
			custlist.add(custArr);
			custlistSize = custlistSize.intValue()+1;
			custInfoMap.put(key, custlist);
			basicCustSize.put(key, custlistSize);
		}
		for(Iterator<?> it=addrinfolist.iterator();it.hasNext();){
			Map addrinfo = (Map)it.next();
			String key =( (String)addrinfo.get("business_partner_role_cde")+(String)addrinfo.get("BUSINESS_PARTNER_NAME")).toLowerCase();
			List custlist = new ArrayList();
			Integer custlistSize = 0;
			String [] custArr = new String[5];
			if(custInfoMap.containsKey(key)){
				custlist = (List)custInfoMap.get(key);
				custlistSize = (Integer)basicCustSize.get(key);
			}
			custArr[0] = (String) addrinfo.get("ADDRESS_TYPE");
			custArr[1] = (String) addrinfo.get("ADDRESS_DETAIL");
//			custArr[2] = (String) custinfo.get("PHONE_NBR");
//			custArr[3] = (String) custinfo.get("AREA_CODE");

			custArr[4] = "2";//地址属性，用于页面输出判断
			
			custlistSize = custlistSize.intValue()+1;
			custlist.add(custArr);
			custInfoMap.put(key, custlist);
			basicCustSize.put(key, custlistSize);
		}
		
		
		this.setTransientVar("custInfoMap", custInfoMap);	
		this.setTransientVar("basicCustSize", basicCustSize);	
		this.setTransientVar("basicCustMap", basicCustMap);	
//		this.setTransientVar("custInfoKey", custInfoMap.keySet());
		
		this.setTransientVar("salesContact", (new ContractDetailWebAction()).getOtherPhoneList(caseSum));
		
		
		SQL sqlIntRate = SQL.begin()
				.sql("select actual_rte ir from FINANCIAL_AGREEMENT ")
				.sql("where contract_id=?", caseSum.getContractId()).end();
		Map<String, Object> irfm = JdbcTemplateEx.getInstance().findFirst(
				sqlIntRate);
		this.setTransientVar("creditRate", irfm.get("ir"));
		
		// 还款账号信息
		SQL sqlAccount = SQL
						.begin()
						.sql("select bm.business_partner_nme pname, bb.account_nbr accountNbr,bb.execution_dte executeDte,")
						.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_primary_id) as bank ,")
						.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_secondary_id) as branch ")
						.sql("from cm_case_sum ccs ")
						.sql("inner join bp_main bm on ccs.business_partner_id=bm.business_partner_id ")
						.sql("left join bp_bank bb on ccs.business_partner_id=bb.business_partner_id ")
						.sql("where ccs.case_id=?", caseId)
						.sql("and bb.account_nbr is not null order by bb.execution_dte")
						.end();
				
		List<?> account = JdbcTemplateEx.getInstance().find(sqlAccount);
		if (!account.isEmpty()){
			this.setTransientVar("account", account);
		}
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
 	    }else{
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
        RepossEntry reposs = RepossHelper.getInstance().getRepossByContractNo(caseId, null);
        		//(RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
        this.setTransientVar("reposs", reposs);
  	    
		//display collection script
		String taskCategoryId = request("taskTypeId").stringValue();
		String templateType = "1004";
		
		//预收次月应收利息
		BigDecimal preInterest = TaskHelper.getPreInterest(caseSum);
		this.setTransientVar("preInterest", preInterest);
		
		//5%提前还款手续费 改为提前还款补偿金
		BigDecimal eTCharge = TaskHelper.getEtCharge(caseSum);// 00016 Early Payout Charges
		this.setTransientVar("eTCharge",eTCharge);

		//补偿金参考
		BigDecimal EtChargeReference = TaskHelper.getEtCharge_Refer(caseSum);// 00016 Early Payout Charges
		this.setTransientVar("EtChargeReference",EtChargeReference);

		//获取补偿金费率 和 补偿金参考费率
		ContractSum contractSum = ContractSumHander.getInstance().getContractSumById(caseSum.getContractId()+"");
		this.setTransientVar("eTChargeRate",contractSum.getEtChargeRate());
		this.setTransientVar("eTChargeReferRate",contractSum.getEtChargeReferRate());
		//获取产品组信息
		this.setTransientVar("fpGroupNme",contractSum.getFpGroupNme());
		
		//停车费
		BigDecimal parkingFee = new BigDecimal(0);
		if(reposs!=null&&reposs.getParkingFee()!=null){
			parkingFee = new BigDecimal(Double.toString(reposs.getParkingFee()));
		}
		//待分配金额额
		BigDecimal unallocatedAmt =TaskHelper.getUnallocatedAmt(caseSum);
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
		BigDecimal ETAmt =TaskHelper.getEtAmt(caseSum);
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
		boolean isTBox = caseSum.getAssetModelDsc()==null?false:caseSum.getAssetModelDsc().toLowerCase().indexOf("tbox")>0;
		if(isTBox){
			if(AttachmentHandler.getInstance().isOutSr(this.getUserId(),this.getPositionId())){//判断是否电信用户或者其他外包用户
				setTransientVar("pcUserOrOutSr", "pcUserOrOutSr");
			}
			setTransientVar("isTBox", isTBox);
		}
		this.setTransientVar("taskCategoryId", taskCategoryId);
		this.setTransientVar("isCaseView", request("isCaseView") == null ? null : request("isCaseView").stringValue());
		//牌照类型
		SQL getAffiliatedFlag = SQL.begin().sql("select cc.licenseplate from contract_configuration cc where cc.contract_id=?",caseSum.getContractId()).end();
		Map AffiliatedFlagMap = JdbcTemplateEx.getInstance().findFirst(getAffiliatedFlag);
		if(AffiliatedFlagMap!=null){
			this.setTransientVar("licenseplate", AffiliatedFlagMap.get("licenseplate"));
		}

		String queryVA = request("queryVA").stringValue();
		if("Y".equals(queryVA)){
			for(Iterator<?> it=customerList.iterator();it.hasNext();){
				Map custinfo = (Map)it.next();
				String roleDsc = (String)custinfo.get("ROLE_DSC");
				String idNbr = (String)custinfo.get("BUSINESS_PARTNER_NBR");
				String idTypeCde = (String)custinfo.get("id_type_cde");
				if("Borrower".equals(roleDsc) && "10".equals(idTypeCde)){
					this.getVirtualAccount(idNbr, caseSum.getContractNo());
					break;
				}
			}
		}
		return success();
	}

	private String getVpsShowContent(CaseSumNew caseSum){
	    String result = null;
		String vps = caseSum.getVpsFlag();
		if("F".equals(vps)){
			result = "";
		}else if("T".equals(vps)){
			SQL sql = SQL.begin().sql("select bp.business_partner_nme as partnerName from bp_main bp,cm_case_sum cc,insurance_policy_detail ipd where bp.business_partner_id=ipd.vps_bp_id and cc.contract_id = ipd.contract_id and cc.case_id=?",caseSum.getCaseId()).end();
			Map resultMap =JdbcTemplateEx.getInstance().findFirst(sql);
			if(resultMap!=null && resultMap.get("partnerName")!=null){
                result = (String)resultMap.get("partnerName");
			}

		}
		return result;
	}

	private void dealAbsFlag(CaseSumNew caseSum){
		SQL sql = SQL.begin().sql("SELECT PAYTO_OTHER_IND,ABS_PROJECT as absProject FROM CONTRACT WHERE EXTERNAL_CONTRACT_NBR =?",caseSum.getContractNo()).end();
		Map resultMap =JdbcTemplateEx.getInstance().findFirst(sql);
		if(resultMap!=null && resultMap.get("absProject")!=null){
			String absProject = (String)resultMap.get("absProject");
			caseSum.setAbsFlag(absProject);
		}else{
			caseSum.setAbsFlag("空");
		}
		if(resultMap!=null && resultMap.get("PAYTO_OTHER_IND")!=null){
			this.setTransientVar("paytoOtherInd",(String)resultMap.get("PAYTO_OTHER_IND"));
		}else{
			this.setTransientVar("paytoOtherInd","");
		}
	}

	private void getVirtualAccount(String idNum, String contractNo){

		String sendUrl = TaskConstant.props.getProperty("VIRTUAL_ACCOUNT_URL");
		List params= new ArrayList();
		String results = "";

		try{
			JSONObject paramsJson = new JSONObject();
			paramsJson.put("idNumber",idNum);//身份证号码
			paramsJson.put("crContractNo",contractNo);//合同号
			params.add(paramsJson.toString());
			params.add(System.currentTimeMillis()+"");
			params.add(this.getSHA256Str("appid:"+TaskConstant.props.getProperty("VIRTUAL_APP_ID")));
//			results = HttpUtils.getInstance().postJSONString(sendUrl, params);

//			Map<String, String> headerMap = new HashMap<String, String>();
//			headerMap.put("traceid",System.currentTimeMillis()+"");
//			headerMap.put("signature",this.getSHA256Str("appid:"+TaskConstant.props.getProperty("VIRTUAL_APP_ID")));

			logger.info("【虚拟账号查询接口】HttpUtilByUrl调用,url=" + sendUrl + ",header_traceid="+ params.get(1) + ",header_signature="+ params.get(2)
					+ ",param=" + paramsJson.toString());
			Date startTime = new Date();
			results = HttpUtils.getInstance().postJSONString(sendUrl, params);
//			results = HttpUtilByUrl.sendPost(sendUrl,headerMap, params.get(0).toString(), "application/json","UTF-8").getResult();
			Date endTime = new Date();
			/*JSONObject objResult = new JSONObject();
			JSONObject objHeader = new JSONObject();
			JSONObject objBody = new JSONObject();
			objHeader.put("code","0");
			objBody.put("virtualAccount","888888");
			objBody.put("accountBankName","建设银行");
			objBody.put("virtualStatus","50");
			objResult.put("header",objHeader);
			objResult.put("body",objBody);
			results = objResult.toString();*/

			JSONObject object = new JSONObject(results);
			JSONObject headerObj = object.getJSONObject("header");
			if(headerObj!=null && "0".equals(headerObj.getString("code"))){//成功
				JSONObject body = object.getJSONObject("body");
				String settlementAccount = body.getString("settlementAccount");//活期结算账户
				String virtualAccount = body.getString("virtualAccount");//虚拟账户
				String accountBankName = body.getString("accountBankName");//账户银行名称
				String virtualStatus = body.getString("virtualStatus");//虚拟账户状态：10-已申请，50-正常，70-注销中，90-已注销
				this.setTransientVar("virtualAccount", settlementAccount + virtualAccount);
				this.setTransientVar("accountBankName", accountBankName);
				this.setTransientVar("virtualStatus", virtualStatus);
			}else{
				logger.error("【虚拟账号查询接口】返回异常,接口耗时="+ (endTime.getTime()-startTime.getTime())/1000 +"秒。url=" + sendUrl + ",param=" + params + ",results=" + results);
			}
			logger.info("【虚拟账号查询接口】返回正常,接口耗时="+ (endTime.getTime()-startTime.getTime())/1000 +"秒。results=" + results);
		}catch (Exception e){
			logger.error("【虚拟账号查询接口】调用异常,url=" + sendUrl + ",param=" + params + ",results=" + results);
			e.printStackTrace();
		}

	}

	private String getSHA256Str(String str){
		MessageDigest md;
		String result = "";
		try{
			md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(str.getBytes("UTF-8"));
			result = Hex.encodeHexString(hash);
		}catch(Exception e){
			e.printStackTrace();
		}

		return result;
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
		/*for(int i=0; i<collectionList.size(); i++){	洁茹的需求：高亮显示。还没落实
			Map tempMap = (Map) collectionList.get(i);
			String str = tempMap.get("collection_Comment")+"";
			str = str.replaceAll("待外包队列", "<b>待外包队列</b>");
			tempMap.put("collection_Comment",str);
		}*/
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
		
		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.caseId = ?",caseId).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		double maxAmount = 0;
		if(wfList!=null && wfList.size()>0){
			Writeoffs wf = (Writeoffs)wfList.get(0);
			this.setTransientVar("writeoffs", wf);
			SQL sqlfa = SQL.begin().sql("select f.ACTUAL_RTE*1.5 as INTEREST_RTE , c.JL_FLAG from FINANCIAL_AGREEMENT f,CM_CASE_SUM c where f.CONTRACT_ID = c.CONTRACT_ID AND f.CONTRACT_ID=?",wf.getContractId()).end();
			List faList = JdbcTemplateEx.getInstance().find(sqlfa);
			if(faList!=null && faList.size()>0){
				this.setTransientVar("interest_rte", faList.get(0));
				this.setTransientVar("JL_FLAG", ((Map)faList.get(0)).get("JL_FLAG"));
			}

			//当前结清金额的上限金额
			maxAmount = (wf.getApplyPricipal()==null?0:wf.getApplyPricipal()) + (wf.getLimitInterest()==null?0:wf.getLimitInterest());
		}
		SQL sqlrepay = SQL.begin().sql("select o from RepayEntryWriteOff o where o.caseId = ? order by o.entryTime desc",caseId).end();
		List repayList = HibernateTemplateEx.getInstance().findByHQL(sqlrepay);
		Map writeoffsHisMap = new HashMap();
		Map repayDetailMap = new HashMap();
		double sumTotal = 0;
		double sumPrincipal = 0;
		double sumPInterest = 0;
		double sumWInterest = 0;
		for(int i=0;i<repayList.size();i++){
			RepayEntryWriteOff rewo = (RepayEntryWriteOff)repayList.get(i);
			sumTotal = sumTotal + (rewo.getRepaymentAmt()==null ? 0 : rewo.getRepaymentAmt().doubleValue());
			SQL sqlWriteoffsHis = SQL.begin().sql("from WriteoffsHis where waiveoffId = ?",rewo.getEntryId()).end();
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

			SQL sqlRepayDetail = SQL.begin().sql("from RepayEntryDetail where entryId = ?",rewo.getEntryId()).end();
			List repayDetailList = HibernateTemplateEx.getInstance().findByHQL(sqlRepayDetail);
			RepayEntryDetail repayEntryDetail = null;
			if(repayDetailList!=null && repayDetailList.size()>0){
				for(int j=0; j<repayDetailList.size(); j++){
					repayEntryDetail = (RepayEntryDetail)repayDetailList.get(j);
					repayDetailMap.put(rewo.getEntryId()+repayEntryDetail.getRepaymentType(),repayEntryDetail.getRepaymentAmt());
					if(repayEntryDetail.getRepaymentType().equalsIgnoreCase("1")){
						sumPrincipal = sumPrincipal + (repayEntryDetail.getRepaymentAmt()==null ? 0 : repayEntryDetail.getRepaymentAmt().doubleValue());
					}else if(repayEntryDetail.getRepaymentType().equalsIgnoreCase("2")){
						sumPInterest = sumPInterest + (repayEntryDetail.getRepaymentAmt()==null ? 0 : repayEntryDetail.getRepaymentAmt().doubleValue());
					}else if(repayEntryDetail.getRepaymentType().equalsIgnoreCase("3")){
						sumWInterest = sumWInterest + (repayEntryDetail.getRepaymentAmt()==null ? 0 : repayEntryDetail.getRepaymentAmt().doubleValue());
					}
				}
			}

		}
		this.setTransientVar("writeoffsHisMap", writeoffsHisMap);
		repayDetailMap.put("sumTotal", new BigDecimal(sumTotal).setScale(2,BigDecimal.ROUND_HALF_UP)+"");
		repayDetailMap.put("sumPrincipal", new BigDecimal(sumPrincipal).setScale(2,BigDecimal.ROUND_HALF_UP)+"");
		repayDetailMap.put("sumPInterest", new BigDecimal(sumPInterest).setScale(2,BigDecimal.ROUND_HALF_UP)+"");
		repayDetailMap.put("sumWInterest", new BigDecimal(sumWInterest).setScale(2,BigDecimal.ROUND_HALF_UP)+"");
		this.setTransientVar("maxAmount", maxAmount<sumTotal ? 0 : new BigDecimal(maxAmount-sumTotal).setScale(2,BigDecimal.ROUND_HALF_UP)+"");
		this.setTransientVar("repayDetailMap", repayDetailMap);
		
		//诉讼费
  	    BigDecimal litiFee=new BigDecimal(0);
        litiFee= new ContentMapGenerator(caseId).getLitiFee();
        this.setTransientVar("litiFee", litiFee);
        
        //停车费即收车费
        RepossEntry reposs = RepossHelper.getInstance().getRepossByContractNo(caseId, null);
        		//(RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
        this.setTransientVar("reposs", reposs);
        
		//获取write of info
		this.setTransientVar("repayList", repayList);
		this.setTransientVar("caseId", caseId);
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
		String deductionResult = request("deductionResult").stringValue();
		String transactionCde = "";
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		if(deductionResult != null && deductionResult.equals("failure")){
			transactionCde = "00002";
		}
		if(deductionResult != null && deductionResult.equals("success")){
			transactionCde = "00001";
		}
		if(caseSum!=null){
			 List<DDPaymentInfoStr> ddList = new ArrayList<DDPaymentInfoStr>(); 
			  SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");  
			  String contractNo = caseSum.getContractNo();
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
		
		List<CaseOperate> operateList = OperateLinkHandler.getOperateList(this.getPositionId(),"0");
		this.setTransientVar("operateList", operateList);
		//tab页
		List<TabPage> tabPageList = TabPageLinkHandler.getTabPageList(this.getPositionId(),"0");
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


	public Object actViewTBox(){
		String url =TaskConstant.props.getProperty("TBOX_URL");
		String appId =TaskConstant.props.getProperty("TBOX_APPID");
		String key =TaskConstant.props.getProperty("TBOX_KEY");
		Long timeStamp =DateUtils.getSysDate().getTime();
		String contractNo = request("vin").stringValue();
		String token =EncryptPassWord.EncryptPwd(timeStamp.toString(), key);
		url =url +"?appId="+appId+"&token="+token+"&timestamp="+timeStamp+"&contract="+contractNo;
		this.setTransientVar("redirect", url);
		return finish();
	}
	
}
