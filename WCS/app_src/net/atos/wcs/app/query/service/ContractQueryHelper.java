package net.atos.wcs.app.query.service;

import workbench.core.db.SQL;

public class ContractQueryHelper {
	/**
	 * 移动端  CFV  通过车牌号或者车架号 查询合同列表
	 * add by 20160325
	 * @param conditionStr  查询条件
	 * @param orderStr 排序字段
	 * @return
	 */
	public static SQL getContractListSQL( String conditionStr,String orderStr) {
		if(orderStr == null || orderStr.equals("")){
			orderStr = " order by decode(ccs.abs_Flag,'Y',1,'N',2,3) desc ";
		}
		else{
			orderStr = " order by " + orderStr;
		}

		SQL sql = SQL.begin().sql(
						"select c.contract_id,objGacBpMain.BUSINESS_PARTNER_NME,case when ccs.asset_model_dsc is not null or ccs.asset_model_dsc != '' then  ccs.asset_model_dsc else   amc.asset_model_dsc end as asset_model_dsc, "+
						"       c.external_contract_nbr,         "+
						"       (case    "+
						"         when (ccs.vin_nbr is not null or ccs.vin_nbr != '') then  "+
						"          ccs.vin_nbr    "+
						"         else   "+
						"          vi.vin_nbr    "+
						"       end) as vin_nbr,  "+
						"       (case  "+
						"         when (ccs.vehicle_reg_nbr is not null or ccs.vehicle_reg_nbr != '') then "+
						"          ccs.vehicle_reg_nbr  "+
						"         else  "+
						"          vi.vehicle_registration_nbr  "+
						"       end) as vehicle_reg_nbr "+
						"  from contract c  join ( select * from CONTRACT_BP  where role_cde = '00003') objcbp  on c.contract_id = objcbp.contract_id join BP_MAIN objGacBpMain  on objGacBpMain.business_partner_id = objcbp.business_partner_id " +
						"  left join contract_asset ca    "+
						"    on ca.contract_id = c.contract_id  "+
						"  left join vehicle_information vi  "+
						"    on vi.asset_id = ca.asset_id "+
						"  left join asset_model_code amc on ( amc.asset_model_cde=vi.asset_model_cde and amc.asset_make_cde = vi.asset_make_cde) left join cm_case_sum ccs "+
						"    on ccs.contract_id = c.contract_id ")
				.sql(conditionStr)
				.sql(" "+orderStr)
					.end();
		return sql;
	}
}
