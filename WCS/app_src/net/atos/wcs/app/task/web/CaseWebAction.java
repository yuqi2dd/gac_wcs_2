package net.atos.wcs.app.task.web;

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
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.contract.web.ContractDetailWebAction;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.memo.CaseMemo;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.payment.DDPaymentInfoStr;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.sms.CaseSumSms;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskHelper;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.Position;
import workbench.functions.content.services.ContentManager;
import workbench.functions.security.EncryptPassWord;
import workbench.utils.DateUtils;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class CaseWebAction extends AppWebAction{
	private final static Map MAP_WRITE_OFF_FLAG_2_DSC = new HashMap() {
		{
			put("Y", "已核销");
			put("W", "待核销");
			put("B", "正在申请核销");
			put("E", "CMS核销不通过");
		}
	};

	private final static Map MAP_REPOSSESSION_FLAG_2_DSC = new HashMap() {
		{
			put("N", "未收车");
			put("Y", "已收车");
			put("P", "已放车");
		}
	};

	/**
	 * 对应 客户信息、客户联系信息 联系电话
	 * */
	public Object actViewCaseContactInfo() {

		Map result = new HashMap();
		try {
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			result.put("contractNo", caseSum.getContractNo());
			String contractId = caseSum.getContractId().toString();
			result.put("contractId", contractId);
			SQL sqlPhone = SQL
					.begin()
					.sql("select * from (select T1.business_partner_role_cde,t1.BUSINESS_PARTNER_ROLE,t1.BUSINESS_PARTNER_NAME,T1.PHONE_TYPE,")
					.sql(" T1.PHONE_TYPE_CDE,T1.PHONE_NBR,T1.AREA_CODE,t2.is_validate,t5.MEMO from BD_CMS_CUSTOMER_PHONE_INFO t1")
					.sql(" left join BD_CMS_CUSTOMER_VALIDATE t2 on t1.contract_id=t2.contract_id")
					.sql(" and t1.business_partner_id=t2.business_partner_id and t1.business_partner_role_cde=t2.business_partner_role_cde")
					.sql(" and t1.phone_type_cde=t2.phone_type_cde and t1.phone_seq=t2.phone_seq")
					.sql(" left join BD_TELNBR_MEMO t5 on t1.contract_id=t5.contract_id and t1.PHONE_NBR=t5.TEL_NBR ")
					.sql(" where t1.contract_id=?", contractId)
					.sql(" and (t2.is_validate='Y' or t2.is_validate is null)")
					.sql(" UNION ALL")
					.sql(" select T3.business_partner_role_cde,t3.BUSINESS_PARTNER_ROLE,t3.BUSINESS_PARTNER_NAME,T3.PHONE_TYPE,T3.PHONE_TYPE_CDE,")
					.sql(" T3.PHONE_NBR,T3.AREA_CODE,t4.is_validate,t6.MEMO from BD_WCS_CUSTOMER_PHONE_INFO t3")
					.sql(" left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID=t4.ID")
					.sql(" left join BD_TELNBR_MEMO t6 on t3.contract_id=t6.contract_id and t3.PHONE_NBR=t6.TEL_NBR")
					.sql(" where t3.contract_id=?", contractId)
					.sql(" and t3.business_partner_role!='others'")
					.sql(" and (t3.status!='2' or t3.status is null)")
					.sql(" and (t4.is_validate='Y' or t4.is_validate is null)) order by business_partner_role_cde asc")
					.end();
			List cusinfolist = JdbcTemplateEx.getInstance().find(sqlPhone);
			result.put("cusinfolist", cusinfolist);

			SQL sqlAdress = SQL
					.begin()
					.sql("select * from (select T1.business_partner_role_cde,t1.BUSINESS_PARTNER_ROLE,t1.BUSINESS_PARTNER_NAME,T1.ADDRESS_TYPE,T1.ADDRESS_DETAIL,t2.is_validate from BD_CMS_CUSTOMER_ADDRESS_INFO t1")
					.sql(" left join BD_CMS_CUSTOMER_VALIDATE t2 on t1.contract_id=t2.contract_id")
					.sql(" and t1.business_partner_id=t2.business_partner_id and t1.business_partner_role_cde=t2.business_partner_role_cde")
					.sql(" and t1.ADDRESS_TYPE_CDE=t2.ADDRESS_TYPE_CDE")
					.sql(" where t1.contract_id=? and (t2.is_validate='Y' or t2.is_validate is null)",
							contractId)
					.sql(" UNION ALL")
					.sql(" select T3.business_partner_role_cde,T3.BUSINESS_PARTNER_ROLE,t3.BUSINESS_PARTNER_NAME,T3.ADDRESS_TYPE,T3.ADDRESS_DETAIL,t4.is_validate from BD_WCS_CUSTOMER_ADDRESS_INFO t3")
					.sql(" left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID=t4.ID")
					.sql(" where t3.contract_id=?", contractId)
					.sql(" and t3.business_partner_role!='others'")
					.sql(" and (t3.status!='2' or t3.status is null)")
					.sql(" and (t4.is_validate='Y' or t4.is_validate is null)) order by business_partner_role_cde asc")
					.end();
			List addrinfolist = JdbcTemplateEx.getInstance().find(sqlAdress);

			SQL sqlCustomerStr = SQL
					.begin()
					.sql("SELECT bc.ROLE_DSC,CS.CONTRACT_ID,cb.BUSINESS_PARTNER_ID,bm.BUSINESS_PARTNER_NME,bm.BUSINESS_PARTNER_NBR,lc.LOAN_CLASSIFICATION_DSC,"
							+ "oc.OCCUPATION_DSC,bi.gender_sts,(SELECT ID_CARD_DSC FROM ID_CARD_TYPE WHERE ID_CARD_CDE = bi.id_type_cde) AS ID_CARD_TYPE,bi.DOB_DTE,COMPANY.BUSINESS_PARTNER_NME as unit_name "
							+ "FROM CM_CASE_SUM cs "
							+ "LEFT JOIN CONTRACT ct ON CS.CONTRACT_ID = CT.CONTRACT_ID "
							+ "LEFT JOIN CONTRACT_BP cb ON CS.CONTRACT_ID = cb.CONTRACT_ID "
							+ "LEFT JOIN BP_ROLE br ON cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID "
							+ "LEFT JOIN BP_ROLE_CODE bc ON br.ROLE_CDE = bc.ROLE_CDE "
							+ "LEFT JOIN BP_INDIVIDUAL bi ON cb.BUSINESS_PARTNER_ID=bi.BUSINESS_PARTNER_ID "
							+ "LEFT JOIN OCCUPATION_CODE oc ON bi.OCCUPATION_CDE = oc.OCCUPATION_CDE "
							+ "LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE = lc.LOAN_CLASSIFICATION_CDE "
							+ "LEFT JOIN BP_MAIN bm ON cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID "
							+ "left join bp_relationship relation on (bm.business_partner_id = relation.BP_SECONDARY_ID and relation.RELATIONSHIP_CDE = '00001') "
							+ "left join bp_main company on company.business_partner_id = relation.BP_PRIMARY_ID "
							+ "where 1=1 "
							+ "and "
							+ " CASE_ID = '"
							+ caseId
							+ "' AND cb.ROLE_CDE in('00003','00004','00005')")
					.end();
			List customerList = JdbcTemplateEx.getInstance().find(
					sqlCustomerStr);
			// result.put"customerList", customerList);

			result.put("addrinfolist", addrinfolist);
			// 为了实现催收主信息页面中，客户基本信息合并显示，遍历查询结果塞到一个map中，在页面中再根据map内容获取
			Map custInfoMap = new HashMap();
			Map basicCustSize = new HashMap();

			for (Iterator<?> it = cusinfolist.iterator(); it.hasNext();) {
				Map custinfo = (Map) it.next();
				String key = ((String) custinfo.get("BUSINESS_PARTNER_ROLE") + (String) custinfo
						.get("BUSINESS_PARTNER_NAME")).toLowerCase();
				List custlist = new ArrayList();
				Integer custlistSize = 0;
				String[] custArr = new String[6];
				if (custInfoMap.containsKey(key)) {
					custlist = (List) custInfoMap.get(key);
					custlistSize = (Integer) basicCustSize.get(key);
				}
				custArr[0] = (String) custinfo.get("PHONE_TYPE");
				custArr[1] = (String) custinfo.get("PHONE_TYPE_CDE");
				custArr[2] = (String) custinfo.get("PHONE_NBR");
				custArr[3] = (String) custinfo.get("AREA_CODE");
				custArr[4] = "1";// 电话号码属性，用于页面输出判断
				custArr[5] = (String) custinfo.get("MEMO");
				custlist.add(custArr);
				custlistSize = custlistSize.intValue() + 1;
				custInfoMap.put(key, custlist);
				basicCustSize.put(key, custlistSize);
			}
			for (Iterator<?> it = addrinfolist.iterator(); it.hasNext();) {
				Map addrinfo = (Map) it.next();
				String key = ((String) addrinfo.get("BUSINESS_PARTNER_ROLE") + (String) addrinfo
						.get("BUSINESS_PARTNER_NAME")).toLowerCase();
				List custlist = new ArrayList();
				Integer custlistSize = 0;
				String[] custArr = new String[5];
				if (custInfoMap.containsKey(key)) {
					custlist = (List) custInfoMap.get(key);
					custlistSize = (Integer) basicCustSize.get(key);
				}
				custArr[0] = (String) addrinfo.get("ADDRESS_TYPE");
				custArr[1] = (String) addrinfo.get("ADDRESS_DETAIL");
				// custArr[2] = (String) custinfo.get("PHONE_NBR");
				// custArr[3] = (String) custinfo.get("AREA_CODE");
				custArr[4] = "2";// 地址属性，用于页面输出判断

				custlistSize = custlistSize.intValue() + 1;
				custlist.add(custArr);
				custInfoMap.put(key, custlist);
				basicCustSize.put(key, custlistSize);
			}

			result.put("custInfoMap", custInfoMap);
			//result.put("basicCustSize", basicCustSize);
			result.put("basicCustMap", customerList);
			result.put("salesContact",
					(new ContractDetailWebAction()).getOtherPhoneList(caseSum));
			
			SQL sqlCus = SQL.begin().sql("select * from CUSTOMER_VIEW cv where cv.CONTRACT_ID =?",contractId).end();
			List cuList = JdbcTemplateEx.getInstance().find(sqlCus);
			String proposalNbr="";
			
		    if (cuList==null || cuList.size()==0){
		    	 proposalNbr="";
		    }else{
		    	Map map =(Map) cuList.get(0);
		    	proposalNbr=map.get("PROPOSAL_NBR")+"";
		    }
		    result.put("proposalNbr", proposalNbr);
			result.put("state", "001");
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return finish();
	}

	/**
	 * 案件标识
	 * @return
	 */
	public Object actViewCaseFlag(){
		Map rresult = new HashMap();
		try {
			Map result = new HashMap();
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			String contractId = caseSum.getContractId().toString();
			
			// display fraud flag and clientGroup flag
			SQL sqlfraud = SQL
					.begin()
					.sql("select t1.case_id,t2.FRAUD_NAME,t3.CLIENT_GROUP_NAME from cm_case_sum t1 ")
					.sql("left join CT_FRAUD t2 on t1.FRAUD_CODE=t2.FRAUD_ID ")
					.sql("left join CT_SENSITIVE_CLIENT_GROUP t3 on t1.CLIENT_GROUP_CODE=t3.CLIENT_GROUP_ID ")
					.sql("where t1.contract_id=?", contractId).end();
			List fraud = JdbcTemplateEx.getInstance().find(sqlfraud);
			Map fraudmap = new HashMap();
			if (!(fraud == null || fraud.size() == 0)) {
				fraudmap = (Map) fraud.get(0);
			}
	
			result.put("fraudName", fraudmap.get("FRAUD_NAME"));
			result.put("sensitiveCustomerFlag", fraudmap.get("CLIENT_GROUP_NAME"));
			result.put("odLBFlag", caseSum.getOdLBFlag());
			result.put("writeOffFlag", caseSum.getWriteOffFlag());
			result.put("absFlag", caseSum.getAbsFlag());
			result.put("vpsFlag", caseSum.getVpsFlag());
			result.put("collectionPauseFlag",caseSum.getCollectionPauseFlag());
			result.put("repossStatus",caseSum.getRepossStatus());
			result.put("ncaWriteoffFlag",caseSum.getNcaWriteoffFlag());
			result.put("gapInsuranceFlag",caseSum.getGapInsuranceFlag());
			result.put("riskLevel",caseSum.getRiskLevel());
			result.put("reasonCode",caseSum.getReasonCode());
			OutsourceCase outsourceCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);//(OutsourceCase) HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
			result.put("status", outsourceCase==null?"":outsourceCase.getStatus());
			
			rresult.put("data", result);
			rresult.put("state", STATUS_SUCC);
			
		} catch (Exception e) {
			rresult.put("state", "000");
			rresult.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(rresult);
		return success();
	}
	/**
	 * 合同详情
	 * 
	 * @return
	 */
	public Object actViewContractDetails(){
		Map rresult = new HashMap();
		try {
			Map result = new HashMap();
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			result.put("requestStatusDsc", caseSum.getRequestStatusDsc());
			result.put("financialProductNme", caseSum.getFinancialProductNme());
			result.put("stateNme", caseSum.getStateNme());
			result.put("cityNme", caseSum.getCityNme());
			result.put("contractStartDte", caseSum.getContractStartDate());
			result.put("contractEndDte", caseSum.getContractEndDate());
			result.put("contractCreationDte", caseSum.getContract().getContractCreationDte());
			result.put("contractSignDte", caseSum.getContract().getContractSignDte());
			result.put("financedAmt", caseSum.getFinancedAmt());
			result.put("rentalTerms", caseSum.getRentalTerms());
			result.put("cashDepositPct", caseSum.getCashDepositPct());
			result.put("residueTotalAmt", caseSum.getResidueTotalAmt());
			result.put("totalPaidPrincipal", caseSum.getTotalPaidPrincipal());
			result.put("paymentDD", caseSum.getPaymentDD());
			result.put("balloonRestructureStatus", caseSum.getBalloonRestructureStatus());
			result.put("writeOffFlag", caseSum.getWriteOffFlag());
			result.put("residualAmt", caseSum.getResidualAmt());
			result.put("writeOffFlag", caseSum.getWriteOffFlag());
			
			SQL sqlIntRate = SQL.begin()
					.sql("select actual_rte ir from FINANCIAL_AGREEMENT ")
					.sql("where contract_id=?", caseSum.getContractId()).end();
			Map<String, Object> irfm = JdbcTemplateEx.getInstance().findFirst(
					sqlIntRate);
			result.put("creditRate", irfm.get("ir"));
			
			rresult.put("data", result);
			rresult.put("state", STATUS_SUCC);
		} catch (Exception e) {
			rresult.put("state", "000");
			rresult.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(rresult);
		return success();
			
	}
	/**
	 * 
	 * @return
	 */
	public Object actViewCaseBasicInfo(){
		Map rresult = new HashMap();
		try {
			Map result = new HashMap();
			String caseId = request("caseId").stringValue();
			
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			String contractId = caseSum.getContractId().toString();
			
			result.put("overdueDD",caseSum.getDisplayFlag().equals("Y")? caseSum.getOverdueDD():"0");
			result.put("lastPaidDate", caseSum.getLastPaidDate());
			result.put("lastPaidAmt", caseSum.getLastPaidAmt());
			result.put("respossFeeAmt", caseSum.getRespossFeeAmt());
			result.put("requestStatusCde", caseSum.getRequestStatusCde());
			if(!"Y".equals(caseSum.getWriteOffFlag())&&("24".equals(caseSum.getRequestStatusCde())||"25".equals(caseSum.getRequestStatusCde()))){
				result.put("totalOdAmt",0);
				result.put("odPricipalAmt", 0);
				result.put("odInterestAmt",0);
				result.put("odCollFeeAmt", 0);
				result.put("odPenaltyAmt",0);
				result.put("rentalTotalOdAmt", 0);
				result.put("unduePrincipalAmt", 0);
				result.put("residuePrincipalAmt", 0);
				result.put("preInterest", 0);
				result.put("eTCharge", 0);
				result.put("otherFee", 0);
				result.put("ETAmt", 0);
				result.put("unallocatedAmt", 0);
			}else{
				result.put("totalOdAmt", caseSum.getTotalOdAmt());
				result.put("odPricipalAmt", caseSum.getOdPricipalAmt());
				result.put("odInterestAmt", caseSum.getOdInterestAmt());
				result.put("odCollFeeAmt", caseSum.getOdCollFeeAmt());
				result.put("odPenaltyAmt", caseSum.getOdPenaltyAmt());
				result.put("rentalTotalOdAmt", caseSum.getRentalTotalOdAmt());
				result.put("unduePrincipalAmt", caseSum.getUnduePrincipalAmt());
				result.put("residuePrincipalAmt", caseSum.getResiduePrincipalAmt());
				 // 预收次月应收利息
		        BigDecimal preInterest = TaskHelper.getPreInterest(caseSum);
		        result.put("preInterest", preInterest);
		        // 5%提前还款手续费
	 			BigDecimal eTCharge = TaskHelper.getEtCharge(caseSum);// 00016 Early
	 			result.put("eTCharge", eTCharge);
	 			result.put("EtChargeReference", ContractSumHander.getInstance().getContractSumById(caseSum.getContractId()+"").getEtChargeRefer());
	 			// 除未偿催收工本费与收车费的其他费用
	 			BigDecimal otherFee = new BigDecimal(0);
	 			BigDecimal OdChargeAmt = new BigDecimal(0);
	 			BigDecimal RespossFeeAmt = new BigDecimal(0);
	 			BigDecimal OdCollFeeAmt = new BigDecimal(0);
	 			if (caseSum.getOdChargeAmt() != null)
	 				OdChargeAmt = caseSum.getOdChargeAmt();
	 			if (caseSum.getRespossFeeAmt() != null)
	 				RespossFeeAmt = caseSum.getRespossFeeAmt();
	 			if (caseSum.getOdCollFeeAmt() != null)
	 				OdCollFeeAmt = caseSum.getOdCollFeeAmt();
	 			otherFee = OdChargeAmt.subtract(RespossFeeAmt).subtract(OdCollFeeAmt);
	 			otherFee = otherFee.setScale(2, BigDecimal.ROUND_HALF_UP);
	 			result.put("otherFee", otherFee);
	 			// 当天E.T结清金额
	 			BigDecimal ETAmt = TaskHelper.getEtAmt(caseSum);
	 			result.put("ETAmt", ETAmt);
	 			// 待分配金额额
	 			BigDecimal unallocatedAmt = TaskHelper.getUnallocatedAmt(caseSum);
	 			result.put("unallocatedAmt", unallocatedAmt);
	 			
			}
			String overdueDate = "";
			int days = 0;
			if(caseSum.getDisplayFlag().equals("Y")){
				SQL sqlod = SQL
					.begin()
					.sql("select min(rental_id) as rental_id, min(to_char(due_dte,'yyyy-MM-dd')) as overdue_date from REPAYMENT_PLAN t ")
					.sql("where contract_id=?", contractId)
					.sql("and ( t.settle_amt<t.rental_amt or (t.settle_amt is null and t.rental_amt>0))")
					.end();
				Map oddate = JdbcTemplateEx.getInstance().findFirst(sqlod);
				if (oddate == null) {
					overdueDate = "";
				} else {
				// overdueDate=(Date)oddate.get("overdue_date");
					overdueDate = (String) (oddate.get("overdue_date") == null ? "" : oddate.get("overdue_date"));
				}
				
				Integer previousRental = caseSum.getCurrRentalId();
				if (previousRental != null) {
					previousRental = previousRental - 1;
				}
				SQL sqlcurr1 = SQL
						.begin()
						.sql("select * from REPAYMENT_PLAN t where t.contract_id=?",
								contractId).sql("and t.rental_id=?", previousRental)
						.end();
		
				Map Mapcurr1 = JdbcTemplateEx.getInstance().findFirst(sqlcurr1);
				
				Date curr1 = DateUtils.getBusinessDate("0001");
				Date due_date = null;
				if (Mapcurr1 == null) {
					days = 0;
				} else {
					String settleAmt = Mapcurr1.get("settle_amt") == null ? ""
							: Mapcurr1.get("settle_amt") + "";
					due_date = (Date) Mapcurr1.get("DUE_DTE");
					try {
						if (settleAmt == null || "".equals(settleAmt)) {
							days = CaseWebAction.daysBetween(due_date, curr1);
						} else {
							days = 0;
						}
					} catch (ParseException e) {
						logger.info("转换异常："+e.getMessage(),e);
					}
					if (days < 0) {
						days = 0;
					}
				}
			}
			result.put("overdueDate", overdueDate);
			
			// current rental overdue days
			result.put("days", days);
			// 当期还款计划
			String currRentalId=caseSum.getCurrRentalId()==null?"":(caseSum.getCurrRentalId()+"");
			SQL sqlcurr = SQL.begin().sql("select RENTAL_AMT from REPAYMENT_PLAN t where t.contract_id=?",contractId)
	                .sql( "and t.rental_id=?",currRentalId)
	                .end();

	        Map Mapcurr =JdbcTemplateEx.getInstance().findFirst(sqlcurr);
	        result.put("rentalAmt", Mapcurr == null ?"":Mapcurr.get("RENTAL_AMT"));
	       
	        // 诉讼费
	        BigDecimal litiFee = new BigDecimal(0);
 			litiFee = new ContentMapGenerator(caseId).getLitiFee();
 			result.put("litiFee", litiFee);
 					
			rresult.put("data", result);
			rresult.put("state", STATUS_SUCC);
		} catch (Exception e) {
			rresult.put("state", "000");
			rresult.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(rresult);
		return success();
	}

	/**
	 * 代购信息
	 * @return
	 */
	public Object actViewCaseStrawBuyer(){
		Map result = new HashMap();
		
		String caseId = request("caseId").stringValue();
		try{
			// 代购信息
			SQL sqlStraw = SQL.begin()
							.sql("select o from StrawBuyer o where o.caseId = ? ", caseId)
							.end();
			
			StrawBuyer sb = (StrawBuyer) HibernateTemplateEx.getInstance()
							.findOneByHql(sqlStraw);
			result.put("Straw", sb);
			result.put("state", "001");
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
			
	}
	
	/**
	 * 经销商信息
	 * @return
	 */
	public Object actViewDealerInfo(){
		Map rresult = new HashMap();
		try {
			Map result = new HashMap();
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			String contractId = caseSum.getContractId().toString();

			// 经销商信息
			SQL sqlDealer = SQL
					.begin()
					.sql("SELECT bd.* FROM contract t join BD_DEALER bd on t.bp_dealer_id = bd.dealer_id where t.contract_id=?",
							contractId).end();
			List dealerList = JdbcTemplateEx.getInstance().find(sqlDealer);
			String dealerName = "";
			String dealerAddr = "";
			String dealerPhone = "";
			String dealerContractPhone = "";
			String isHelpCollection = "";
			String dealerContractName = "";
			if (dealerList == null || dealerList.size() == 0) {
				// proposalNbr="";
			} else {
				Map map = (Map) dealerList.get(0);
				dealerName = (String) (map.get("dealer_name") == null ? "" : map
						.get("dealer_name"));
				dealerAddr = (String) (map.get("dealer_addr") == null ? "" : map
						.get("dealer_addr"));
				dealerPhone = (String) (map.get("dealer_phone") == null ? "" : map
						.get("dealer_phone"));
				dealerContractPhone = (String) (map.get("dealer_contact_phone") == null ? ""
						: map.get("dealer_contact_phone"));
				isHelpCollection = (String) (map.get("is_help_collection") == null ? ""
						: map.get("is_help_collection"));
				dealerContractName = (String) (map.get("dealer_contact_name") == null ? ""
						: map.get("dealer_contact_name"));
			}

			result.put("dealerName", dealerName);
			result.put("dealerAddr", dealerAddr);
			result.put("dealerPhone", dealerPhone);
			result.put("dealerContractPhone", dealerContractPhone);
			result.put("isHelpCollection", isHelpCollection);
			result.put("dealerContractName", dealerContractName);
			
			rresult.put("data", result);
			rresult.put("state", STATUS_SUCC);
		}catch (Exception e) {
			rresult.put("state", "000");
			rresult.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(rresult);
		return success();
	}
	/**
	 * 对应 车辆基本信息
	 * */
	public Object actViewCaseCarInfo() {
		Map rresult = new HashMap();
		try {
			Map result = new HashMap();
			
			String caseId = request("caseId").stringValue();
			RepossEntry reposs =RepossHelper.getInstance().getRepossByContractNo(caseId, null);
			//(RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
		        
			result.put("collectionPart", reposs==null?"":reposs.getCollectionPart());
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			result.put("assetModelDsc", caseSum.getAssetModelDsc());
			boolean isTBox = caseSum.getAssetModelDsc()==null?false:caseSum.getAssetModelDsc().toLowerCase().indexOf("tbox")>0;
			boolean pc =false;
			
			if(isTBox){
				if(AttachmentHandler.getInstance().isOutSr(this.getUserId(),this.getPositionId())){//判断是否电信用户或者其他外包用户
					pc=true;
				}
			}
			result.put("isTBox",isTBox?(pc?"N":"Y"):"N");
			result.put("vinNbr", caseSum.getVinNbr());
			result.put("vehicleRegNbr", caseSum.getVehicleRegNbr());
			result.put("repossDate", caseSum.getRepossDate());
		    result.put("repossStatus", caseSum.getRepossStatus()) ;
			// 发动机号
			String engineNbr = caseSum.getEngineNo();
			result.put("engineNo", engineNbr);
			rresult.put("data", result);
			rresult.put("state", "001");
			
		} catch (Exception e) {
			rresult.put("state", "000");
			rresult.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(rresult);
		return success();
	}

	/**
	 * 还款账号信息
	 * @return
	 */
	public Object actViewCasePaymentAccouts(){
		Map result = new HashMap();
		try {
			String caseId = request("caseId").stringValue();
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
				
			result.put("account", account);
			result.put("state", STATUS_SUCC);
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 案件并行状态
	 * @return
	 */
	public Object actViewParallelTask(){
		Map result = new HashMap();
		try {
			String caseId = request("caseId").stringValue();
			
			String taskId = request("taskId").stringValue();
			
			// parallel task
						
			SqlBuilder tasklistbuilder = SQL
					.begin()
					.sql("select task_category_name taskCategory,p.position_name position,user_id userid "
							+ "from th_ru_task task,sm_position p "
							+ "where case_id=? and task.position_id=p.position_id",
							caseId).sql(" and task.closed_time is null");
			if (taskId != null && !"".equals(taskId)) {
				tasklistbuilder.sql(" and task.task_Id!=?", taskId);
			}
			List<?> taskList = JdbcTemplateEx.getInstance().find(
					tasklistbuilder.end());
			result.put("parallelTask", taskList);
	
			result.put("state", STATUS_SUCC);	
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 话术指引 
	 * */
	public Object actViewCaseOtherInfo() {
		Map result = new HashMap();
		try {
			String taskCategoryId = request("taskTypeId").stringValue();
			String taskId = request("taskId").stringValue();
			if(taskId == null||!"".equals(taskId)){
				RuTask rutask = (RuTask) HibernateTemplateEx.getInstance()
					.get(RuTask.class, taskId);
				taskCategoryId = rutask.getTaskCategoryId();
			}
			String templateType = "1004";
			
	
			// 话术指引
			SQL sqlScript = SQL
					.begin()
					.sql("select t.CONTENT_TEMPLATE_NAME,t.CONTENT_TEMPLATE_DOCUMENT "
							+ "from TM_CONTENT_TEMPLATE t "
							+ "left join TMP_TASK_AUTH t2 on t.content_template_id = t2.template_id "
							+ "where t2.task_category_id =? and t2.content_type_id =?",
							taskCategoryId, templateType).end();
			List scriptList = JdbcTemplateEx.getInstance().find(sqlScript);
			List newScriptList = null;
	
			if (scriptList != null && scriptList.size() > 0) {
				newScriptList = new ArrayList();
				for (int i = 0; i < scriptList.size(); i++) {
					Map map = (Map) scriptList.get(i);
					ContentTemplate ct = new ContentTemplate();
					ct.setContentTemplateName(map.get("CONTENT_TEMPLATE_NAME") + "");
					String content = map.get("CONTENT_TEMPLATE_DOCUMENT") + "";
					if (content != null && !"".equals(content)) {
						CaseSumSms caseSumSms = (CaseSumSms) EntityManager.get(
								CaseSumSms.class, requestCaseId());
						content = ContentManager.getInstance().generateMultil(
								content, caseSumSms, null);
					}
					ct.setContentTemplateDocument(content);
					newScriptList.add(ct);
				}
			}
			result.put("scriptList", newScriptList);
	
			
			result.put("state", "001");
		} catch (Exception e) {
			result.put("state", "000");
			result.put("msg", "查询异常：" + e.getMessage());
			logger.error("查询异常：+" + e.getMessage(), e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	public static int daysBetween(Date smdate, Date bdate)
			throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		smdate = sdf.parse(sdf.format(smdate));
		bdate = sdf.parse(sdf.format(bdate));
		Calendar cal = Calendar.getInstance();
		cal.setTime(smdate);
		long time1 = cal.getTimeInMillis();
		cal.setTime(bdate);
		long time2 = cal.getTimeInMillis();
		long between_days = (time2 - time1) / (1000 * 3600 * 24);

		return Integer.parseInt(String.valueOf(between_days));
	}
  
	/**
	 * 催收历史-催收历史
	 * @return
	 */
	public Object actViewCollectHS(){
		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String userid= request("userid").stringValue();
			String actionCode= request("actionCode").stringValue();
			String memo= request("memo").stringValue();
			String collectionDate1= request("collectionDate1").stringValue();
			String collectionDate2= request("collectionDate2").stringValue();
			
			StringBuilder conditionBuilder=new StringBuilder();
			//用户ID
			if(userid!=null&&!("".equals(userid))){
				conditionBuilder.append(" and o.COLLECTION_USER like '%").append(userid.trim()).append("%' ");
			}
			//催收代码
			if(actionCode!=null&&!("".equals(actionCode))){
				conditionBuilder.append(" and o.COLLECTION_CODE_NAME like '%").append(actionCode.trim()).append("%' ");
			}
			//备注
			if(memo!=null&&!("".equals(memo))){
				conditionBuilder.append(" and o.COLLECTION_COMMENT like '%").append(memo.trim()).append("%' ");
			}
			//催收时间
			if(collectionDate2!=null&&!("".equals(collectionDate2))&&(collectionDate1==null||collectionDate1.equals(""))){
				conditionBuilder.append(" and o.create_Datetime <= ").append("to_date('"+collectionDate2+"','YYYY-MM-DD')");
			}
			if(collectionDate1!=null&&!("".equals(collectionDate1))&&(collectionDate2==null||collectionDate2.equals(""))){
				conditionBuilder.append(" and o.create_Datetime >= ").append("to_date('"+collectionDate1+"','YYYY-MM-DD')");
			}
			if(collectionDate1!=null&&!("".equals(collectionDate1))&&collectionDate2!=null&&!("".equals(collectionDate2))){
				conditionBuilder.append(" and o.create_Datetime between ").append("to_date('"+collectionDate1+"','YYYY-MM-DD')").append(" and ").append("to_date('"+collectionDate2+"','YYYY-MM-DD')");
			}
			
			String conditionStr=conditionBuilder.toString();
			SQL sqlColl = SQL.begin().sql("select * from bd_Cust_Collection o where o.case_Id=?",caseId)
					.sql(conditionStr)
					.sql(" order by o.create_Datetime desc").end();
			JsonPager pager = pager(sqlColl);
			result.put("pager", pager);
			
			//List<CustCollection> collectionList = JdbcTemplateEx.getInstance().find(sqlColl);
			result.put("state", "001");
			//result.put("collectionList", collectionList);
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
		   logger.error("查询异常：+"+e.getMessage(),e);
		}
	 
	   paraseJsonDateFormatDefault(result);
	   return success();
	}
	
	/**
	 * 催收历史-任务轨迹
	 * @return
	 */
	public Object actViewCollectHSTask(){
    	Map result   = new HashMap();
    	
    	try{
    		String caseId = request("caseId").stringValue();
    		Position p =(Position)HibernateTemplateEx.getInstance().get(Position.class, getPositionId());
    		result.put("state", "001");
    		if(!"Y".equals(p.getIsOutsource())){
    			SQL sql = SQL.begin().sql("SELECT tt.USER_ID,tt.create_type,tt.HANDLER,TT.TASK_CATEGORY_ID,TT.TASK_CATEGORY_NAME,SP.POSITION_NAME,TT.CREATE_TIME,TT.CLOSED_TIME,tt.IS_ENTRUSTMENT,be.VALID,be.NEWUSER_ID,tt.follow_up_ps from TH_RU_TASK tt LEFT JOIN SM_POSITION sp ON tt.POSITION_ID=SP.POSITION_ID LEFT JOIN BD_CASE_ENTRUSTMENT be ON tt.TASK_ID = be.TASK_ID WHERE TT.CASE_ID = ? order by tt.CREATE_TIME desc",caseId).end();
    			//JsonPager pager = pager(sql);
    			List taskList = JdbcTemplateEx.getInstance().find(sql);
    			result.put("taskList", taskList);
    			//this.setTransientVar("taskList", taskList);
    			result.put("Power", "Y");
    		}else if("Y".equals(p.getIsOutsource())){
    			result.put("Power", "N");
    		}
    	}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
    	}
    	paraseJsonDateFormatDefault(result);
		return success();
	}
    
    /**
	 * 催收历史-行动代码 
	 * @return
	 */
    
	public Object actViewCollectHSSysColl(){
    	  
    	Map result   = new HashMap();
    	
    	try{
    		String caseId = request("caseId").stringValue();
       	 
        	String hql = "from SysCollection sc where sc.caseId='"+ caseId +"'";
    		List<SysCollection> syCollectionList =  HibernateTemplateEx.getInstance().find(hql);
    		result.put("state", "001");
			result.put("syCollectionList", syCollectionList);
    	}catch(Exception e){
    		result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
		   logger.error("查询异常：+"+e.getMessage(),e);
    	}
    	paraseJsonDateFormatDefault(result);
		return success();
	}

    /**
   	 * 催收历史-最新一条行动备注 
   	 * @return
   	 */
    public Object actViewCollectHSMemo(){
    	  
    	Map result   = new HashMap();
    	
    	try{
    		String caseId = request("caseId").stringValue();
    		SQL sqlMemo = SQL.begin().sql("select o from CaseMemo o where o.caseId = ? order by o.createTime desc",caseId).end();
    		List memoList = HibernateTemplateEx.getInstance().findByHQL(sqlMemo);
    		if(memoList!=null&&memoList.size()>0){
    			Object o = memoList.get(0);
    			result.put("state", "001");
    			result.put("lastMemo", o);
    		}else{
    			result.put("state", "002");
    			result.put("msg", "没有查询到结果");
    		}
    	}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
    	}
    	paraseJsonDateFormatDefault(result);
    	return success();
   	}

    /**
     * 扣款流水
     * @return
     */
	public Object actViewDDpayment(){
		Map result   = new HashMap();
    	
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
			try{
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
				}else if(transactionCde.equals("00002")){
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
				 result.put("state", "001");
				 result.put("ddList", ddList);
				 
			}catch(Exception e){
				result.put("state", "000");
				result.put("msg", "查询异常："+e.getMessage());
				logger.error("查询异常："+e.getMessage(),e);
			}
		}
		paraseJsonDateFormatDefault(result);
    	return success();
		
	}
	/**
	 * 查看还款计划
	 * @return
	 */
	public Object actViewPlan(){
		Map result   = new HashMap();
		String caseId=request("caseId").stringValue();
		try{
			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class,caseId);
			if(caseSum!=null){
				SQL sql=SQL.begin()
						.sql("SELECT rp.rental_id,rp.due_dte,ras.principal_amt,ras.interest_amt,ras.monthly_interest_amt,")
						.sql("ras.compound_interest_amt,rp.rental_amt,rp.settle_amt,ras.principal_outstanding_amt, ")
						.sql("(SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as payDate,")
						.sql("(SELECT sum(ro.overdue_dd) FROM rental_overdue ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as overdue_dd ")
						.sql("FROM repayment_plan rp ")
						.sql("left join rental_amortization_schedule ras on (rp.contract_id=ras.contract_id and rp.rental_id=ras.rental_id) ")
						.sql("WHERE rp.contract_id=?",caseSum.getContractId())
						.sql(" order by rp.rental_id")
						.end();
				
				List<Map<String, Object>> planList=JdbcTemplateEx.getInstance().find(sql);
				result.put("state", "001");
				result.put("planList", planList);
			}
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormat(result,"yyyy-MM-dd");
		return success();
	}
	
	/**
	 * 保存/删除备注
	 * @return
	 * @throws Exception 
	 */
	public Object actSaveMemo() throws Exception{
		Map result   = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String memoContent = request("memoContent").stringValue();
			
			SQL sqlMemo = SQL.begin().sql("select o from CaseMemo o where o.caseId = ? order by o.createTime desc",caseId).end();
			List memoList = HibernateTemplateEx.getInstance().findByHQL(sqlMemo);
			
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
			if(memoContent!=null){
				try {
					memoContent =java.net.URLDecoder.decode(memoContent,"UTF-8");
				} catch (Exception e) {
					result.put("state", "000");
					result.put("msg", "查询异常："+e.getMessage());
					logger.error("查询异常："+e.getMessage(),e);
				}
			}
			caseMemo.setMemoContent(memoContent);
			caseMemo.setUserId(this.getUserId());
			
			HibernateTemplateEx.getInstance().save(caseMemo);
			HibernateTemplateEx.getInstance().flush();
			result.put("state", "001");
				

		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormat(result,"yyyy-MM-dd");
		return finish();
	}

	/**
	 *  查看案件备注历史记录
	 * */
	public  Object actQueryCaseMemo(){
		Map result   = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
		//获取memo列表  
			SQL sqlMemo = SQL.begin().sql("select o from CaseMemo o where o.caseId = ? order by o.createTime desc",caseId).end();
			List memoList = HibernateTemplateEx.getInstance().findByHQL(sqlMemo);
			//修改， 拿出最新的一条备注
			if(memoList!=null && memoList.size()>0){
				result.put("lastMemo",memoList.get(0));
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormat(result,"yyyy-MM-dd");
		return finish();		
				
	}

	public Object actViewTBox(){
		Map result   = new HashMap();
		try{
			String url =TaskConstant.props.getProperty("TBOX_URL");
			String appId =TaskConstant.props.getProperty("TBOX_APPID");
			String key =TaskConstant.props.getProperty("TBOX_KEY");
			Long timeStamp =DateUtils.getSysDate().getTime();
			String caseId = request("caseId").stringValue();
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
					.get(CaseSumNew.class, caseId);
			String contractNo = caseSum.getContractNo();
			String token =EncryptPassWord.EncryptPwd(timeStamp.toString(), key);
			url =url +"?appId="+appId+"&token="+token+"&timestamp="+timeStamp+"&contract="+contractNo;
			this.setTransientVar("redirect", url);
			result.put("redirect", url);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormat(result,"yyyy-MM-dd");
		return finish();	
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
		                	logger.error("sort："+ne.getMessage(),ne);
		                }catch(IllegalAccessException ie){   
		                	logger.error("sort："+ie.getMessage(),ie);   
		                }catch(InvocationTargetException it){   
		                	logger.error("sort："+it.getMessage(),it);   
		                }   
		                return ret;   
		            }   
		         });   
		    }   
	}  
}
