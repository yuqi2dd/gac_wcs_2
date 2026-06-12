package net.atos.wcs.app.task.service;

import workbench.core.db.SQL;
import workbench.utils.DateUtils;

public class TaskMangerHandler {
	
	/**
	 * 移动端  CFV  我的任务  查询
	 * add by 20160325
	 * @param positionId
	 * @param userId
	 * @param taskCategoryId
	 * @param conditionStr  查询条件
	 * @param orderStr 排序字段
	 * @return
	 */
	public static SQL getFiledUserTaskSQL(String positionId, String userId,	String taskCategoryId, String conditionStr,String orderStr) {
		if(orderStr == null || orderStr.equals("")){
			orderStr = " order by trt.create_time asc ";
		}
		else{
			orderStr = " order by " + orderStr + " desc";
		}
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		String ptpTime  = ",CASE WHEN collection.commit_date IS NULL THEN NULL ELSE " +
				"(CASE WHEN (trunc(collection.commit_date, 'DD') - trunc(to_date('"+currentDt+"', 'YYYY-MM-DD HH24:MI:SS'), 'DD'))>((CASE WHEN ccs.RISK_LEVEL='1' THEN 60 WHEN ccs.RISK_LEVEL='2' THEN 60 WHEN ccs.RISK_LEVEL='3' THEN 90 WHEN ccs.RISK_LEVEL='4' THEN 90 WHEN ccs.RISK_LEVEL='5' THEN 90 ELSE 60 END)- ccs.overdue_dd) " +
				"THEN (trunc(collection.commit_date, 'DD') - trunc(to_date('"+currentDt+"', 'YYYY-MM-DD HH24:MI:SS'), 'DD'))" +
				"ELSE ((CASE WHEN ccs.RISK_LEVEL='1' THEN 60 WHEN ccs.RISK_LEVEL='2' THEN 60 WHEN ccs.RISK_LEVEL='3' THEN 90 WHEN ccs.RISK_LEVEL='4' THEN 90 WHEN ccs.RISK_LEVEL='5' THEN 90 ELSE 60 END)- ccs.overdue_dd) END) END ptpTime";


		SQL sql = SQL.begin().sql(
				"select trt.task_id,                                                                    "+
				"       ccs.case_id,                                                                    "+
				"       ccs.BUSINESS_PARTNER_NME,                                                       "+
				"       ccs.city_nme,                                                       "+
				"       ccs.contract_id,                                                                "+
				"       ccs.contract_no,                                                                "+
				"       ccs.overdue_dd,                                                                 "+
				"       ccs.total_od_amt,                                                               "+
				"       ccs.vehicle_reg_nbr,                                                            "+
				"       ccs.asset_model_dsc,                                                            "+
				"       ccs.RISK_LEVEL,                                                               "+
				"       trt.LAST_UPDATE_TIME,                                                            "+
				"       nvl(ccs2.ET_CHARGE,0)+nvl(ccs.total_od_amt,0)" +
				"		+nvl(ccs.Undue_Principal_Amt,0)+nvl(temp2.interest_amt,0)" +
				"		-nvl(temp3.unallocatedAmt,0) as ET_CHG_AMT                                       "+
				ptpTime +
				"  from th_ru_task trt                                                                  "+
				"  left join BD_CUST_COLLECTION collection on collection.case_id=trt.CASE_ID and collection.PTP_FLAG='Y' and collection.collection_result='P' " +
				"  left join cm_case_sum ccs                                                            "+
				"    on ccs.case_id = trt.case_id                                                       "+
				//查询et_charge
				"  left join CM_CONTRACT_SUM ccs2                                                        "+
				"                on ccs.case_id=ccs2.case_id                                            "+
				//查询pre_interest
				"  left join (SELECT cc.case_id,t.interest_amt                                          "+
				"              FROM rental_amortization_schedule t,                                      "+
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
				"				from receivable_paid rp,                                 ")
				.sql(" (select ccs.contract_id,ccs.case_id from cm_case_sum ccs,th_ru_task trt where ccs.case_id = trt.case_id and trt.closed_time is null  "+
				"  and trt.task_category_id in ('CFV_FIELD','CFV_F_M2') and  trt.position_id =?  and trt.user_id = ? ) c ",positionId,userId)
				.sql("			   where NVL(RECEIPT_STS, 'XXXXX') <> upper('C')                            "+
				"				 AND NVL(RECEIPT_TYP, 'XXXXX') NOT IN ('7')                             "+
				"				 and((RECEIPT_TYP in ('R', 'E') AND                                     "+
				"					  rp.CONTRACT_REFERENCE_ID = c.contract_id)                         "+
				"				  OR (RECEIPT_TYP NOT in ('R', 'E')                                     "+
				"				  AND rp.CONTRACT_ID = c.contract_id)) group by c.case_id)temp3          "+
				"                on temp3.case_id=ccs.case_id                                           "+
				" where trt.case_id = ccs.case_id                                                       "+
				"   and trt.position_id = ?                                                             "+
				"   and trt.user_id = ?                                                                 "+
				"   and trt.task_category_id in ('CFV_FIELD','CFV_F_M2')                                "+
				"   and trt.closed_time is null                                                         "
				,positionId,userId)
				.sql(conditionStr)
				.sql(" "+orderStr)
					.end();
		return sql;
	}
	/**
	 * 移动端  CFV  任务对应的 家庭地址、单位地址、4S经销商地址
	 * add by 20160325
	 * @param contractId
	 * @return
	 */
	public static SQL getGetAddressSQL(String contractId){
			SQL sql = SQL.begin().sql(
					"select t1.contract_id      CONTRACT_ID,                                             "+
							"       T1.ADDRESS_TYPE_cde ADDRESS_TYPE_cde,                                        "+
							"       T1.ADDRESS_DETAIL   ADDRESS_DETAIL                                           "+
							"  from BD_CMS_CUSTOMER_ADDRESS_INFO t1                                              "+
							"  left join BD_CMS_CUSTOMER_VALIDATE t2                                             "+
							"    on t1.contract_id = t2.contract_id                                              "+
							"   and t1.business_partner_id = t2.business_partner_id                              "+
							"   and t1.business_partner_role_cde = t2.business_partner_role_cde                  "+
							"   and t1.ADDRESS_TYPE_CDE = t2.ADDRESS_TYPE_CDE                                    "+
							" where (t2.is_validate = 'Y' or t2.is_validate is null)                             "+
							"   and (t1.ADDRESS_TYPE_CDE = '00002' or t1.ADDRESS_TYPE_CDE = '00003')             "+
							"   and t1.business_partner_role_cde = '00003'                                       "+
							"   and t1.contract_id = ?                                                           "+
							" group by t1.contract_id, t1.address_type_cde, t1.address_detail                    "+
							"UNION ALL                                                                           "+
							"select t3.contract_id      CONTRACT_ID,                                             "+
							"       T3.ADDRESS_TYPE_cde ADDRESS_TYPE_cde,                                        "+
							"       T3.ADDRESS_DETAIL   ADDRESS_DETAIL                                           "+
							"  from BD_WCS_CUSTOMER_ADDRESS_INFO t3                                              "+
							"  left join BD_CMS_CUSTOMER_VALIDATE t4                                             "+
							"    on t3.ID = t4.ID                                                                "+
							" where t3.business_partner_role_cde = '00003'                                       "+
							"   and (t3.status != '2' or t3.status is null)                                      "+
							"   and (t4.is_validate = 'Y' or t4.is_validate is null)                             "+
							"   and (t3.ADDRESS_TYPE_CDE = '00002' or t3.ADDRESS_TYPE_CDE = '00003')             "+
							"   and t3.contract_id = ?                                                           "+
							" group by t3.contract_id, t3.address_type_cde, t3.address_detail                    "+
							"UNION ALL                                                                           "+
							"select T.CONTRACT_ID || '' CONTRACT_ID,                                             "+
							"       '00004' ADDRESS_TYPE_cde,                                                    "+
							"       bd.dealer_addr as ADDRESS_DETAIL                                             "+
							"  FROM contract t                                                                   "+
							"  join BD_DEALER bd                                                                 "+
							"    on t.bp_dealer_id = bd.dealer_id                                                "+
							"   and t.contract_id = ?                                                            "+
							" group by T.CONTRACT_ID, bd.dealer_addr                                             "
					,contractId,contractId,contractId)
						.end();
			return sql;
	}
			
}
