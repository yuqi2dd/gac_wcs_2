package net.atos.wcs.app.operation.web;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;
import net.atos.wcs.app.operation.service.TrackHandler;
/**
 * pc端  行程监控
 * */
@SuppressWarnings("rawtypes")
public class TrackWebAction extends DaoWebAction{

	private static final String BAIDU_AK = "BAIDU_AK";
	private static final String BAIDU_SERVICE_ID ="BAIDU_SERVICE_ID";
	/**
	 * 获取配置的ak及鹰眼服务id
	 * @return
	 */
	public Object actGetConfig(){
		String ak = (String) TrackHandler.getInstance().getValidValue(BAIDU_AK);
		String serviceId= (String) TrackHandler.getInstance().getValidValue(BAIDU_SERVICE_ID);
		
		this.setTransientVar("serviceId", serviceId==null?"":serviceId);
		this.setTransientVar("ak", ak==null?"":ak);
		
		
		//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
		String positionId = this.getPositionId();
		SQL sql =  TrackHandler.getInstance().getTrackUsers(positionId);
		List userList =JdbcTemplateEx.getInstance().find(sql);
		String entityNames="";
		if(userList!=null&&userList.size()>0){
			for (Iterator it=userList.iterator();it.hasNext();) {
				Map poi = (Map)it.next();
				// 百度鹰眼http://api.map.baidu.com/trace/v2/entity/list  支持输入多个entity_name，以英文 ’,’ 逗号分开，如： car01,car02,car03, 
				entityNames=entityNames+(String) poi.get("user_id")+",";
			}
		}
		this.setTransientVar("entityNames",entityNames);
		
		return success();
	}
	
	/**
	 * 查询实地催收员 行程计划执行情况
	 * @return
	 */
	public Object actQueryPlan(){
		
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
		String searchUserId = request("searchUserId").stringValue();//查询用户
		String searchDateStr1 = request("searchDateStr1").stringValue();//查询日期
		
		String currDateStr = DateUtils.getBusinessDate("yyyy-MM-dd",DateUtils.CASE_TYPE_ONE);//当前日期
		StringBuilder sqlBuilder=new StringBuilder(
				"select ap.user_id,ccs.business_partner_nme,                                   "+
						"       ccs.contract_no,                                            "+
						"       atl.plan_address,                                           "+
						"       decode(atl.curr_state,                                      "+
						"              'P',                                                 "+
						"              '未处理',                                            "+
						"              'F',                                                 "+
						"              '已经处理','D','取消','C','正在处理') as curr_state,                            "+
						"       to_char(ap.create_time,'yyyy-mm-dd') as create_time  "+
						"  from app_plan ap, app_task_line atl, cm_case_sum ccs             "+
						" where atl.plan_id = ap.id                                         "+
						"   and ccs.case_id = atl.case_id                                 ");
		if(searchUserId!=null&&!"".equals(searchUserId)){
			sqlBuilder.append("and ap.user_id='").append(searchUserId+"' ");
		}
		if(!userIds.equals("")){
			sqlBuilder.append("and ap.user_id in (").append(userIds+") ");
			this.setTransientVar("userList", userList);
		}
		else{
			this.setTransientVar("userList", userList);
		}
		
		if(searchDateStr1!=null&&!"".equals(searchDateStr1)){
			sqlBuilder.append("and to_char(ap.create_time, 'yyyy-mm-dd') ='").append(searchDateStr1+"' ");
		}
		else{
			sqlBuilder.append("and to_char(ap.create_time, 'yyyy-mm-dd') ='").append(currDateStr+"' ");
		}
		sqlBuilder.append(" order by ap.user_id ");
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		this.makePagerNew_SQL(sql);
		this.setTransientVar("searchUserId", searchUserId);
		this.setTransientVar("searchDateStr1", searchDateStr1);
		return success();
	}
	
	
	/**
	 * cfv 行程详情
	 * 
	 * */
	public  Object actQueryRoute(){
		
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
						"       round(nvl(ar.distance,0)/1000,2) as distance,                                                    "+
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
			sqlBuilder.append("and to_char(ar.create_date,'yyyy-mm-dd') = '").append(createDate+"' ");
		}
		else{
			sqlBuilder.append("and to_char(ar.create_date,'yyyy-mm-dd') = '").append(currDate+"' ");
		}
		sqlBuilder.append(" order by ar.user_id ,ar.create_date");
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		this.makePagerNew_SQL(sql);
		this.setTransientVar("userId", userId);
		this.setTransientVar("createDate", createDate);
		return success();
	}
	 
	/**
	 * 获取可以查看的用户列表
	 * 暂时不考虑分页
	 * @return
	 */
	/*public Object actGetTrackUsers(){
		String positionId = this.getPositionId();
		//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
		
		Map result = new HashMap();
		try{
			SQL sql =  TrackHandler.getInstance().getTrackUsers(positionId);
			List userList =JdbcTemplateEx.getInstance().find(sql);
			String entityNames="";
			if(userList!=null&&userList.size()>0){
				for (Iterator it=userList.iterator();it.hasNext();) {
					Map poi = (Map)it.next();
					entityNames=entityNames+(String) poi.get("entity_name")+",";// 百度鹰眼http://api.map.baidu.com/trace/v2/entity/list  支持输入多个entity_name，以英文 ’,’ 逗号分开，如： car01,car02,car03, 
				}
			}
			result.put("status",STATUS_SUCC);
			result.put("entityNames",entityNames);
		}catch(Exception e){
			result.put("status", STATUS_FAILED);
			result.put("msg", "签入异常,请重试！");
			logger.error("签入异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}*/
}
