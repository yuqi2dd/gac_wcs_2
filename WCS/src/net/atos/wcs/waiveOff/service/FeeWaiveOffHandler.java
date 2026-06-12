package net.atos.wcs.waiveOff.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.accountEvent.web.AccEventCache;
import net.atos.wcs.accountEvent.web.AccEventConstants;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoff.WriteoffsHis;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.waiveOff.WaiveOffConstant;
import net.atos.wcs.webservice.callFeeWaiveWebService.CallFeeWaiveWebService;
import net.atos.wcs.webservice.callFeeWaiveWebService.FeeWaive;
import net.atos.wcs.writeoff.bean.GlSendBean;
import net.atos.wcs.writeoff.service.WriteoffDetailHandelr;
import net.atos.wcs.writeoff.service.WriteoffsHisHandler;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class FeeWaiveOffHandler extends EntityDao {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int version2003 = 2003;
	private static final int version2007 = 2007;
	private static int version = version2003;

	public String getCurrentDt(){
		String date = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		return date;
	}
	
	public Map<String,List> getContactFeesInfo(Long contractId){
		Map<String,List> resultMap = new HashMap<String, List>();
		//CHARGE_RECEIVABLE
		List chargeReceivableList = this.getChargeReceivableList(contractId);
		//RENTAL_OVERDUE
		List rentalOverdueList = this.getRentalOverdueList(contractId);
		//Repayment_plan
		List repaymentPlanList = this.getRepaymentPlanList(contractId);
		
		
		resultMap.put("chargeReceivable", chargeReceivableList);
		resultMap.put("rentalOverdue", rentalOverdueList);
		resultMap.put("repaymentPlan", repaymentPlanList);
		return resultMap;
	}
	
	private List getChargeReceivableList(Long contractId){
		SQL sqlStr = SQL.begin().sql(" SELECT CCR.CONTRACT_ID, CCR.CHARGE_CDE,CCR.CHARGE_SEQ,")
				.sql("CCR.CHARGE_AMT,CCR.EXECUTION_DTE, CCR.INSERTED_BY,CTC.CHARGE_DSC,nvl(CCR.SETTLE_AMT,0) as SETTLE_AMT,nvl(ccr.ADJUSTED_AMT,0) as ADJUSTED_AMT")
				.sql(",NVL(CCR.CHARGE_WAIVE_AMT,0) as WAIVEOFFED_AMT")
				.sql(" FROM CTR_CHARGE_RECEIVABLE CCR  LEFT JOIN CHARGE_TYPE_CODE CTC ON ")
				.sql("CCR.CHARGE_CDE = CTC.CHARGE_CDE WHERE CCR.CONTRACT_ID = ?",contractId)
				.sql("and (ccr.charge_amt - nvl(CCR.CHARGE_WAIVE_AMT,0) - nvl(ccr.settle_amt,0) - nvl(ccr.ADJUSTED_AMT,0) ) > 0 ")
				.sql(" ORDER BY CCR.CHARGE_SEQ ASC").end();
				List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
				return sqlResultList;
	}
	
	private List getRentalOverdueList(Long contractId){
		SQL sqlStr = SQL.begin().sql(" SELECT RO.CONTRACT_ID,RO.RENTAL_OVERDUE_SEQ,RO.RENTAL_ID,RO.OVERDUE_DD,RO.RENTAL_OVERDUE_AMT,")
					.sql(" RO.NET_OVERDUE_AMT,RO.FROM_OVERDUE_DTE,RO.TO_OVERDUE_DTE")
					.sql(",NVL(RO.CHARGE_WAIVE_AMT,0) as WAIVEOFFED_AMT")
					.sql(" FROM RENTAL_OVERDUE RO ")
					.sql(" WHERE RO.NET_OVERDUE_AMT > 0 AND RO.CONTRACT_ID = ?",contractId)
					.sql(" ORDER BY RO.RENTAL_ID,RO.RENTAL_OVERDUE_SEQ ").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
	
	private List getRepaymentPlanList(Long contractId){
		SQL sqlStr = SQL.begin().sql(" select RAS.CONTRACT_ID,RAS.RENTAL_ID,RAS.PRINCIPAL_AMT,RAS.INTEREST_AMT,RP.RENTAL_AMT, ")
		.sql(" RP.SETTLE_AMT from RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN REPAYMENT_PLAN RP ")
		.sql(" ON RAS.CONTRACT_ID = RP.CONTRACT_ID AND RAS.RENTAL_ID = RP.RENTAL_ID ")
		.sql(" WHERE (RP.SETTLE_AMT < RAS.PRINCIPAL_AMT OR RP.SETTLE_AMT IS NULL)  AND RAS.CONTRACT_ID = ?",contractId)
//		.sql(" ORDER BY RP.RENTAL_ID ASC").end();
		.sql(" ORDER BY RAS.RENTAL_ID ").end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		return sqlResultList;
	}
	
	public ListOrderedMap getFeeChargeReceivable(String contractId,String chargeCde,String chargeSeq){
		SQL sqlStr = SQL.begin().sql(" SELECT CCR.CONTRACT_ID, CCR.CHARGE_CDE,CCR.CHARGE_SEQ,")
		.sql("CCR.CHARGE_AMT,CCR.EXECUTION_DTE, CCR.INSERTED_BY,CTC.CHARGE_DSC,nvl(CCR.SETTLE_AMT,0) as SETTLE_AMT,nvl(ccr.ADJUSTED_AMT,0) as ADJUSTED_AMT,")
		.sql("NVL((select sum(WAIVE_AMT) from BD_FEE_WAIVEOFF waiveoff,sm_cutover sc where sc.case_type_id ='0001' and sc.curr_date = trunc(waiveoff.CREATE_DT,'dd') and waiveoff.cancel_status is null and (waiveoff.IS_APPROVE is null or waiveoff.IS_APPROVE !='1' )and waiveoff.CONTRACT_ID = CCR.CONTRACT_ID and CCR.CHARGE_CDE = waiveoff.CHARGE_CODE and CCR.CHARGE_SEQ = waiveoff.CHARGE_SEQ ),0) as WAIVEOFFED_AMT FROM ")
		.sql("CTR_CHARGE_RECEIVABLE CCR  LEFT JOIN CHARGE_TYPE_CODE CTC ON ")
		.sql("CCR.CHARGE_CDE = CTC.CHARGE_CDE WHERE CTC.CHARGE_CDE = ?",chargeCde)
		.sql(" AND CHARGE_SEQ = ?",chargeSeq)
		.sql(" AND CCR.CONTRACT_ID = ?",contractId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}
	
	public String checkHavingNoHandler(String contractId,String chargeCode,String chargeSeq){
		SQL sqlStr = SQL.begin().sql(" select CASE_ID from BD_FEE_WAIVEOFF WHERE ((WRITEOFF_STATUS = '1' AND (IS_APPROVE = '0' OR IS_APPROVE = '2') AND  IS_SYN = 'N') ")
		.sql(" OR WRITEOFF_STATUS IS NULL OR TO_CHAR(APPROVE_DT,'YYYY-MM-DD') = ?) ",this.getCurrentDt())
		.sql("AND CONTRACT_ID = ? AND CHARGE_CODE = ? AND CHARGE_SEQ = ? AND WAIVE_AMT > 0",contractId,chargeCode,chargeSeq).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		if(sqlResultList != null && sqlResultList.size()>0)
			return "Y";
		return "N";
	}
	
	public ListOrderedMap getRentalOverAmt(String contractId,String seq,String rentalId ){
		SQL sqlStr = SQL.begin().sql(" SELECT RO.CONTRACT_ID, RO.RENTAL_ID,RO.RENTAL_OVERDUE_SEQ,RO.OVERDUE_DD,RO.RENTAL_OVERDUE_AMT,")
		.sql(" RO.NET_OVERDUE_AMT,RO.FROM_OVERDUE_DTE,RO.TO_OVERDUE_DTE  FROM RENTAL_OVERDUE RO ")
		.sql(" WHERE RO.NET_OVERDUE_AMT > 0 AND RO.RENTAL_OVERDUE_SEQ =?",seq)
		.sql(" AND RO.RENTAL_ID =?",rentalId)
		.sql(" AND RO.CONTRACT_ID = ?",contractId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}
	
	public String checkNoHandlerInterest(String contractId,String rentalId,String seq){
		String sqlStr = " select CASE_ID from BD_FEE_WAIVEOFF WHERE ((WRITEOFF_STATUS = '1' AND IS_APPROVE = '0' AND IS_SYN = 'N') OR WRITEOFF_STATUS IS NULL "
						+" OR TO_CHAR(APPROVE_DT,'YYYY-MM-DD') = ?) AND WAIVE_TYPE = '2' AND CONTRACT_ID = ? AND WAIVE_RENTAL = ? AND CHARGE_SEQ = ? AND WAIVE_AMT > 0 ";
		
		List paras = new ArrayList(4);
		paras.add(new Integer(0));
		paras.add(new Integer(0));
		paras.add(new Integer(0));
		paras.add(new Integer(0));

		SQL sqlObj = new SQL(sqlStr, paras);
		sqlObj.setParam(0, this.getCurrentDt());
		sqlObj.setParam(1, contractId);
		sqlObj.setParam(2, rentalId);
		sqlObj.setParam(3, seq);
		
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlObj);
		if(sqlResultList != null && sqlResultList.size()>0)
			return "Y";
		return "N";
	}
	
	public ListOrderedMap getRentalInterest(String contractId,String rentalId){
		SQL sqlStr = SQL.begin().sql(" select RAS.CONTRACT_ID,RAS.RENTAL_ID,RAS.PRINCIPAL_AMT,RAS.INTEREST_AMT,RP.RENTAL_AMT, ")
		.sql(" RP.SETTLE_AMT from RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN REPAYMENT_PLAN RP ")
		.sql(" ON RAS.CONTRACT_ID = RP.CONTRACT_ID AND RAS.RENTAL_ID = RP.RENTAL_ID ")
		.sql(" WHERE (RP.SETTLE_AMT < RAS.PRINCIPAL_AMT OR RP.SETTLE_AMT IS NULL) AND RAS.RENTAL_ID = ?",rentalId)
		.sql(" AND RAS.CONTRACT_ID = ?",contractId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}
	
	public String checkNoHandlerRentalInst(String contractId,String rentalId){
		SQL sqlStr = SQL.begin().sql(" select CASE_ID from BD_FEE_WAIVEOFF WHERE ((WRITEOFF_STATUS = '1' AND IS_APPROVE = '0' AND IS_SYN = 'N') OR WRITEOFF_STATUS IS NULL")
		.sql("  OR TO_CHAR(APPROVE_DT,'YYYY-MM-DD') = ?) AND WAIVE_TYPE = '3' AND CONTRACT_ID = ? AND WAIVE_RENTAL = ?  AND WAIVE_AMT > 0",this.getCurrentDt(),contractId,rentalId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		if(sqlResultList != null && sqlResultList.size()>0)
			return "Y";
		return "N";
	}
	
	public ListOrderedMap getWriteOffFee(String caseId){
		SQL sqlStr = SQL.begin().sql(" select CASE_ID,CONTRACT_ID,CONTRACTNO,PACKAGE_PRINCIPAL,PACKAGE_INTEREST,PACKAGE_CHARGE, ")
		.sql(" WCS_INTEREST,WCS_CHARGE from BD_WRITEOFFS WHERE CASE_ID =?",caseId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}
	
	/**
	 * 通过案件得到已经申请过且没审批完成的减免的类型
	 * @param caseId
	 * @return
	 */
	public String getHandleWaiveFee(String caseId){
		SQL sqlStr = SQL.begin().sql("select ','||wm_concat(distinct WAIVE_TYPE||(case when WAIVE_TYPE = '1' then charge_seq||'' when WAIVE_TYPE = '2' then charge_seq||''||waive_rental||'' else waive_rental||'' end))||',' HWTYPES from BD_FEE_WAIVEOFF")
		//.sql(" WHERE ((WRITEOFF_STATUS = '1' AND IS_APPROVE = '1' AND IS_SYN IS NULL) OR  WRITEOFF_STATUS IS NULL OR TO_CHAR(APPROVE_DT, 'YYYY-MM-DD') = ?)
		.sql(" WHERE (IS_SYN ='N' or IS_SYN is null) and cancel_status is null and is_approve !='1' AND CASE_ID = ? and waive_Amt > 0",caseId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		Map map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (Map) it.next();
		}
		if(map == null || !map.containsKey("HWTYPES") || map.get("HWTYPES") == null){
			return "";
		}else{
			return map.get("HWTYPES").toString();
		}
	}
	
	// 获取当天已经审批并同步成功的费用
	public String getHandleCurrentDayWaiveFee(String caseId, Long contractId){
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		
		SQL sqlStr = SQL.begin().sql("select ','||wm_concat(distinct WAIVE_TYPE||(case when WAIVE_TYPE = '1' then charge_seq end)||','||( trunc(syn_success_dt,'DD') - trunc(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS'),'DD')))||',' HWTYPES from BD_FEE_WAIVEOFF")
		//.sql(" WHERE ((WRITEOFF_STATUS = '1' AND IS_APPROVE = '1' AND IS_SYN IS NULL) OR  WRITEOFF_STATUS IS NULL OR TO_CHAR(APPROVE_DT, 'YYYY-MM-DD') = ?)
		.sql(" WHERE IS_SYN ='Y' and cancel_status is null and is_approve !='1' AND CASE_ID = ? and contract_id = ? and waive_Amt > 0 ",caseId, contractId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		Map map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (Map) it.next();
		}
		if(map == null || !map.containsKey("HWTYPES") || map.get("HWTYPES") == null){
			return "";
		}else{
			return map.get("HWTYPES").toString();
		}
	}
	
	public FeeWaiveoff saveFeeWaive(HashMap<String,Object> map){
		FeeWaiveoff feeWaive = new FeeWaiveoff();
		feeWaive.setChargeCode(map.get("chargeCde") == null ? null : map.get("chargeCde").toString());
		feeWaive.setCaseId(map.get("caseId")== null ? null : map.get("caseId").toString());
		feeWaive.setContractId(map.get("contractId") == null ? null : map.get("contractId").toString());
		feeWaive.setProcInstId(map.get("procId") == null ? null : map.get("procId").toString());
		feeWaive.setWaiveAmt(map.get("waiveAmt") == null ? 0 : new Double(map.get("waiveAmt").toString()));
		feeWaive.setWaivePercent(map.get("waivePercent") == null ? 0 : new Double(map.get("waivePercent").toString()));
		feeWaive.setOdiFromdte(map.get("fromDate") == null ? null : (Date)map.get("fromDate"));
		feeWaive.setOdiTodte(map.get("toDate") == null ? null : (Date)map.get("toDate"));
		feeWaive.setProposer(map.get("currentUser") == null ? null : map.get("currentUser").toString());
		feeWaive.setCreateDt(DateUtils.getBusinessDate("0001"));
		feeWaive.setWaiveReason(map.get("comment")== null ? null : map.get("comment").toString());
		feeWaive.setWaiveRental(map.get("rentalId") == null ? null : (Integer)map.get("rentalId"));
		feeWaive.setWaiveType(map.get("waiveType") == null ? null : map.get("waiveType").toString());
		feeWaive.setChargeSeq(map.get("chargeSeq") == null ? null : (Integer)map.get("chargeSeq"));
		feeWaive.setRequestNo(map.get("requestNo") == null ? null : (Integer)map.get("requestNo"));
		feeWaive.setIsSyn(map.get("isSyn")== null ? null : map.get("isSyn").toString());
		feeWaive.setIsApprove(map.get("isApprove")== null ? null : map.get("isApprove").toString());
		feeWaive.setWriteoffStatus(map.get("writeOffStatus")== null ? null : map.get("writeOffStatus").toString());
		feeWaive.setTaskId(map.get("taskId")== null ? null : map.get("taskId").toString());
		feeWaive.setApproveDt(map.get("approveDt") ==null ? null : (Date)map.get("approveDt"));
		feeWaive.setProposerPosId(map.get("proposerPosId")== null ? null : map.get("proposerPosId").toString());
		
		// 批量减免用到的字段:
		// 执行减免时当期欠款金额
		feeWaive.setAmtWhenWaive(map.get("amtWhenWaive") == null ? 0 : new Double(map.get("amtWhenWaive").toString()));
		// 建议减免的百分比(实际减免百分比需根据客户给出的逻辑算出)
		feeWaive.setSggstWaivePercent(map.get("sggstWaivePercent") == null ? feeWaive.getWaivePercent() : new Double(map.get("sggstWaivePercent").toString()));
		
//		if(feeWaive.getWaiveAmt() > 0){
			HibernateTemplateEx.getInstance().save(feeWaive);
			HibernateTemplateEx.getInstance().flush();
//		}
		
		return feeWaive;
	}
	

	public FeeWaiveoff getFeeWaiveOff(String procId) {
		SQL sql=SQL.begin().sql(" from FeeWaiveoff feeWaiveoff where feeWaiveoff.procInstId=?",procId).end();
		List list = getHibernateTemplateEx().findByHQL(sql);
		if(list != null && list.size()>0)
			return (FeeWaiveoff) list.get(0);
		return null;
	}
	
	public boolean isFirstCIF(String caseId,String ChargeCde,String waiveType){
		String csql = " from FeeWaiveoff feeWaiveoff where feeWaiveoff.caseId =? and feeWaiveoff.waiveType =? and feeWaiveoff.chargeCode =? and (feeWaiveoff.cancelStatus!='Y' or feeWaiveoff.cancelStatus is null )";
		List paras = new ArrayList(2);
		paras.add(new Integer(0));
		paras.add(new Integer(0));
		paras.add(new Integer(0));

		SQL sqlObj = new SQL(csql, paras);
		sqlObj.setParam(0, caseId);
		sqlObj.setParam(1, waiveType);
		sqlObj.setParam(2, ChargeCde);
		List list = getHibernateTemplateEx().findByHQL(sqlObj);
		ListOrderedMap map = null;
		if(list != null && list.size()>0)
			return false;
		return true;
	}
	
	public List getWaiveOffList(String caseId){
		SQL sql=SQL.begin().sql(" from FeeWaiveoff feeWaiveoff where feeWaiveoff.caseId=?  and feeWaiveoff.waiveAmt>0 order by feeWaiveoff.waiveRental,feeWaiveoff.chargeSeq",caseId).end();
		List list = getHibernateTemplateEx().findByHQL(sql);
		return list;
	}
	
	/**
	 * 获取减免历史单批汇总信息
	 * @param caseId
	 * @return
	 */
	public List getWaiveOffMainList(String caseId){
		SQL sqlStr = SQL.begin().sql("SELECT t.proc_inst_id, max(t.proposer) proposer,  round((sum(t.waive_amt) / max(t.sggst_waive_percent)) * 100,2) allAmt,")
				.sql(" sum(t.waive_amt) waive_amt, avg(t.sggst_waive_percent) sggst_waive_percent,max(to_char(t.create_dt, 'yyyy-mm-dd')) create_dt, max(t.is_approve) is_approve,min(t.is_syn) is_syn,min(t.cancel_status) cancel_status")
		.sql(" FROM BD_FEE_WAIVEOFF t where t.CASE_ID = ? and t.WAIVE_AMT > 0  GROUP BY t.proc_inst_id ORDER BY t.proc_inst_id",caseId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		Map map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (Map) it.next();
		}
		
		return sqlResultList;//TODO
	}
	
	public String checkNoHandlerWriteOff(String caseId,String waiveType){
		SQL sqlStr = SQL.begin().sql(" select CASE_ID from BD_FEE_WAIVEOFF WHERE ((WRITEOFF_STATUS = '1' AND IS_APPROVE = '1' AND IS_SYN IS NULL) OR WRITEOFF_STATUS IS NULL")
		.sql(" OR TO_CHAR(APPROVE_DT,'YYYY-MM-DD') = ?) AND WAIVE_TYPE = ? AND CASE_ID = ? AND WAIVE_AMT > 0",this.getCurrentDt(),waiveType,caseId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		if(sqlResultList != null && sqlResultList.size()>0)
			return "Y";
		return "N";
	}
	
	public boolean checkCaseIsWriteOff(String caseId){
		SQL sql=SQL.begin().sql(" from CaseSumNew casesum where casesum.caseId=?",caseId).end();
		List list = getHibernateTemplateEx().findByHQL(sql);
		CaseSumNew casesum = null;
		if(list != null && list.size()>0)
			casesum = (CaseSumNew) list.get(0);
		if(casesum != null){
			if("Y".equals(casesum.getWriteOffFlag())){
				return true;
			}
		}
		return false;
	}
	
	public String getMaxRequestNo(String caseId){
		SQL sqlStr = SQL.begin().sql(" SELECT NVL(MAX(REQUEST_NO),0)+1 MAX_NO FROM BD_FEE_WAIVEOFF WHERE CASE_ID =?",caseId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		String maxRequestNo = "";
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
			maxRequestNo = ((BigDecimal) map.get("MAX_NO")).toString();
		}
		return maxRequestNo;
	}
	
	public String synToCms(FeeWaiveoff waiveOff) throws Exception{
		//CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, waiveOff.getCaseId());
		ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
		//Date currentTime = new Date();
		Date currentTime = DateUtils.getBusinessDate("0001");
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		FeeWaive feeWaive = new FeeWaive();
		feeWaive.setChargeCode(waiveOff.getChargeCode() == null ? "" : waiveOff.getChargeCode());
		feeWaive.setChargeSeq(waiveOff.getChargeSeq() == null ? "" : waiveOff.getChargeSeq().toString());
		feeWaive.setComment(waiveOff.getWaiveReason());
		feeWaive.setContractNo(caseSum.getContractNo());
		feeWaive.setFeeType(waiveOff.getWaiveType());//减免的费用类型1.费用减免.2逾期利息减免3.月供利息减免
		feeWaive.setWaiveType("1");//减免方式1.按金额减免2.按百分比减免
		DecimalFormat df = new DecimalFormat("0.00");
		feeWaive.setWaiveAmount(df.format(waiveOff.getWaiveAmt()).toString());
		feeWaive.setODIFromdte(waiveOff.getOdiFromdte()== null ? "" : formatterDate.format(waiveOff.getOdiFromdte()));
		feeWaive.setODITodte(waiveOff.getOdiTodte()== null ? "" :formatterDate.format(waiveOff.getOdiTodte()));
		feeWaive.setRequestDate(formatterDate.format(currentTime).toString());
		// 测试用
		//feeWaive.setRequestDate("20140625");
		feeWaive.setRequestNo(getMaxRequestNo(waiveOff.getCaseId()));//当前合同同步CMS的次数
		feeWaive.setRequestTime(formatterTime.format(currentTime).toLowerCase());
		feeWaive.setRequestUser(waiveOff.getProposer());
		feeWaive.setRequestUserID(waiveOff.getProposer());
		feeWaive.setWaiveRental(waiveOff.getWaiveRental() == null ? "" : waiveOff.getWaiveRental().toString());
		//feeWaive.setWaivePercent(waiveOff.getWaivePercent() == null ? "" : waiveOff.getWaivePercent().toString());

		//鲲腾一期，更改费用减免同步接口调用方式：将webservice改为http
//		CallFeeWaiveWebService webService = new CallFeeWaiveWebService();
//		FeeWaive feeWaive2 = webService.callInterface(feeWaive);
		FeeWaiveOffSynService synService = new FeeWaiveOffSynService();
		FeeWaive feeWaive2 = synService.callInterface(feeWaive);
		
		// 保存CMS返回信息
		waiveOff.setSynMsg(feeWaive2.getMessage());
		EntityManager.getInstance().saveOrUpdate(waiveOff);
		String result = feeWaive2.getResult();
		if("1".equals(result)){
			if(feeWaive.getRequestNo()!=null){
				//减免同步成功后，需要更新wcs 的数据、
				this.updateWcsCharge(waiveOff);
			}
			return feeWaive.getRequestNo();
		}
		return null;
	}
	
	public String synGl(final FeeWaiveoff waiveOff,final String userId){
		try {
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					try{
						logger.error("11--start");
						String waiveType = waiveOff.getWaiveType();
						SQL hql = SQL.begin().sql(" from Writeoffs writeOff where writeOff.caseId =? and writeOff.contractId =?",waiveOff.getCaseId(),waiveOff.getContractId()).end();
						final Writeoffs writeOff = (Writeoffs) getHibernateTemplateEx().findOneByHql(hql);
						
						//记录入账前的值-Start
						final String contractno = writeOff.getContractno();
						final double packagePrincipal = writeOff.getPackagePrincipal();
						final double packageInterest = writeOff.getPackageInterest();
						final double packageCharge = writeOff.getPackageCharge();
						final double wcsInterest = writeOff.getWcsInterest();
						final double wcsCharge = writeOff.getWcsCharge();
						final Long contractId = writeOff.getContractId();
						//记录入账前的值-End
						logger.error("11--end");
						//获取核销后金额记录
						//SQL hqlamt = SQL.begin().sql(" from WriteoffAmt writeOffAmt where writeOffAmt.caseId =? ",waiveOff.getCaseId()).end();
						//WriteoffAmt writeOffAmt = (WriteoffAmt) getHibernateTemplateEx().findOneByHql(hqlamt);
						if(new Integer("4") <= new Integer(waiveOff.getWaiveType())){//核销后且同步成功,&& "Y".equals(waiveOff.getIsSyn())
							// 保存核销减免记录历史数据
							WriteoffsHisHandler.getInstance().saveWaiveOffWriteoffsHis(waiveOff, userId,contractno,packagePrincipal,packageInterest,packageCharge,wcsInterest,wcsCharge,contractId);
						}
						logger.error("22--start");
						GlService gl = new GlService();
						Date bizDate = DateUtils.getBusinessDate(WaiveOffConstant.CASE_TYPE);
						GlView glView = gl.getGlView(new Long(waiveOff.getContractId()));
						GlHead glHead = gl.getGlHead(bizDate);
						GlSendBean glBean = new GlSendBean();
						glBean.setContractId(new Long(waiveOff.getContractId()));
						glBean.setAccountAmount(waiveOff.getWaiveAmt());
						logger.error("22--end");
						if("4".equals(waiveType)){
							logger.error("33--start");
							AccountEventCode eveCode = AccEventCache.getInstance().getAccEventCodeCache(AccEventConstants.WAIVEFEE_CODE_BJ);
							
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							
							writeOff.setPackagePrincipal(writeOff.getPackagePrincipal() - waiveOff.getWaiveAmt());
							
							logger.error("33--end");
						}else if("5".equals(waiveType)){
							logger.error("44--start");
							AccountEventCode eveCode = AccEventCache.getInstance().getAccEventCodeCache(AccEventConstants.WAIVEFEE_CMS_LX);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							writeOff.setPackageInterest(writeOff.getPackageInterest() - waiveOff.getWaiveAmt());
							
							//打包利息减免分成减免逾期利息、应收利息、逾期罚息
							Double remain= waiveOff.getWaiveAmt();
							WriteoffDetailHandelr.saveinterestDetail(remain,writeOff);
							logger.error("44--end");
						}else if("6".equals(waiveType)){
							logger.error("55--start");
							AccountEventCode eveCode = AccEventCache.getInstance().getAccEventCodeCache(AccEventConstants.WAIVEFEE_CMS_FEE);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							writeOff.setPackageCharge(writeOff.getPackageCharge() - waiveOff.getWaiveAmt());
							
							//打包费用减免分成减免提前还款手续费、逾期费用、收车费、诉讼费
							Double remain= waiveOff.getWaiveAmt();
							WriteoffDetailHandelr.saveFeeDetail(remain,writeOff);
							logger.error("55--end");
						}else if("7".equals(waiveType)){
							logger.error("66--start");
							AccountEventCode eveCode = AccEventCache.getInstance().getAccEventCodeCache(AccEventConstants.WAIVEFEE_WCS_LX);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							writeOff.setWcsInterest(writeOff.getWcsInterest() - waiveOff.getWaiveAmt());
							logger.error("66--end");
						}else if("8".equals(waiveType)){
							logger.error("77--start");
							AccountEventCode eveCode = AccEventCache.getInstance().getAccEventCodeCache(AccEventConstants.WAIVEFEE_WCS_FEE);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							writeOff.setWcsCharge(writeOff.getWcsCharge() - waiveOff.getWaiveAmt());
							logger.error("77--end");
						}
						logger.error("88--start");
						writeOff.setUpdatetime(DateUtils.getSysDate());
						logger.error("88--end");
						logger.error("10--start");
						gl.glInterface(glHead, glBean, glView);
						logger.error("10--end");
						//同步更新核销记录表
						logger.error("99--start");
						HibernateTemplateEx.getInstance().saveOrUpdate(writeOff);
						logger.error("99--end1");
						HibernateTemplateEx.getInstance().flush();
						logger.error("99--end2");
					}catch(Exception e){
						logger.error("feeWaiveOffHander error:"+e.getMessage(),e);
						throw new HibernateException(e);
					}
					return null;
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			logger.error(e.toString());
			return "N";
		}
		return "Y";
	}
	
	private BigDecimal BigDecimal(Double remain) {
		// TODO Auto-generated method stub
		return null;
	}

	public List<String> postionList(FeeWaiveoff waiveOff){
		String taskType = getTaskType(waiveOff.getTaskId());
		String positionType = "";
		if(WaiveOffConstant.PHONE_COLL.equals(taskType)){
			positionType = WaiveOffConstant.PCSM_POSITION;
		}else{
			positionType = WaiveOffConstant.APCSM_POSITION;
		}
		SQL sqlStr = SQL.begin().sql("SELECT PARAM_VALUE FROM SM_SYSTEM_PARAM ")
				.sql(" WHERE PARAM_NAME = ?",positionType).end();
			List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
			List<String> positionList = new ArrayList<String>();
			for(Iterator it = sqlResultList.iterator();it.hasNext();){
					ListOrderedMap map = (ListOrderedMap) it.next();
					positionList.add(map.get("PARAM_VALUE").toString());
			}		
		return positionList;
	}
	
	public String getTaskType(String taskId){
		SQL sqlStr = SQL.begin().sql("SELECT TTC.CASE_TYPE_ID FROM TH_RU_TASK TRT,TH_TASK_CATEGORY TTC  ")
		.sql(" WHERE TRT.TASK_CATEGORY_ID = TTC.TASK_CATEGORY_ID AND TRT.TASK_ID =?",taskId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
				ListOrderedMap map = (ListOrderedMap) it.next();
				return (String) map.get("CASE_TYPE_ID");
		}	
		return "";
	}
	
	public String getTaskCategory(String taskId){
		SQL sqlStr = SQL.begin().sql(" select CASE_TYPE_ID from TH_TASK_CATEGORY where task_category_id in (select task_category_id from ")
		.sql(" th_ru_task where task_id = ?)",taskId).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		if(sqlResultList != null && sqlResultList.size()>0){
			ListOrderedMap orderMap = (ListOrderedMap) sqlResultList.get(0);
			return (String) orderMap.get("CASE_TYPE_ID");
		}
		return "";
	}
	
	public List approveUsers(String taskId,String userType){
		String categoryType = "";
		if(taskId != null && !"".equals(taskId)){
			categoryType = getTaskCategory(taskId);
			if("REPOSS_COL".equals(categoryType)){
				categoryType = WaiveOffConstant.CAR_REPOSSESS;
			}
		}else{
			categoryType = WaiveOffConstant.CAR_REPOSSESS;
		}
		System.out.println("categoryType=" +categoryType+ "        userType="+userType);
		logger.info("categoryType=" +categoryType+ "        userType="+userType);
		List positions = this.approvePositions(categoryType, userType);
		List userList = PositionHandler.getInstance().findUsersByPosition(positions);
		return userList;
	}
	
	public List approvePositions(String stage,String userType){
		SQL sql = SQL.begin().sql("SELECT cto.positionId FROM CtWaiveOff cto WHERE cto.isvalid = 'Y' and cto.caseTypeId = ? AND cto.userType = ? ",stage,userType).end();
		return getHibernateTemplateEx().findByHQL(sql);
	}
	
	public Double getMaxWaiveAmt(String taskId,String userType,String positionId){
		String categoryType = "";
		if(taskId != null && !"".equals(taskId)){
			categoryType = getTaskCategory(taskId);
			if("REPOSS_COL".equals(categoryType)){
				categoryType = WaiveOffConstant.CAR_REPOSSESS;
			}
		}else{
			categoryType = WaiveOffConstant.CAR_REPOSSESS;
		}
		
		SQL sql = SQL.begin().sql("SELECT cto.maxWaiveAmt FROM CtWaiveOff cto WHERE cto.isvalid = 'Y' and cto.caseTypeId = ? AND cto.userType = ? and cto.positionId=?",categoryType,userType,positionId).end();
		return HibernateTemplateEx.getInstance().findDouble(sql, 0.00);
	}

	/**
	 * 【费用减免配置】中配置了银行审批岗位和金额，且小于减免的金额，则需流转至银行审批岗进行审批
	 * @param taskId
	 * @param waiveAmt
	 * @return
	 */
	public boolean needBankApprove(String taskId, double waiveAmt){
		boolean result = false;
		String categoryType = "";
		if(taskId != null && !"".equals(taskId)){
			categoryType = getTaskCategory(taskId);
			if("REPOSS_COL".equals(categoryType)){
				categoryType = WaiveOffConstant.CAR_REPOSSESS;
			}
		}else{
			categoryType = WaiveOffConstant.CAR_REPOSSESS;
		}

		SQL sql = SQL.begin().sql("SELECT cto.maxWaiveAmt FROM CtWaiveOff cto WHERE cto.isvalid = 'Y' and cto.caseTypeId = ? AND cto.userType = 'bankApprove'",categoryType).end();
		Object obj = HibernateTemplateEx.getInstance().findOneByHql(sql);
		double maxWaiveAmt = 0;
		if(obj != null){
			if(obj instanceof String){
				maxWaiveAmt = Double.parseDouble(obj.toString());
			}else{
				maxWaiveAmt = ((Number)obj).doubleValue();
			}
			if(waiveAmt > maxWaiveAmt){
				result = true;
			}
		}

		return result;
	}

	public Map getWaiveOffHisMap(String caseId) {
		Map waiveOffHisMap = new HashMap();
		SQL sql=SQL.begin().sql(" from WriteoffsHis wh where wh.caseId=? ",caseId).end();
		List list = getHibernateTemplateEx().findByHQL(sql);
		for(int i=0;i<list.size();i++){
			WriteoffsHis wh = (WriteoffsHis)list.get(i);
			if(wh != null ){
				waiveOffHisMap.put(wh.getWaiveoffId(), wh);
			}else{
				waiveOffHisMap.put(wh.getWaiveoffId(), "N");
			}
			
		}
		return waiveOffHisMap;
	}

	public Map getWaiveOffHisMainMap(String caseId) {
		Map waiveOffHisMainMap = new HashMap();
		SQL sql=SQL.begin().sql(" from WriteoffsHis wh where wh.caseId=? ",caseId).end();
		List list = getHibernateTemplateEx().findByHQL(sql);
		for(int i=0;i<list.size();i++){
			WriteoffsHis wh = (WriteoffsHis)list.get(i);
			String id = wh.getWaiveoffId();
			FeeWaiveoff feeWaiveoff = (FeeWaiveoff)EntityManager.get(FeeWaiveoff.class, id);
			if(feeWaiveoff==null){
				continue;
			}
			if(waiveOffHisMainMap.containsKey(feeWaiveoff.getProcInstId())&&"Y".equals(waiveOffHisMainMap.get(feeWaiveoff.getProcInstId()))){
				continue;
			}else{
				waiveOffHisMainMap.put(feeWaiveoff.getProcInstId(), wh.getStatus());
			}
			
		}
		return waiveOffHisMainMap;
	}

	/**
	 * 核销前的减免CMS减免同步成功后，立即更新WCS的减免项金额。便于还需要对该减免项进行减免可以再次发起减免
	 * 
	 * @author 2016-03-14 
	 * 
	 * **/
	public void updateWcsCharge(FeeWaiveoff feeWaiveoff){
		
		String waiveType=feeWaiveoff.getWaiveType();
		
		if ("1".equals(waiveType)) {//减免费用
			
			SQL sql=SQL.begin().sql("select NVL(charge_waive_amt ,0) as charge_waive_amt  from CTR_CHARGE_RECEIVABLE a where a.contract_id=? and a.charge_seq=?",feeWaiveoff.getContractId(),feeWaiveoff.getChargeSeq()).end(); 
			Map<?, ?> map = JdbcTemplateEx.getInstance().findFirst(sql);
			String waiveAmt = map.get("charge_waive_amt").toString();
			String sql1="update CTR_CHARGE_RECEIVABLE a set a.charge_waive_amt="+(feeWaiveoff.getWaiveAmt() + Double.valueOf(waiveAmt))
					+" where a.contract_id='"+feeWaiveoff.getContractId()
					+"' and a.charge_seq="+feeWaiveoff.getChargeSeq();
			
			JdbcTemplateEx.getInstance().execute(sql1);
			
		}
		if ("2".equals(waiveType)) {//减免逾期到期利息
			DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String OdiFromdteStr = sdf.format(feeWaiveoff.getOdiFromdte());
			String OdiTodteStr = sdf.format(feeWaiveoff.getOdiTodte());
			String sql2="update RENTAL_OVERDUE b set b.NET_OVERDUE_AMT=nvl(b.NET_OVERDUE_AMT,0)-nvl("
					+feeWaiveoff.getWaiveAmt()+",0) " 
					+"where b.contract_id='"+feeWaiveoff.getContractId()
					+"' and b.rental_id="+feeWaiveoff.getWaiveRental()
					+"  and b.From_Overdue_Dte=to_date('"+OdiFromdteStr+"','yyyy-mm-dd') "
					+"  and b.to_overdue_dte=to_date('"+OdiTodteStr+"','yyyy-mm-dd') ";
			JdbcTemplateEx.getInstance().execute(sql2);
		}
		if ("3".equals(waiveType)) {//减免月供利息
			String sql3="update RENTAL_AMORTIZATION_SCHEDULE c set c.interest_amt=nvl(c.interest_amt,0)-nvl("
					+feeWaiveoff.getWaiveAmt()+",0) " 
					+"where c.contract_id='"+feeWaiveoff.getContractId()
					+"' and c.rental_id="+feeWaiveoff.getWaiveRental();
			JdbcTemplateEx.getInstance().execute(sql3);
		}
		
		
	}

	/**
	 * 验证是否减免存在
	 * @param map
	 * @return
	 */
	public boolean checkWaiveExsits(HashMap<String, Object> map) {
		String caseId = map.get("caseId")==null?null:(String) map.get("caseId");
		if(caseId!=null){
			SqlBuilder sql = SQL.begin().sql("select count(1) from BD_FEE_WAIVEOFF bw where bw.case_id = ? and cancel_status is null  and (IS_SYN ='N' or IS_SYN is null) ",caseId);
			if(map.get("chargeCde")!=null){
				sql.sql(" and CHARGE_CODE = ? " ,map.get("chargeCde"));
			}
			
			if(map.get("waiveType")!=null){
				sql.sql(" and WAIVE_TYPE = ? " ,map.get("waiveType"));
			}
			if(map.get("rentalId")!=null){
				sql.sql(" and WAIVE_RENTAL = ? " ,map.get("rentalId"));
			}
			if(map.get("chargeSeq")!=null){
				sql.sql(" and CHARGE_SEQ = ? " ,map.get("chargeSeq"));
			}
			 
			int i =JdbcTemplateEx.getInstance().findInt(sql.end());
			if(i!=0){
				return true;
			}
		}
		return false;
	}

	public List<HashMap> parseFile(File file) throws Exception {
		String filePath = file.getPath();
		if (filePath.toLowerCase().endsWith(".xls"))
			version = version2003;
		else if (filePath.toLowerCase().endsWith(".xlsx"))
			version = version2007;
		List<HashMap> rsList = new ArrayList<HashMap>();
		Workbook book = null;
		InputStream stream=null;
		try{
			if (version == version2003) {
				stream = new FileInputStream(filePath);
				book = (Workbook) new HSSFWorkbook(stream);
			} else if (version == version2007) {
				book = (Workbook) new XSSFWorkbook(filePath);
			}
			Sheet sheet =  book.getSheetAt(0);
			int rowCount = sheet.getPhysicalNumberOfRows();
			HashMap<String, Object> dataMap = null;
			for (int i = 1; i < rowCount; i++) {
				dataMap = new HashMap<String, Object>();
				try {
					Row row = sheet.getRow(i);
					dataMap.put("row",i+"");
					if(StringUtils.isNullOrEmpty(getString(row.getCell(0)))){
						dataMap.put("contractNo", "error");
						dataMap.put("exception","【合同号】数据格式有误，请修正后再次上传导入！");
					}else{
						dataMap.put("contractNo", getString(row.getCell(0)));
						if(getWaiveOffAmt(row.getCell(2))==null){
							dataMap.put("exception","【修正本金】数据格式有误，请修正后再次上传导入！");
						}else if(getWaiveOffAmt(row.getCell(3))==null){
							dataMap.put("exception","【修正利息】数据格式有误，请修正后再次上传导入！");
						}else if(getWaiveOffAmt(row.getCell(4))==null){
							dataMap.put("exception","【修正费用】数据格式有误，请修正后再次上传导入！");
						}else if(getWaiveOffAmt(row.getCell(5))==null){
							dataMap.put("exception","【修正WCS产生利息】数据格式有误，请修正后再次上传导入！");
						}else if(getWaiveOffAmt(row.getCell(6))==null){
							dataMap.put("exception","【修正WCS产生费用】数据格式有误，请修正后再次上传导入！");
						}else{
							dataMap.put("principal", getWaiveOffAmt(row.getCell(2)));
							dataMap.put("interest", getWaiveOffAmt(row.getCell(3)));
							dataMap.put("charge", getWaiveOffAmt(row.getCell(4)));
							dataMap.put("wcsInterest", getWaiveOffAmt(row.getCell(5)));
							dataMap.put("wcsCharge", getWaiveOffAmt(row.getCell(6)));
						}
					}
				} catch (Exception e) {
					logger.error("行:" + i + " 出错原因：" + e.getMessage() ,e);
					dataMap.put("exception","第"+i+"条数据格式有误，请修正后再次上传导入！");
				}
				rsList.add(dataMap);
			}
		}catch(Exception e){
			logger.error("读取文件异常："+e.getMessage(),e);
			throw e;
		}finally{
			if(stream!=null){
				stream.close();
			}
		}

		return rsList;
	}

	public String getString(Cell cell, int maxLength, String fieldName) throws Exception, IOException {
		String rs = null;

		if(cell == null ){
			//out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return  rs;
		}

		try {
			rs = getString(cell).trim();
		} catch (Exception e) {
			e.printStackTrace();
		}

		if(rs == null ||"".equals(rs)){
			//out.write(("行:" + rowNum + fieldName +" 值为空\n").getBytes());
			return  rs;
		}
		//计算在数据库的可以使用的长度

		if(rs.length() > maxLength) {
			return rs.substring(0,maxLength);
			// ok = false;
			//out.write(("行:" + rowNum +  fieldName +" 字段"+ "值:|" + rs+"|" +"超长！最长为：" +maxLength + "\n").getBytes());
		}
		return rs;
	}

	public String getString(Cell cell) {
		try {
			if(cell == null) return "";
			if(cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) return String.valueOf(cell.getNumericCellValue());
			else return cell.getStringCellValue().trim();
		} catch (Exception e) {
			if(e.getMessage().startsWith("You cannot get a string value from an error cell")) return null;
			//else throw e;
		}
		return null;
	}
	private int  getRowNumber(Cell cell) throws Exception {
		String value = getString(cell);
		if(value == null ||"".equals(value) ){
			return  0;
		}
		return 1;
	}

	public BigDecimal getWaiveOffAmt(Cell cell) throws IOException{

		String value = null;
		try {
			if(cell == null) return new BigDecimal(0);
			if(cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC){
				return (new BigDecimal(cell.getNumericCellValue())).setScale(2, BigDecimal.ROUND_HALF_UP);
			}else {
				value = cell.getStringCellValue();
				if(value == null ||value.trim().length() == 0){
					return new BigDecimal(0);
				}

				return new BigDecimal(value.trim()).setScale(2, BigDecimal.ROUND_HALF_UP);
			}
		} catch (RuntimeException e) {
			e.printStackTrace();
			return null;
		}

	}

	public Date getDate(Cell cell) throws Exception{
		Date date =null;
		if(cell == null) return null;
		String value = getString(cell);
		if(value == null || value.trim().length() == 0) {
		}

		try {
			return DateUtils.parse(value, "yyyy-MM-dd");
		} catch (ParseException e) {

			try {
				date = cell.getDateCellValue();
			} catch (RuntimeException e1) {
				e1.printStackTrace();
			}
			return date;
		}
	}

	public String getEnumId(List enumData,String userInfo){
		if(enumData == null || enumData.isEmpty())
			return null;
		int i,n=enumData.size();
		for(i=0;i<n;i++){
			Map item = (Map)enumData.get(i);
			Object itemValue = item.get("value");
			if(itemValue.equals(userInfo))
			{
				Object id=item.get("id");
				if(id!=null)
					return id.toString();
				else
					return null;
			}
		}
		return null;
	}
	public Map<String,CollectionCode> getCollection(){
		SQL sql = SQL.begin() .sql(" from CollectionCode cc  ").end();
		List l =HibernateTemplateEx.getInstance().findByHQL(sql);
		Map m = new HashMap();
		if(l!=null&&!l.isEmpty()){
			for (Object object : l) {
				CollectionCode cc = (CollectionCode) object;
				m.put(cc.getCollectionCodeName(), cc);
			}
		}
		return m;
	}
	public ListOrderedMap getCaseInfo(String contractNo){
		SQL sqlStr = SQL.begin().sql(" SELECT CASE_ID,CONTRACT_NO FROM CM_CONTRACT_SUM WHERE CONTRACT_NO =?",contractNo).end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);
		ListOrderedMap map = null;
		for(Iterator it = sqlResultList.iterator();it.hasNext();){
			map = (ListOrderedMap) it.next();
		}
		return map;
	}

	//查询费用减免记录
	public static SQL getQuerySql(String contractNo, String jlFlag, String applyMan, String applyTime1, String applyTime2, String realQuery) {
		SqlBuilder sb = SQL.begin();
		sb.sql(" SELECT" +
				" ccs.CONTRACT_NO," +
				" ccs.BUSINESS_PARTNER_NME AS CLINET_NAME," +
				" ccs.JL_FLAG," +
				" bm.BUSINESS_PARTNER_NME AS BANK_NAME," +
				" ca.JNT_FINC_SHRG_PCNT," +
				" CASE WHEN b.WAIVE_TYPE ='1' THEN '费用减免'" +
				" WHEN b.WAIVE_TYPE ='2' THEN '逾期利息减免'" +
				" WHEN b.WAIVE_TYPE ='3' THEN '月供利息减免'" +
				" WHEN b.WAIVE_TYPE ='4' THEN '冲账后本金'" +
				" WHEN b.WAIVE_TYPE ='5' THEN '冲账后利息'" +
				" WHEN b.WAIVE_TYPE ='6' THEN '冲账后费用'" +
				" WHEN b.WAIVE_TYPE ='7' THEN 'WCS产生利息'" +
				" WHEN b.WAIVE_TYPE ='8' THEN 'WCS产生费用'" +
				" END WAIVE_TYPE," +
				" b.WAIVE_AMT," +
				" b.WAIVE_PERCENT," +
				" b.WAIVE_RENTAL," +
				" CASE WHEN b.IS_APPROVE ='0' THEN '审批通过'" +
				" WHEN b.IS_APPROVE ='1' THEN '拒绝'" +
				" WHEN b.IS_APPROVE ='2' THEN '不需审批'" +
				" WHEN b.IS_APPROVE ='3' THEN '待审批'" +
				" END IS_APPROVE," +
				" b.PROPOSER," +
				" b.CREATE_DT" +
				" FROM BD_FEE_WAIVEOFF b" +
				" LEFT JOIN CM_CASE_SUM ccs ON b.CASE_ID = ccs.CASE_ID " +
				" LEFT JOIN CONTRACT c ON b.CONTRACT_ID = c.CONTRACT_ID " +
				" LEFT JOIN CONTRACT_ASSET ca ON c.CONTRACT_ID = ca.CONTRACT_ID " +
				" LEFT JOIN BP_MAIN bm ON c.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID " +
				" WHERE 1=1 ");
		if(!StringUtils.isNullOrEmpty(contractNo)){
			sb.sql(" and ccs.CONTRACT_NO = ?",contractNo.trim());
		}
		if(!StringUtils.isNullOrEmpty(jlFlag)){
			sb.sql(" and ccs.JL_FLAG = ?",jlFlag.trim());
		}
		if(!StringUtils.isNullOrEmpty(applyMan)){
			sb.sql(" and b.PROPOSER = ?",applyMan.trim());
		}
		if(!StringUtils.isNullOrEmpty(applyTime1)){
			sb.sql(" and to_char(b.CREATE_DT,'YYYY-MM-DD') >= ? " ,applyTime1);
		}
		if(!StringUtils.isNullOrEmpty(applyTime2)){
			sb.sql(" and to_char(b.CREATE_DT,'YYYY-MM-DD') <= ? " ,applyTime2);
		}

		if(!"Y".equals(realQuery)){
			sb.sql(" and 1=2");
		}

		sb.sql(" ORDER BY c.EXTERNAL_CONTRACT_NBR ,b.CREATE_DT DESC ");

		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
}
