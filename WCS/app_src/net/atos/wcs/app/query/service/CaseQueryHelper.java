package net.atos.wcs.app.query.service;

import workbench.core.db.SQL;

public class CaseQueryHelper {
	/**
	 * 移动端  CFV  案件 查询
	 * add by 20160325
	 * @param conditionStr  查询条件
	 * @param orderStr 排序字段
	 * @return
	 */
	public static SQL getCaseListSQL( String conditionStr,String orderStr) {
		if(orderStr == null || orderStr.equals("")){
			orderStr = " order by decode(ccs.abs_Flag,'Y',1,'N',2,3) desc ";
		}
		else{
			orderStr = " order by " + orderStr;
		}

		SQL sql = SQL.begin().sql(
				"select ccs.case_id,                                                                    "+
				"       ccs.BUSINESS_PARTNER_NME,                                                       "+
				"       ccs.city_nme,                                                       "+
				"       ccs.contract_id,                                                                "+
				"       ccs.contract_no,                                                                "+
				"       ccs.overdue_dd,                                                                 "+
				"       ccs.total_od_amt,                                                               "+
				"       ccs.vehicle_reg_nbr,                                                            "+
				"       ccs.asset_model_dsc,                                                            "+
				"       nvl(ccs2.ET_CHARGE,0)+nvl(ccs.total_od_amt,0)" +
				"		+nvl(ccs.Undue_Principal_Amt,0)+nvl(temp2.interest_amt,0)" +
				"		-nvl(temp3.unallocatedAmt,0) as ET_CHG_AMT                                       "+
				"  from cm_case_sum ccs                                                                 "+
				"  left join CM_CONTRACT_SUM ccs2 on ccs.case_id=ccs2.case_id                           "+
				//查询pre_interest
				"  left join (SELECT cc.case_id,t.interest_amt                                          "+
				"              FROM rental_amortization_schedule t ,                                     "+
				"                    cm_case_sum                  cc,                                   "+
				"                    contract                     P                                     "+
				"              WHERE t.CONTRACT_ID = P.CONTRACT_ID                                      "+
				"                and t.rental_id =                                                      "+
				"                    (select case                                                       "+
				"                              when to_number(cc.payment_dd) =                          "+
				"                                   to_number(to_char(sm.curr_date, 'dd')) then         "+
				"                               cc.curr_rental_id+1                                     "+
				"                              else                                                     "+
				"                               cc.curr_rental_id                                       "+
				"                            end                                                        "+
				"                       from sm_cutover sm                                              "+
				"                      where sm.case_type_id = '0001')                                  "+
				"                and cc.contract_id = p.contract_id) temp2                              "+
				"                on temp2.case_id=ccs.case_id                                           "+
				//查询待分配金额
				"  left join (select c.case_id, sum(rp.unallocated_amt) as unallocatedAmt               "+
				"				from receivable_paid rp, (select * from cm_case_sum ccs where 1 = 1 "+conditionStr+") c"+
				"			   where NVL(RECEIPT_STS, 'XXXXX') <> upper('C')                            "+
				"				 AND NVL(RECEIPT_TYP, 'XXXXX') NOT IN ('7')                             "+
				"				 and (RECEIPT_TYP in ('R', 'E') AND                                     "+
				"					  rp.CONTRACT_REFERENCE_ID = c.contract_id)                         "+
				"				  OR (RECEIPT_TYP NOT in ('R', 'E')                                     "+
				"				  AND rp.CONTRACT_ID = c.contract_id) group by c.case_id)temp3          "+
				"                on temp3.case_id=ccs.case_id                                           "+
				" where 1=1                                                                             ")
				.sql(conditionStr)
				.sql(" "+orderStr)
					.end();
		return sql;
	}
}
