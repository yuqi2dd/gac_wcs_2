package net.atos.wcs.monitor.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.monitor.service.TaskMonitorService;
import net.atos.wcs.repossession.web.PageModel;
import net.atos.wcs.task.helper.TaskQueryHandler;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.TaskDataStatManager;
import net.atos.wcs.taskstat.collector.PositionTaskCountCollector;
import net.atos.wcs.taskstat.collector.UserTaskCountCollector;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.user.helper.PositionHelper;
import workbench.utils.DateUtils;

public class TaskMonitorWebAction extends DaoWebAction{

	public Object actQuery(){
		AbstractTaskCountCollector positionStat = TaskDataStatManager.getInstance().getCollector(PositionTaskCountCollector.class);
		//岗位任务分布缓存数据清除，add by YuQi
		positionStat.getherAll();
		this.setTransientVar("positionStat", positionStat.getCachedCountMap());

		AbstractTaskCountCollector userStat = TaskDataStatManager.getInstance().getCollector(UserTaskCountCollector.class);
		//重新清除缓存数据，读取最新缓存数据 added by ysh
		userStat.getherAll();
		this.setTransientVar("userStat", userStat.getCachedCountMap());
		
		this.setTransientVar("positionMap", getPositionMap());
		
		this.setTransientVar("categoryMap", getCategoryMap());
		
		this.setTransientVar("userMap", getUserMap());
		
		return finish();
	}
	
	/**
	 * 该方法用于获取系统的岗位“ID-名称”Map
	 */
	public static Map<String,String> getPositionMap(){
		Map<String,String> positionMap=new HashMap<String,String>();
		SQL sql=SQL.begin().sql("SELECT sp.position_id id,sp.position_name name FROM sm_position sp").end();
		List<Map<String,Object>> positionList=JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<Map<String, Object>> it=positionList.iterator();it.hasNext();){
			Map<String,Object> pMap=(Map<String,Object>) it.next();
			String id=pMap.get("id").toString();
			String name=pMap.get("name").toString();
			positionMap.put(id, name);
		}
		return positionMap;
	}
	
	/**
	 * 该方法用于获取系统的队列“ID-名称”Map
	 * @return
	 */
	public static Map<String,String> getCategoryMap(){
		Map<String,String> categoryMap=new HashMap<String,String>();
		SQL sql=SQL.begin().sql("SELECT ttc.task_category_id id,ttc.task_category_name_cn name FROM TH_TASK_CATEGORY ttc").end();
		List<Map<String,Object>> categoryList=JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<Map<String, Object>> it=categoryList.iterator();it.hasNext();){
			Map<String,Object> cMap=(Map<String,Object>) it.next();
			String id=cMap.get("id").toString();
			String name=cMap.get("name").toString();
			categoryMap.put(id, name);
		}
		return categoryMap;
	}
	
	/**
	 * 该方法用于获取系统的用户“ID-名称”Map
	 * @return
	 */
	public static Map<String,String> getUserMap(){
		Map<String,String> userMap=new HashMap<String,String>();
		SQL sql=SQL.begin().sql("SELECT su.user_id id, su.user_name_cn name FROM sm_user su").end();
		List<Map<String,Object>> userList=JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<Map<String, Object>> it=userList.iterator();it.hasNext();){
			Map<String,Object> uMap=(Map<String,Object>) it.next();
			String id=uMap.get("id").toString();
			String name=uMap.get("name").toString();
			userMap.put(id, name);
		}
		return userMap;
	}
	
	public Object actPreTaskMonitor(){
		String currPositionId = this.getPositionId();
		List<Position> subPositionList = null;
		if(!TaskMonitorService.getInstance().getCFVAssistantPosition().contains(currPositionId)){
			Position currPos = (Position)HibernateTemplateEx.getInstance().get(Position.class, currPositionId);
			subPositionList = PositionHelper.getInstance().getAllChild(currPos);
		}else{
			subPositionList =TaskMonitorService.getInstance().getCFVPositions();
		}
		this.setTransientVar("positions", subPositionList);
		
		SQL sqlRegion = new SQL("select o from CityRegion o");
		List<?> regionList = HibernateTemplateEx.getInstance().findByHQL(sqlRegion);
		this.setTransientVar("regionList", regionList);
		
		SQL sqlState = new SQL("select state_cde CODE,state_nme NAME from state_code order by CODE");
		List<?> stateList = JdbcTemplateEx.getInstance().find(sqlState);
		this.setTransientVar("stateList", stateList);
		
		SQL sql = new SQL("select state_cde STATECDE, city_cde CODE,city_nme NAME from city_code order by STATECDE,CODE");
		List<?> cityList = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("cityList", cityList);
		
		return finish();
	}
	
	public Object actQueryCategoryUser(){
		String positionId = request("positionId").stringValue();
		List<String> positionList = new ArrayList<String>();
		List<?> categoryList =null;
		SqlBuilder sqlUserBuilder = SQL.begin().sql("select distinct user_id USERID from sm_user_position");
		if(positionId==null||"".equals(positionId)||"undefined".equals(positionId)){
			positionId=this.getPositionId();
			Position currPos = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			List<Position> subPositionList = PositionHelper.getInstance().getAllChild(currPos);
			if(subPositionList!=null&&subPositionList.size()>0){
				for(Iterator<Position> it=subPositionList.iterator();it.hasNext();){
					Position p = it.next();
					positionList.add(p.getPositionId());
				}
			}
			String ql = "select distinct cp.task_category_id CID,tc.task_category_name_cn NAME from th_task_category_position cp,th_task_category tc where cp.task_category_id=tc.task_category_id and cp.position_id ";
			SQL sql=SQL.begin().sql(ql).in(positionList).end();
			categoryList = JdbcTemplateEx.getInstance().find(sql);
			
			sqlUserBuilder.sql(" where position_id ").in(positionList);
		}else{
			SQL sql = SQL.begin().sql("select cp.task_category_id CID,tc.task_category_name_cn NAME from th_task_category_position cp,th_task_category tc where cp.task_category_id=tc.task_category_id and cp.position_id =?",positionId).end();
			
			categoryList = JdbcTemplateEx.getInstance().find(sql);
			sqlUserBuilder.sql(" where position_id =?", positionId);
		}
		
		
		StringBuffer sb = new StringBuffer("CAT=");
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			Map<?,?> m = (Map<?,?>)it.next();
			sb.append((String)m.get("CID") + ":" + (String)m.get("NAME") +",");
		}
		
		SQL sqlUser = sqlUserBuilder.end();
		
		List<?> userList = JdbcTemplateEx.getInstance().find(sqlUser);
		sb.append("UID=");
		for(Iterator<?> it=userList.iterator();it.hasNext();){
			Map<?,?> m = (Map<?,?>)it.next();
			sb.append((String)m.get("USERID")+",");
		}
		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	
	public Object actTaskMonitor(){
		String empty = "";
		//岗位
		String positionId = this.request("selPosition").stringValue();
		SqlBuilder sqlBuilder =null;
		List<String> positionList = new ArrayList<String>();
		if("".equals(positionId)||positionId==null){
			positionId=this.getPositionId();
			Position currPos = (Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			List<Position> subPositionList = PositionHelper.getInstance().getAllChild(currPos);
			if(subPositionList!=null&&subPositionList.size()>0){
				for(Iterator<Position> it=subPositionList.iterator();it.hasNext();){
					Position p = it.next();
					positionList.add(p.getPositionId());
				}
			}
			sqlBuilder= TaskMonitorService.getInstance().getCaseListSQL();
			sqlBuilder.sql(" and task.position_id").in(positionList);
		}else{
			sqlBuilder= TaskMonitorService.getInstance().getCaseListSQL();
			sqlBuilder.sql(" and task.position_id=?",positionId);
		}
		//队列
		String taskCategoryId = this.request("selTaskCategory").stringValue();
		if(taskCategoryId!=null&&!taskCategoryId.equals(empty))
			sqlBuilder.sql(" and task.task_category_id=?",taskCategoryId);
		//用户
		String selUser = this.request("selUser").stringValue();
		if(selUser!=null&&!selUser.equals(empty))
			sqlBuilder.sql(" and task.user_id=?",selUser);
		//催收评分区间
		String scoreCard1=request("scoreCard1").stringValue();
		String scoreCard2=request("scoreCard2").stringValue();
		if(scoreCard1==null||scoreCard1.equals(""))
			scoreCard1="0";
		if(scoreCard2==null||scoreCard2.equals(""))
			scoreCard2="1000";
		if(scoreCard1.equals("0")){
			sqlBuilder.sql(" and (cc.score_card is null or cc.score_card between ").sql(scoreCard1.trim()).sql(" and ").sql(scoreCard2.trim() + " )");
		}else{
			sqlBuilder.sql(" and cc.score_card between ").sql(scoreCard1.trim()).sql(" and ").sql(scoreCard2.trim());
		}
//		sqlBuilder.sql(" and cc.score_card between ? and ?", scoreCard1.trim(), scoreCard2.trim());
		// 逾期天数
		String overdueDDOpe = this.request("overdueDDOpe").stringValue();
		String overdueDD1 = this.request("overdueDD1").stringValue();
		int overdueDD2 = this.request("overdueDD2").intValue();
		if(overdueDD1!=null && !overdueDD1.equals(empty)){
			if(overdueDDOpe.equals("between")){
				sqlBuilder.sql(" and cc.overdue_dd between ? and ?", Integer.parseInt(overdueDD1), overdueDD2);
			}else if(overdueDDOpe.equals("1")){
				sqlBuilder.sql(" and cc.overdue_dd >= ? ",Integer.parseInt(overdueDD1));
			}else if(overdueDDOpe.equals("2")){
				sqlBuilder.sql(" and cc.overdue_dd <= ? ",Integer.parseInt(overdueDD1));
			}else{
				sqlBuilder.sql(" and cc.overdue_dd = ? ",Integer.parseInt(overdueDD1));
			}
		}
		//逾期金额
		String overdueAmtOpe = this.request("overdueAmtOpe").stringValue();
		String overdueAmt1 = this.request("overdueAmt1").stringValue();
		double overdueAmt2 = this.request("overdueAmt2").doubleValue();
		if(overdueAmt1!=null&&!overdueAmt1.equals(empty)){
			if(overdueAmtOpe.equals("between")){
				sqlBuilder.sql(" and cc.total_Od_Amt between ? and ?", Double.parseDouble(overdueAmt1), overdueAmt2);
			}else if(overdueAmtOpe.equals("1")){
				sqlBuilder.sql(" and cc.total_Od_Amt >= ?",Double.parseDouble(overdueAmt1));
			}else if(overdueAmtOpe.equals("2")){
				sqlBuilder.sql(" and cc.total_Od_Amt <= ?",Double.parseDouble(overdueAmt1));
			}else{
				sqlBuilder.sql(" and cc.total_Od_Amt = ?",Double.parseDouble(overdueAmt1));
			}
		}
		//区域
		String region = this.request("region").stringValue();
		if(region !=null&&!region.equals(empty))
			sqlBuilder.sql(" and cc.region_Cde=?", region);
		//省份
		String state = this.request("state").stringValue();
		if(state!=null&&!state.equals(empty))
			sqlBuilder.sql(" and cc.state_Cde=?", state);
		//城市
		String city = this.request("city").stringValue();
		if(city!= null && !city.equals(empty))
			sqlBuilder.sql(" and cc.city_Cde=?", city);
		//联合贷标识
		String jlFlag=request("jlFlag").stringValue();
		if(jlFlag!=null&&!("".equals(jlFlag))){
			sqlBuilder.sql(" and cc.JL_FLAG = ?", jlFlag.trim());
		}
		//排序
		String firstOrder = request("firstOrderField").stringValue();
		String firstSort = request("firstSort").stringValue();
		if(firstOrder != null && !firstOrder.equals(empty)){
			sqlBuilder.sql(" order by " + firstOrder + " " + firstSort);
		}else{
			sqlBuilder.sql(" order by cc.state_cde,cc.city_cde,task.create_time");
		}

		SQL sqlData=sqlBuilder.end();
		this.makePager_SQL(sqlData);
		
		String outsflag = "Y";  //是否展示外包标识
		if(taskCategoryId!=null&&!taskCategoryId.equals(empty)){
			TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
			//外包阶段的任务不需要显示“外包标识列”
			if(taskCategory.getCaseTypeId().equals("OUTSR_COLL"))
				outsflag = "N";
		}
		else{
			//当主管未选择具体队列时, 外包主管不需要显示
			boolean isosuser =TaskQueryHandler.ISOSuser(this.getPositionId());
			if(isosuser)
			    outsflag = "N";
		}
		SQL csusersql = SQL
				.begin()
				.sql("select count(1)  from  sm_system_param  ssp,sm_role_position srp where ssp.param_name in  ('SCFV_ROLE')  and ssp.PARAM_VALUE = srp.role_id   and srp.position_id = ?",
						this.getPositionId()).end();
		Map csuser = JdbcTemplateEx.getInstance().findFirst(csusersql);
		int count = Integer.valueOf(csuser.get("count(1)").toString());
		String ptpTimeFlag = count > 0 ? "Y" : "N";
		
		getHttpSession().setAttribute("ptpTimeFlag", ptpTimeFlag);
		getHttpSession().setAttribute("outsflag", outsflag);
		
		return finish();
	}
	
	//任务实时统计
	public Object actUserQuery(){
		String cdStr = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		String postion = request("postion").stringValue();
		String user = request("user").stringValue();
		List<Position> list =null;
		if(!TaskMonitorService.getInstance().getCFVAssistantPosition().contains(getPositionId())){
			Position currPos = (Position)HibernateTemplateEx.getInstance().get(Position.class, getPositionId());
			list = PositionHelper.getInstance().getAllChild(currPos);
		}else{
			list =TaskMonitorService.getInstance().getCFVPositions();
		}
//		Position p = (Position)HibernateTemplateEx.getInstance().get(Position.class, getPositionId());
//		List<Position> list = PositionHelper.getInstance().getAllChild(p);
		String positions = "";
		for (int i = 0; i < list.size(); i++) {
			positions += "'"+list.get(i).getPositionId()+"',";
		}
		StringBuilder sqlStr = new StringBuilder();
		positions = positions.substring(0,positions.length()-1);
		if(user!=null && !"".equals(user)){
			if("全部".equals(user)){
				sqlStr.append("SELECT tc.TASK_CATEGORY_NAME_CN as taskCategoryName,smp.POSITION_NAME as positionName,user_id,sum(case when status in('0300','0410','0420') then cs.TOTAL_OD_AMT else 0 end) as totalOdAmt,")
					  	.append("sum(case when status in('0300','0410','0420') then CS.RESIDUAL_TOTAL_AMT else 0 end) AS residueTotalAmt, SUM (CASE WHEN PR.PROCED IS NOT NULL THEN 1 ELSE 0 END) processed,")
					  		.append("SUM (CASE WHEN PR.PROCED IS NULL THEN 1 ELSE 0 END) untreated from TH_RU_TASK rt LEFT JOIN CM_CASE_SUM cs ON rt.case_id=CS.case_id ")
					  			.append("LEFT JOIN TH_TASK_CATEGORY tc ON tc.task_category_id = rt.task_category_id LEFT JOIN SM_POSITION smp ON smp.POSITION_ID = rt.position_id ")
					  			.append(" LEFT JOIN (select TASK_ID AS PROCED  from BD_CUST_COLLECTION ")
					.append(" WHERE (COLLECTION_RESULT <> 'C' OR COLLECTION_RESULT IS NULL) ")
					.append("AND trunc(CREATE_DATETIME) = to_date('"+cdStr+"','yyyy-MM-dd')  group by TASK_ID) PR")
					.append(" ON RT.TASK_ID = PR.PROCED")
					  				.append(" WHERE rt.position_id ='"+postion+"' AND rt.user_id IS NOT NULL ")
									.append(" and RT.CLOSED_TIME is null ")
					  				.append("GROUP BY tc.TASK_CATEGORY_NAME_CN,smp.POSITION_NAME,rt.user_id ")
					  					.append("ORDER BY tc.TASK_CATEGORY_NAME_CN");
			}else{
				sqlStr.append("SELECT tc.TASK_CATEGORY_NAME_CN as taskCategoryName,smp.POSITION_NAME as positionName,user_id,sum(case when status in('0300','0410','0420') then cs.TOTAL_OD_AMT else 0 end) as totalOdAmt,")
						.append("sum(case when status in('0300','0410','0420') then CS.RESIDUAL_TOTAL_AMT else 0 end) AS residueTotalAmt, SUM (CASE WHEN PR.PROCED IS NOT NULL THEN 1 ELSE 0 END) processed,")
								.append("SUM (CASE WHEN PR.PROCED IS NULL THEN 1 ELSE 0 END) untreated from TH_RU_TASK rt LEFT JOIN CM_CASE_SUM cs ON rt.case_id=CS.case_id")
										.append(" LEFT JOIN TH_TASK_CATEGORY tc ON tc.task_category_id = rt.task_category_id LEFT JOIN SM_POSITION smp ON smp.POSITION_ID = rt.position_id ")
										.append(" LEFT JOIN (select TASK_ID AS PROCED  from BD_CUST_COLLECTION ")
										.append(" WHERE (COLLECTION_RESULT <> 'C' OR COLLECTION_RESULT IS NULL) ")
										.append("AND trunc(CREATE_DATETIME) = to_date('"+cdStr+"','yyyy-MM-dd')  group by TASK_ID) PR")
										.append(" ON RT.TASK_ID = PR.PROCED")
												.append(" WHERE rt.user_id ='"+ user +"' and rt.position_id ='"+postion)
												.append(" 'and RT.CLOSED_TIME is null ")
												.append(" GROUP BY tc.TASK_CATEGORY_NAME_CN,smp.POSITION_NAME,rt.user_id ")
														.append("ORDER BY tc.TASK_CATEGORY_NAME_CN");
			}
		}else{
			if(postion!=null && !"".equals(postion)){
				sqlStr.append("SELECT (select TASK_CATEGORY_NAME_CN from TH_TASK_CATEGORY where task_category_id = rt.task_category_id) AS taskCategoryName,")
						.append("(select POSITION_NAME FROM SM_POSITION WHERE POSITION_ID = rt.position_id) as positionName,sum(case when status in('0300','0410','0420') then cs.TOTAL_OD_AMT else 0 end) AS totalOdAmt,")
								.append("sum(case when status in('0300','0410','0420') then CS.RESIDUAL_TOTAL_AMT else 0 end) AS residueTotalAmt,SUM (CASE WHEN PR.PROCED IS NOT NULL THEN 1 ELSE 0 END) processed, SUM (CASE WHEN PR.PROCED IS NULL THEN 1 ELSE 0 END) untreated")
										.append(" from TH_RU_TASK rt LEFT JOIN CM_CASE_SUM cs ON rt.case_id=CS.case_id")
										.append(" LEFT JOIN (select TASK_ID AS PROCED  from BD_CUST_COLLECTION ")
					.append(" WHERE (COLLECTION_RESULT <> 'C' OR COLLECTION_RESULT IS NULL) ")
					.append("AND trunc(CREATE_DATETIME) = to_date('"+cdStr+"','yyyy-MM-dd')  group by TASK_ID) PR")
					.append(" ON RT.TASK_ID = PR.PROCED")
					.append(" WHERE rt.position_id ='"+ postion+"'")
					.append(" and RT.CLOSED_TIME is null ")
					.append(" GROUP BY rt.task_category_id,rt.position_id ORDER BY task_category_id");
			}else{
				sqlStr.append("SELECT (select TASK_CATEGORY_NAME_CN from TH_TASK_CATEGORY where task_category_id = rt.task_category_id) AS taskCategoryName,")
						.append("(select POSITION_NAME FROM SM_POSITION WHERE POSITION_ID = rt.position_id) as positionName,sum(case when status in('0300','0410','0420') then cs.TOTAL_OD_AMT else 0 end) AS totalOdAmt," )
								.append("sum(case when status in('0300','0410','0420') then CS.RESIDUAL_TOTAL_AMT else 0 end) AS residueTotalAmt," )
								.append(" SUM (CASE WHEN PR.PROCED IS NOT NULL THEN 1 ELSE 0 END) processed,SUM (CASE WHEN PR.PROCED IS NULL THEN 1 ELSE 0 END) untreated")
										.append("  from TH_RU_TASK rt LEFT JOIN CM_CASE_SUM cs ON rt.case_id=CS.case_id ")
										.append(" LEFT JOIN  (  SELECT TASK_ID AS PROCED FROM BD_CUST_COLLECTION ")
										.append(" WHERE     (COLLECTION_RESULT <> 'C' OR COLLECTION_RESULT IS NULL)")
										.append(" AND TRUNC (CREATE_DATETIME) = TO_DATE ('"+cdStr+"', 'yyyy-MM-dd') GROUP BY TASK_ID) PR   ON RT.TASK_ID = PR.PROCED")
												.append(" WHERE rt.position_id in("+ positions +")")
												.append(" and RT.CLOSED_TIME is null ")
												.append(" GROUP BY rt.task_category_id,rt.position_id ORDER BY task_category_id");
			}
		}
		SQL sql = SQL.begin().sql(sqlStr.toString()).end();
		List listTask = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("listTask",listTask);
		//this.makePagerNew_SQL(sql); 分页使用
		this.setTransientVar("postionList", list);
		this.setTransientVar("user", user);
		return finish();
	}
	public Object actStageMonitor(){
		return finish();
	}
	/**主管监控中的实时监控
	 * @author 余琦
	 * @return
	 */
	public Object actCFVMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=1;
		String cfvMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		List<String> cfvMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(cfvMonitorSql,"CFV_ROLE").end());
		setTransientVar("cfvMonitorList",cfvMonitorList);
		return finish();
	}
	public Object actSCFVMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=2;
		String scfvMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		List<String> scfvMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(scfvMonitorSql,"SCFV_ROLE").end());
		setTransientVar("scfvMonitorList",scfvMonitorList);
		return finish();
	}
	public Object actPSCFVMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=3;
		String pscfvMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		String userId = this.getUserId();
		List<String> pscfvMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(pscfvMonitorSql,"CS_OUTSOURCE_ROLE","SCFV_ROLE",userId, userId).end());
		setTransientVar("pscfvMonitorList",pscfvMonitorList);
		return finish();
	}
	public Object actPSOUTMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=4;
		String psoutMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		String userId = this.getUserId();
		SQL sql=SQL.begin().sql(psoutMonitorSql,"CS_OUTSOURCE_ROLE",userId, userId, dateStr,dateStr,dateStr).end();
		List<String> psoutMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(psoutMonitorSql,"CS_OUTSOURCE_ROLE",userId, userId).end());
		setTransientVar("psoutMonitorList",psoutMonitorList);
		return finish();
	}
	public Object actPSLITIMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=5;
		String pslitiMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		String userId = this.getUserId();
		List<String> pslitiMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(pslitiMonitorSql,"CS_LITIGA_ROLE",userId, userId).end());
		setTransientVar("pslitiMonitorList",pslitiMonitorList);
		return finish();
	}
	public Object actPSremarkMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=6;
		String psremarkMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		List<String> psremarkMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(psremarkMonitorSql,"REPOSS_ROLE").end());
		setTransientVar("psremarkMonitorList",psremarkMonitorList);
		return finish();
	}
	public Object actPSwriteMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		int monitorcode=7;
		String pswriteMonitorSql=TaskMonitorService.getInstance().getMonitorSqlStr(monitorcode);
		List<String> pswriteMonitorList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(pswriteMonitorSql,"WRITEOFF_ROLE").end());
		setTransientVar("pswriteMonitorList",pswriteMonitorList);
		return finish();
	}
	
	public Object actInfoRepairMonitor(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String dateMonthStr = DateUtils.getBusinessDate("yyyy-MM", "0001");
		SQL sql = SQL.begin().sql("select DISTINCT su.user_id,su.user_name_cn,tjCaseCount.casecount,tjMonthRepair.monthRepair,tjSuccRepair.succRepair,tjDayRepair.dayRepair,tjDayPhone.dayPhone from ct_csuser_area cca, sm_user su ")
						.sql("left join ")
						.sql("(select cca.user_id, count(1) as casecount from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca  ")
						.sql("where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code AND cca.task_category = 'INF_REPAIR' ")
						.sql("and trt.closed_time is null  and trt.task_category_id in ('SKIP_TRACE') group by cca.user_id) tjCaseCount ")
						.sql("on su.user_id = tjCaseCount.user_id ")
						.sql("left join ")
						.sql("(select cca.user_id, count(1) as monthRepair from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc ")
						.sql("where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id ")
						.sql("and trt.task_id = bcc.task_id ")
						.sql("AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm') = ?",dateMonthStr)
						.sql(" and  bcc.collection_code_name in ('ST1','ST2','ST3') ")
						.sql(" and bcc.collection_user = cca.user_id and trt.task_category_id in ('SKIP_TRACE') group by cca.user_id) tjMonthRepair ")
						.sql(" on su.user_id = tjMonthRepair.user_id ")
						.sql(" left join  ")
						.sql(" (select cca.user_id, count(1) as succRepair from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc ")
						.sql(" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id  ")
						.sql(" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm') = ?",dateMonthStr)
						.sql(" and  bcc.collection_code_name = 'RR' and bcc.collection_user = cca.user_id ")
						.sql(" and trt.task_category_id in ('SKIP_TRACE') group by cca.user_id) tjSuccRepair on su.user_id = tjSuccRepair.user_id  ")
						.sql(" left join  ")
						.sql(" (select cca.user_id, count(1) as dayRepair from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc ")
						.sql(" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id  ")
						.sql(" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm-dd') = ?",dateStr)
						.sql(" and  bcc.collection_code_name in ('ST1','ST2','ST3') and bcc.collection_user = cca.user_id  ")
						.sql(" and trt.task_category_id in ('SKIP_TRACE') group by cca.user_id) tjDayRepair on su.user_id = tjDayRepair.user_id  ")
						.sql(" left join  ")
						.sql(" (select cca.user_id, count(1) as dayPhone from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc ")
						.sql(" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id  ")
						.sql(" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm-dd') = ?",dateStr)
						.sql(" and  bcc.collection_code_name in ('PTP','NR','TNA','BR','TC','IBC','TSM','HU','TPN','TPT','TA','TTL','VSR','TOTP','PP','PBH','IFW','CLR','GCIF','OT','SMS','ACP','THV','VRT','VRS','FVRC','RR','CLE','CI3P','CARDP','CDPP') ")
						.sql(" and bcc.collection_user = cca.user_id and trt.task_category_id in ('SKIP_TRACE') group by cca.user_id) tjDayPhone ")
						.sql(" on su.user_id = tjDayPhone.user_id  ")
						.sql(" where su.user_id = cca.user_id and cca.task_category = 'INF_REPAIR' ").end();
		List<String> infoRepairMonitor = JdbcTemplateEx.getInstance().find(sql);
		setTransientVar("infoRepairMonitor",infoRepairMonitor);
		return finish();
	}
	
	
	/**主管监控中的实时监控,各数量链接的案件列表
	 * @author 余琦
	 * @return
	 */
	public Object actCFVCaseList(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd HH:mm:ss", "0001");
		String  CFVcategorySql = "select tt.case_id from th_ru_task tt " +
				"where tt.task_category_id in (select task_category_id from th_task_category where case_type_id='FIELD_COLL') " +
				"and tt.user_id=? " +
				"and tt.closed_time is null "+
				"group by case_id";
		String  CFVaddressSql = "select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVBH-NA','FVBH-Y','FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group by bcc.case_id";
		String  CFVcontractnoSql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVBH-NA','FVBH-Y','FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group by bcc.case_id";
		String PCcontractnoSql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group by bcc.case_id";
		String otherContractSql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  not  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP','FVBH-NA','FVBH-Y'," +
				"'FVBH-N','FVBW-NA','FVBW-Y','FVBW-N','FVCH-NA','FVCH-Y','FVCH-N','FVCW-NA'," +
				"'FVCW-Y','FVCW-N','FVGH-NA','FVGH-Y','FVGH-N','FVGW-NA','FVGW-Y','FVGW-N','FVO-NA','FVO-Y','FVO-N','PTP') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group by bcc.case_id";
		String ptpcaseSql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('PTP') and  bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group by bcc.case_id ";
		String threeDaySql = "select temp.case_id from  "+
				" (select trt.case_id,NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS')  - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS')  - min(trt.create_time),0)) as pnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID "+
				" and BCC.COLLECTION_CODE_NAME in ('FVBC','FVCC','FVGC') "+
				"where trt.user_id=? and  trt.CLOSED_TIME is null and trt.task_category_id='CFV_FIELD' GROUP by trt.case_id) temp where temp.pnoc >= 3";
		String tenDaySql = "select temp.case_id from "+
				" (select trt.case_id, NVL(round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS')  - max(bcc.create_datetime),0),round(to_date('"+currentDt+"','YYYY-MM-DD HH24:MI:SS')  - min(trt.create_time),0)) as fnoc from th_ru_task trt left join BD_CUST_COLLECTION bcc on TRT.TASK_ID = BCC.TASK_ID"+
				" and BCC.COLLECTION_CODE_NAME in ('FVCH-NA','FVCW-Y','FVGH-NA','FVGH-N','FVGW-NA','FVO-NA','FVO-N','FVBH-Y','FVBH-N','FVBW-NA','FVBW-N','FVGW-Y','FVGW-N','FVCH-Y','FVCW-NA','FVO-Y','FVBH-NA','FVBW-Y','FVCH-N','FVCW-N','FVGH-Y') "+
				" where trt.user_id=? and trt.closed_time is null and trt.task_category_id='CFV_FIELD'   GROUP by trt.case_id) temp where temp.fnoc >= 10";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String caselistSql=null;
		List<String> caseinfoList=null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("CFVcontractno"))
			caselistSql=CFVcontractnoSql;
		if (casetype.equals("CFVaddress"))
			caselistSql=CFVaddressSql;
		if (casetype.equals("PCcontractno"))
			caselistSql=PCcontractnoSql;
		if (casetype.equals("otherContract"))
			caselistSql=otherContractSql;
		if (casetype.equals("ptpcase"))
			caselistSql=ptpcaseSql;
		SQL sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		if (casetype.equals("CFVcategory") ){
			caselistSql=CFVcategorySql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId).end();
		}
		if (casetype.equals("threeDaycase")){
			caselistSql=threeDaySql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId).end();
		}
		if (casetype.equals("tenDaycase")){
			caselistSql=tenDaySql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId).end();
		}
		makePager_SQL(sql);
		return finish();
	}
	public Object actSCFVCaseList(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String  checkcountsql = "select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('PROCA-V','PRORA-V','PRCFV-V') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group  by bcc.case_id";
		String  contractcountsql ="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVWCFV')  " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group  by bcc.case_id";
		String  cfvcheckcountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('FVOCA','PRORA') " +
				"and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				"group  by bcc.case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String caselistSql=null;
		if (casetype.equals("checkcount"))
			caselistSql=checkcountsql;
		if (casetype.equals("contractcount"))
			caselistSql=contractcountsql;
		if (casetype.equals("cfvcheckcount"))
			caselistSql=cfvcheckcountsql;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		SQL sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		makePager_SQL(sql);
		return finish();
	}
	public Object actPSCFVCaseList(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String  preoutsourcecountsql = "select cc.case_id from  ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_OUTSOC'  " +
				
				" and (tt.follow_up_ps = ? " +	
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				" and cca.user_id=? " +
				"        ))" +
				
				" and tt.closed_time is null "+
				" group by cc.case_id";
		String  outsourcecountsql = " select cc.case_id from ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_OUTSOC' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				" and cca.user_id=?  " +
				"        ))" +
				
				" and tt.closed_time is null "+
				"group by cc.case_id";
		String  AsOutCountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String PCOUTcountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String assignCountsql="select pm.case_id from pm_outsource_case pm " +
				"where pm.assign_person=? " +
				"and  pm.PLAC_DATE=to_date(?,'yyyy-mm-dd') and pm.status='A' group by pm.case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String caselistSql=null;
		List<String> caseinfoList  =null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("AsOutCount"))
			caselistSql=AsOutCountsql;
		if (casetype.equals("PCOUTcount"))
			caselistSql=PCOUTcountsql;
		if (casetype.equals("assignCount"))
			caselistSql=assignCountsql;
		SQL sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		if (casetype.equals("preoutsourcecount")){
			caselistSql=preoutsourcecountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId, userId).end();
		}
		if (casetype.equals("outsourcecount")){
			caselistSql=outsourcecountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId, userId).end();
		}
		makePager_SQL(sql);
		return finish();
	}
	public Object actPSOUTCaseList(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String  preoutsourcecountsql = "select cc.case_id from  ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_OUTSOC'  " + 
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				" and cca.user_id=? " +
				"          )) " + 
				
				" and tt.closed_time is null "+
				" group by cc.case_id";
		String  outsourcecountsql = " select cc.case_id from ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_OUTSOC' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='OUTSR_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='OUTSR_COLL' " +
				" and cca.user_id=?  " +
				"          ))" + 
				
				" and tt.closed_time is null "+
				"group by cc.case_id";
		String  AsOutCountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String PCOUTcountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String assignCountsql="select pm.case_id from pm_outsource_case pm " +
				"where pm.assign_person=? " +
				"and  pm.PLAC_DATE=to_date(?,'yyyy-mm-dd') and pm.status='A' group by pm.case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String caselistSql=null;
		List<String> caseinfoList  =null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("AsOutCount"))
			caselistSql=AsOutCountsql;
		if (casetype.equals("PCOUTcount"))
			caselistSql=PCOUTcountsql;
		if (casetype.equals("assignCount"))
			caselistSql=assignCountsql;
		SQL sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		if (casetype.equals("preoutsourcecount")){
			caselistSql=preoutsourcecountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,userId).end();
		}
		if (casetype.equals("outsourcecount")){
			caselistSql=outsourcecountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,userId).end();
		}
		makePager_SQL(sql);
		return finish();
	}
	public Object actPSLITICaseList(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String  prelitigacountsql = "select cc.case_id from  ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id  and tt.task_category_id ='PRE_LITIGA'  " + 
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='LITIG_COLL' " +
				" and cca.user_id=? " +
				"         ))" + 
				
				" and tt.closed_time is null "+
				" group by cc.case_id";
		String  outlitigacountsql = " select cc.case_id from ct_csuser_area cca , cm_case_sum cc, th_ru_task tt " +
				"where cc.case_id=tt.case_id " +
				" and tt.task_category_id !='PRE_LITIGA' " +
				" and tt.task_category_id in (select task_category_id from th_task_category where case_type_id='LITIG_COLL') " +
				
                " and (tt.follow_up_ps = ? " +
				"      or (tt.follow_up_ps is null and cc.region_cde =CCA.AREA_CODE " +
				" and CC.OVERDUE_DD>=CCA.OD_DAYS_START " +
				" and CC.OVERDUE_DD<=CCA.OD_DAYS_END " +
				" and (cca.OUTSOURCE_LITIGA_FLAG ='A' OR cca.OUTSOURCE_LITIGA_FLAG=cc.OUTSOURCE_LITIGA_FLAG) " +
				" and cca.task_category='LITIG_COLL' " +
				" and cca.user_id=?  " +
				"         ))" +
				
				" and tt.closed_time is null "+
				"group by cc.case_id";
		String  aslitigacountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String pclitigacountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('TNA','TC','IBC','HU','FVBC','FVCC','FVGC','FVRC','CDPP') and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String litigadatacountsql="select bcc.case_id from  bd_cust_collection bcc " +
				"where  bcc.collection_code_name  in ('OLFLD','PSLD') and bcc.collection_user=? " +
				"and to_char(bcc.create_datetime,'YYYY-MM-DD')=? "+
				" group by bcc.case_id";
		String assignCountsql="select pm.case_id from pm_litiga_case pm " +
				"where pm.assign_person=? " +
				"and  pm.PLAC_DATE=to_date(?,'yyyy-mm-dd') and pm.status='A' group by pm.case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String caselistSql=null;
		List<String> caseinfoList  =null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("aslitigacount"))
			caselistSql=aslitigacountsql;
		if (casetype.equals("pclitigacount"))
			caselistSql=pclitigacountsql;
		if (casetype.equals("litigadatacount"))
			caselistSql=litigadatacountsql;
		if (casetype.equals("assignCount"))
			caselistSql=assignCountsql;
		SQL sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		if (casetype.equals("prelitigacount")){
			caselistSql=prelitigacountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,userId).end();
		}
		if (casetype.equals("outlitigacount")){
			caselistSql=outlitigacountsql;
			sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,userId).end();
		}
		makePager_SQL(sql);
		return finish();
	}
	
	public Object actPSremarkCaseList(){
		String  assesscountsql = "select  case_id from  BD_ASSESS_ESTIMATE " +
				"where operator=? and to_char(add_time,'YYYY-MM-DD')=? group by case_id";
		String  buypricecountsql = "select  case_id from  BD_BUYER_PRICE " +
				"where operator=? and to_char(add_time,'YYYY-MM-DD')=? group by case_id";
		String  carputcountsql="select  case_id from  BD_VEHICLE_PUT " +
				"where put_name=? and put_date = to_date(?,'YYYY-MM-DD') " +
				"group by case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String caselistSql=null;
		List<String> caseinfoList  =null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("assesscount"))
			caselistSql=assesscountsql;
		if (casetype.equals("buypricecount"))
			caselistSql=buypricecountsql;
		if (casetype.equals("carputcount"))
			caselistSql=carputcountsql;
		SQL	sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		makePager_SQL(sql);
		return finish();
	}
	public Object actPSwriteCaseList(){
		String  writeoffcountsql = "select bd.case_id  from BD_WRITEOFFS bd where WRITE_OFF_FLAG !='W' " +
				"and bd.userid=? " +
				" and to_char(bd.approved_date,'YYYY-MM-DD')=? "+
				"group by bd.case_id";
		String casetype=request("casetype").stringValue();
		String userId=request("userId").stringValue();
		String dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String caselistSql=null;
		List<String> caseinfoList  =null;
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		if (casetype.equals("writeoffcount"))
				caselistSql=writeoffcountsql;
		caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end());
		SQL	sql=SQL.begin().sql(caseinfoSql+"("+caselistSql+")",userId,dateStr).end();
		makePager_SQL(sql);
		setTransientVar("caseinfoList",caseinfoList);
		return finish();
	}
	
	public Object actInfoRepairCase(){
		String  dateStr = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		String dateMonthStr = DateUtils.getBusinessDate("yyyy-MM", "0001");
		String casetype=request("casetype").stringValue();
		String userId = request("userId").stringValue();
		
		String caselistSql=null;
		List<String> caseinfoList  =null;
		
		String  assesscountsql = "select ccs.case_id from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca "+
										" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code AND cca.task_category = 'INF_REPAIR' "+
										" and trt.closed_time is null  and trt.task_category_id in ('SKIP_TRACE') and cca.user_id = ?";
		String monthRepair = "select ccs.case_id from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc "+
										"where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id "+
										"and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm') = ?"+
										"and  bcc.collection_code_name in ('ST1','ST2','ST3') "+
										"and bcc.collection_user = cca.user_id and trt.task_category_id in ('SKIP_TRACE')  and cca.user_id = ?";	
		String monthRepairSucc = "select ccs.case_id from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc "+
											" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id "+
											" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm') = ?"+
											" and  bcc.collection_code_name = 'RP' and bcc.collection_user = cca.user_id "+
											" and trt.task_category_id in ('SKIP_TRACE') and cca.user_id = ?";
		String dayRepairCount = "select ccs.case_id from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc "+
											"where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id "+
											" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm-dd') = ?"+
											" and  bcc.collection_code_name in ('ST1','ST2','ST3') and bcc.collection_user = cca.user_id "+
											" and trt.task_category_id in ('SKIP_TRACE')  and cca.user_id = ?";
		String dayPhoneCount = "select ccs.case_id from th_ru_task trt,cm_case_sum ccs, ct_csuser_area cca, bd_cust_collection bcc "+
											" where trt.case_id = ccs.case_id and ccs.region_cde = cca.area_code and ccs.case_id = bcc.case_id "+
											" and trt.task_id = bcc.task_id AND cca.task_category = 'INF_REPAIR' and to_char(bcc.create_datetime,'yyyy-mm-dd') = ?"+
											" and  bcc.collection_code_name in ('PTP','NR','TNA','BR','TC','IBC','TSM','HU','TPN','TPT','TA','TTL','VSR','TOTP','PP','PBH','IFW','CLR','GCIF','OT','SMS','ACP','THV','VRT','VRS','FVRC','RR','CLE','CI3P','CARDP','CDPP') "+
											"and bcc.collection_user = cca.user_id and trt.task_category_id in ('SKIP_TRACE') and cca.user_id = ?";
				
		
		String caseinfoSql="select case_Id,BUSINESS_PARTNER_NME,contract_No,overdue_DD,total_Od_Amt,city_Nme,last_Collection_Code,ptp_Result,request_Status_Dsc,balloon_Restructure_Status from cm_case_sum where case_id  in ";
		SQL	sql = null;
		if (casetype.equals("assesscountsql")){
			caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+assesscountsql+")",userId).end());
			sql=SQL.begin().sql(caseinfoSql+"("+assesscountsql+")",userId).end();
		}else if(casetype.equals("monthRepair")){
			caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+monthRepair+")",dateMonthStr,userId).end());
			sql=SQL.begin().sql(caseinfoSql+"("+monthRepairSucc+")",userId).end();
		}else if(casetype.equals("monthRepairSucc")){
			caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+monthRepairSucc+")",dateMonthStr,userId).end());
			sql=SQL.begin().sql(caseinfoSql+"("+monthRepairSucc+")",userId).end();
		}else if(casetype.equals("dayRepairCount")){
			caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+dayRepairCount+")",dateStr,userId).end());
			sql=SQL.begin().sql(caseinfoSql+"("+dayRepairCount+")",userId).end();
		}else if(casetype.equals("dayPhoneCount")){
			caseinfoList  = JdbcTemplateEx.getInstance().find(SQL.begin().sql(caseinfoSql+"("+dayPhoneCount+")",dateStr,userId).end());
			sql=SQL.begin().sql(caseinfoSql+"("+dayPhoneCount+")",userId).end();
		}

		
		makePager_SQL(sql);
		return finish();
	}
	
	public Object actPostionUser(){
		String postion = request("postion").stringValue();
		StringBuilder userArray = null;
		if(postion!=null && !"".equals(postion)){
			Position p = (Position)HibernateTemplateEx.getInstance().get(Position.class, postion);
			Set userSet = p.getUsers();
			Iterator it = userSet.iterator();
			userArray = new StringBuilder("[");
			while (it.hasNext()) {
				User user = (User) it.next();
				userArray.append("{\"userId\" : \"" + user.getUserId() + "\", \"userName\" : \"" + StringUtils.trim(user.getUserNameCn())+ "\"},");
			}
			userArray.deleteCharAt(userArray.length() - 1).append("]");
		}
		setTransientVar("ajaxString",userArray);
		return finish();
	}
}
