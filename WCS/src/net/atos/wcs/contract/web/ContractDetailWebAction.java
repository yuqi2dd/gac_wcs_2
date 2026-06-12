package net.atos.wcs.contract.web;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;

import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cms.GacContract;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.web.CaseWebAction;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;

public class ContractDetailWebAction extends DaoWebAction {

	public Object actViewDetail() {
		String caseId = request("caseId").stringValue();
		CaseSumNew caseSum = (CaseSumNew) EntityManager.getInstance().get(
				CaseSumNew.class.getName(), caseId);

		this.setTransientVar("caseSum", caseSum);
 
		SQL sqlIntRate = SQL.begin()
				.sql("select actual_rte ir from FINANCIAL_AGREEMENT ")
				.sql("where contract_id=?", caseSum.getContractId()).end();
		Map<String, Object> irfm = JdbcTemplateEx.getInstance().findFirst(
				sqlIntRate);
		this.setTransientVar("creditRate", irfm.get("ir"));

		// 诉讼费
		this.setTransientVar("litiFee",
				new ContentMapGenerator(caseId).getLitiFee());

		// 停车费即收车费
		//this.setTransientVar("reposs", (RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId));
		this.setTransientVar("reposs", RepossHelper.getInstance().getRepossByContractNo(caseId, null));
		
		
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
		if (!account.isEmpty())
			this.setTransientVar("account", account);

		this.setTransientVar("salesContact", getOtherPhoneList(caseSum));
		
		// 本次逾期天数
		this.setTransientVar("days", getCurrentOdDays(caseSum));
		return success();
	}

	/**
	 * 获取案件的“本次逾期天数”
	 * 
	 * @param caseSum
	 * @return
	 */
	public static int getCurrentOdDays(CaseSumNew caseSum) {
		String contractId = caseSum.getContractId().toString();
		Integer previousRental = caseSum.getCurrRentalId();
		if (previousRental != null) {
			previousRental = previousRental - 1;
		}
		SQL sqlcurr1 = SQL
				.begin()
				.sql("select * from REPAYMENT_PLAN t where t.contract_id=?",
						contractId).sql("and t.rental_id=?", previousRental)
				.end();

		Map<String, Object> Mapcurr1 = JdbcTemplateEx.getInstance().findFirst(
				sqlcurr1);
		// current rental overdue days
		int days = 0;
		Date curr1 = DateUtils.getBusinessDate("0001");
		Date due_date = null;
		if (Mapcurr1 == null) {
			days = 0;
		} else {
			due_date = (Date) Mapcurr1.get("DUE_DTE");
			try {
				days = CaseWebAction.daysBetween(due_date, curr1);
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (days < 0) {
				days = 0;
			}
		}
		return days;
	}

	/**
	 * 获取合同的“本期逾期天数”
	 * 
	 * @param
	 * @return
	 */
	public static int getCurrentOdDays2(Long contractId) {

		SQL currRentalSql = SQL
				.begin()
				.sql("SELECT rp.rental_id as rental_id FROM repayment_plan rp WHERE  add_months(rp.due_dte,+1) >=( SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001')")
				.sql("and ( SELECT CURR_DATE FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001')> rp.due_dte and rp.contract_id=?",
						contractId).end();
		Map<Integer, Object> currRental = JdbcTemplateEx.getInstance()
				.findFirst(currRentalSql);

		int days = 0;
		if (currRental == null) {
			days = 0;
		}
		if (currRental != null) {
			SQL currRentalNetSql = SQL
					.begin()
					.sql("select RO.NET_OVERDUE_AMT as net from rental_overdue  ro where ro.contract_id =? and ro.rental_id=?",
							contractId, currRental.get("rental_id")).end();
			Map currRentalNet = JdbcTemplateEx.getInstance().findFirst(
					currRentalNetSql);
			if(currRentalNet==null)
				days = 0;
			else {
				String currRentalNetAmtStr = currRentalNet.get("net").toString();
			
				BigDecimal currRentalNetAmt = new BigDecimal(
						currRentalNetAmtStr);
				if (currRentalNetAmt.compareTo(new BigDecimal("0")) == 0)
					days = 0;
				if (currRentalNetAmt.compareTo(new BigDecimal("0")) == 1) {
					SQL sqlcurr1 = SQL
							.begin()
							.sql("select * from REPAYMENT_PLAN t where t.contract_id=?",
									contractId)
							.sql("and t.rental_id=?",
									currRental.get("rental_id")).end();
					Map<String, Object> Mapcurr1 = JdbcTemplateEx.getInstance()
							.findFirst(sqlcurr1);

					// current rental overdue days

					Date curr1 = DateUtils.getBusinessDate("0001");
					Date due_date = null;
					if (Mapcurr1 == null) {
						days = 0;
					} else {
						due_date = (Date) Mapcurr1.get("DUE_DTE");
						try {
							days = CaseWebAction.daysBetween(due_date, curr1);
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						if (days < 0) {
							days = 0;
						}
					}
				}
			}
		}
		return days;
	}

	public Object actSearchDetail() {

		// 校验权限 - 合同详情查看相关权限
		List<String> modelIds = Arrays.asList(
			"0000000820",
			"2000004020", 
			"2000004021",
			"2000070001",
			"2000004050",
			"2000004051"
		);
		this.validateAuth(modelIds);

		Long contractId = request("contractId").longValue();
		GacContract contract = (GacContract) HibernateTemplateEx.getInstance()
				.get(GacContract.class, contractId);
		this.setTransientVar("contract", contract);
		// 合同状态
		SQL contractStatusSql = SQL
				.begin()
				.sql("select nvl(request_Status_Dsc,' ') rsd from Request_Status_Code,contract ")
				.sql("where contract.request_Status_cde=Request_Status_Code.request_Status_cde and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> contractStatus = JdbcTemplateEx.getInstance()
				.findFirst(contractStatusSql);
		if (contractStatus != null)
			this.setTransientVar("contractStatus", contractStatus.get("rsd"));
		// 产品
		SQL financialProductSql = SQL
				.begin()
				.sql("select nvl(financial_product_nme,' ') pro from financial_product,contract ")
				.sql("where contract.financial_product_id=financial_product.financial_product_id and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> financialProduct = JdbcTemplateEx.getInstance()
				.findFirst(financialProductSql);
		if (financialProduct != null)
			this.setTransientVar("financialProduct",
					financialProduct.get("pro"));
		// 贷款金额
		SQL financialAmtSql = SQL
				.begin()
				.sql("select nvl(financed_amt,0) amt from financial_agreement,contract ")
				.sql("where contract.contract_id=financial_agreement.contract_id and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> financedAmt = JdbcTemplateEx.getInstance()
				.findFirst(financialAmtSql);
		if (financedAmt != null)
			this.setTransientVar("financedAmt", financedAmt.get("amt"));
		// 首付比例
		SQL cashDepositPctSql = SQL
				.begin()
				.sql("select nvl(f.cash_deposit_pct,0) pct from contract  c, financial_agreement f where f.contract_id=c.contract_id and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> cashDepositPct = JdbcTemplateEx.getInstance()
				.findFirst(cashDepositPctSql);
		if (cashDepositPct != null)
			this.setTransientVar("cashDepositPct", cashDepositPct.get("pct"));
		// 利率
		SQL interestRteSql = SQL
				.begin()
				.sql("select nvl(financial_agreement.actual_rte,0) rtr from financial_agreement,contract ")
				.sql("where contract.contract_id=financial_agreement.contract_id and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> interestRte = JdbcTemplateEx.getInstance()
				.findFirst(interestRteSql);
		if (interestRte != null)
			this.setTransientVar("interestRte", interestRte.get("rtr"));
		// 贷款余额
		SQL residualTotalAmtSql = SQL
				.begin()
				.sql("select t0.contract_id ,nvl(PRINCIPAL_AMT+INTEREST_AMT+NET_OVERDUE_AMT+nvl(OD_CHARGE_AMT,0)+undue_INTEREST_AMT+ ")
				.sql("nvl(undue_principal_amt,0),0) amt,PRINCIPAL_AMT, INTEREST_AMT,NET_OVERDUE_AMT,nvl(OD_CHARGE_AMT,0),undue_INTEREST_AMT, ")
				.sql("undue_principal_amt from contract t0 left join ( SELECT SUM ( CASE WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE ")
				.sql("< PD.PROCESSING_DTE THEN NVL(RAS.PRINCIPAL_AMT,0) - NVL(RPN.PRINCIPAL_SETTLED_AMT,0) ELSE 0 END) AS PRINCIPAL_AMT,c.contract_id ")
				.sql("FROM contract c, REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 ")
				.sql("WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND ")
				.sql("RPN.RENTAL_ID = RAS.RENTAL_ID group by c.contract_id ) t1 on t0.contract_id=t1.contract_id left join (SELECT SUM(CASE ")
				.sql("WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE THEN NVL(RAS.INTEREST_AMT,0) - ")
				.sql("NVL(RPN.INTEREST_SETTLED_AMT,0) ELSE 0 END) AS INTEREST_AMT,c.contract_id FROM contract c, REPAYMENT_PLAN RPN, ")
				.sql("RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  ")
				.sql("AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID ")
				.sql("group by c.contract_id) t2 on t0.contract_id=t2.contract_id left join (SELECT SUM(CASE WHEN NVL(OD.OVERDUE_AMT,0)- ")
				.sql("(NVL(OD.SETTLE_AMT,0)+NVL(OD.CHARGE_WAIVE_AMT,0)+NVL(OD.ADJUSTED_AMT,0)) > 0 AND NVL(OD.REFUND_AMT,0) = 0 ")
				.sql("THEN NVL(OD.NET_OVERDUE_AMT,0) ELSE 0 END ) NET_OVERDUE_AMT,c.contract_id  FROM RENTAL_OVERDUE OD,contract c ")
				.sql("WHERE OD.CONTRACT_ID = c.CONTRACT_ID group by c.contract_id) t3 on t0.contract_id=t3.contract_id left join ")
				.sql("(SELECT NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0)-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0) ")
				.sql("-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS OD_CHARGE_AMT,c.contract_id FROM contract c, CTR_CHARGE_RECEIVABLE CCR LEFT JOIN ")
				.sql("PROCESSING_DATE PD ON 1 = 1 WHERE CCR.CONTRACT_ID = c.CONTRACT_ID AND CCR.DUE_DTE < pd.PROCESSING_DTE  group by c.contract_id) t4 ")
				.sql("on t0.contract_id=t4.contract_id left join (select sum( NVL(ras.interest_amt,0)) undue_INTEREST_AMT,c.contract_id ")
				.sql("from RENTAL_AMORTIZATION_SCHEDULE ras,contract c ,PROCESSING_DATE  where  ras.contract_id=c.contract_id and ras.rental_id in ( ")
				.sql("select rp.rental_id from repayment_plan rp where  rp.contract_id=c.contract_id and rp.due_dte>PROCESSING_DTE) group by ")
				.sql("c.contract_id) t5 on t0.contract_id =t5.contract_id left join (select sum( NVL(ras.principal_amt,0)) undue_principal_amt, ")
				.sql("c.contract_id from RENTAL_AMORTIZATION_SCHEDULE ras ,contract c ,PROCESSING_DATE where  ras.rental_id in ( select rp.rental_id ")
				.sql("from repayment_plan rp where rp.contract_id=c.contract_id and rp.due_dte>PROCESSING_DTE) and c.contract_id =ras.contract_id ")
				.sql("group by c.contract_id) t6 on t0.contract_id=t6.contract_id where t0.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> residualTotalAmt = JdbcTemplateEx.getInstance()
				.findFirst(residualTotalAmtSql);
		if (residualTotalAmt != null)
			this.setTransientVar("residualTotalAmt",
					residualTotalAmt.get("amt"));
		// 已偿还本金
		SQL settledAmtSql = SQL
				.begin()
				.sql("select nvl(sum( NVL(rp.principal_settled_amt,0)),0) amt from repayment_plan rp ,contract c where rp.contract_id=c.contract_id and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> settledAmt = JdbcTemplateEx.getInstance()
				.findFirst(settledAmtSql);
		if (settledAmt != null)
			this.setTransientVar("settledAmt", settledAmt.get("amt"));
		// 剩余本金总额
		SQL overdueAmtSql = SQL
				.begin()
				.sql(" select nvl(PRINCIPAL_AMT,0)+ nvl(undue_principal_amt,0) amt,t0.contract_id from contract t0 left join (SELECT SUM (CASE ")
				.sql("WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE THEN NVL(RAS.PRINCIPAL_AMT,0) - ")
				.sql("NVL(RPN.PRINCIPAL_SETTLED_AMT,0) ELSE 0 END ) AS PRINCIPAL_AMT,c.contract_id  FROM contract c, REPAYMENT_PLAN RPN, ")
				.sql("RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  ")
				.sql("AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID  ")
				.sql("group by c.contract_id) t1 on t0.contract_id = t1.contract_id left join ( select sum( NVL(ras.principal_amt,0)) ")
				.sql("undue_principal_amt,c.contract_id  from RENTAL_AMORTIZATION_SCHEDULE ras,contract c,processing_date where ")
				.sql(" ras.contract_id=c.contract_id and ras.rental_id in ( select rp.rental_id from repayment_plan rp ")
				.sql("where rp.contract_id=c.contract_id and rp.due_dte>PROCESSING_DTE)  group by c.contract_id) t2 on t0.contract_id=t2.contract_id ")
				.sql("where t0.contract_id=?", contract.getContractId()).end();
		Map<String, Object> overdueAmt = JdbcTemplateEx.getInstance()
				.findFirst(overdueAmtSql);
		if (overdueAmt != null)
			this.setTransientVar("overdueAmt", overdueAmt.get("amt"));
		// 未到期本金
		SQL rentalAmtSql = SQL
				.begin()
				.sql("select nvl(sum( NVL(ras.principal_amt,0)),0) amt from contract c, RENTAL_AMORTIZATION_SCHEDULE  ras ,processing_date where ras.contract_id=c.contract_id  and ras.rental_id in (")
				.sql("select rp.rental_id from repayment_plan rp where rp.contract_id=c.contract_id  and rp.due_dte>PROCESSING_DTE)  and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> rentalAmt = JdbcTemplateEx.getInstance().findFirst(
				rentalAmtSql);
		if (rentalAmt != null)
			this.setTransientVar("rentalAmt", rentalAmt.get("amt"));
		// 逾期利息总计
		SQL overdueInterestSql = SQL
				.begin()
				.sql("SELECT nvl(SUM( CASE WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE THEN NVL(RAS.INTEREST_AMT,0) - NVL(RPN.INTEREST_SETTLED_AMT,0) ELSE 0 END ),0) amt ")
				.sql("FROM contract c, REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 ")
				.sql("WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> overdueInterest = JdbcTemplateEx.getInstance()
				.findFirst(overdueInterestSql);
		if (overdueInterest != null)
			this.setTransientVar("overdueInterest", overdueInterest.get("amt"));
		// 逾期罚息
		SQL ODpenaltySql = SQL
				.begin()
				.sql("SELECT nvl(SUM( CASE WHEN NVL(OD.OVERDUE_AMT,0)-(NVL(OD.SETTLE_AMT,0)+NVL(OD.CHARGE_WAIVE_AMT,0)+NVL(OD.ADJUSTED_AMT,0)) > 0 AND NVL(OD.REFUND_AMT,0) = 0 THEN NVL(OD.NET_OVERDUE_AMT,0) ELSE 0 END ),0) amt ")
				.sql("FROM RENTAL_OVERDUE OD,contract c WHERE OD.CONTRACT_ID = c.CONTRACT_ID and  c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> ODpenalty = JdbcTemplateEx.getInstance().findFirst(
				ODpenaltySql);
		if (ODpenalty != null)
			this.setTransientVar("ODpenalty", ODpenalty.get("amt"));
		// 逾期总金额
		String ToalODAmtString = " select t1.contract_id,nvl(PRINCIPAL_AMT+INTEREST_AMT+NET_OVERDUE_AMT+ nvl(OD_CHARGE_AMT,0),0) amt from "
				+ "contract t0 left join ( SELECT SUM ( CASE WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE "
				+ "THEN NVL(RAS.PRINCIPAL_AMT,0) - NVL(RPN.PRINCIPAL_SETTLED_AMT,0) ELSE 0 END ) AS PRINCIPAL_AMT,c.contract_id  contract_id "
				+ "FROM contract c, REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 "
				+ " WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ "
				+ "AND RPN.RENTAL_ID = RAS.RENTAL_ID group by c.contract_id )  t1 on t0.contract_id = t1.contract_id left join "
				+ "(SELECT SUM(CASE WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE THEN NVL(RAS.INTEREST_AMT,0) "
				+ "- NVL(RPN.INTEREST_SETTLED_AMT,0) ELSE 0 END) AS INTEREST_AMT,c.contract_id contract_id FROM contract c, REPAYMENT_PLAN RPN, "
				+ "RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  AND "
				+ "RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID group by "
				+ "c.contract_id) t2 on t0.contract_id = t2.contract_id left join (SELECT SUM(CASE WHEN NVL(OD.OVERDUE_AMT,0)-(NVL(OD.SETTLE_AMT,0) "
				+ "+NVL(OD.CHARGE_WAIVE_AMT,0)+NVL(OD.ADJUSTED_AMT,0)) > 0 AND NVL(OD.REFUND_AMT,0) = 0 THEN NVL(OD.NET_OVERDUE_AMT,0) ELSE 0 END ) "
				+ "NET_OVERDUE_AMT,c.contract_id  FROM RENTAL_OVERDUE OD,contract c WHERE OD.CONTRACT_ID = c.CONTRACT_ID group by c.contract_id) t3 "
				+ "on t0.contract_id = t3.contract_id left join ( SELECT NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0) "
				+ "-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0)-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS OD_CHARGE_AMT,c.contract_id "
				+ "FROM contract c,CTR_CHARGE_RECEIVABLE CCR LEFT JOIN PROCESSING_DATE PD ON 1 = 1 WHERE CCR.CONTRACT_ID = c.CONTRACT_ID "
				+ "AND CCR.DUE_DTE < PROCESSING_DTE  group by c.contract_id) t4 on t0.contract_id = t4.contract_id where t0.contract_id=?";
		SQL ToalODAmtSql = SQL.begin()
				.sql(ToalODAmtString, contract.getContractId()).end();
		Map<String, Object> ToalODAmt = JdbcTemplateEx.getInstance().findFirst(
				ToalODAmtSql);
		if (ToalODAmt != null)
			this.setTransientVar("ToalODAmt", ToalODAmt.get("amt"));
		// 付款日
		SQL paymentDDSql = SQL
				.begin()
				.sql("select (CASE WHEN c.payment_dd is  null THEN to_char(c.contract_start_dte,'dd') ELSE to_char(c.payment_dd) END) as payment_dd  from contract c where c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> paymentDD = JdbcTemplateEx.getInstance().findFirst(
				paymentDDSql);
		if (paymentDD != null)
			this.setTransientVar("paymentDD", paymentDD.get("payment_dd"));
		// 本期逾期天数
		int CurTrmODDay = getCurrentOdDays2(contractId);
		this.setTransientVar("CurTrmODDay", CurTrmODDay);
		// 最近一次还款日期
		SQL lastPayDateSql = SQL
				.begin()
				.sql("select nvl(rp.receipt_dte,'') dt from contract c,contract_receivable_paid crp Join Receivable_Paid rp On crp.receipt_id =rp.receipt_id "
						+ "where rownum =1 and c.contract_id=crp.contract_id and crp.receipt_id=(Select max(CRP.RECEIPT_ID ) from contract c,receivable_paid RP join contract_receivable_paid CRP on CRP.receipt_id =RP.receipt_id "
						+ "where C.CONTRACT_ID =? ", contract.getContractId())
				.sql("and RP.receipt_Sts ='A' and c.contract_id=crp.contract_id) and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> lastPayDate = JdbcTemplateEx.getInstance()
				.findFirst(lastPayDateSql);
		if (lastPayDate != null)
			this.setTransientVar("lastPayDate", lastPayDate.get("dt"));

		// 最近一次还款金额
		SQL LastPaymentSql = SQL
				.begin()
				.sql("select nvl(rp.receipt_amt,0) amt From contract c,contract_receivable_paid crp Join Receivable_Paid rp On crp.receipt_id =rp.receipt_id "
						+ "where rownum =1 and c.contract_id=crp.contract_id and crp.receipt_id=(Select max(CRP.RECEIPT_ID ) from contract c,receivable_paid RP join contract_receivable_paid CRP on CRP.receipt_id =RP.receipt_id "
						+ "where C.CONTRACT_ID =? ", contract.getContractId())
				.sql("and RP.receipt_Sts ='A' and c.contract_id=crp.contract_id) and c.contract_id=?",
						contract.getContractId()).end();
		Map<String, Object> LastPayment = JdbcTemplateEx.getInstance()
				.findFirst(LastPaymentSql);
		if (LastPayment != null)
			this.setTransientVar("LastPayment", LastPayment.get("amt"));
		// 城市
		SQL cityNameSql = SQL
				.begin()
				.sql("select nvl(city_nme,' ') city from city_code,contract ")
				.sql("where contract.city_cde=city_code.city_cde and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> cityName = JdbcTemplateEx.getInstance().findFirst(
				cityNameSql);
		if (cityName != null)
			this.setTransientVar("cityName", cityName.get("city"));
		// 省份
		SQL stateNameSql = SQL
				.begin()
				.sql("select nvl(state_nme,' ') state from state_code,contract ")
				.sql("where contract.state_cde=state_code.state_cde and contract.contract_id =? ",
						contract.getContractId()).end();
		Map<String, Object> stateName = JdbcTemplateEx.getInstance().findFirst(
				stateNameSql);
		if (stateName != null)
			this.setTransientVar("stateName", stateName.get("state"));
		// 还款账号信息
		SQL sqlAccount = SQL
				.begin()
				.sql("select bm.business_partner_nme pname, bb.account_nbr accountNbr,bb.execution_dte executeDte,")
				.sql("(select bm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_primary_id) as bank ,")
				.sql("(select bpm.business_partner_nme from bp_main bpm where bpm.business_partner_id=bb.bp_secondary_id) as branch ")
				.sql("from bp_bank bb inner join contract_bp cb on cb.business_partner_id=bb.business_partner_id and cb.role_cde in('00003','00004','00005') ")
				.sql("inner join contract c on cb.contract_id=c.contract_id ")
				.sql("inner join bp_main bm on bm.business_partner_id=cb.business_partner_id ")
				.sql("where bb.account_nbr is not null and c.contract_id=?",
						contract.getContractId())
				.sql("order by bb.execution_dte ").end();
		List<?> account = JdbcTemplateEx.getInstance().find(sqlAccount);
		if (!account.isEmpty())
			this.setTransientVar("account", account);
		return success();

	}
	
	public List getOtherPhoneList(CaseSumNew caseSum){
		Long borrowerId = caseSum.getBusinessPartnerId();
		Long contractId = caseSum.getContractId();
		
		//查询合同相关角色，不包括主共申
		SQL sqlRole =SQL
				.begin()
				.sql("SELECT cb.business_partner_id id,brc.role_dsc role ")
				.sql("FROM contract_bp cb ")
				.sql("inner join bp_role_code brc on brc.role_cde=cb.role_cde ")
				.sql("where cb.role_cde not in('00003','00004','00005') ")
				.sql("and cb.contract_id= ? ",contractId)
				.end();
		List roleList = (List) JdbcTemplateEx.getInstance().find(sqlRole);
		
		//查询和借款人有关系的人的id和关系类型
		SQL sqlRelation =SQL
				.begin()
				.sql("SELECT (case  when br.bp_primary_id=? then br.bp_secondary_id else br.bp_primary_id end) as id,rc.relationship_dsc role, br.relationship_cde code ",borrowerId)
				.sql("FROM bp_relationship br ")
				.sql("inner join relationship_code rc on br.relationship_cde=rc.relationship_cde ")
				.sql("WHERE (br.bp_primary_id=?",borrowerId)
				.sql("or br.bp_secondary_id=?)",borrowerId)
				.end();
		List relationList = (List) JdbcTemplateEx.getInstance().find(sqlRelation);
		
		//将roleList和relationList合并为一个idList，id重复时，保留角色，去除关系。
		List idList =roleList;
		for(Iterator it=relationList.iterator();it.hasNext();){
			Map m=(Map)it.next();
			SQL sql=SQL
					.begin()
					.sql("SELECT * ")
					.sql("FROM contract_bp cb ")
					.sql("WHERE cb.contract_id=?",contractId)
					.sql("and cb.business_partner_id=?",m.get("id"))
					.end();
			if(JdbcTemplateEx.getInstance().findFirst(sql)==null){
				idList.add(m);
			}
		}
		
		//查询idList中每一个id的姓名，电话类型，区号和电话号码
		List phoneList = new LinkedList();
		for(Iterator it=idList.iterator();it.hasNext();){
			Map m=(Map)it.next();
			SQL sql=SQL
					.begin()
					.sql("SELECT ? as role, bm.business_partner_nme name,ptc.phone_type_dsc type,ptc.phone_type_cde typeCode,bp.area_cde areaCode,bp.phone_nbr phone ",m.get("role"))
					.sql(", ? as code FROM bp_phone bp ",m.get("code"))
					.sql("left join phone_type_code ptc on bp.phone_type_cde=ptc.phone_type_cde ")
					.sql("left join bp_main bm on bm.business_partner_id = bp.business_partner_id ")
					.sql("WHERE bp.business_partner_id=?",m.get("id"))
					.end();
			List list=JdbcTemplateEx.getInstance().find(sql);
			phoneList.addAll(list);
		}
		
		

		Map map = new HashMap();
		Map tmpMap = new HashMap();
		for(Iterator it=phoneList.iterator();it.hasNext();){
			Map m=(Map)it.next();
			String key = (String)m.get("name")+(String)m.get("type")+(String)m.get("phone");
			if("00010".equals((String)m.get("code"))){
				map.put(key, m);
			}else{
				tmpMap.put(key, m);
			}
		}
		Set keySet = map.keySet();
		for(Iterator it=keySet.iterator();it.hasNext();){
			String key = (String)it.next();
			if(tmpMap.containsKey(key)){
				phoneList.remove(map.get(key));
			}
		}
		
		
		//查询在WCS中添加的其他联系人信息,合并到phoneList中
		SQL sqlWCSPhone=SQL.begin()
				.sql("SELECT wp.business_partner_role role,wp.business_partner_name name,wp.phone_type type,wp.phone_type_cde typeCode,wp.area_code areaCode,wp.phone_nbr phone ")
				.sql("FROM bd_wcs_customer_phone_info wp ") 
				.sql("where wp.business_partner_role_cde not in('00003','00004','00005') ")
				.sql("and wp.contract_id= ?",contractId)
				.end();
		phoneList.addAll(JdbcTemplateEx.getInstance().find(sqlWCSPhone));

		//鲲腾新增雇佣关系人员信息,合并到phoneList中
		SQL sqlQTPhone=SQL.begin()
				.sql("SELECT '雇主Employer' role, be.NME name, ptc.phone_type_dsc type, ptc.phone_type_cde typeCode, '' areaCode, be.PHN_NUMB phone FROM contract_bp cb ")
				.sql("JOIN BP_EMPLOYMENT be ON cb.BUSINESS_PARTNER_ID = be.BP_SECONDARY_ID AND be.NME IS NOT NULL ")
				.sql("LEFT JOIN PHONE_TYPE_CODE ptc ON be.EXTR_CODE = ptc.phone_type_cde ")
				.sql("WHERE cb.ROLE_CDE = '00003' AND cb.CONTRACT_ID = ?",contractId)
				.end();
		phoneList.addAll(JdbcTemplateEx.getInstance().find(sqlQTPhone));

		//鲲腾后，因bp_relationship表不再更新信息,cms增加中间库表BP_OTHR_CNCT_PRSN用于提供新的联系人方式，合并到phoneList中。并固定显示为'手机 Mobile Phone',并支持拨号
		SQL sqlNEWPhone=SQL.begin()
				.sql("select '--' role,bc.name_ch name,'手机 Mobile Phone' TYPE,'00003' typeCode,'--' areaCode, bc.MOBILE_NBR phone  from contract c ")
				.sql("join CONTRACT_BP cba on c.CONTRACT_ID =cba. CONTRACT_ID ")
				.sql("join BP_OTHR_CNCT_PRSN bc on bc.BUSINESS_PARTNER_ID=cba.BUSINESS_PARTNER_ID ")
				.sql("where c.CONTRACT_ID =? and  cba.ROLE_CDE = '00003'",contractId)
				.end();
		phoneList.addAll(JdbcTemplateEx.getInstance().find(sqlNEWPhone));
		
		return phoneList;
	}

}
