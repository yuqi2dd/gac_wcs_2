package net.atos.wcs.app.query.web;

import java.util.HashMap;
import java.util.Map;

import workbench.core.db.SQL;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.query.service.CaseQueryHelper;

public class CaseQueryWebAction extends AppWebAction{
	

	public Object actDoQuery() {
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//获取筛选条件
			StringBuilder conditionBuilder=new StringBuilder();
			
			//合同号
			String contractNo= request("contractNo").stringValue();
			if(contractNo!=null&&!("".equals(contractNo))){
				conditionBuilder.append(" and ccs.contract_No ='").append(contractNo.trim()).append("' ");
			}
			//车牌号
			String vehicleRegNbr= request("vehicleRegNbr").stringValue();
			if(vehicleRegNbr!=null&&!("".equals(vehicleRegNbr))){
				conditionBuilder.append(" and ccs.vehicle_Reg_Nbr like '").append(vehicleRegNbr.trim()).append("%' ");
			}
			//当事人
			String bpName=request("bpName").stringValue();
			if(bpName!=null&&!("".equals(bpName))){
				conditionBuilder.append(" and ccs.BUSINESS_PARTNER_NME like '").append(bpName.trim()).append("%' ");
				//result.put("bpName", bpName);
			}
			//城市
			String city=request("city").stringValue();
			if(city!=null&&!("".equals(city))){
				conditionBuilder.append(" and ccs.CITY_NME like '").append(city.trim()).append("%' ");
			}
			//省份
			String state=request("state").stringValue();
			if(state!=null&&!("".equals(state))){
				conditionBuilder.append(" and ccs.state_nme like '").append(state.trim()).append("%' ");
			}
			//逾期天数区间
			String overdueDD1=request("overdueDD1").stringValue();
			String overdueDD2=request("overdueDD2").stringValue();
			if(overdueDD1==null||overdueDD1.trim().equals(""))
				overdueDD1="0";
			if(overdueDD2==null||overdueDD2.trim().equals(""))
				overdueDD2="999999";
			conditionBuilder.append(" and ccs.OVERDUE_DD between ").append(overdueDD1.trim()).append(" and ").append(overdueDD2.trim());
			//筛选条件
			String conditionClause=conditionBuilder.toString();
	
			SQL sql = CaseQueryHelper.getCaseListSQL(conditionClause,null);
			JsonPager pager = pager(sql);
			result.put("pager", pager);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success(result);
	}
	
}
