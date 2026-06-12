package net.atos.wcs.docexport;
/**
 * 未还款明细2和还款计划
 */
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import workbench.apps.css.entities.generated.FormatTemplate;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.utils.DateUtils;
import workbench.utils.DocTemplateEntry;
import workbench.utils.Word2007Utils;

public class RentalMapGenerator implements IDocumentGenerator{


	public void generateDocx(File templateFile, Map<String, Object> params,
			File destFile) throws Exception {
		
		String caseId = (String) params.get("caseId");
		String docType = (String) params.get("docType");
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		String contractNo =caseSum.getContractNo();
		String contractId =caseSum.getContractId().toString();
		Integer currRentalId=caseSum.getCurrRentalId();
		if(currRentalId==null){
			currRentalId=999;
		}
		
		SQL sqlCus = SQL.begin().sql("select * from customer_view cv where cv.CONTRACT_ID = '"+contractId+ "'").end();
		List cuList = JdbcTemplateEx.getInstance().find(sqlCus);
		Map map=(Map) cuList.get(0);
		
		ContentMapGenerator cgenerator=new ContentMapGenerator(caseId);
		BigDecimal receInt=cgenerator.getReceInt();
		BigDecimal totalPriInt=cgenerator.getTotalInt().add(caseSum.getResiduePrincipalAmt());
		BigDecimal cvCharge= cgenerator.getPenaltyCharge();
		BigDecimal etFee=cgenerator.getETCharge();
		BigDecimal totalCharge=cgenerator.getTotalCharge();
		BigDecimal totalAmt=cgenerator.getTotal();
		
		Map<String,Object> contents = new HashMap<String, Object>();
		contents.put("BusinessPartnerName", caseSum.getBusinessPartnerName());  //借款人
		contents.put("ContractNo", contractNo); //CMS合同号
		contents.put("CurrentDate", cgenerator.getCurrentDate()); //截止日期
		
		contents.put("ProposalNo", map.get("PROPOSAL_NBR")); //申请合同号
		contents.put("Borrower", map.get("business_partner_nme"));  //借款人姓名
		contents.put("NidNbr", map.get("nid_nbr"));  //身份证号码
		contents.put("RentalTerms",caseSum.getRentalTerms());   // 贷款合同期数
		contents.put("PayDate",caseSum.getPaymentDD());   //每月应还款日
		contents.put("FinancialAmt",caseSum.getFinancedAmt().setScale(2));  //贷款金额
		contents.put("ContractStartDate",caseSum.getContractStartDate()==null?"":DateUtils.format(caseSum.getContractStartDate(), "yyyy-MM-dd"));  //贷款发放日期
		
		
		//欠款金额明细
		contents.put("ResiPriAmt",caseSum.getResiduePrincipalAmt());  //剩余本金
		contents.put("cvCharge",cvCharge);  //催收、控制车辆违约金
		contents.put("ResiInt",caseSum.getOdInterestAmt());  //到期利息
		contents.put("etFee",etFee); //提前还款手续费
		contents.put("receInt",receInt); //应收利息
		contents.put("ODIntAmt",caseSum.getOdPenaltyAmt()); //逾期利息
		//合计
		contents.put("otherCharge",0); //其他费用
		contents.put("totalPriInt",totalPriInt); 
		contents.put("totalCharge",totalCharge); 
		contents.put("totalAmt",totalAmt);
		
		Map<Integer, List<Map<String,Object>>> tableContentList = new HashMap<Integer, List<Map<String,Object>>>();
		//实际还款天数加1
	    //逾期月供款
		
		List repaymentplan = this.getRepaymentPlan(caseId);

		//未还款明细2--逾期月供款
    	if(docType.equals("UPD_0002")){
    		List<Map<String,Object>> repaymentplanList = repaymentplanOfRentalDetail(repaymentplan,currRentalId);
    		tableContentList.put(2, repaymentplanList);	
    	}
    	else{ //还款计划
    		List<Map<String,Object>> repaymentplanList =repaymentplanOfRepayPlan(repaymentplan);
    		SQL sqlSum1=SQL.begin().sql("select sum(ras.principal_amt) as pri_sum, sum(ras.interest_amt) as int_sum ")
    				.sql("from rental_amortization_schedule ras ")
    				.sql("where ras.contract_id=?",contractId)
    				.end();
    		
    		SQL sqlSum2=SQL.begin().sql("select sum(rp.rental_amt) as rental_sum ")
    				.sql("from repayment_plan rp where rp.contract_id=?",contractId)
    				.end();
    		Map repaymentSum1 = JdbcTemplateEx.getInstance().findFirst(sqlSum1);
    		Map repaymentSum2 = JdbcTemplateEx.getInstance().findFirst(sqlSum2);
    		BigDecimal priSum = new BigDecimal(0);
    		BigDecimal intSum = new BigDecimal(0);
    		BigDecimal rentalSum = new BigDecimal(0);
    		if(repaymentSum1!=null){
    			priSum = (java.math.BigDecimal) repaymentSum1.get("pri_sum");
    			intSum = (java.math.BigDecimal)repaymentSum1.get("int_sum");
    		}
    		if(repaymentSum2!=null){
    			rentalSum = (java.math.BigDecimal)repaymentSum2.get("rental_sum");
    		}
    		
    		Map<String,Object> cellmap = new HashMap<String,Object>();
    		cellmap.put("RenId", "合计");  //还款期数
			cellmap.put("DueDte","");//到期日;
			cellmap.put("PriAmt",priSum);  //月度应还款本金
			cellmap.put("IntAmt",intSum);   //月度应还款利息
			cellmap.put("MonIntAmt","");
			cellmap.put("ComIntAmt","");  //复合利息金额
			cellmap.put("RenAmt",rentalSum);  //分期付款金额
			cellmap.put("SetAmt","");  //已还金额  
			cellmap.put("PriOutAmt","");  //未结清本金金额
			cellmap.put("PayDte","");//实际还款日;
			cellmap.put("OverDueDd","");//逾期天数;
    		repaymentplanList.add(cellmap);//逾期月供总金额
    		tableContentList.put(1, repaymentplanList);	
    	}
    
		
		if(docType.equals("UPD_0002")){
			//本期还款计划
			SQL sqlcurr = SQL.begin().sql("select * from RENTAL_AMORTIZATION_SCHEDULE t where t.contract_id=?",contractId)
					                 .sql( "and t.rental_id=?",currRentalId)
					                 .end();
			
			Map Mapcurr =JdbcTemplateEx.getInstance().findFirst(sqlcurr);
			
			//查询所有cms产生的费用
			SQL sqlfee = SQL.begin().sql("SELECT ccr.charge_cde, ccr.due_dte,ccr.charge_amt,ccr.settle_amt, ")
					.sql("(NVL(CCR.TOTAL_CHARGE_AMT,0)-NVL(CCR.SETTLE_AMT,0)-NVL(CCR.CHARGE_WAIVE_AMT,0)-NVL(CCR.ADJUSTED_AMT,0)-NVL(CCR.TAX_SETTLE_AMT,0)) as finalFee")
	                .sql(" FROM ctr_charge_receivable ccr")
	                .sql(" WHERE ccr.Contract_Id=?",contractId)
	                .sql(" and ccr.charge_cde in(121,63)")
	                .sql(" order by ccr.CHARGE_SEQ")
	                .end();
			
			List feeList = JdbcTemplateEx.getInstance().find(sqlfee);
			
			//催收工本费
			feeOfRentalDetail(tableContentList,feeList,caseSum);
	       
			
		    //rental overdue 表
		    SQL sqloverdue = SQL.begin().sql("select * from RENTAL_overdue t where t.contract_id=?",contractId)
		    		.sql(" and t.net_overdue_amt!=0")
		    		.sql(" order by t.rental_id")
	                .end();
	        List odList =JdbcTemplateEx.getInstance().find(sqloverdue);
	       
	       //逾期利息
	        List<Map<String,Object>> yqList = odListOfRentalDetail(odList, caseSum);
	    	tableContentList.put(5, yqList);
	        
		}
		
		//生成文档
		Word2007Utils.replaceOrAutoExtendTable(templateFile, contents, destFile, tableContentList);
		
	}


	public Map<String, Object> generateContents(Map<String, Object> params)
			throws Exception {

		return params;
	}

	public File getTemplateFile(String templateId) throws Exception {
		String templateFileName = ((FormatTemplate) EntityManager.get(
				FormatTemplate.class, templateId)).getTemplatePath();
		if (templateFileName == null || templateFileName.equalsIgnoreCase(""))
			throw new Exception("Template File Name has not been set:"
					+ templateId);
		File templateFile = DocTemplateEntry.getTemplateFile(templateFileName);
		return templateFile;
	}


	public File getDestFile(String path, String FileName) throws Exception {
		
		File filePath = new File(path);
		if (!filePath.exists()) {
			filePath.mkdirs();
		}
		return new File(path, FileName);
	}
	
	/*
	 * 本方法用于获取还款计划表，
	 */
	private List getRepaymentPlan(String caseId){
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class,caseId);
		
		SQL sql=SQL.begin()
				.sql("SELECT rp.rental_id,rp.due_dte,ras.principal_amt,ras.interest_amt,ras.monthly_interest_amt,")
				.sql("ras.compound_interest_amt,rp.rental_amt,rp.settle_amt,ras.principal_outstanding_amt,RP.PRINCIPAL_SETTLED_AMT,RP.INTEREST_SETTLED_AMT, ")
				.sql("(SELECT max(ro.execution_dte) FROM rental_trans ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as payDate,")
				.sql("(SELECT sum(ro.overdue_dd) FROM rental_overdue ro WHERE ro.contract_id=rp.contract_id and ro.rental_id=rp.rental_id) as overdue_dd ")
				.sql("FROM repayment_plan rp ")
				.sql("left join rental_amortization_schedule ras on (rp.contract_id=ras.contract_id and rp.rental_id=ras.rental_id) ")
				.sql("WHERE rp.contract_id=?",caseSum.getContractId())
				.sql(" order by rp.rental_id")
				.end();
		
		List<Map<String, Object>> planList=JdbcTemplateEx.getInstance().find(sql);
		return planList;
	}
	
	/**
	 * 未还款明细2的--逾期月供款
	 * @param tableContentList
	 */
	public List<Map<String,Object>> repaymentplanOfRentalDetail(List repaymentplan, Integer currRentalId){
		
		List<Map<String,Object>> repaymentplanList = new ArrayList<Map<String,Object>>();
		Double totalExpirePriAmt =0.00;
		Double totalExpireIntAmt =0.00;
		if (repaymentplan==null || repaymentplan.size()==0){
            
	    }
	    else{
			for(int i=0;i<repaymentplan.size();i++){
	    		Map map0 =(Map) repaymentplan.get(i);
	    		if( ((java.math.BigDecimal)map0.get("rental_id")).intValue()<currRentalId){    			
	    			BigDecimal rental_amt = (java.math.BigDecimal)map0.get("rental_amt");
	    			BigDecimal settle_amt = (java.math.BigDecimal)map0.get("settle_amt");
	    			// 对应jsp中   <c:if test="${repaymentplan.rental_amt!=repaymentplan.settle_amt}">
	    			if((rental_amt==null &&settle_amt!=null) || (rental_amt !=null&&settle_amt==null) 
	    					|| (rental_amt!=null&&settle_amt!=null&&rental_amt.compareTo(settle_amt) !=0))
	    	          {
	    				BigDecimal PRINCIPAL_AMT =  (java.math.BigDecimal)map0.get("PRINCIPAL_AMT");
	    				BigDecimal INTEREST_AMT = (java.math.BigDecimal)map0.get("INTEREST_AMT");
	    				totalExpirePriAmt = totalExpirePriAmt+(PRINCIPAL_AMT==null? 0.00:PRINCIPAL_AMT.doubleValue());
	    				totalExpireIntAmt = totalExpireIntAmt +(INTEREST_AMT==null? 0.00:INTEREST_AMT.doubleValue());
	    				Map<String,Object> celllMap = new HashMap<String,Object>(); 
	    				celllMap.put("RentalId", map0.get("rental_id")); //到期月供期数
		    			Date DUE_DTE = (Date)map0.get("DUE_DTE");
		    			celllMap.put("DueDte",DUE_DTE ==null? "": DateUtils.format(DUE_DTE, "yyyy-MM-dd"));//到期月供期数;
		    			celllMap.put("PrincipalAmt", PRINCIPAL_AMT ==null? "": PRINCIPAL_AMT);
		    			celllMap.put("InterestAmt",INTEREST_AMT==null?"": INTEREST_AMT);
		    			BigDecimal RENTAL_AMT = ((java.math.BigDecimal)map0.get("RENTAL_AMT"));
		    			celllMap.put("RentalAmt",RENTAL_AMT==null?"": RENTAL_AMT);
		    			repaymentplanList.add(celllMap);
	    			}   			
	    		}
			}
	    }

		Map<String,Object> celllMap = new HashMap<String,Object>(); 
		celllMap.put("RentalId", "合计"); //到期月供期数
		celllMap.put("DueDte", ""); //到期日
		celllMap.put("PrincipalAmt", new BigDecimal(totalExpirePriAmt).setScale(2,BigDecimal.ROUND_HALF_UP));//到期本金
		celllMap.put("InterestAmt", new BigDecimal(totalExpireIntAmt).setScale(2,BigDecimal.ROUND_HALF_UP));//到期利息
		celllMap.put("RentalAmt", new BigDecimal(totalExpirePriAmt +totalExpireIntAmt).setScale(2,BigDecimal.ROUND_HALF_UP));//到期利息
		repaymentplanList.add(celllMap);//逾期月供总金额
		
		return repaymentplanList;
	}
	
	/**
	 * 未还款明细2 ---催收工本费和控制车辆违约金
	 * @param repaymentplan
	 * @param currRentalId
	 * @return
	 */
	public void feeOfRentalDetail(Map<Integer, List<Map<String,Object>>> tableContentList,List feeList,CaseSumNew caseSum){
		//控制车辆违约金
	    List<Map<String,Object>> wyFeeList = new ArrayList<Map<String,Object>>();
	  //催收工本费
		List<Map<String,Object>> feerowList = new ArrayList<Map<String,Object>>();
		
		 if (feeList==null || feeList.size()==0)
		 {
				
	     }else{
	    	 	for(int i=0;i<feeList.size();i++){
	        		Map map0 =(Map) feeList.get(i);
	        		if( map0.get("charge_cde").toString().equals("00121")){ //催收工本费 
	        			Map<String,Object> cellls = new HashMap<String,Object>(); 
	        			Date DUE_DTE = (Date)map0.get("DUE_DTE");
	        			cellls.put("DueDte", DUE_DTE ==null? "": DateUtils.format(DUE_DTE, "yyyy-MM-dd"));//到期月供期数;
	        			BigDecimal CHARGE_AMT = ((java.math.BigDecimal)map0.get("CHARGE_AMT"));
	        			cellls.put("ChargeAmt", CHARGE_AMT==null?"": CHARGE_AMT);
	        			BigDecimal finalFee = ((java.math.BigDecimal)map0.get("finalFee"));
	        			cellls.put("FinalFee", finalFee==null?"": finalFee);
	        			feerowList.add(cellls);
	        		}
	        		else if(map0.get("charge_cde").toString().equals("00063")){ //控制车辆违约金
	        			BigDecimal respossFeeAmt = caseSum.getRespossFeeAmt()==null? new BigDecimal(0):caseSum.getRespossFeeAmt();
	        			//对应jsp中 <c:if test="${caseSum.respossFeeAmt!=0}">
	        			if(caseSum.getRespossFeeAmt()==null ||(caseSum.getRespossFeeAmt()!=null&&respossFeeAmt.compareTo(BigDecimal.ZERO) !=0)){
	        				Map<String,Object> cellls = new HashMap<String,Object>(); 
	    	    			Date DUE_DTE = (Date)map0.get("DUE_DTE");
	    	    			cellls.put("DueDte", DUE_DTE ==null? "": DateUtils.format(DUE_DTE, "yyyy-MM-dd"));//到期月供期数;
	    	    			BigDecimal CHARGE_AMT = ((java.math.BigDecimal)map0.get("CHARGE_AMT"));
	    	    			cellls.put("ChargeAmt", CHARGE_AMT==null?"": CHARGE_AMT);
	    	    			wyFeeList.add(cellls);
	        			}
	        		}
	        	}
		 }
		 
    	Map<String,Object> cellls = new HashMap<String,Object>(); 
    	cellls.put("DueDte","合计");
    	cellls.put("ChargeAmt","");
    	cellls.put("FinalFee", caseSum.getOdCollFeeAmt()==null? "":caseSum.getOdCollFeeAmt());
		feerowList.add(cellls);
		tableContentList.put(3, feerowList);
		tableContentList.put(4, wyFeeList);
	}
	
	/**
	 * 未还款计划2 ----逾期利息
	 * @param tableContentList
	 * @param feeList
	 * @param caseSum
	 */
	public List<Map<String,Object>> odListOfRentalDetail(List odList,CaseSumNew caseSum){
		 Integer OD_D=0;
	     //逾期利息
	     List<Map<String,Object>> yqList = new ArrayList<Map<String,Object>>();
	     if (odList==null || odList.size()==0){
				
	    }else{
	    	for(int i=0;i<odList.size();i++){
	    		Map map0 =(Map) odList.get(i);
	    		Map<String,Object> cellrow = new HashMap<String,Object>(); 
				Date FROM_OVERDUE_DTE = (Date)map0.get("FROM_OVERDUE_DTE");
				cellrow.put("FromOverDte", FROM_OVERDUE_DTE ==null? "": DateUtils.format(FROM_OVERDUE_DTE, "yyyy-MM-dd"));//起始日期
				Date TO_OVERDUE_DTE = (Date)map0.get("TO_OVERDUE_DTE"); //截止日期
				cellrow.put("ToOverDte", TO_OVERDUE_DTE ==null? "": DateUtils.format(TO_OVERDUE_DTE, "yyyy-MM-dd"));
				Integer OVERDUE_DD =((java.math.BigDecimal)map0.get("OVERDUE_DD")) ==null? 0:((java.math.BigDecimal)map0.get("OVERDUE_DD")).intValue();  
				OD_D = OD_D +OVERDUE_DD; 
				cellrow.put("OverDueDte", OVERDUE_DD==null? "": OVERDUE_DD); //逾期天数
				BigDecimal OVERDUE_RTE = ((java.math.BigDecimal)map0.get("OVERDUE_RTE")); 
				cellrow.put("OverDueRte", OVERDUE_RTE==null?"": OVERDUE_RTE); //费率
				BigDecimal NET_OVERDUE_AMT = ((java.math.BigDecimal)map0.get("NET_OVERDUE_AMT")); 
				cellrow.put("NetDueAmt", NET_OVERDUE_AMT==null?"": NET_OVERDUE_AMT);//逾期利息
				yqList.add(cellrow);
	    	}
	    		
	    }
		
		Map<String,Object> cellrow = new HashMap<String,Object>(); 
		cellrow.put("FromOverDte", "合计");
		cellrow.put("ToOverDte", "");
		cellrow.put("OverDueDte", OD_D);
		cellrow.put("OverDueRte", ""); 
		cellrow.put("NetDueAmt", caseSum.getOdPenaltyAmt()==null?"":caseSum.getOdPenaltyAmt());
		yqList.add(cellrow);
		return yqList;
	}
	
	
	/**
	 * 还款计划
	 * @param tableContentList
	 */
	public List<Map<String,Object>> repaymentplanOfRepayPlan( List repaymentplan){
		
		List<Map<String,Object>> repaymentplanList = new ArrayList<Map<String,Object>>();
		
		if (repaymentplan==null || repaymentplan.size()==0){
            
	    }
	    else{
	    	
	    	for(int i=0;i<repaymentplan.size();i++){
	    		Map map0 =(Map) repaymentplan.get(i);
	    		Map<String,Object> cellmap = new HashMap<String,Object>(); 
	    		cellmap.put("RenId", map0.get("rental_id"));  //还款期数
				Date DUE_DTE = (Date)map0.get("DUE_DTE");  
				cellmap.put("DueDte",DUE_DTE ==null? "": DateUtils.format(DUE_DTE, "yyyy-MM-dd"));//到期日;
				BigDecimal PRINCIPAL_AMT = (java.math.BigDecimal)map0.get("PRINCIPAL_AMT");
				cellmap.put("PriAmt",PRINCIPAL_AMT ==null? "":PRINCIPAL_AMT);  //月度应还款本金
				BigDecimal INTEREST_AMT = (java.math.BigDecimal)map0.get("INTEREST_AMT");
				cellmap.put("IntAmt",INTEREST_AMT==null?"":INTEREST_AMT);   //月度应还款利息
				BigDecimal monthly_interest_amt = ((java.math.BigDecimal)map0.get("monthly_interest_amt"));  //月息
				cellmap.put("MonIntAmt",monthly_interest_amt==null?"": monthly_interest_amt);
				BigDecimal compound_interest_amt = ((java.math.BigDecimal)map0.get("compound_interest_amt"));  
				cellmap.put("ComIntAmt",compound_interest_amt==null?"": compound_interest_amt);  //复合利息金额
				BigDecimal RENTAL_AMT = ((java.math.BigDecimal)map0.get("RENTAL_AMT"));  
				cellmap.put("RenAmt",RENTAL_AMT==null?"": RENTAL_AMT);  //分期付款金额
				BigDecimal SETTLE_AMT = ((java.math.BigDecimal)map0.get("SETTLE_AMT"));  
				cellmap.put("SetAmt",SETTLE_AMT==null?"": SETTLE_AMT);  //已还金额
				BigDecimal PRINCIPAL_SETTLED_AMT =map0.get("PRINCIPAL_SETTLED_AMT")==null?null:((java.math.BigDecimal)map0.get("PRINCIPAL_SETTLED_AMT"));  
				cellmap.put("PrincSetAmt",PRINCIPAL_SETTLED_AMT==null?"": PRINCIPAL_SETTLED_AMT);  //已还本金
				BigDecimal INTEREST_SETTLED_AMT = map0.get("INTEREST_SETTLED_AMT")==null?null:((java.math.BigDecimal)map0.get("INTEREST_SETTLED_AMT"));  
				cellmap.put("InterSetAmt",INTEREST_SETTLED_AMT==null?"": INTEREST_SETTLED_AMT);  //已还利息
				BigDecimal principal_outstanding_amt = ((java.math.BigDecimal)map0.get("principal_outstanding_amt"));  
				cellmap.put("PriOutAmt",principal_outstanding_amt==null?"": principal_outstanding_amt);  //未结清本金金额
				Date payDate = (Date)map0.get("payDate");  
				cellmap.put("PayDte",payDate ==null? "": DateUtils.format(payDate, "yyyy-MM-dd"));//实际还款日;
				cellmap.put("OverDueDd",map0.get("OVERDUE_DD") ==null? "": map0.get("OVERDUE_DD"));//逾期天数;
				repaymentplanList.add(cellmap);
			}
	    	
	    }
		
		
		return repaymentplanList;
		
	}
	
	public static void main(String[] args) {
		

		Object c =null;

		
	}
	
}