package net.atos.wcs.app.query.web;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.query.service.ContractQueryHelper;
import net.atos.wcs.entity.cms.GacContract;
import net.atos.wcs.task.web.CaseWebAction;

public class ContractQueryWebAction extends AppWebAction{
	
	/**
	 * 通过 车架号  或者 车牌号 查询合同列表
	 * */
	public Object actQuery() {
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//车架号 或者车牌号
			String vinNbrOrVehicleRegNbr=request("number").stringValue();
			//type=A 则标识为车牌号 type=B 标识为车架号
			String type = request("type").stringValue();
			
			//获取筛选条件
			StringBuilder conditionBuilder=new StringBuilder();
			//车牌号
			if(vinNbrOrVehicleRegNbr!=null&&!("".equals(vinNbrOrVehicleRegNbr))&&"A".equals(type)){
				conditionBuilder.append(" where vi.vehicle_registration_nbr like '%").
				append(vinNbrOrVehicleRegNbr.trim()).append("%' or  ccs.vehicle_Reg_Nbr like '%").
				append(vinNbrOrVehicleRegNbr.trim()).append("%' ");
			}
			//车架号
			if(vinNbrOrVehicleRegNbr!=null&&!("".equals(vinNbrOrVehicleRegNbr))&&"B".equals(type)){
				conditionBuilder.append(" where vi.vin_nbr like '%").
				append(vinNbrOrVehicleRegNbr.trim()).append("%' or  ccs.vin_nbr like '%").
				append(vinNbrOrVehicleRegNbr.trim()).append("%' ");

			}
			
			//筛选条件
			String conditionClause=conditionBuilder.toString();
			SQL sql = ContractQueryHelper.getContractListSQL(conditionClause,null);
			
			List list =JdbcTemplateEx.getInstance().find(sql);
			result.put("list", list);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return finish();
	}
	
	@SuppressWarnings("unchecked")
	public Object actSearchDetail() {
		Map<String, Object> result = new HashMap<String, Object>();
		try{
		
			Map rresult  = new HashMap();
		
			Long contractId = request("contractId").longValue();
			GacContract contract = (GacContract) HibernateTemplateEx.getInstance()
					.get(GacContract.class, contractId);
			
			rresult.put("externalContractNbr",contract.getExternalContractNbr());
			rresult.put("contractStartDte",contract.getContractStartDte());
			
			rresult.put("contractEndDte",contract.getContractEndDte());
			
			rresult.put("contractCreationDte",contract.getContractCreationDte());
			
			rresult.put("contractSignDte",contract.getContractSignDte());
			rresult.put("contractTrm",contract.getContractTrm());
			rresult.put("overdueDd",contract.getOverdueDd());
			
			// 合同状态
			SQL contractStatusSql = SQL
					.begin()
					.sql("select nvl(request_Status_Dsc,' ') rsd from Request_Status_Code,contract ")
					.sql("where contract.request_Status_cde=Request_Status_Code.request_Status_cde and contract.contract_id =? ",
							contract.getContractId()).end();
			Map<String, Object> contractStatus = JdbcTemplateEx.getInstance()
					.findFirst(contractStatusSql);
			
				
			rresult.put("contractStatus", contractStatus==null?"":contractStatus.get("rsd"));
			// 产品
			SQL financialProductSql = SQL
					.begin()
					.sql("select nvl(financial_product_nme,' ') pro from financial_product,contract ")
					.sql("where contract.financial_product_id=financial_product.financial_product_id and contract.contract_id =? ",
							contract.getContractId()).end();
			Map<String, Object> financialProduct = JdbcTemplateEx.getInstance()
					.findFirst(financialProductSql);
			rresult.put("financialProduct",financialProduct==null?"":financialProduct.get("pro"));
			
			SQL financialAmtSql = SQL
					.begin()
					.sql("select nvl(f.financed_amt,0) amt  ,nvl(f.cash_deposit_pct,0) pct, nvl(f.actual_rte,0) rtr from financial_agreement f,contract ")
					.sql("where contract.contract_id=f.contract_id and contract.contract_id =? ",
							contract.getContractId()).end();
			Map<String, Object> financedAmt = JdbcTemplateEx.getInstance()
					.findFirst(financialAmtSql);
			// 贷款金额
			rresult.put("financedAmt",financedAmt==null?"": financedAmt.get("amt"));
			// 首付比例
			rresult.put("cashDepositPct",financedAmt==null?"": financedAmt.get("pct"));
			// 利率	
			rresult.put("interestRte",financedAmt==null?"": financedAmt.get("rtr"));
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
			rresult.put("residualTotalAmt",
						residualTotalAmt.get("amt"));
			// 已偿还本金
			SQL settledAmtSql = SQL
					.begin()
					.sql("select nvl(sum( NVL(rp.principal_settled_amt,0)),0) amt from repayment_plan rp ,contract c where rp.contract_id=c.contract_id and c.contract_id=?",
							contract.getContractId()).end();
			Map<String, Object> settledAmt = JdbcTemplateEx.getInstance()
					.findFirst(settledAmtSql);
			rresult.put("settledAmt", settledAmt.get("amt"));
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
			rresult.put("overdueAmt", overdueAmt.get("amt"));
			// 未到期本金
			SQL rentalAmtSql = SQL
					.begin()
					.sql("select nvl(sum( NVL(ras.principal_amt,0)),0) amt from contract c, RENTAL_AMORTIZATION_SCHEDULE  ras ,processing_date where ras.contract_id=c.contract_id  and ras.rental_id in (")
					.sql("select rp.rental_id from repayment_plan rp where rp.contract_id=c.contract_id  and rp.due_dte>PROCESSING_DTE)  and c.contract_id=?",
							contract.getContractId()).end();
			Map<String, Object> rentalAmt = JdbcTemplateEx.getInstance().findFirst(
					rentalAmtSql);
			rresult.put("rentalAmt", rentalAmt.get("amt"));
			// 逾期利息总计
			SQL overdueInterestSql = SQL
					.begin()
					.sql("SELECT nvl(SUM( CASE WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE THEN NVL(RAS.INTEREST_AMT,0) - NVL(RPN.INTEREST_SETTLED_AMT,0) ELSE 0 END ),0) amt ")
					.sql("FROM contract c, REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS LEFT JOIN PROCESSING_DATE PD ON 1 = 1 ")
					.sql("WHERE c.CONTRACT_ID = RPN.CONTRACT_ID  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID and c.contract_id=?",
							contract.getContractId()).end();
			Map<String, Object> overdueInterest = JdbcTemplateEx.getInstance()
					.findFirst(overdueInterestSql);
			rresult.put("overdueInterest", overdueInterest.get("amt"));
			// 逾期罚息
			SQL ODpenaltySql = SQL
					.begin()
					.sql("SELECT nvl(SUM( CASE WHEN NVL(OD.OVERDUE_AMT,0)-(NVL(OD.SETTLE_AMT,0)+NVL(OD.CHARGE_WAIVE_AMT,0)+NVL(OD.ADJUSTED_AMT,0)) > 0 AND NVL(OD.REFUND_AMT,0) = 0 THEN NVL(OD.NET_OVERDUE_AMT,0) ELSE 0 END ),0) amt ")
					.sql("FROM RENTAL_OVERDUE OD,contract c WHERE OD.CONTRACT_ID = c.CONTRACT_ID and  c.contract_id=?",
							contract.getContractId()).end();
			Map<String, Object> ODpenalty = JdbcTemplateEx.getInstance().findFirst(
					ODpenaltySql);
			rresult.put("ODpenalty", ODpenalty.get("amt"));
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
			rresult.put("ToalODAmt", ToalODAmt.get("amt"));
			// 付款日
			SQL paymentDDSql = SQL
					.begin()
					.sql("select (CASE WHEN c.payment_dd is  null THEN to_char(c.contract_start_dte,'dd') ELSE to_char(c.payment_dd) END) as payment_dd  from contract c where c.contract_id=?",
							contract.getContractId()).end();
			Map<String, Object> paymentDD = JdbcTemplateEx.getInstance().findFirst(
					paymentDDSql);
			rresult.put("paymentDD", paymentDD.get("payment_dd"));
			// 本期逾期天数
			int CurTrmODDay = getCurrentOdDays2(contractId);
			rresult.put("CurTrmODDay", CurTrmODDay);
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
			rresult.put("lastPayDate", lastPayDate.get("dt"));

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
			rresult.put("LastPayment", LastPayment.get("amt"));
			// 城市
			SQL cityNameSql = SQL
					.begin()
					.sql("select nvl(city_nme,' ') city from city_code,contract ")
					.sql("where contract.city_cde=city_code.city_cde and contract.contract_id =? ",
							contract.getContractId()).end();
			Map<String, Object> cityName = JdbcTemplateEx.getInstance().findFirst(
					cityNameSql);
			rresult.put("cityName", cityName.get("city"));
			// 省份
			SQL stateNameSql = SQL
					.begin()
					.sql("select nvl(state_nme,' ') state from state_code,contract ")
					.sql("where contract.state_cde=state_code.state_cde and contract.contract_id =? ",
							contract.getContractId()).end();
			Map<String, Object> stateName = JdbcTemplateEx.getInstance().findFirst(
					stateNameSql);
			rresult.put("stateName", stateName.get("state"));
			
			result.put("data", rresult);
			result.put("state", "001");
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();

	}
	
	public  int getCurrentOdDays2(Long contractId) {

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

}
