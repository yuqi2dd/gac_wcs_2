package net.atos.wcs.app.address.web;

import java.util.HashMap;

import net.atos.wcs.app.common.web.AppWebAction;

public class AddressManagerWebAction extends AppWebAction{
	
	/**
	 * 目的地确定并保存客户的真实地址
	 * */
	public Object actAddTrueAddress() {
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String contractNo = request("contractNo").stringValue();//合同号
			String taskId= request("contractNo").stringValue();//任务ID
			String planId= request("planId").stringValue();//行程规划ID
			String taskLineId =request("taskLineId").stringValue();//线路ID
			
			
			result.put("state", "001");
		}
		catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "查询异常："+e.getMessage());
	    		logger.error("查询异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
