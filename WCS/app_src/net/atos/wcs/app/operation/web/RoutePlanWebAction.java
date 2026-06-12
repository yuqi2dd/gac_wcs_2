package net.atos.wcs.app.operation.web;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.app.operation.service.RoutePlanHandler;
import net.atos.wcs.app.operation.service.TrackHandler;
import net.atos.wcs.entity.appinfo.AppPlan;

/**
 * 线路计划
 * @author Administrator
 *
 */
@SuppressWarnings({ "unchecked", "rawtypes" })
public class RoutePlanWebAction extends AppWebAction{
  
	/**
	 * 保存线路规划
	 *  需  保存 appTask 
	 * @return
	 */
	public Object actSavePlan(){
		HashMap result = new HashMap();
		try{
			String userId = this.getUserId();
			String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
			
			AppPlan plan =  RoutePlanHandler.getInstance().getCurrDateAppPlan(userId,currDate);;
			if(plan==null){
				plan = RoutePlanHandler.getInstance().saveAppPlan(userId);
			}
			String address =  request("addressList").stringValue();
			if(!StringUtils.isNullOrEmpty(address)){
				List addressList = Arrays.asList(address.split(","));
				RoutePlanHandler.getInstance().saveTaskLine(plan,addressList);
				result.put("state", "001");
			}else{
				result.put("state", "000");
				result.put("msg","isNull");
			}
		}catch(Exception e){
			e.printStackTrace();
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
		   logger.error("查询异常：+"+e.getMessage(),e);
		}
	 
	   paraseJsonDateFormatDefault(result);
		
		return success();
	}

	/**
	 * 增加虚任务时检查合同号是否存在
	 * @return
	 */
	public Object actCheckContractNo(){
		HashMap result = new HashMap();
		try{
			String contractNo  = request("contractNo").stringValue();
			Map f = RoutePlanHandler.getInstance().checkContractNo(contractNo);
			Map rresult = new HashMap();
			if(f!=null&&f.containsKey("CASEID")){
				rresult.put("flag", "T");
				rresult.put("caseId", f.get("CASEID"));
				Map t = RoutePlanHandler.getInstance().checkTask(this.getPositionId(),this.getUserId(),contractNo);
				rresult.put("taskId", t==null||t.get("TASKID")==null?"":t.get("TASKID"));
			}else{
				rresult.put("flag", "F");
			}
			result.put("data",rresult);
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
	 * 查询当天的路线规划
	 * @return
	 */
	public Object actQueryCurrRoutePlan(){
		HashMap result = new HashMap();
		try{
			String currDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
			String userId= this.getUserId();
			Map m = RoutePlanHandler.getInstance().getCurrRouteState(userId,currDate);
			userId = "'"+userId+"'";
			SQL sqlColl =RoutePlanHandler.getInstance().getCurrRoutePlan(userId,currDate);
			result.put("data", JdbcTemplateEx.getInstance().find(sqlColl));
			result.put("currPlanState",m);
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
	 * 更新计划状态
	 * @return
	 */
	public Object actUpdateTask(){
		
		HashMap result = new HashMap();
		try{
			String taskLineId = request("taskLineId").stringValue();
			String state  = request("state").stringValue();
			if(state!=null&&!state.equals("F")){
				RoutePlanHandler.getInstance().updateTaskState(taskLineId,state);
				result.put("state", "001");
			}else{
				if(RoutePlanHandler.getInstance().checkSingin(taskLineId)){
					RoutePlanHandler.getInstance().updateTaskState(taskLineId,state);
					result.put("state", "001");
				}else{
					result.put("state", "002");
					result.put("msg", "notSingin");
				}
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
	 * 查询计划
	 * @return
	 */
	public Object actQueryRoutePlan(){
		HashMap result = new HashMap();
		try{
			String currDate = request("currDate").stringValue();
			String userId= request("userId").stringValue();
			if(StringUtils.isNullOrEmpty(userId)){
				String positionId = this.getPositionId();
				SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
				List userList =JdbcTemplateEx.getInstance().find(userListsql);
				userId ="";
				if(userList!=null&&userList.size()>0){
					for (Iterator it=userList.iterator();it.hasNext();) {
						Map poi = (Map)it.next();
						// 'user1','user2','user3' ... 
						userId=userId+"'"+(String) poi.get("user_id")+"'";
						if(it.hasNext()){
							userId=userId+",";
						}
					}
				}
			}else{
				userId = "'"+userId+"'";
			}
			SQL sqlColl =RoutePlanHandler.getInstance().getCurrRoutePlan(userId,currDate);
			
			JsonPager pager = pager(sqlColl);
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
}
