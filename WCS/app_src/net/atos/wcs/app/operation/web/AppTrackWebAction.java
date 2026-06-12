package net.atos.wcs.app.operation.web;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.app.common.utils.BaiduHttpApiUtil;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.operation.service.RoutePlanHandler;
import net.atos.wcs.app.operation.service.TrackHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;
/**
 * 行程记录查看接口
 * 
 * */
@SuppressWarnings("rawtypes")
public class AppTrackWebAction extends AppWebAction{

	public static final String CFV_WORK_TIME = "CFV_WORK_TIME";
	/**
	 * cfv 行程管理 统计
	 * 
	 * 暂时不用
	 * */
	public Object actQueryList(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
			String positionId = this.getPositionId();
			SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
			List userList =JdbcTemplateEx.getInstance().find(userListsql);
			String userIds="";
			if(userList!=null&&userList.size()>0){
				for (Iterator it=userList.iterator();it.hasNext();) {
					Map poi = (Map)it.next();
					// 'user1','user2','user3' ... 
					userIds=userIds+"'"+(String) poi.get("user_id")+"'";
					if(it.hasNext()){
						userIds=userIds+",";
					}
				}
			}
			
			String userId = request("userId").stringValue();
			String createDate = request("createDate").stringValue();//查询条件-行程日期
			String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");//默认条件-当前日期
			StringBuilder sqlBuilder=new StringBuilder(
					"select ar.id as route_id,                                                "+
							"       ar.create_date,                                                   "+
							"       atl.task_id,                                                      "+
							"       to_char(aus.sign_Date, 'hh24:mi:ss') as start_date,               "+
							"       to_char(aus2.sign_Date, 'hh24:mi:ss') as end_date,                "+
							"       aus.sign_Address as start_address,                                "+
							"       aus2.sign_Address as end_address,                                 "+
							"       sum(ar.distance) as sum_distance,                                 "+
							"       (nvl(sum(acf.parking_fee), 0) + nvl(sum(acf.toll_fee), 0) +       "+
							"       nvl(sum(acf.refueling_fee), 0) + nvl(sum(acf.hotel_fee), 0) +     "+
							"       nvl(sum(acf.other_fee), 0)) as sum_amt                            "+
							"  from APP_ROUTE ar                                                      "+
							"  left join APP_CFV_FEE acf                                              "+
							"    on ar.id = acf.route_id                                              "+
							"  left join app_task_line atl                                            "+
							"    on atl.id = ar.task_line_id                                          "+
							"  left join APP_USER_SIGN aus                                            "+
							"    on aus.id = ar.start_sign_id                                         "+
							"  left join APP_USER_SIGN aus2                                           "+
							"    on aus2.id = ar.end_sign_id                                          "+
							" where 1=1 ");
			if(userId!=null&&!"".equals(userId)){
				sqlBuilder.append("and ar.user_id='").append(userId+"' ");
			}
			if(!userIds.equals("")){
				sqlBuilder.append("and ar.user_id in (").append(userIds+") ");
			}
			if(createDate!=null&&!"".equals(createDate)){
				sqlBuilder.append("and ar.create_date = to_date('").append(createDate+"','yyyy-mm-dd' ");
			}
			else{
				sqlBuilder.append("and ar.create_date = to_date('").append(currDate+"','yyyy-mm-dd' ");
			}
			sqlBuilder.append(
					" group by ar.id,ar.create_date,                                          "+
					"       atl.task_id,                                                      "+
					"       to_char(aus.sign_Date, 'hh24:mi:ss') ,                            "+
					"       to_char(aus2.sign_Date, 'hh24:mi:ss'),                            "+
					"       aus.sign_Address ,                                                "+
					"       aus2.sign_Address                                                 ");
			SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
			JsonPager pager = pager(sql);
			result.put("pager", pager);
			result.put("state", "001");
		}catch(Exception e){
			result.put("status", STATUS_FAILED);
			result.put("msg", "查询异常！");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	
	/**
	 * cfv 地图监控 需要查询 的用户列表
	 * 
	 * 暂时不用
	 * */
	public Object actGetTrackUser(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
			String positionId = this.getPositionId();
			SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
			List userList =JdbcTemplateEx.getInstance().find(userListsql);
			String userIds="";
			if(userList!=null&&userList.size()>0){
				for (Iterator it=userList.iterator();it.hasNext();) {
					Map poi = (Map)it.next();
					// 'user1','user2','user3' ... 
					userIds=userIds+(String) poi.get("user_id");
					if(it.hasNext()){
						userIds=userIds+",";
					}
				}
			}
//			String url = "http://api.map.baidu.com/trace/v2/entity/list";
			String url = "http://yingyan.baidu.com/api/v3/entity/list";//升级 2022-05
			String ak = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_AK);// 百度鹰眼ak
			String service_id = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_SERVICE_ID);// 百度鹰眼service_id
			String params = "?ak=" + ak + "&service_id=" + service_id
					+ "&mcode=com.gsafc.wcs.new&entity_names=" + userIds ;
			// 通过查询百度鹰眼API,查询用户的历史轨迹
			String jsonString = BaiduHttpApiUtil.loadJson(url + params);
			Map jsonMap = BaiduHttpApiUtil.toMap(jsonString);
			
			/*ArrayList<String> entityNames=new ArrayList<String>();
			String entites=null;
			if (jsonMap != null) {
				entites = (String) jsonMap.get("entities");
				ArrayList<String> entityNames=new ArrayList<String>();
				for (Iterator<?> it = entites.iterator(); it.hasNext();) {
					Map<String, String> poi = (Map<String, String>) it.next();
					String entityName = (String) poi.get("entity_name");
					entityNames.add(entityName);
				}
			}*/

			result.put("jsonMap", jsonMap);
			result.put("state", "001");
		}catch(Exception e){
			result.put("status", STATUS_FAILED);
			result.put("msg", "查询异常！");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * cfv 行程详情
	 * 
	 * */
	public  Object actQueryRoute(){
		
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
			String positionId = this.getPositionId();
			SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
			List userList =JdbcTemplateEx.getInstance().find(userListsql);
			String userIds="";
			if(userList!=null&&userList.size()>0){
				for (Iterator it=userList.iterator();it.hasNext();) {
					Map poi = (Map)it.next();
					// 'user1','user2','user3' ... 
					userIds=userIds+"'"+(String) poi.get("user_id")+"'";
					if(it.hasNext()){
						userIds=userIds+",";
					}
				}
			}
			String userId = request("userId").stringValue();
			String createDate = request("createDate").stringValue();//查询条件-行程日期
			String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");//默认条件-当前日期
			StringBuilder sqlBuilder=new StringBuilder(
					"select ar.user_id,to_char(ar.create_date,'yyyy-mm-dd')  as create_date,          "+
							"       ccs.BUSINESS_PARTNER_NME,                                       "+
							"       ccs.contract_no,                                      "+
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
				if(!this.getUserId().equals(userId)){//漏洞修复：防止平行越权
					result.put("state", "000");
					result.put("msg", "越权访问！");
					paraseJsonDateFormatDefault(result);
					return success();
				}
				sqlBuilder.append("and ar.user_id='").append(userId+"' ");
			}
			if(!userIds.equals("")){
				sqlBuilder.append("and ar.user_id in (").append(userIds+") ");
				this.setTransientVar("userList", userList);
			}
			else{
				this.setTransientVar("userList", userList);
			}
			if(createDate!=null&&!"".equals(createDate)){
				sqlBuilder.append("and to_char(ar.create_date ,'yyyy-mm-dd')='").append(createDate+"' ");
			}
			else{
				sqlBuilder.append("and to_char(ar.create_date,'yyyy-mm-dd') = '").append(currDate+"' ");
			}
			sqlBuilder.append(" order by ar.create_date desc ");
			SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
			JsonPager pager = pager(sql);
			result.put("pager", pager);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常！");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	public Object actGetTrackUsers(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String positionId = this.getPositionId();
			SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
			List userList =JdbcTemplateEx.getInstance().find(userListsql);
			result.put("data", userList);
			result.put("state", STATUS_SUCC);
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常！");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * 
	 * @return
	 */
	public Object actListRoute(){

		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String taskLineId =  request("taskLineId").stringValue();
			String userId =  request("userId").stringValue();
			String currDate =  request("currDate").stringValue();
			SQL s  = RoutePlanHandler.getInstance().getActualRoute(taskLineId,userId,currDate);
			List l = JdbcTemplateEx.getInstance().find(s);
			result.put("routeList",l);
			
			result.put("state",STATUS_SUCC);
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常！");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	/**
	 * CFV_WORK_TIME 
	 * @return
	 */
	public Object actGetWorkTime(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String workTime = (String) TrackHandler.getInstance().getValidValue(CFV_WORK_TIME);
			if(!StringUtils.isNullOrEmpty(workTime)&&workTime.contains("-")){
				String[]times = workTime.split("-");
				
				String d = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
				Date begin = DateUtils.parse(d+" "+times[0], "yyyy-MM-dd HH:mm");
				Date end = DateUtils.parse(d+" "+times[1], "yyyy-MM-dd HH:mm");;
				Date currTime =  DateUtils.getBusinessDate("0001");
				result.put("begin", times[0]);
				result.put("end", times[1]);
				result.put("flag", !(currTime.after(begin)&&currTime.before(end)));
				result.put("currTime", DateUtils.getBusinessDate("yyyy-MM-dd HH:mm" , "0001"));
				result.put("state", "001");
			}else{
				result.put("state", "002");
				result.put("state", "notConfigure");
			}
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success(result);
	}
}
