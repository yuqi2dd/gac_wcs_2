package net.atos.wcs.app.cfvFee.web;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.cfvFee.service.CfvFeeManagerHander;
import net.atos.wcs.entity.cfvFee.CfvFee;

/**
 * APP端CFV 费用管理功能
 * 
 * 添加费用
 * 费用补登
 * 查看费用列表
 * 主管查看费用情况
 * 
 * ***/
@SuppressWarnings("rawtypes")
public class AppCfvFeeManagerWebAction extends AppWebAction{
	
	
	/**
	 * 添加费用
	 * **/
	public Object actAddCfvFee(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String feeId = request("feeId").stringValue();//费用ID
			String routeId = request("routeId").stringValue();//行程ID
			//费用
			String parkingFee=request("parkingFee").stringValue()==null?null:request("parkingFee").stringValue().trim();
			String tollFee=request("tollFee").stringValue()==null?null:request("tollFee").stringValue().trim();
			String hotelFee=request("hotelFee").stringValue()==null?null:request("hotelFee").stringValue().trim();
			String refuelingFee=request("refuelingFee").stringValue()==null?null:request("refuelingFee").stringValue().trim();
			String otherFee=request("otherFee").stringValue()==null?null:request("otherFee").stringValue().trim();
			
			String feeDemo=request("feeDemo").stringValue();
			String userId=request("userId").stringValue();
			String positionId=request("positionId").stringValue();
			Timestamp createTime=DateUtils.getBusinessTimestamp("0001");
			
			CfvFee cfvFee=new CfvFee();
			if(feeId!=null&&!feeId.equals("")){
				cfvFee=(CfvFee) HibernateTemplateEx.getInstance().get(CfvFee.class, feeId);
			}
			
			cfvFee.setRouteId(routeId);
			cfvFee.setCreateDatetime(createTime);
	//		cfvFee.setCreatePositionId(positionId);
			cfvFee.setCreateUserId(userId);
			if(!(parkingFee==null||"".equals(parkingFee))){
				cfvFee.setParkingFee(new BigDecimal(parkingFee));
			}
			if(!(tollFee==null||"".equals(tollFee))){
				cfvFee.setTollFee(new BigDecimal(tollFee));
			}
			if(!(hotelFee==null||"".equals(hotelFee))){
				cfvFee.setHotelFee(new BigDecimal(hotelFee));
			}
			if(!(refuelingFee==null||"".equals(refuelingFee))){
				cfvFee.setRefuelingFee(new BigDecimal(refuelingFee));
			}
			if(!(otherFee==null||"".equals(otherFee))){
				cfvFee.setOtherFee(new BigDecimal(otherFee));
			}
			
			cfvFee.setFeeDemo(feeDemo);
			HibernateTemplateEx.getInstance().saveOrUpdate(cfvFee);
			HibernateTemplateEx.getInstance().flush();
			result.put("state", "001");
		}
		catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "异常："+e.getMessage());
	    		logger.error("异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 查看费用列表
	 * **/
	@Override
	public Object actQuery(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String userId=request("userId").stringValue();
			
			String feeId=request("feeId").stringValue();
			
			String feeDate=request("feeDate").stringValue();//查询条件-费用日期
			
			StringBuilder sqlBuilder=new StringBuilder(
					"select to_char(ar.create_date,'yyyy-mm-dd')  as create_date,          "+
							"       ccs.BUSINESS_PARTNER_NME,                                       "+
							"  ccs.contract_no,"+
							"       ar.id as route_id,                                                 "+
							"      	to_char(aus.sign_Date,'hh24:mi:ss') as start_date,                 "+
							"       to_char(aus2.sign_Date,'hh24:mi:ss') as end_date,               "+
							"       aus.sign_Address as start_address,                                               "+
							"       aus2.sign_Address as end_address,                                                 "+
							"       ar.distance,                                                    "+
							"       acf.id as fee_id,                                                   "+
							"       acf.parking_fee,                                                "+
							"       acf.toll_fee,                                                   "+
							"       acf.refueling_fee,                                              "+
							"       acf.hotel_fee,                                                  "+
							"       acf.other_fee,                                                  "+
							"       acf.fee_demo,                                                   "+
							"       to_char(acf.create_datetime,'yyyy-mm-dd hh24:mi:ss') as    create_datetime "+
							"  from app_route ar                                                    "+
							"  left join app_task_line atl                                          "+
							"    on atl.id = ar.task_line_id                                        "+
							"  left join APP_USER_SIGN aus                                          "+
							"    on aus.id = ar.start_sign_id                                      "+
							"  left join APP_USER_SIGN aus2                                          "+
							"    on aus2.id = ar.end_sign_id                                        "+
							"  left join app_cfv_fee acf                                            "+
							"    on acf.route_id = ar.id                                            "+
							"  left join cm_case_sum ccs                                            "+
							"    on ccs.case_id = atl.case_id                                       "+
							" where 1 = 1                                                           ");
			if(userId!=null&&!"".equals(userId)){
				sqlBuilder.append("and ar.user_Id='").append(userId+"' ");
			}
			if(feeDate!=null&&!"".equals(feeDate)){
				sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')=").append("to_date('"+feeDate+"','yyyy-mm-dd') ");
			}
			if(feeId!=null&&!"".equals(feeId)){
				sqlBuilder.append("and acf.fee_id='").append(feeId+"' ");
			}
			SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
			JsonPager pager = pager(sql);
			result.put("pager", pager);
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
	
	@SuppressWarnings("unchecked")
	public Object actApplyCfvFee(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
		
			HashMap<String, Object> m = new HashMap();
			
			String approver=request("approver").stringValue();

			m.put("approver", approver);
			String approverPositionId = request("approverPosition").stringValue();
			m.put("approverPosition", approverPositionId);
			
			String routeId=request("routeId").stringValue();
			m.put("routeId", routeId);
			
			String feeDemo=request("feeDemo").stringValue();
			m.put("comment", feeDemo);
			String userId = this.getUserId();
			m.put("currentUser", userId);
			//费用
			double parkingFee = StringUtils.isNullOrEmpty(request("parkingFee").stringValue()) ? 0.0: request("parkingFee").doubleValue();
			m.put("parkingFee", parkingFee);
			double tollFee=StringUtils.isNullOrEmpty(request("tollFee").stringValue())?0.0:request("tollFee").doubleValue();
			m.put("tollFee", tollFee);
			double hotelFee=StringUtils.isNullOrEmpty(request("hotelFee").stringValue())?0:request("hotelFee").doubleValue();
			m.put("hotelFee", hotelFee);
			double refuelingFee=StringUtils.isNullOrEmpty(request("refuelingFee").stringValue())?0:request("refuelingFee").doubleValue();
			m.put("refuelingFee", refuelingFee);
			double otherFee=StringUtils.isNullOrEmpty(request("otherFee").stringValue())?0:request("otherFee").doubleValue();
			m.put("otherFee", otherFee);
			
			//费用
			double oldParkingFee=StringUtils.isNullOrEmpty(request("oldParkingFee").stringValue())?0:request("oldParkingFee").doubleValue();
			m.put("oldParkingFee", oldParkingFee);
			double oldTollFee=StringUtils.isNullOrEmpty(request("oldTollFee").stringValue())?0:request("oldTollFee").doubleValue();
			m.put("oldTollFee", oldTollFee);
			double oldHotelFee=StringUtils.isNullOrEmpty(request("oldHotelFee").stringValue())?0:request("oldHotelFee").doubleValue();
			m.put("oldHotelFee", oldHotelFee);
			double oldRefuelingFee=StringUtils.isNullOrEmpty(request("oldRefuelingFee").stringValue())?0:request("oldRefuelingFee").doubleValue();
			m.put("oldRefuelingFee", oldRefuelingFee);
			double oldOtherFee=StringUtils.isNullOrEmpty(request("oldOtherFee").stringValue())?0:request("oldOtherFee").doubleValue();
			m.put("oldOtherFee", oldOtherFee);
			if(!CfvFeeManagerHander.getInstance().checkApplyExist(routeId)){
				CfvFeeManagerHander.getInstance().applyFeeFill(m);
				result.put("state", "001");
			}else{
				result.put("state", "002");
			}
		}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
 
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 补登费用
	 * **/
	public Object actFillCfvFee(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String routeId = request("routeId").stringValue();//行程ID
			//漏洞修复：防止平行越权
			String currUser = this.getUserId();
			SQL userIdSql = SQL.begin().sql("SELECT user_id FROM APP_ROUTE WHERE id ='"+routeId+"'").end();
			Map userIdMap = JdbcTemplateEx.getInstance().findFirst(userIdSql);
			if(userIdMap!=null && !currUser.equals(userIdMap.get("user_id")+"")){
				result.put("state", "000");
				result.put("msg", "越权访问！");
			}else{

				String feeId ="";//费用id
				SQL sql = SQL.begin().sql("select id from app_cfv_fee where route_id='"+routeId+"'").end();
				Map idMap = JdbcTemplateEx.getInstance().findFirst(sql);
				if(idMap!=null){
					feeId = (String) idMap.get("id");
				}
				//费用
				String parkingFee=request("parkingFee").stringValue()==null?null:request("parkingFee").stringValue().trim();
				String tollFee=request("tollFee").stringValue()==null?null:request("tollFee").stringValue().trim();
				String hotelFee=request("hotelFee").stringValue()==null?null:request("hotelFee").stringValue().trim();
				String refuelingFee=request("refuelingFee").stringValue()==null?null:request("refuelingFee").stringValue().trim();
				String otherFee=request("otherFee").stringValue()==null?null:request("otherFee").stringValue().trim();

				String feeDemo=request("feeDemo").stringValue();
				String userId=request("userId").stringValue();
				String positionId=request("positionId").stringValue();
				Timestamp createTime=DateUtils.getBusinessTimestamp("0001");
				CfvFee cfvFee;
				if(!(feeId==null||"".equals(feeId))){
					cfvFee=(CfvFee)HibernateTemplateEx.getInstance().get(CfvFee.class, feeId);
				}
				else{
					cfvFee=new CfvFee();
					cfvFee.setRouteId(routeId);
				}
				cfvFee.setCreateDatetime(createTime);
				//	cfvFee.setCreatePositionId(positionId);
				cfvFee.setCreateUserId(userId);

				if(!(parkingFee==null||"".equals(parkingFee))){
					cfvFee.setParkingFee(new BigDecimal(parkingFee));
				}
				if(!(tollFee==null||"".equals(tollFee))){
					cfvFee.setTollFee(new BigDecimal(tollFee));
				}
				if(!(hotelFee==null||"".equals(hotelFee))){
					cfvFee.setHotelFee(new BigDecimal(hotelFee));
				}
				if(!(refuelingFee==null||"".equals(refuelingFee))){
					cfvFee.setRefuelingFee(new BigDecimal(refuelingFee));
				}
				if(!(otherFee==null||"".equals(otherFee))){
					cfvFee.setOtherFee(new BigDecimal(otherFee));
				}
				cfvFee.setFeeDemo(feeDemo);

				HibernateTemplateEx.getInstance().save(cfvFee);
				HibernateTemplateEx.getInstance().flush();

				result.put("state", "001");
			}
		}
		catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "查询异常："+e.getMessage());
	    		logger.error("查询异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 主管查看费用情况
	 * **/
	public Object actMonitorCfvFee(){
		
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String feeDate1 = request("feeDate1").stringValue();
			String feeDate2 = request("feeDate2").stringValue();
			String userId = request("userId").stringValue();
			
			StringBuilder sqlBuilder=new StringBuilder(
					"select ar.user_id," +
					"       to_char(ar.create_date,'yyyy-mm-dd') as create_date," +
					"       count(1) as  count ," +
					"      sum(distance) as  sum_distance ," +
					"      (nvl(sum(acf.parking_fee),0)+nvl(sum(acf.toll_fee),0)+nvl(sum(acf.refueling_fee),0)+nvl(sum(acf.hotel_fee),0)+nvl(sum(acf.other_fee),0)) as sum_amt " +
					"from APP_CFV_FEE acf ,APP_ROUTE ar " +
					"where acf.route_id = ar.id ");
			if(userId!=null&&!"".equals(userId)){
				sqlBuilder.append("and ar.user_id='").append(userId+"' ");
			}
			if(feeDate1!=null&&!"".equals(feeDate1)){
				sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')>=").append("to_date('"+feeDate1+"','yyyy-mm-dd') ");
			}
			if(feeDate2!=null&&!"".equals(feeDate2)){
				sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')<=").append("to_date('"+feeDate2+"','yyyy-mm-dd') ");
			}
			sqlBuilder.append(" group by user_id,to_char(ar.create_date,'yyyy-mm-dd')");
			SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
			
			JsonPager pager = pager(sql);
			result.put("pager", pager);
			result.put("state", "001");
		}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 查询当前行程费用
	 * @return
	 */
	public Object actGetFeeByRoute(){
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String routeId = request("routeId").stringValue();//行程ID
			SQL sql = SQL.begin().sql(" from CfvFee f where f.routeId = ? ",routeId).end();
			Object o  = HibernateTemplateEx.getInstance().findOneByHql(sql);
			if(o==null){
				result.put("state", "002");
				result.put("msg", "noFee");
			}else{
				result.put("state", STATUS_SUCC);
				result.put("data", o);
			}
		}catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}

}
