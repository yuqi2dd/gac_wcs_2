package net.atos.wcs.app.operation.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.app.common.utils.JsonDateValueProcessor;
import net.atos.wcs.entity.appinfo.AppPlan;
import net.atos.wcs.entity.appinfo.AppTaskLine;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

@SuppressWarnings("rawtypes")
public class RoutePlanHandler extends EntityDao {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static RoutePlanHandler _inst = null;
	private static Object _obj = new Object();
	
	public static RoutePlanHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new RoutePlanHandler();
			}
		}
		return _inst;
	}

	/**
	 * 新增计划
	 * @param userId
	 * @return
	 */
	public AppPlan saveAppPlan(String userId) {
		
		AppPlan plan = new AppPlan();
		plan.setUserId(userId);
		plan.setCreateTime(DateUtils.getBusinessDate("0001"));
		String currDate = DateUtils.getBusinessDate("yyyy年MM月dd日", "0001");
		String planName =currDate+"计划";
		plan.setPlanName(planName);
		String id =(String) HibernateTemplateEx.getInstance().save(plan);
		plan.setId(id);
		
		return plan;
	}

	/**
	 * 根据选择的地址保存到task_line中
	 * address组成    type|taskId|caseId|cintractNo|address
	 * @param plan
	 * @param addressList
	 */
	public void saveTaskLine(final AppPlan plan, final List addressList) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {

				//deleteUnfinishedPlan(plan.getId());
				if(plan!=null&&addressList!=null&&!addressList.isEmpty()){
					for (int i=0;i<addressList.size();i++) {
						String addString  =(String)addressList.get(i);
						if(addString!=null){
							AppTaskLine line = null;
							String[] s = addString.split("#");
							if(s!=null&&s.length>=5){
								
								line = getAppTaskLine(plan.getId(),s[0], s[1]);
								if(line!=null&&("P".equals(line.getCurrState())||"C".equals(line.getCurrState()))&&!line.getType().equals("10001")){
									continue;
								}						
								line =new AppTaskLine();
								line.setType(s[0]==null?"":s[0]);
								line.setTaskId(s[1]==null?"":s[1]);
								line.setCaseId(s[2]==null?"":s[2]);
								line.setContractNo(s[3]==null?"":s[3]);
								String add = s[4]==null?"":s[4];
								try{
									int k = getIndex(addString,4);
									add = addString.substring(k+1,addString.length());
								}catch(Exception e){
									logger.info("地址截取异常："+e.getMessage(),e);
								}
								line.setPlanAddress(add);
								line.setCreateDate(DateUtils.getBusinessDate("0001"));
								line.setCurrState("P");
								line.setPlanId(plan.getId());
								HibernateTemplateEx.getInstance().save(line);
							}
							
						}
					}
					HibernateTemplateEx.getInstance().flush();
					HibernateTemplateEx.getInstance().clear();
				}
				return null;
			}
		});
	}
	/**
	 * 保存规划及相关的信息
	 * @param plan
	 * @param jsonArray   {taskId ,contractNo,caseId,order,memoContent,Routeline}
	 */
	public void savePlanByJson(final AppPlan plan, final JSONArray jsonArray) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				deleteUnfinishedPlan(plan.getId());
				precssTask(plan,jsonArray);
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}

			
		});
		
		
	}
	
	public int getIndex(String s,int in){
		Pattern pattern = Pattern.compile("#");  
		Matcher findMatcher = pattern.matcher(s);  
		int number = 0;  
		while(findMatcher.find()) {  
			number++;  
			if(number == in){//当“/”第二次出现时停止  
				break;  
			}  
		}  
		int i = findMatcher.start();//“/”第二次出现的位置  
	    return i;   
	}
	/**
	 * 删除未完成的规划
	 * @param planId
	 */
	private void deleteUnfinishedPlan(String planId) {
		
		String sql2 =  "delete from app_task_line taskLine where taskLine.curr_state ='P' and taskLine.plan_id = '"+planId+"'" ;
		JdbcTemplateEx.getInstance().execute(sql2);
		
	}
	
	/**
	 * 保存规划
	 * @param planId
	 * @param tasks
	 */
	private  void precssTask(AppPlan plan, JSONArray tasks) {
		int defaultOrder = getTaskCountByPlan(plan.getId());
				
		for (int i = 0; i < tasks.size(); i++) {
			AppTaskLine taskLine = new AppTaskLine();
			JSONObject task = tasks.getJSONObject(i);
			String taskId =  task.getString("taskId");
			String contractNo =  task.getString("contractNo");
			String caseId =  task.getString("caseId");
			int order =task.getInt("order");
			String memoContent = task.getString("memoContent");
			taskLine.setCaseId(caseId);
			taskLine.setContractNo(contractNo);
			taskLine.setOrderNumber(order+defaultOrder);
			taskLine.setTaskId(taskId);
			taskLine.setMemoContent(memoContent);
			taskLine.setPlanId(plan.getId());	
			JSONObject jline =task.getJSONObject("routeline");
			if(jline!=null){
				int distance = jline.getInt("distance");
				String duration = jline.getString("duration");
				JSONObject starting =jline.getJSONObject("starting");
				if(starting!=null){
					String startTitle = starting.getString("title");
					double startLongitude = starting.getDouble("longitude");
					double startLatitude = starting.getDouble("latitude");
					taskLine.setStartTitle(startTitle);
					taskLine.setStartLatitude(startLatitude);
					taskLine.setStartLongitude(startLongitude);
				}
				JSONObject terminal =jline.getJSONObject("terminal");
				if(terminal!=null){
					String endTitle = starting.getString("title");
					double endLongitude = starting.getDouble("longitude");
					double endLatitude = starting.getDouble("latitude");
				
					taskLine.setEndLatitude(endLatitude);
					taskLine.setEndLongitude(endLongitude);
					taskLine.setEndTitle(endTitle);
				}
				taskLine.setDistance(distance);
				
				String id =(String) HibernateTemplateEx.getInstance().save(taskLine);
				JSONArray steps = jline.getJSONArray("steps");
				precssSteps(id,steps);		
				
			}

		
			
		}
	}

	private int getTaskCountByPlan(String planId) {
		SQL sql = SQL.begin().sql("select count(1) from app_task_line taskLine where taskLine.plan_Id =? ",planId).end();
		int  i =JdbcTemplateEx.getInstance().findInt(sql);
		return i;
	}

	private void precssSteps(String appTaskid, JSONArray steps) {
		int order =0;
		for (int i = 0; i < steps.size(); i++) {
			JSONObject step = steps.getJSONObject(i);
			
			int distance = step.getInt("distance");
			int duration =step.getInt("duration");
			JSONArray points = step.getJSONArray("points");
			for(int j=0;j<points.size();j++){
				JSONObject point = points.getJSONObject(j);
//				AppTaskLineStep s = new AppTaskLineStep();
//				s.setAppTaskId(appTaskid);
//				s.setDistance(distance);
//				s.setDuration(duration);
//				s.setPointsCount(points.size());
//				s.setOrderNumber(order);
//				order++;
//				if(points!=null){
//					double latitude = point.getDouble("y");
//					double longitude =point.getDouble("x");
//					s.setLatitude(latitude);
//					s.setLongitude(longitude);
//					String id =(String) HibernateTemplateEx.getInstance().save(s);
//				}
			}
		}
	}

	public static void main(String[] args) {
		AppPlan plan  = new AppPlan();
		 String format ="yyyy-MM-dd"; 
		JsonConfig jsonConfig = new JsonConfig();
		jsonConfig.registerJsonValueProcessor(Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Timestamp.class,new JsonDateValueProcessor(format));
		 
		
		plan.setId("1");
		String jsonString = "[{taskId:1wseeq3123 ,contractNo:\"CR0001\",caseId:10000000000000630522,order:1,memoContent:\"测试\",routeline:{distance:10,duration:\"2016-03-28 12:12:12\",starting:{title:\"xx\",longitude:99.12,latitude:101.10},terminal:{title:\"xx\",longitude:99.12,latitude:101.10},title:123,steps:[{distance:10,duration:12,pointsCount:1,points:{x:102.21,y:123.09}},{distance:10 ,duration:12,pointsCount:1,points:{x:104.21,y:123.09}},{distance:10 ,duration:12,pointsCount:1,points:{x:105.21,y:125.09}}]}}]";
		JSONArray jsonArray = JSONArray.fromObject(jsonString,jsonConfig);
		//precssTask("s",jsonArray);
	}

	/**
	 * 指定天的计划下的任务
	 * @param userId
	 * @param currDate
	 * @return
	 */
	public SQL getCurrRoutePlan(String userId, String currDate) {
		SqlBuilder sb = SQL.begin();
		sb.sql("select  plan.user_id userId,to_char(plan.create_time,'YYYY-MM-DD') createTime,ccs.business_partner_nme,line.task_id,line.case_id,line.contract_no,line.id as taskLineId ,line.type,line.curr_state,line.contract_no,line.plan_address,ccs.overdue_dd,ccs.total_od_amt, ccs.vehicle_reg_nbr,ccs.asset_model_dsc ");
	    sb.sql(" from app_plan plan  left join  app_task_line line on  line.plan_id= plan.id left join th_ru_task task on task.task_id =line.task_id left join cm_case_sum ccs on ccs.case_id = line.case_id where 1 > 0 ");
	    if(!StringUtils.isNullOrEmpty(userId)){
	    	String s = " and plan.user_id in ( "+userId+")";
	    	sb.sql(s);
	    }
	    if(!StringUtils.isNullOrEmpty(currDate)){
	    	sb.sql(" and to_char(plan.create_time,'YYYY-MM-DD') = ? ",currDate);
	    }
	    sb.sql(" order by plan.create_time desc ");
		return sb.end();
	}

	public Map getCurrRouteState(String userId, String currDate){
		
		SqlBuilder sql = SQL.begin();
		sql.sql("select line.id as TASKLINEID ,line.curr_state as CURRSTATE,line.plan_id as planId,line.contract_no as contractNo,case when line.case_Id = null then '' else  line.case_Id end  as caseId,case when line.task_id = null then '' else  line.task_id end  as taskId from app_plan plan  left join  app_task_line line on  line.plan_id= plan.id left join th_ru_task task on task.task_id =line.task_id left join cm_case_sum ccs on ccs.case_id = line.case_id where line.curr_state = 'C' ");
		if(!StringUtils.isNullOrEmpty(userId)){
			sql.sql(" and plan.user_id = ? ",userId);
		}
		    
		if(!StringUtils.isNullOrEmpty(currDate)){
			sql.sql(" and to_char(plan.create_time,'YYYY-MM-DD') = ? ",currDate);
		}
		Map m = JdbcTemplateEx.getInstance().findFirst(sql.end());
		if(m!=null&&!m.isEmpty()){
			return m;
		}else{
			Map result = new HashMap();
			result.put("CURRSTATE", "P");
			return result;
		}
		
	}
	/**
	 * 指定天 的计划
	 * @param userId
	 * @return
	 */
	public AppPlan getCurrDateAppPlan(String userId,String currDate) {
		
		SQL sb = SQL.begin().sql("from AppPlan plan where to_char(plan.createTime,'YYYY-MM-DD') =? and plan.userId = ? ",currDate,userId).end();
		
		return (AppPlan) HibernateTemplateEx.getInstance().findOneByHql(sb);
	}

	/**
	 * 指定天 的计划任务
	 * @param userId
	 * @return
	 */
	public AppTaskLine getAppTaskLine(String planId,String type,String taskId) {
		
		SQL sb = SQL.begin().sql("from AppTaskLine line where line.taskId =?  and line.type = ? and line.planId = ? and line.currState in ('P','Y') ",taskId,type,planId).end();
		
		return (AppTaskLine) HibernateTemplateEx.getInstance().findOneByHql(sb);
	}

	/**
	 * 更新task状态
	 * @param taskLineId
	 * @param state
	 */
	public void updateTaskState(String taskLineId, String state) {
		AppTaskLine t = (AppTaskLine) HibernateTemplateEx.getInstance().get(AppTaskLine.class, taskLineId);
		t.setCurrState(state);
		HibernateTemplateEx.getInstance().update(t);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
	}

	/**
	 * 检查合同号是否已经入过催
	 * @param contractNo
	 * @return
	 */
	public Map checkContractNo(String contractNo) {
		SQL sql = SQL.begin().sql("select case_id as CASEID from cm_case_sum where contract_no = ?", contractNo).end();
		Map i = JdbcTemplateEx.getInstance().findFirst(sql);
	    return i ;
	}
	/**
	 * 检查合同号是否已经入过催
	 * @param contractNo
	 * @return
	 */
	public Map checkTask(String positionId,String userId,String contractNo) {
		SQL sql = SQL.begin().sql("select  t.task_id TASKID from th_ru_task t left join  cm_case_sum s on t.case_id = s.case_id  where t.task_category_id = 'CFV_FIELD' and t.closed_time is null and t.position_id = ? and t.user_id = ? and contract_no = ?",positionId,userId,contractNo).end();
		Map i = JdbcTemplateEx.getInstance().findFirst(sql);
	    return i ;
	}
	public SQL getActualRoute(String taskLineId,String userId,String currDate){
		SqlBuilder sql = SQL.begin().sql("select  aus.sign_date startDate ,aus.sign_address startAddress,aus2.sign_date endDate ,aus2.sign_address endAddress,ar.distance from app_route ar  left join APP_USER_SIGN aus on aus.id = ar.start_sign_id  left join APP_USER_SIGN aus2 on aus2.id = ar.end_sign_id where 2>1 ");
		if(!StringUtils.isNullOrEmpty(taskLineId)){
			if(taskLineId.equals("other")){
				sql.sql(" and ar.task_line_id is null " );
			}else{
			sql.sql(" and ar.task_line_id = ? " ,taskLineId);
		}
		}
		if(!StringUtils.isNullOrEmpty(userId)){
			sql.sql(" and ar.User_id = ? " ,userId);
		}
		if(!StringUtils.isNullOrEmpty(currDate)){
			sql.sql(" and to_char(ar.create_date,'YYYY-MM-DD') = ? " ,currDate);
		}
		return sql.end();
	}

	/**
	 * 点击完成时验证是否已经签到
	 * @param taskLineId
	 * @return
	 */
	public boolean checkSingin(String taskLineId) {
		SQL hql = SQL.begin().sql(" from AppRoute ar where ar.taskLineId = ? ",taskLineId).end();
		List l = HibernateTemplateEx.getInstance().findByHQL(hql);
		if(l!=null&&!l.isEmpty()){
			return true;
		}
		return false;
	}

	public AppTaskLine getAppTaskLineByRoute(String routeId) {
		SQL hql = SQL.begin().sql("select line from AppTaskLine line ,AppRoute r where line.id = r.taskLineId and r.id = ? " ,routeId).end();
		List l = HibernateTemplateEx.getInstance().findByHQL(hql);
		return l.isEmpty()?null:(AppTaskLine)l.get(0);
	}
}
