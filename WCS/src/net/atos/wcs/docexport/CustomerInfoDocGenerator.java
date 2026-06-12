package net.atos.wcs.docexport;

import java.io.File;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cms.GacBpAddress;
import net.atos.wcs.entity.cms.GacBpMain;
import net.atos.wcs.entity.cms.GacBpPhone;
import net.atos.wcs.entity.cms.GacContract;
import net.atos.wcs.entity.contractBp.GacContractBp;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateFormatUtils;
import workbench.utils.DateUtils;
import workbench.utils.Word2007Utils;

public class CustomerInfoDocGenerator extends BasicDocGenerator {
	
	@Override
	public Map<String, Object> generateContents(Map<String, Object> params)
			throws Exception {

		return params;
	}
	

	public void generateDocx(File templateFile,Map<String, Object> params,File destFile){
		String contractNo = (String) params.get("contractNo");
		SQL sql = 
				SQL.begin()
					.sql("from CaseSumNew cs  where cs.contractNo =?",contractNo)
					.end();
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(sql);
		ContentMapGenerator cgenerator=new ContentMapGenerator(caseSum.getCaseId());
		
		GacBpMain bpMain = caseSum.getBpMain();
		Set<GacBpAddress> bpAddresses = bpMain.getBpAddresses();
		Set<GacBpPhone> bpPhones=bpMain.getBpPhones();
		GacContract contract =  caseSum.getContract();

		Map<String, Object> rsMap = new HashMap<String, Object>();
		rsMap.put("CurrentDate", DateUtils.getBusinessDate("yyyy-MM-dd", "0001"));
		
		//借款人信息
		rsMap.put("Borrower", bpMain.getBusinessPartnerNme());
		
		String Address2="";
		String Address3="";
		String Address6="";
		for (Iterator<GacBpAddress> iter = bpAddresses.iterator(); iter.hasNext();) {
			GacBpAddress bpAddresse = iter.next();
		   if("00002".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address2 = bpAddresse.getBuildingNme();
		   }if("00003".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address3=bpAddresse.getBuildingNme(); //办公地址 
		   }if("00006".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address6 = bpAddresse.getBuildingNme();  //户口地址
		   }
		}
		rsMap.put("Address2", Address2);
		rsMap.put("Address3", Address3);
		rsMap.put("Address6", Address6);
		
		String Phone2="";
		String Phone1="";
		String Phone3="";
		for (Iterator<GacBpPhone> iter = bpPhones.iterator(); iter.hasNext();) {
			GacBpPhone bpPhone = iter.next();
		   if("00001".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone2= bpPhone.getAreaCde()+bpPhone.getPhoneNbr();   //单位电话 区号
		   }if("00002".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone1=bpPhone.getAreaCde()+bpPhone.getPhoneNbr();    //家庭电话
		   }if("00003".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone3=bpPhone.getPhoneNbr();    //手机
		   }
		}
		rsMap.put("Phone2", Phone2);
		rsMap.put("Phone1", Phone1);
		rsMap.put("Phone3", Phone3);
		
		//共同借款人信息 和 担保人信息
		SQL CoBorrowerSql = 
			SQL.begin()
				.sql("from GacBpMain bm  where bm.businessPartnerId =(select bp.id.businessPartnerId from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde ='00004') ",
						caseSum.getContractId()+"")
				.end();
		GacBpMain coBorrower = 
			(GacBpMain)HibernateTemplateEx.getInstance().findOneByHql(CoBorrowerSql);
		if(coBorrower!=null) {
			//增加共同借款人单位名称  
			rsMap.put("CoCompany", coBorrower.getTradeNme());
			
			rsMap.put("CoBorrower", coBorrower.getBusinessPartnerNme());
			Set<GacBpAddress> CoAddresses = coBorrower.getBpAddresses();
			Set<GacBpPhone> CoPhones=coBorrower.getBpPhones();
			for (Iterator<GacBpAddress> iter = CoAddresses.iterator(); iter.hasNext();) {
				GacBpAddress CoAddress = iter.next();
			   if("00002".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress2", CoAddress.getBuildingNme());
			   } if("00003".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress3", CoAddress.getBuildingNme());
			   }if("00006".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress6", CoAddress.getBuildingNme());
			   }
			}
			for (Iterator<GacBpPhone> iter = CoPhones.iterator(); iter.hasNext();) {
				GacBpPhone CoPhone = iter.next();
			   if("00002".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone1", CoPhone.getAreaCde()+CoPhone.getPhoneNbr());
			   }if("00001".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone2", CoPhone.getAreaCde()+CoPhone.getPhoneNbr());
			   }if("00003".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone3",CoPhone.getPhoneNbr());
			   }
			}
		}
		
		if(!rsMap.containsKey("CoCompany"))
			rsMap.put("CoCompany", "");
		if(!rsMap.containsKey("CoBorrower"))
			rsMap.put("CoBorrower", "");
		if(!rsMap.containsKey("CoAddress2"))
			rsMap.put("CoAddress2", "");
		if(!rsMap.containsKey("CoAddress3"))
			rsMap.put("CoAddress3", "");
		if(!rsMap.containsKey("CoAddress6"))
			rsMap.put("CoAddress6", "");
		if(!rsMap.containsKey("CoPhone1"))
			rsMap.put("CoPhone1", "");
		if(!rsMap.containsKey("CoPhone2"))
			rsMap.put("CoPhone2","");
		if(!rsMap.containsKey("CoPhone3"))
			rsMap.put("CoPhone3","");
		
		//担保人信息	
		SQL GuarantorSql = 
			SQL.begin()
				.sql("from GacBpMain bm where bm.businessPartnerId =(select bp.id.businessPartnerId from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde ='00005') ", 
						caseSum.getContractId()+"")
				.end();
		GacBpMain guarantor = 
			(GacBpMain)HibernateTemplateEx.getInstance().findOneByHql(GuarantorSql);
		if(guarantor!=null) {
			rsMap.put("Guarantor", guarantor.getBusinessPartnerNme());
			Set<GacBpAddress> guarAddresses = guarantor.getBpAddresses();
			Set<GacBpPhone> guarPhones = guarantor.getBpPhones();
			for (Iterator<GacBpAddress> iter = guarAddresses.iterator(); iter.hasNext();) {
				GacBpAddress GuarAddress = iter.next();
			   if("00002".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress2", GuarAddress.getBuildingNme());
			   } if("00003".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress3", GuarAddress.getBuildingNme());
			   }if("00006".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress6", GuarAddress.getBuildingNme());
			   }
			}
			for (Iterator<GacBpPhone> iter = guarPhones.iterator(); iter.hasNext();) {
				GacBpPhone GuarPhone = iter.next();
			   if("00002".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone1", GuarPhone.getAreaCde()+ GuarPhone.getPhoneNbr());
			   }if("00001".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone2",GuarPhone.getAreaCde()+GuarPhone.getPhoneNbr());
			   }if("00003".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone3",GuarPhone.getPhoneNbr());
			   }
			}
		}

		if(!rsMap.containsKey("Guarantor"))
			rsMap.put("Guarantor", "");
		if(!rsMap.containsKey("GuarAddress2"))
			rsMap.put("GuarAddress2", "");
		if(!rsMap.containsKey("GuarAddress3"))
			rsMap.put("GuarAddress3", "");
		if(!rsMap.containsKey("GuarAddress6"))
			rsMap.put("GuarAddress6", "");
		if(!rsMap.containsKey("GuarPhone1"))
			rsMap.put("GuarPhone1", "");
		if(!rsMap.containsKey("GuarPhone2"))
			rsMap.put("GuarPhone2","");
		if(!rsMap.containsKey("GuarPhone3"))
			rsMap.put("GuarPhone3", "");
		
		//获取借款人、共同借款人
		SQL sqlCus = SQL.begin().sql("select cbp.role_cde, c.contract_id,bm.business_partner_id, bm.business_partner_nme,")
				      .sql("company.business_partner_nme as unit_name")
				      .sql(" from contract c  join contract_bp cbp ")
				      .sql(" on  c.contract_id=cbp.contract_id ")
				      .sql(" and cbp.role_cde in ('00003', '00004') ")
				      .sql(" left join bp_main bm ")
				      .sql("  on cbp.role_cde in('00003','00004') ")
				      .sql(" and  bm.business_partner_id=cbp.business_partner_id ")
				      .sql(" left join bp_relationship relation ")
				      .sql("  on (bm.business_partner_id = relation.BP_SECONDARY_ID and relation.RELATIONSHIP_CDE = '00001') ")
				      .sql(" left join bp_main company ")
				      .sql(" on company.business_partner_id = relation.BP_PRIMARY_ID ")
				      .sql("  where 1=1 ")
				      .sql(" and c.contract_id=?", caseSum.getContractId()+" ")
				      .end();
		List companyList = JdbcTemplateEx.getInstance().find(sqlCus);

		if(!companyList.isEmpty()){
			
			for(Iterator it=companyList.iterator();it.hasNext();){
				Map company = (Map)it.next();
				if("00003".equals(company.get("role_cde")))   
				{
					if(!rsMap.containsKey("Company"))
					    rsMap.put("Company",company.get("unit_name")==null?"":company.get("unit_name"));  //借款人单位
				}
				if("00004".equals(company.get("role_cde"))){
					if(!rsMap.containsKey("CoCompany"))
					    rsMap.put("CoCompany",company.get("unit_name")==null?"":company.get("unit_name"));  //共同借款人单位
				}
				if("00005".equals(company.get("role_cde"))){
					if(!rsMap.containsKey("GuarCompany"))
					    rsMap.put("GuarCompany",company.get("unit_name")==null?"":company.get("unit_name"));  //担保人单位
				}
			}
		}
		if(!rsMap.containsKey("Company"))
		    rsMap.put("Company","");  
		if(!rsMap.containsKey("CoCompany"))
			 rsMap.put("CoCompany","");
		if(!rsMap.containsKey("GuarCompany"))
			 rsMap.put("GuarCompany","");
		
		Map<Integer, List<Map<String,Object>>> tableContentList = new HashMap<Integer, List<Map<String,Object>>>();
		List<Map<String,Object>> other = new ArrayList<Map<String,Object>>();
		
		//其他联系人信息
		SQL otherSql = 
				SQL.begin()
					.sql("from GacBpMain bm where bm.businessPartnerId in (select bp.id.businessPartnerId from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde not in ('00003','00004','00005')) ", 
							caseSum.getContractId()+"")
					.end();
	    List otherList = HibernateTemplateEx.getInstance().findByHQL(otherSql);
	    if(!otherList.isEmpty()){
	    	for(Iterator it=otherList.iterator();it.hasNext();){
	    		GacBpMain otherBpman =(GacBpMain)it.next();
	    		Set<GacBpAddress> guarAddresses = otherBpman.getBpAddresses();
				Set<GacBpPhone> guarPhones = otherBpman.getBpPhones();
				Map<String,Object> otherMap = new HashMap<String,Object>();
				otherMap.put("OtherBorrower", otherBpman.getBusinessPartnerNme());  //其他联络人
				for (Iterator<GacBpAddress> iter = guarAddresses.iterator(); iter.hasNext();) {
					GacBpAddress GuarAddress = iter.next(); 
					if("00002".equals(GuarAddress.getAddressTypeCde()))
				    	otherMap.put("OtherAddress1", GuarAddress.getBuildingNme()==null?"住址：":"住址："+GuarAddress.getBuildingNme());  //住址信息
				
				}
				for (Iterator<GacBpPhone> iter = guarPhones.iterator(); iter.hasNext();) {
					GacBpPhone GuarPhone = iter.next();
					if("00002".equals(GuarPhone.getPhoneTypeCde()))  //固定电话---家庭电话
				    {
						otherMap.put("OtherPhone1", GuarPhone.getAreaCde()+GuarPhone.getPhoneNbr());
				    }
					if("00003".equals(GuarPhone.getPhoneTypeCde()))   
				    {
				    	otherMap.put("OtherPhone2",GuarPhone.getPhoneNbr());
				    }
				}
				//当其他联系人有电话信息的时候才放入表中
				if(!otherMap.isEmpty()&&(otherMap.get("OtherPhone1")!=null ||otherMap.get("OtherPhone2")!=null))
					other.add(otherMap);
	    	}
	    }
	    if(other.size()>0)
	    	tableContentList.put(3, other);
		
		
		// 首付比例
		SQL cashDepositPctSql = SQL
				.begin()
				.sql("select nvl(f.cash_deposit_pct,0) pct from contract c, financial_agreement f where f.contract_id=c.contract_id and c.contract_id=?",
						caseSum.getContractId()).end();
		Map<String, Object> cashDepositPct = JdbcTemplateEx.getInstance().findFirst(cashDepositPctSql);
		BigDecimal firstPayRate =(BigDecimal)cashDepositPct.get("pct");
		if (cashDepositPct != null)
			rsMap.put("FirstPayRate", firstPayRate);//--首付比率 
		else
			rsMap.put("FirstPayRate", "");

		//贷款合同信息
		rsMap.put("ContractNo", caseSum.getContractNo());
		rsMap.put("StartDate", DateFormatUtils.format(contract.getContractStartDte(), "yyyy-MM-dd"));  //合同起始日
		rsMap.put("Model", caseSum.getAssetModelDsc()); //车型---
		rsMap.put("RegNo", caseSum.getVehicleRegNbr());//车牌号码 ----
		
		//车辆颜色和品牌
		SQL brandsql = SQL
				.begin()
				.sql("select abc.asset_brand_dsc brand, acc.color_dsc color from contract_asset ca ")
				.sql("inner join vehicle_information vi on ca.asset_id=vi.asset_id ")
				.sql("left join asset_brand_code abc on vi.asset_brand_cde=abc.asset_brand_cde ")
				.sql("left join ASSET_COLOR_CODE acc on vi.color_cde=acc.color_cde ")
				.sql("where ca.contract_id=?", caseSum.getContractId()).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(brandsql);
		if (map != null)
		{
			rsMap.put("Color", (String) map.get("color")); //车辆颜色 ----
			rsMap.put("Brand", (String) map.get("brand")); //品牌----
		}
		else{
			rsMap.put("Color", ""); 
			rsMap.put("Brand", ""); 
		}
		
		//“购车金额”：在WCS内还没有，可以再ＣＭＳ内取，或者在ＷＣＳ内计算，公式为“贷款金额”／１－“首付比例”％
		BigDecimal percent = new BigDecimal(1);
		
		if(caseSum.getFinancedAmt()!=null &&firstPayRate!=null)
		{
			firstPayRate = firstPayRate.divide(new BigDecimal(100));
			if(percent.subtract(firstPayRate).compareTo(BigDecimal.ZERO)>0){
				BigDecimal AssetCost = caseSum.getFinancedAmt().divide(percent.subtract(firstPayRate),5);
				rsMap.put("AssetCost", AssetCost); //购车金额----
			}
		}
		
		if(!rsMap.containsKey("AssetCost"))
			rsMap.put("AssetCost", ""); 
			
		rsMap.put("FinancedAmt", caseSum.getFinancedAmt());  //贷款金额--
		rsMap.put("ContractTerm", contract.getContractTrm()); //合同期数---
		rsMap.put("ProdCod", caseSum.getFinancialProductId());//产品代码---
		rsMap.put("DealerName", caseSum.getDealerNme());  //经销商名称----
		rsMap.put("SalesMan", "");  //销售姓名?????????????
	
	     
	    Integer previousRental =caseSum.getCurrRentalId();
	     if (previousRental != null){
		  previousRental=previousRental-1;
	     }
		SQL sqlcurr1 = SQL.begin().sql("select * from REPAYMENT_PLAN t where t.contract_id=?",caseSum.getContractId())
                .sql( "and t.rental_id=?",previousRental)
                .end();
		Map Mapcurr1 =JdbcTemplateEx.getInstance().findFirst(sqlcurr1);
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
					 days=daysBetween(due_date,curr1);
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
		rsMap.put("ODdays", days); //本期逾期天数 ---
	
		rsMap.put("DueDays", caseSum.getOverdueDD());  //逾期天数---
		rsMap.put("RentalPaid", caseSum.getPaidRentals());  //已还期数-- 
		rsMap.put("PayDay", caseSum.getPaymentDD()); //还款日----
		rsMap.put("TotalODAmt", caseSum.getTotalOdAmt() );  //逾期金额---
		rsMap.put("PenaltyAmt", caseSum.getOdPenaltyAmt());  //罚息---
		rsMap.put("ChargeAmt", caseSum.getOdChargeAmt());   //费用---
		rsMap.put("RiskLevel", caseSum.getRiskLevel());   //高风险信息---
	
		//还款情况????????????有问题
	    String currRentalId=caseSum.getCurrRentalId()==null?"":(caseSum.getCurrRentalId()+"");
        //逾期次数指的是该客户出现过逾期的期数
		Integer currrentalId = 999;
		if(caseSum.getCurrRentalId() != null){
			currrentalId= caseSum.getCurrRentalId();
		}
		SQL dueTimesSql =SQL.begin().sql("select ")
		    		.sql(" sum(case when rental_id<=? and (payDate is null or payDate> due_dte) then 1 else 0 end) as DueTimes, ",currrentalId) //逾期次数
		    		.sql(" sum(case when (payDate is null or payDate> due_dte) then 1 else 0 end) as TotalODTimes, ")  //逾期次数(目前)
		    		.sql(" sum(case when rental_id=1 then nvl(rental_amt,0) else 0 end) as FirstMonthRentalAmt, ")  //（首月）还款金额
		    		.sql(" sum(case when rental_id=? then nvl(RENTAL_AMT,0) else 0 end) as RENTAL_AMT, ",currRentalId)  //月还款金额
		    		.sql(" min(case when (settle_amt<rental_amt or (settle_amt is null and rental_amt>0)) ")
		    		.sql("     then to_char(due_dte,'yyyy-MM-dd') end) as overdue_date, ") //逾期日期
		    		.sql("  max(overdue_dd)  MaxODdays ")  //最长逾期天数----
		    		.sql(" from ( ")
		    		.sql("  SELECT rp.rental_id,  rp.due_dte,  rp.rental_amt,  rp.settle_amt, ")
		    		.sql("  (SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id = rp.contract_id and ro.rental_id = rp.rental_id) as payDate,")
		    		.sql("  (SELECT sum(ro.overdue_dd)  FROM rental_overdue ro WHERE ro.contract_id = rp.contract_id and ro.rental_id = rp.rental_id) as overdue_dd " )
		    		.sql("     FROM repayment_plan rp left join rental_amortization_schedule ras ")
		    		.sql("    on (rp.contract_id = ras.contract_id and rp.rental_id = ras.rental_id) ")
		    		.sql("   where rp.contract_id =?  ",caseSum.getContractId())
		    		.sql("  ) ")
		    		.end();
		Map dueMap = JdbcTemplateEx.getInstance().findFirst(dueTimesSql);
		rsMap.put("FirstMonthRentalAmt", dueMap.get("FirstMonthRentalAmt") ); //（首月）还款金额-----
		rsMap.put("RentalAmt", dueMap.get("RENTAL_AMT")); //月还款金额--
		String overdueDate = dueMap==null? null:dueMap.get("overdue_date")+"";
		rsMap.put("DueStartDate", overdueDate);  //逾期起始日--
		rsMap.put("DueTimes", dueMap.get("DueTimes") );  //逾期次数：
		rsMap.put("TotalODTimes", dueMap.get("TotalODTimes") ); //逾期次数(目前)： ---
		//最长逾期天数，就是指还款计划内，逾期天数项内，历史最大的那个数字。
		rsMap.put("MaxODdays",  dueMap.get("MaxODdays"));   //最长逾期天数----
		
		
		rsMap.put("PrincipalOSAmt", caseSum.getResiduePrincipalAmt()); //本金余额---
		rsMap.put("ODInterestAmt", cgenerator.getReceInt());   //应收利息----
		
		//实际购车人是指代购：取代购信息里面的字段
		SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseSum.getCaseId()).end();
		StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);
		if(sb!=null){
			rsMap.put("HasStrawbuyer", sb.getHasStrawbuyer());  //代购标识--
			rsMap.put("StrawBuyerName", sb.getStrawbuyerName());  //实际购车人 ----
			rsMap.put("StrawbuyerPhone", sb.getStrawbuyerContactPhone());  //实际购车人电话 ----
		}
		else{
			rsMap.put("HasStrawbuyer", "");  
			rsMap.put("StrawBuyerName", ""); 
			rsMap.put("StrawbuyerPhone", "");  
		}

		List<Map<String,Object>> accounts = new ArrayList<Map<String,Object>>();
		// 还款账号信息,动态表格
		SQL sqlAccount = SQL
				.begin()
				.sql("select bm.business_partner_nme pname, bb.account_nbr accountNbr,bb.execution_dte executeDte,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_primary_id) as bank ,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_secondary_id) as branch ")
				.sql("from cm_case_sum ccs ")
				.sql("inner join bp_main bm on ccs.business_partner_id=bm.business_partner_id ")
				.sql("left join bp_bank bb on ccs.business_partner_id=bb.business_partner_id ")
				.sql("where ccs.case_id=?", caseSum.getCaseId())
				.sql("and bb.account_nbr is not null order by bb.execution_dte desc")
				.end();
		List<?> account = JdbcTemplateEx.getInstance().find(sqlAccount);
		if (!account.isEmpty())
		{
			Map bankMap = (Map)account.get(0);
			//还款账户信息
			Map<String,Object> bank = new HashMap<String,Object>();
			bank.put("Bank", bankMap.get("bank"));
			bank.put("AcctNbr", bankMap.get("accountNbr"));
			bank.put("BankAcctName", bankMap.get("pname")); 
			accounts.add(bank);
		}
		
		if(accounts.size()>0)
			tableContentList.put(6, accounts);

		//生成文档
	    Word2007Utils.replaceOrAutoExtendTable(templateFile, rsMap, destFile, tableContentList);
				
	}
	
	// SME
	public void generateSMEDocx(File templateFile,Map<String, Object> params,File destFile){
		
	    String contractNo = (String) params.get("contractNo");
		SQL sql = 
				SQL.begin()
					.sql("from CaseSumNew cs  where cs.contractNo =?",contractNo)
					.end();
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(sql);
		ContentMapGenerator cgenerator=new ContentMapGenerator(caseSum.getCaseId());
		
		GacBpMain bpMain = caseSum.getBpMain();
		Set<GacBpAddress> bpAddresses = bpMain.getBpAddresses();
		Set<GacBpPhone> bpPhones=bpMain.getBpPhones();
		GacContract contract =  caseSum.getContract();

		Map<String, Object> rsMap = new HashMap<String, Object>();
		rsMap.put("CurrentDate", DateUtils.getBusinessDate("yyyy-MM-dd", "0001"));
		
		//借款人信息
		rsMap.put("Borrower", bpMain.getBusinessPartnerNme());
		
		String Address2="";
		String Address3="";
		String Address6="";
		for (Iterator<GacBpAddress> iter = bpAddresses.iterator(); iter.hasNext();) {
			GacBpAddress bpAddresse = iter.next();
		   if("00002".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address2 = bpAddresse.getBuildingNme();
		   }if("00003".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address3=bpAddresse.getBuildingNme(); //办公地址 
		   }if("00006".equals(bpAddresse.getAddressTypeCde()))
		   {
			   Address6 = bpAddresse.getBuildingNme();  //户口地址
		   }
		}
		rsMap.put("Address2", Address2);
		rsMap.put("Address3", Address3);
		rsMap.put("Address6", Address6);
		
		String Phone2="";
		String Phone1="";
		String Phone3="";
		for (Iterator<GacBpPhone> iter = bpPhones.iterator(); iter.hasNext();) {
			GacBpPhone bpPhone = iter.next();
		   if("00001".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone2= bpPhone.getAreaCde()+bpPhone.getPhoneNbr();   //单位电话 区号
		   }if("00002".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone1=bpPhone.getAreaCde()+bpPhone.getPhoneNbr();    //家庭电话
		   }if("00003".equals(bpPhone.getPhoneTypeCde()))
		   {
			   Phone3=bpPhone.getPhoneNbr();    //手机
		   }
		}
		rsMap.put("Phone2", Phone2);
		rsMap.put("Phone1", Phone1);
		rsMap.put("Phone3", Phone3);
		
		//共同借款人信息 和 担保人信息
		SQL CoBorrowerSql = 
			SQL.begin()
				.sql("from GacBpMain bm  where bm.businessPartnerId =(select bp.id.businessPartnerId from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde ='00004') ",
						caseSum.getContractId()+"")
				.end();
		GacBpMain coBorrower = 
			(GacBpMain)HibernateTemplateEx.getInstance().findOneByHql(CoBorrowerSql);
		if(coBorrower!=null) {
			//增加共同借款人单位名称  
			rsMap.put("CoCompany", coBorrower.getTradeNme());
			
			rsMap.put("CoBorrower", coBorrower.getBusinessPartnerNme());
			Set<GacBpAddress> CoAddresses = coBorrower.getBpAddresses();
			Set<GacBpPhone> CoPhones=coBorrower.getBpPhones();
			for (Iterator<GacBpAddress> iter = CoAddresses.iterator(); iter.hasNext();) {
				GacBpAddress CoAddress = iter.next();
			   if("00002".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress2", CoAddress.getBuildingNme());
			   } if("00003".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress3", CoAddress.getBuildingNme());
			   }if("00006".equals(CoAddress.getAddressTypeCde()))
			   {
				   rsMap.put("CoAddress6", CoAddress.getBuildingNme());
			   }
			}
			for (Iterator<GacBpPhone> iter = CoPhones.iterator(); iter.hasNext();) {
				GacBpPhone CoPhone = iter.next();
			   if("00002".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone1", CoPhone.getAreaCde()+CoPhone.getPhoneNbr());
			   }if("00001".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone2", CoPhone.getAreaCde()+CoPhone.getPhoneNbr());
			   }if("00003".equals(CoPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("CoPhone3",CoPhone.getPhoneNbr());
			   }
			}
		}
		
		if(!rsMap.containsKey("CoCompany"))
			rsMap.put("CoCompany", "");
		if(!rsMap.containsKey("CoBorrower"))
			rsMap.put("CoBorrower", "");
		if(!rsMap.containsKey("CoAddress2"))
			rsMap.put("CoAddress2", "");
		if(!rsMap.containsKey("CoAddress3"))
			rsMap.put("CoAddress3", "");
		if(!rsMap.containsKey("CoAddress6"))
			rsMap.put("CoAddress6", "");
		if(!rsMap.containsKey("CoPhone1"))
			rsMap.put("CoPhone1", "");
		if(!rsMap.containsKey("CoPhone2"))
			rsMap.put("CoPhone2","");
		if(!rsMap.containsKey("CoPhone3"))
			rsMap.put("CoPhone3","");
		
		//担保人信息
		SQL guarantorSql = SQL.begin()
						.sql(" from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde ='00005' ", 
								caseSum.getContractId()+"")
						.end();
				List guarantorList = HibernateTemplateEx.getInstance().findByHQL(guarantorSql);
				List<GacBpMain> list = new ArrayList<GacBpMain>();
				for (Iterator iterator = guarantorList.iterator(); iterator.hasNext();) {
					GacContractBp gacContractBp = (GacContractBp) iterator.next();
					SQL GuarantorSql = 
							SQL.begin()
								.sql("select bm from GacBpMain bm where bm.businessPartnerId = ? ", gacContractBp.getId().getBusinessPartnerId()).end();
								;
						GacBpMain guarantor = 
							(GacBpMain)HibernateTemplateEx.getInstance().findOneByHql(GuarantorSql);
						list.add(guarantor);
				}
		if(guarantorList!=null&&guarantorList.size() > 0) {
			GacBpMain guarantor = list.get(0);
			rsMap.put("Guarantor", guarantor.getBusinessPartnerNme());
			Set<GacBpAddress> guarAddresses = guarantor.getBpAddresses();
			Set<GacBpPhone> guarPhones = guarantor.getBpPhones();
			for (Iterator<GacBpAddress> iter = guarAddresses.iterator(); iter.hasNext();) {
				GacBpAddress GuarAddress = iter.next();
			   if("00002".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress2", GuarAddress.getBuildingNme());
			   } if("00003".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress3", GuarAddress.getBuildingNme());
			   }if("00006".equals(GuarAddress.getAddressTypeCde()))
			   {
				   rsMap.put("GuarAddress6", GuarAddress.getBuildingNme());
			   }
			}
			for (Iterator<GacBpPhone> iter = guarPhones.iterator(); iter.hasNext();) {
				GacBpPhone GuarPhone = iter.next();
			   if("00002".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone1", GuarPhone.getAreaCde()+ GuarPhone.getPhoneNbr());
			   }if("00001".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone2",GuarPhone.getAreaCde()+GuarPhone.getPhoneNbr());
			   }if("00003".equals(GuarPhone.getPhoneTypeCde()))
			   {
				   rsMap.put("GuarPhone3",GuarPhone.getPhoneNbr());
			   }
			}
		}

		if(!rsMap.containsKey("Guarantor"))
			rsMap.put("Guarantor", "");
		if(!rsMap.containsKey("GuarAddress2"))
			rsMap.put("GuarAddress2", "");
		if(!rsMap.containsKey("GuarAddress3"))
			rsMap.put("GuarAddress3", "");
		if(!rsMap.containsKey("GuarAddress6"))
			rsMap.put("GuarAddress6", "");
		if(!rsMap.containsKey("GuarPhone1"))
			rsMap.put("GuarPhone1", "");
		if(!rsMap.containsKey("GuarPhone2"))
			rsMap.put("GuarPhone2","");
		if(!rsMap.containsKey("GuarPhone3"))
			rsMap.put("GuarPhone3", "");
		list.remove(0);
		Map<Integer, List<Map<String,Object>>> tableContentList = new HashMap<Integer, List<Map<String,Object>>>();
		List<Map<String,Object>> otherGuarantorList = new ArrayList<Map<String,Object>>();
		if(!list.isEmpty()){
	    	for(Iterator it=list.iterator();it.hasNext();){
	    		Map<String,Object> otherMap = new HashMap<String,Object>();
	    		GacBpMain otherBpman =(GacBpMain)it.next();
	    		otherMap.put("Guarantor", otherBpman.getBusinessPartnerNme());
				Set<GacBpAddress> guarAddresses = otherBpman.getBpAddresses();
				Set<GacBpPhone> guarPhones = otherBpman.getBpPhones();
				for (Iterator<GacBpAddress> iter = guarAddresses.iterator(); iter.hasNext();) {
					GacBpAddress GuarAddress = iter.next(); 
					if("00002".equals(GuarAddress.getAddressTypeCde()))
					   {
						otherMap.put("GuarAddress2", GuarAddress.getBuildingNme());
					   } if("00003".equals(GuarAddress.getAddressTypeCde()))
					   {
						   otherMap.put("GuarAddress3", GuarAddress.getBuildingNme());
					   }if("00006".equals(GuarAddress.getAddressTypeCde()))
					   {
						   otherMap.put("GuarAddress6", GuarAddress.getBuildingNme());
					   }
				}
				for (Iterator<GacBpPhone> iter = guarPhones.iterator(); iter.hasNext();) {
					GacBpPhone GuarPhone = iter.next();
					if("00002".equals(GuarPhone.getPhoneTypeCde()))
					   {
						otherMap.put("GuarPhone1", GuarPhone.getAreaCde()+ GuarPhone.getPhoneNbr());
					   }if("00001".equals(GuarPhone.getPhoneTypeCde()))
					   {
						   otherMap.put("GuarPhone2",GuarPhone.getAreaCde()+GuarPhone.getPhoneNbr());
					   }if("00003".equals(GuarPhone.getPhoneTypeCde()))
					   {
						   otherMap.put("GuarPhone3",GuarPhone.getPhoneNbr());
					   }
				}
				if(!otherMap.isEmpty()&&(otherMap.get("Guarantor")!=null))
					otherGuarantorList.add(otherMap);
	    	}
	    }
	    if(otherGuarantorList.size()>0)
	    	tableContentList.put(3, otherGuarantorList);
		
		
		//获取借款人、共同借款人
		SQL sqlCus = SQL.begin().sql("select cbp.role_cde, c.contract_id,bm.business_partner_id, bm.business_partner_nme,")
				      .sql("company.business_partner_nme as unit_name")
				      .sql(" from contract c  join contract_bp cbp ")
				      .sql(" on  c.contract_id=cbp.contract_id ")
				      .sql(" and cbp.role_cde in ('00003', '00004') ")
				      .sql(" left join bp_main bm ")
				      .sql("  on cbp.role_cde in('00003','00004') ")
				      .sql(" and  bm.business_partner_id=cbp.business_partner_id ")
				      .sql(" left join bp_relationship relation ")
				      .sql("  on (bm.business_partner_id = relation.BP_SECONDARY_ID and relation.RELATIONSHIP_CDE = '00001') ")
				      .sql(" left join bp_main company ")
				      .sql(" on company.business_partner_id = relation.BP_PRIMARY_ID ")
				      .sql("  where 1=1 ")
				      .sql(" and c.contract_id=?", caseSum.getContractId()+" ")
				      .end();
		List companyList = JdbcTemplateEx.getInstance().find(sqlCus);
		
		if(!companyList.isEmpty()){
			
			for(Iterator it=companyList.iterator();it.hasNext();){
				Map company = (Map)it.next();
				if("00003".equals(company.get("role_cde")))   
				{
					if(!rsMap.containsKey("Company"))
					    rsMap.put("Company",company.get("unit_name")==null?"":company.get("unit_name"));  //借款人单位
				}
				if("00004".equals(company.get("role_cde"))){
					if(!rsMap.containsKey("CoCompany"))
					    rsMap.put("CoCompany",company.get("unit_name")==null?"":company.get("unit_name"));  //共同借款人单位
				}
				if("00005".equals(company.get("role_cde"))){
					if(!rsMap.containsKey("GuarCompany"))
					    rsMap.put("GuarCompany",company.get("unit_name")==null?"":company.get("unit_name"));  //担保人单位
				}
			}
		}
		if(!rsMap.containsKey("Company"))
		    rsMap.put("Company","");  
		if(!rsMap.containsKey("CoCompany"))
			 rsMap.put("CoCompany","");
		if(!rsMap.containsKey("GuarCompany"))
			 rsMap.put("GuarCompany","");
		
		
		List<Map<String,Object>> other = new ArrayList<Map<String,Object>>();
		
		//其他联系人信息
		SQL otherSql = 
				SQL.begin()
					.sql("from GacBpMain bm where bm.businessPartnerId in (select bp.id.businessPartnerId from GacContractBp bp where bp.id.contractId=? and bp.id.roleCde not in ('00003','00004','00005')) ", 
							caseSum.getContractId()+"")
					.end();
	    List otherList = HibernateTemplateEx.getInstance().findByHQL(otherSql);
	    if(!otherList.isEmpty()){
	    	for(Iterator it=otherList.iterator();it.hasNext();){
	    		GacBpMain otherBpman =(GacBpMain)it.next();
	    		Set<GacBpAddress> guarAddresses = otherBpman.getBpAddresses();
				Set<GacBpPhone> guarPhones = otherBpman.getBpPhones();
				Map<String,Object> otherMap = new HashMap<String,Object>();
				otherMap.put("OtherBorrower", otherBpman.getBusinessPartnerNme());  //其他联络人
				for (Iterator<GacBpAddress> iter = guarAddresses.iterator(); iter.hasNext();) {
					GacBpAddress GuarAddress = iter.next(); 
					if("00002".equals(GuarAddress.getAddressTypeCde()))
				    	otherMap.put("OtherAddress1", GuarAddress.getBuildingNme()==null?"住址：":"住址："+GuarAddress.getBuildingNme());  //住址信息
				
				}
				for (Iterator<GacBpPhone> iter = guarPhones.iterator(); iter.hasNext();) {
					GacBpPhone GuarPhone = iter.next();
					if("00002".equals(GuarPhone.getPhoneTypeCde()))  //固定电话---家庭电话
				    {
						otherMap.put("OtherPhone1", GuarPhone.getAreaCde()+GuarPhone.getPhoneNbr());
				    }
					if("00003".equals(GuarPhone.getPhoneTypeCde()))   
				    {
				    	otherMap.put("OtherPhone2",GuarPhone.getPhoneNbr());
				    }
				}
				//当其他联系人有电话信息的时候才放入表中
				if(!otherMap.isEmpty()&&(otherMap.get("OtherPhone1")!=null ||otherMap.get("OtherPhone2")!=null))
					other.add(otherMap);
	    	}
	    }
	    if(other.size()>0)
	    	tableContentList.put(3, other);
		
		
		// 首付比例
		SQL cashDepositPctSql = SQL
				.begin()
				.sql("select nvl(f.cash_deposit_pct,0) pct from contract c, financial_agreement f where f.contract_id=c.contract_id and c.contract_id=?",
						caseSum.getContractId()).end();
		Map<String, Object> cashDepositPct = JdbcTemplateEx.getInstance().findFirst(cashDepositPctSql);
		BigDecimal firstPayRate =(BigDecimal)cashDepositPct.get("pct");
		if (cashDepositPct != null)
			rsMap.put("FirstPayRate", firstPayRate);//--首付比率 
		else
			rsMap.put("FirstPayRate", "");

		//贷款合同信息
		rsMap.put("ContractNo", caseSum.getContractNo());
		rsMap.put("StartDate", DateFormatUtils.format(contract.getContractStartDte(), "yyyy-MM-dd"));  //合同起始日
		rsMap.put("Model", caseSum.getAssetModelDsc()); //车型---
		rsMap.put("RegNo", caseSum.getVehicleRegNbr());//车牌号码 ----
		
		//车辆颜色和品牌
		SQL brandsql = SQL
				.begin()
				.sql("select abc.asset_brand_dsc brand, acc.color_dsc color from contract_asset ca ")
				.sql("inner join vehicle_information vi on ca.asset_id=vi.asset_id ")
				.sql("left join asset_brand_code abc on vi.asset_brand_cde=abc.asset_brand_cde ")
				.sql("left join ASSET_COLOR_CODE acc on vi.color_cde=acc.color_cde ")
				.sql("where ca.contract_id=?", caseSum.getContractId()).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(brandsql);
		if (map != null)
		{
			rsMap.put("Color", (String) map.get("color")); //车辆颜色 ----
			rsMap.put("Brand", (String) map.get("brand")); //品牌----
		}
		else{
			rsMap.put("Color", ""); 
			rsMap.put("Brand", ""); 
		}
		
		//“购车金额”：在WCS内还没有，可以再ＣＭＳ内取，或者在ＷＣＳ内计算，公式为“贷款金额”／１－“首付比例”％
		BigDecimal percent = new BigDecimal(1);
		
		if(caseSum.getFinancedAmt()!=null &&firstPayRate!=null)
		{
			firstPayRate = firstPayRate.divide(new BigDecimal(100));
			if(percent.subtract(firstPayRate).compareTo(BigDecimal.ZERO)>0){
				BigDecimal AssetCost = caseSum.getFinancedAmt().divide(percent.subtract(firstPayRate),5);
				rsMap.put("AssetCost", AssetCost); //购车金额----
			}
		}
		
		if(!rsMap.containsKey("AssetCost"))
			rsMap.put("AssetCost", ""); 
			
		rsMap.put("FinancedAmt", caseSum.getFinancedAmt());  //贷款金额--
		rsMap.put("ContractTerm", contract.getContractTrm()); //合同期数---
		rsMap.put("ProdCod", caseSum.getFinancialProductId());//产品代码---
		rsMap.put("DealerName", caseSum.getDealerNme());  //经销商名称----
		rsMap.put("SalesMan", "");  //销售姓名?????????????
	
	     
	    Integer previousRental =caseSum.getCurrRentalId();
	     if (previousRental != null){
		  previousRental=previousRental-1;
	     }
		SQL sqlcurr1 = SQL.begin().sql("select * from REPAYMENT_PLAN t where t.contract_id=?",caseSum.getContractId())
                .sql( "and t.rental_id=?",previousRental)
                .end();
		Map Mapcurr1 =JdbcTemplateEx.getInstance().findFirst(sqlcurr1);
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
					 days=daysBetween(due_date,curr1);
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
		rsMap.put("ODdays", days); //本期逾期天数 ---
	
		rsMap.put("DueDays", caseSum.getOverdueDD());  //逾期天数---
		rsMap.put("RentalPaid", caseSum.getPaidRentals());  //已还期数-- 
		rsMap.put("PayDay", caseSum.getPaymentDD()); //还款日----
		rsMap.put("TotalODAmt", caseSum.getTotalOdAmt() );  //逾期金额---
		rsMap.put("PenaltyAmt", caseSum.getOdPenaltyAmt());  //罚息---
		rsMap.put("ChargeAmt", caseSum.getOdChargeAmt());   //费用---
		rsMap.put("RiskLevel", caseSum.getRiskLevel());   //高风险信息---
	
		//还款情况????????????有问题
	    String currRentalId=caseSum.getCurrRentalId()==null?"":(caseSum.getCurrRentalId()+"");
        //逾期次数指的是该客户出现过逾期的期数
		Integer currrentalId = 999;
		if(caseSum.getCurrRentalId() != null){
			currrentalId= caseSum.getCurrRentalId();
		}
		SQL dueTimesSql =SQL.begin().sql("select ")
		    		.sql(" sum(case when rental_id<=? and (payDate is null or payDate> due_dte) then 1 else 0 end) as DueTimes, ",currrentalId) //逾期次数
		    		.sql(" sum(case when (payDate is null or payDate> due_dte) then 1 else 0 end) as TotalODTimes, ")  //逾期次数(目前)
		    		.sql(" sum(case when rental_id=1 then nvl(rental_amt,0) else 0 end) as FirstMonthRentalAmt, ")  //（首月）还款金额
		    		.sql(" sum(case when rental_id=? then nvl(RENTAL_AMT,0) else 0 end) as RENTAL_AMT, ",currRentalId)  //月还款金额
		    		.sql(" min(case when (settle_amt<rental_amt or (settle_amt is null and rental_amt>0)) ")
		    		.sql("     then to_char(due_dte,'yyyy-MM-dd') end) as overdue_date, ") //逾期日期
		    		.sql("  max(overdue_dd)  MaxODdays ")  //最长逾期天数----
		    		.sql(" from ( ")
		    		.sql("  SELECT rp.rental_id,  rp.due_dte,  rp.rental_amt,  rp.settle_amt, ")
		    		.sql("  (SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id = rp.contract_id and ro.rental_id = rp.rental_id) as payDate,")
		    		.sql("  (SELECT sum(ro.overdue_dd)  FROM rental_overdue ro WHERE ro.contract_id = rp.contract_id and ro.rental_id = rp.rental_id) as overdue_dd " )
		    		.sql("     FROM repayment_plan rp left join rental_amortization_schedule ras ")
		    		.sql("    on (rp.contract_id = ras.contract_id and rp.rental_id = ras.rental_id) ")
		    		.sql("   where rp.contract_id =?  ",caseSum.getContractId())
		    		.sql("  ) ")
		    		.end();
		Map dueMap = JdbcTemplateEx.getInstance().findFirst(dueTimesSql);
		rsMap.put("FirstMonthRentalAmt", dueMap.get("FirstMonthRentalAmt") ); //（首月）还款金额-----
		rsMap.put("RentalAmt", dueMap.get("RENTAL_AMT")); //月还款金额--
		String overdueDate = dueMap==null? null:dueMap.get("overdue_date")+"";
		rsMap.put("DueStartDate", overdueDate);  //逾期起始日--
		rsMap.put("DueTimes", dueMap.get("DueTimes") );  //逾期次数：
		rsMap.put("TotalODTimes", dueMap.get("TotalODTimes") ); //逾期次数(目前)： ---
		//最长逾期天数，就是指还款计划内，逾期天数项内，历史最大的那个数字。
		rsMap.put("MaxODdays",  dueMap.get("MaxODdays"));   //最长逾期天数----
		
		
		rsMap.put("PrincipalOSAmt", caseSum.getResiduePrincipalAmt()); //本金余额---
		rsMap.put("ODInterestAmt", cgenerator.getReceInt());   //应收利息----
		
		//实际购车人是指代购：取代购信息里面的字段
		SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseSum.getCaseId()).end();
		StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);
		if(sb!=null){
			rsMap.put("HasStrawbuyer", sb.getHasStrawbuyer());  //代购标识--
			rsMap.put("StrawBuyerName", sb.getStrawbuyerName());  //实际购车人 ----
			rsMap.put("StrawbuyerPhone", sb.getStrawbuyerContactPhone());  //实际购车人电话 ----
		}
		else{
			rsMap.put("HasStrawbuyer", "");  
			rsMap.put("StrawBuyerName", ""); 
			rsMap.put("StrawbuyerPhone", "");  
		}

		List<Map<String,Object>> accounts = new ArrayList<Map<String,Object>>();
		// 还款账号信息,动态表格
		SQL sqlAccount = SQL
				.begin()
				.sql("select bm.business_partner_nme pname, bb.account_nbr accountNbr,bb.execution_dte executeDte,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_primary_id) as bank ,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_secondary_id) as branch ")
				.sql("from cm_case_sum ccs ")
				.sql("inner join bp_main bm on ccs.business_partner_id=bm.business_partner_id ")
				.sql("left join bp_bank bb on ccs.business_partner_id=bb.business_partner_id ")
				.sql("where ccs.case_id=?", caseSum.getCaseId())
				.sql("and bb.account_nbr is not null order by bb.execution_dte desc")
				.end();
		List<?> account = JdbcTemplateEx.getInstance().find(sqlAccount);
		if (!account.isEmpty())
		{
			Map bankMap = (Map)account.get(0);
			//还款账户信息
			Map<String,Object> bank = new HashMap<String,Object>();
			bank.put("Bank", bankMap.get("bank"));
			bank.put("AcctNbr", bankMap.get("accountNbr"));
			bank.put("BankAcctName", bankMap.get("pname")); 
			accounts.add(bank);
		}
		
		if(accounts.size()>0)
			tableContentList.put(6, accounts);

		//生成文档
	    Word2007Utils.replaceOrAutoExtendTable(templateFile, rsMap, destFile, tableContentList);
		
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
	
}
