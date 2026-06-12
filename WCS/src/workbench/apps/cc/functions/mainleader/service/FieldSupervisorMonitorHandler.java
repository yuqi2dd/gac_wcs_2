package workbench.apps.cc.functions.mainleader.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.utils.DBUtils;
import workbench.utils.DateUtils;

public class FieldSupervisorMonitorHandler extends EntityDao {
	
	static FieldSupervisorMonitorHandler _instance = new FieldSupervisorMonitorHandler();
	
	public static FieldSupervisorMonitorHandler getInstance() {
		if (BeanLoader.containsBean(FieldSupervisorMonitorHandler.class))
			return (FieldSupervisorMonitorHandler) BeanLoader.getBean(FieldSupervisorMonitorHandler.class);
		else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	public List<FieldKpiHelper> getFieldKpi4Region(String positionId){
		List<FieldKpiHelper> fieldKpi4RegionList = 
			new ArrayList<FieldKpiHelper>();
		
		String regionListSql = 
			"select r.regionCode, r.regionName from CityRegion r " +
			"where r.isvalid='Y' order by r.regionCode";
		List regionList = 
			HibernateTemplateEx.getInstance().find(regionListSql);
		
		List<Map<String,Object>> countCase1Result = this.getCountCase1();
		List<Map<String,Object>> countCase2Result = this.getCountCase2();
		List<Map<String,Object>> countCase3Result = this.getCountCase3();
		
		for(int i=0; i<regionList.size(); i++) {
			Object[] region = (Object[])regionList.get(i);
			
			Map<String, Object> regionResult1 = null;
			for(int j=0; j<countCase1Result.size(); j++) {
				Map<String,Object> row = countCase1Result.get(j);
				if(region[0].equals(row.get("regionCode"))) {
					regionResult1 = row;
					break;
				}
			}
			
			Map<String, Object> regionResult2 = null;
			for(int j=0; j<countCase2Result.size(); j++) {
				Map<String,Object> row = countCase2Result.get(j);
				if(region[0].equals(row.get("regionCode"))) {
					regionResult2 = row;
					break;
				}
			}
			
			Map<String, Object> regionResult3 = null;
			for(int j=0; j<countCase3Result.size(); j++) {
				Map<String,Object> row = countCase3Result.get(j);
				if(region[0].equals(row.get("regionCode"))) {
					regionResult3 = row;
					break;
				}
			}
			
			FieldKpiHelper fieldKpi = new FieldKpiHelper();
			fieldKpi.setRegionCode((String)region[0]);
			fieldKpi.setRegionName((String)region[1]);
			if(regionResult1!=null) {
				fieldKpi.setStockCount(DBUtils.toInteger(regionResult1.get("stockCount")));
				fieldKpi.setNewCount(DBUtils.toInteger(regionResult1.get("newCount")));
				fieldKpi.setBrandNewCount(DBUtils.toInteger(regionResult1.get("brandNewCount")));
				fieldKpi.setPtpCount(DBUtils.toInteger(regionResult1.get("ptpCount")));
				fieldKpi.setPtpBrokenCount(DBUtils.toInteger(regionResult1.get("ptpBrokenCount")));
				fieldKpi.setMoreThan10DaysNoFVCount(DBUtils.toInteger(regionResult1.get("moreThan10DaysNoFVCount")));
				fieldKpi.setMoreThan3DaysNoFCCount(DBUtils.toInteger(regionResult1.get("moreThan3DaysNoFCCount")));
			}
			if(regionResult3!=null) {
				fieldKpi.setFvCount(DBUtils.toInteger(regionResult3.get("fvCount")));
				fieldKpi.setFcCount(DBUtils.toInteger(regionResult3.get("fcCount")));
				fieldKpi.setFsCount(DBUtils.toInteger(regionResult3.get("fsCount")));
			}
			if(regionResult2!=null) {
				fieldKpi.setTcAtTotal(DBUtils.toInteger(regionResult2.get("tcAtTotal")));
				fieldKpi.setTcAtHandling(DBUtils.toInteger(regionResult2.get("tcAtHandling")));
				fieldKpi.setLcAtTotal(DBUtils.toInteger(regionResult2.get("lcAtTotal")));
				fieldKpi.setLcAtHandling(DBUtils.toInteger(regionResult2.get("lcAtHandling")));
			}
			fieldKpi4RegionList.add(fieldKpi);
		}
		
		FieldKpiHelper fieldKpi = new FieldKpiHelper();
		fieldKpi.setRegionCode("TOTAL");
		fieldKpi.setRegionName("TOTAL");
		for(int i=0; i<fieldKpi4RegionList.size(); i++) {
			fieldKpi.setStockCount(fieldKpi.getStockCount()+fieldKpi4RegionList.get(i).getStockCount());
			fieldKpi.setNewCount(fieldKpi.getNewCount()+fieldKpi4RegionList.get(i).getNewCount());
			fieldKpi.setBrandNewCount(fieldKpi.getBrandNewCount()+fieldKpi4RegionList.get(i).getBrandNewCount());
			fieldKpi.setPtpCount(fieldKpi.getPtpCount()+fieldKpi4RegionList.get(i).getPtpCount());
			fieldKpi.setPtpBrokenCount(fieldKpi.getPtpBrokenCount()+fieldKpi4RegionList.get(i).getPtpBrokenCount());
			fieldKpi.setFvCount(fieldKpi.getFvCount()+(fieldKpi4RegionList.get(i).getFvCount()==null?0:fieldKpi4RegionList.get(i).getFvCount()));
			fieldKpi.setFcCount(fieldKpi.getFcCount()+(fieldKpi4RegionList.get(i).getFcCount()==null?0:fieldKpi4RegionList.get(i).getFcCount()));
			fieldKpi.setFsCount(fieldKpi.getFsCount()+(fieldKpi4RegionList.get(i).getFsCount()==null?0:fieldKpi4RegionList.get(i).getFsCount()));
			fieldKpi.setMoreThan10DaysNoFVCount(fieldKpi.getMoreThan10DaysNoFVCount()+fieldKpi4RegionList.get(i).getMoreThan10DaysNoFVCount());
			fieldKpi.setMoreThan3DaysNoFCCount(fieldKpi.getMoreThan3DaysNoFCCount()+fieldKpi4RegionList.get(i).getMoreThan3DaysNoFCCount());
			fieldKpi.setTcAtTotal(fieldKpi.getTcAtTotal()+fieldKpi4RegionList.get(i).getTcAtTotal());
			fieldKpi.setTcAtHandling(fieldKpi.getTcAtHandling()+fieldKpi4RegionList.get(i).getTcAtHandling());
			fieldKpi.setLcAtTotal(fieldKpi.getLcAtTotal()+fieldKpi4RegionList.get(i).getLcAtTotal());
			fieldKpi.setLcAtHandling(fieldKpi.getLcAtHandling()+fieldKpi4RegionList.get(i).getLcAtHandling());
		}
		fieldKpi4RegionList.add(fieldKpi);
		return fieldKpi4RegionList;
	}
	
	public List<FieldKpiHelper> getFieldKpi4User(String regionCode) {
		List<FieldKpiHelper> fieldKpi4UserList = 
			new ArrayList<FieldKpiHelper>();
		
		String userListSql = 
			"select distinct u.userId from User u left join u.positions p " +
			"where p.region=? and p.phase='FI' order by u.userId";
		List userList = HibernateTemplateEx.getInstance().find(userListSql, regionCode);
		
		List<Map<String,Object>> countUserCase1Result = this.getCountCase4User1(regionCode);
		List<Map<String,Object>> countUserCase2Result = this.getCountCase4User2(regionCode);
		List<Map<String,Object>> countUserCase3Result = this.getCountCase4User3(regionCode);
		
		for(int i=0; i<userList.size(); i++) {
			String userId = (String)userList.get(i);
			
			Map<String, Object> userResult1 = null;
			for(int j=0; j<countUserCase1Result.size(); j++) {
				Map<String,Object> row = countUserCase1Result.get(j);
				if(userId.equals(row.get("userId"))) {
					userResult1 = row;
					break;
				}
			}
			
			Map<String, Object> userResult2 = null;
			for(int j=0; j<countUserCase2Result.size(); j++) {
				Map<String,Object> row = countUserCase2Result.get(j);
				if(userId.equals(row.get("userId"))) {
					userResult2 = row;
					break;
				}
			}
			
			Map<String, Object> userResult3 = null;
			for(int j=0; j<countUserCase3Result.size(); j++) {
				Map<String,Object> row = countUserCase3Result.get(j);
				if(userId.equals(row.get("userId"))) {
					userResult3 = row;
					break;
				}
			}
			
			FieldKpiHelper fieldKpi = new FieldKpiHelper();
			fieldKpi.setUserId(userId);
			fieldKpi.setRegionCode(regionCode);
			if(userResult1!=null) {
				fieldKpi.setStockCount(DBUtils.toInteger(userResult1.get("stockCount")));
				fieldKpi.setNewCount(DBUtils.toInteger(userResult1.get("newCount")));
				fieldKpi.setBrandNewCount(DBUtils.toInteger(userResult1.get("brandNewCount")));
				fieldKpi.setPtpCount(DBUtils.toInteger(userResult1.get("ptpCount")));
				fieldKpi.setPtpBrokenCount(DBUtils.toInteger(userResult1.get("ptpBrokenCount")));
				fieldKpi.setMoreThan10DaysNoFVCount(DBUtils.toInteger(userResult1.get("moreThan10DaysNoFVCount")));
				fieldKpi.setMoreThan3DaysNoFCCount(DBUtils.toInteger(userResult1.get("moreThan3DaysNoFCCount")));
			}
			if(userResult3!=null) {
				fieldKpi.setFvCount(DBUtils.toInteger(userResult3.get("fvCount")));
				fieldKpi.setFcCount(DBUtils.toInteger(userResult3.get("fcCount")));
				fieldKpi.setFsCount(DBUtils.toInteger(userResult3.get("fsCount")));
			}
			if(userResult2!=null) {
				fieldKpi.setTcAtTotal(DBUtils.toInteger(userResult2.get("tcAtTotal")));
				fieldKpi.setTcAtHandling(DBUtils.toInteger(userResult2.get("tcAtHandling")));
				fieldKpi.setLcAtTotal(DBUtils.toInteger(userResult2.get("lcAtTotal")));
				fieldKpi.setLcAtHandling(DBUtils.toInteger(userResult2.get("lcAtHandling")));
			}
			fieldKpi4UserList.add(fieldKpi);
		}
		
		FieldKpiHelper fieldKpi = new FieldKpiHelper();
		fieldKpi.setUserId("TOTAL");
		for(int i=0; i<fieldKpi4UserList.size(); i++) {
			fieldKpi.setStockCount(fieldKpi.getStockCount()+fieldKpi4UserList.get(i).getStockCount());
			fieldKpi.setNewCount(fieldKpi.getNewCount()+fieldKpi4UserList.get(i).getNewCount());
			fieldKpi.setBrandNewCount(fieldKpi.getBrandNewCount()+fieldKpi4UserList.get(i).getBrandNewCount());
			fieldKpi.setPtpCount(fieldKpi.getPtpCount()+fieldKpi4UserList.get(i).getPtpCount());
			fieldKpi.setPtpBrokenCount(fieldKpi.getPtpBrokenCount()+fieldKpi4UserList.get(i).getPtpBrokenCount());
			fieldKpi.setFvCount(fieldKpi.getFvCount()+(fieldKpi4UserList.get(i).getFvCount()==null?0:fieldKpi4UserList.get(i).getFvCount()));
			fieldKpi.setFcCount(fieldKpi.getFcCount()+(fieldKpi4UserList.get(i).getFcCount()==null?0:fieldKpi4UserList.get(i).getFcCount()));
			fieldKpi.setFsCount(fieldKpi.getFsCount()+(fieldKpi4UserList.get(i).getFsCount()==null?0:fieldKpi4UserList.get(i).getFsCount()));
			fieldKpi.setMoreThan10DaysNoFVCount(fieldKpi.getMoreThan10DaysNoFVCount()+fieldKpi4UserList.get(i).getMoreThan10DaysNoFVCount());
			fieldKpi.setMoreThan3DaysNoFCCount(fieldKpi.getMoreThan3DaysNoFCCount()+fieldKpi4UserList.get(i).getMoreThan3DaysNoFCCount());
			fieldKpi.setTcAtTotal(fieldKpi.getTcAtTotal()+fieldKpi4UserList.get(i).getTcAtTotal());
			fieldKpi.setTcAtHandling(fieldKpi.getTcAtHandling()+fieldKpi4UserList.get(i).getTcAtHandling());
			fieldKpi.setLcAtTotal(fieldKpi.getLcAtTotal()+fieldKpi4UserList.get(i).getLcAtTotal());
			fieldKpi.setLcAtHandling(fieldKpi.getLcAtHandling()+fieldKpi4UserList.get(i).getLcAtHandling());
		}
		fieldKpi4UserList.add(fieldKpi);
		return fieldKpi4UserList;
	}
	
	public List getCountCase1() {
		
		String countSql1Str = 
			"select city.region_code as regionCode, " +
				"count(cs.case_id) as stockCount, " +
				"count(case when to_char(t.task_start_date,'yyyy-mm-dd')=? and ptt.category_id<>'FIEC' then 1 else null end) as newCount, " +
				"count(case when to_char(t.task_start_date,'yyyy-mm-dd')=? and ptt.category_id<>'FIEC' and cs.field_first_flag='Y' then 1 else null end) as brandNewCount, " +
				"count(case when exists(select car.action_id from cm_custom_action_remind car where car.type='PTP' and car.task_id=cs.curr_task_id) then 1 else null end) as ptpCount, " +
				"count(case when cs.ptp_broken='Y' then 1 else null end) as ptpBrokenCount, " +
				"count(case when t.task_start_date+10<to_date(?, 'yyyy-mm-dd') and not exists(select a.action_id from cm_action a where a.action_name in ('FVBA', 'FVCA', 'FVGA', 'FVBW', 'FVCW', 'FVGW', 'FVRU', 'FVOP', 'FVRV', 'FVAG') and a.task_id=cs.curr_task_id) then 1 else null end) as moreThan10DaysNoFVCount,  " +
				"count(case when t.task_start_date+3<to_date(?, 'yyyy-mm-dd') and not exists(select a1.action_id from cm_action a1 where a1.action_name in ('FVBC', 'FVCC', 'FVGC', 'FVRC', 'FVLQ', 'FVOS') and a1.task_id=cs.curr_task_id) then 1 else null end) as moreThan3DaysNoFCCount  " +
			"from cm_case_sum cs " + 
				"left join ct_city_info city on cs.city_cde=city.city_code " +
				"left join cm_task t on cs.curr_task_id=t.task_id " +
				"left join cm_task_type tt on cs.curr_task_type_id=tt.task_type_id " +
				"left join cm_task_type ptt on cs.prev_task_type_id=ptt.task_type_id " +
			"where tt.category_id='FIEC' and t.status_id in ('0300','0410') " +
			"group by city.region_code " +
			"order by city.region_code";
		List params = new ArrayList();
		String currBizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001"); 
		params.add(currBizDate);
		params.add(currBizDate);
		params.add(currBizDate);
		params.add(currBizDate);
		
		SQL countSql1 = new SQL(countSql1Str, params);
		
		List<Map<String,Object>> result = JdbcTemplateEx.getInstance().find(countSql1);
		return result;
	}
	
	public List getCountCase2() {
		String countSql2Str = 
			"select city.region_code as regionCode, "+
				"count(case when at.type='01' and at.status='01' then 1 else null end) as tcAtTotal, "+
				"count(case when at.type='02' and at.status='01' then 1 else null end) as lcAtTotal, "+ 
				"count(case when at.type='01' and exists(select a.action_id from cm_action a where a.task_id=t.task_id and a.action_name='FVRA' and a.action_user=at.owner_id and a.create_datetime>at.created_time) then 1 else null end) as tcAtHandling, "+ 
				"count(case when at.type='02' and exists(select le.law_event_id from cm_lawsuit_event le left join cm_lawsuit_case lc on le.lawsuit_case_id=lc.lawsuit_case_id where lc.case_id=cs.case_id and le.user_id=at.owner_id and le.create_time>at.created_time) then 1 else null end) as lcAtHandling "+
			"from cm_assist_task at "+ 
				"inner join cm_case_sum cs on at.case_id=cs.case_id "+
			    "inner join cm_task t on cs.curr_task_id=t.task_id "+ 
			    "inner join ct_city_info city on cs.city_cde=city.city_code "+ 
			"where t.status_id in ('0300','0410') "+
			"group by city.region_code "+
			"order by city.region_code";
		SQL countSql2 = new SQL(countSql2Str);
		List<Map<String,Object>> result = JdbcTemplateEx.getInstance().find(countSql2);
		return result;
	}
	
	public List getCountCase3() {
		String countSql3Str = 
			"select city.region_code as regionCode, "+
		       "count(case when a.action_name in ('FVBA', 'FVCA', 'FVGA', 'FVBW', 'FVCW', 'FVGW', 'FVRU', 'FVOP', 'FVRV', 'FVAG') then 1 else NULL end) as fvCount, "+ 
		       "count(case when a.action_name in ('FVBC', 'FVCC', 'FVGC', 'FVRC', 'FVLQ', 'FVOS') then 1 else NULL end) as fcCount,  "+
		       "count(case when a.action_name = 'FVSM' then 1 else NULL end) as fsCount "+       
		    "from cm_action a  "+
			     "left join cm_case_sum cs on cs.case_id=a.case_id "+
			     "left join ct_city_info city on cs.city_cde=city.city_code "+ 
			"where to_char(a.create_datetime,'yyyy-mm-dd')=? "+
			"group by city.region_code  "+
			"order by city.region_code ";
		List params = new ArrayList();
		String currBizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001"); 
		params.add(currBizDate);
		SQL countSql3 = new SQL(countSql3Str, params);
		List<Map<String,Object>> result = 
			JdbcTemplateEx.getInstance().find(countSql3);
		return result;
	}
	
	public List getCountCase4User1(String regionCode) {
		
		String countSql1Str = 
			"select cs.curr_user_id as userId, " +
				"count(cs.case_id) as stockCount, " +
				"count(case when to_char(t.task_start_date,'yyyy-mm-dd')=? and ptt.category_id<>'FIEC' then 1 else null end) as newCount, " +
				"count(case when to_char(t.task_start_date,'yyyy-mm-dd')=? and ptt.category_id<>'FIEC' and cs.field_first_flag='Y' then 1 else null end) as brandNewCount, " +
				"count(case when exists(select car.action_id from cm_custom_action_remind car where car.type='PTP' and car.task_id=cs.curr_task_id) then 1 else null end) as ptpCount, " +
				"count(case when cs.ptp_broken='Y' then 1 else null end) as ptpBrokenCount, " +
				"count(case when t.task_start_date+10<to_date(?, 'yyyy-mm-dd') and not exists(select a.action_id from cm_action a where a.action_name in ('FVBA', 'FVCA', 'FVGA', 'FVBW', 'FVCW', 'FVGW', 'FVRU', 'FVOP', 'FVRV', 'FVAG') and a.task_id=cs.curr_task_id) then 1 else null end) as moreThan10DaysNoFVCount,  " +
				"count(case when t.task_start_date+3<to_date(?, 'yyyy-mm-dd') and not exists(select a1.action_id from cm_action a1 where a1.action_name in ('FVBC', 'FVCC', 'FVGC', 'FVRC', 'FVLQ', 'FVOS') and a1.task_id=cs.curr_task_id) then 1 else null end) as moreThan3DaysNoFCCount  " +
			"from cm_case_sum cs " + 
				"left join ct_city_info city on cs.city_cde=city.city_code " +
				"left join cm_task t on cs.curr_task_id=t.task_id " +
				"left join cm_task_type tt on cs.curr_task_type_id=tt.task_type_id " +
				"left join cm_task_type ptt on cs.prev_task_type_id=ptt.task_type_id " +
			"where tt.category_id='FIEC' and t.status_id in ('0300','0410') and city.region_code=? " +
			"group by cs.curr_user_id " +
			"order by cs.curr_user_id";
		List params = new ArrayList();
		String currBizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001"); 
		params.add(currBizDate);
		params.add(currBizDate);
		params.add(currBizDate);
		params.add(currBizDate);
		params.add(regionCode);
		SQL countSql1 = new SQL(countSql1Str, params);
		
		List<Map<String,Object>> result = JdbcTemplateEx.getInstance().find(countSql1);
		return result;
	}

	public List getCountCase4User2(String regionCode) {
		String countSql2Str = 
			"select at.owner_id as userId, "+
				"count(case when at.type='01' and at.status='01' then 1 else null end) as tcAtTotal, "+
				"count(case when at.type='02' and at.status='01' then 1 else null end) as lcAtTotal, "+ 
				"count(case when at.type='01' and exists(select a.action_id from cm_action a where a.task_id=t.task_id and a.action_name='FVRA' and a.action_user=at.owner_id and a.create_datetime>at.created_time) then 1 else null end) as tcAtHandling, "+ 
				"count(case when at.type='02' and exists(select le.law_event_id from cm_lawsuit_event le left join cm_lawsuit_case lc on le.lawsuit_case_id=lc.lawsuit_case_id where lc.case_id=cs.case_id and le.user_id=at.owner_id and le.create_time>at.created_time) then 1 else null end) as lcAtHandling "+
			"from cm_assist_task at "+ 
				"inner join cm_case_sum cs on at.case_id=cs.case_id "+
			    "inner join cm_task t on cs.curr_task_id=t.task_id "+ 
			    "inner join ct_city_info city on cs.city_cde=city.city_code "+             
			"where t.status_id in ('0300','0410') and city.region_code=? "+
			"group by at.owner_id "+
			"order by at.owner_id";
		List params = new ArrayList();
		params.add(regionCode);
		SQL countSql2 = new SQL(countSql2Str, params);
		List<Map<String,Object>> result = JdbcTemplateEx.getInstance().find(countSql2);
		return result;
	}
	
	public List getCountCase4User3(String regionCode) {
		String countSql3Str = 
			"select a.action_user as userId,  "+
		       "count(case when a.action_name in ('FVBA', 'FVCA', 'FVGA', 'FVBW', 'FVCW', 'FVGW', 'FVRU', 'FVOP', 'FVRV', 'FVAG') then 1 else NULL end) as fvCount, "+ 
		       "count(case when a.action_name in ('FVBC', 'FVCC', 'FVGC', 'FVRC', 'FVLQ', 'FVOS') then 1 else NULL end) as fcCount,  "+
		       "count(case when a.action_name = 'FVSM' then 1 else NULL end) as fsCount "+       
		"from cm_action a  "+
		     "left join cm_case_sum cs on cs.case_id=a.case_id "+
		     "left join ct_city_info city on cs.city_cde=city.city_code "+ 
		"where to_char(a.create_datetime,'yyyy-mm-dd')=? "+
		      "and city.region_code=? "+
		"group by a.action_user  "+
		"order by a.action_user";
		List params = new ArrayList();
		String currBizDate = DateUtils.getBusinessDate("yyyy-MM-dd", "0001"); 
		params.add(currBizDate);
		params.add(regionCode);
		SQL countSql3 = new SQL(countSql3Str, params);
		List<Map<String,Object>> result = JdbcTemplateEx.getInstance().find(countSql3);
		return result;
	}
}
