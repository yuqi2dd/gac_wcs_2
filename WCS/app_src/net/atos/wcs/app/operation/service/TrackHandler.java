package net.atos.wcs.app.operation.service;

import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
/**
 * 敏感操作
 * @author Administrator
 *
 */
public class TrackHandler {
	
	private static TrackHandler inst = null;
	private static Object obj = new Object();
	//private static final String POSITION_ALL = "GAC1020000";
	
	public static TrackHandler getInstance(){
		if(inst == null){
			synchronized (obj) {
				if(inst == null)
					inst = new TrackHandler();
			}
		}
		return inst;
	}

	public Object getValidValue(String name){
		SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,name).end();
		
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		
		return m==null?"":(m.get("value")==null?"":(String)m.get("value"));
		
	}
	public String getPositionAll(){
		return (String) this.getValidValue("CFV_POSITION_ALL");
	}
	public SQL getTrackUsers(String positionId){
		SqlBuilder sql = SQL.begin().sql("select a.user_id ,a.user_name_cn  from (");
		sql.sql(" select distinct u.user_id ,u.user_name_cn from sm_user u,sm_user_position p where ");
		sql.sql("  p.position_id in ( select p.position_id from sm_position p  start with ");
		//String positionAll= 
		if(getPositionAll().contains(positionId)){
			sql.sql(" p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )");
		}else{
			sql.sql(" p.position_id  = ? ",positionId);
		}
		sql.sql(" connect by prior p.position_id = p.parent_position_id  ) and u.user_id =p.user_id )a");
		return  sql.end();
	}
	
	public int getActivesUsers(String positionId){
		String date = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SqlBuilder sql = SQL.begin().sql("select count(1) as count from (");
		sql.sql(" select distinct u.user_id from sm_user u,sm_user_position p where ");
		sql.sql("  p.position_id in ( select p.position_id from sm_position p  start with ");
		if(getPositionAll().contains(positionId)){
			sql.sql(" p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )");
		}else{
			sql.sql(" p.position_id  = ? ",positionId);
		}
		sql.sql(" connect by prior p.position_id = p.parent_position_id  ) and u.user_id =p.user_id )a left join ( ");
		sql.sql(" select s.user_id from app_user_sign s where to_char(s.sign_date,'YYYY-MM-DD') = ? ",date);
		sql.sql(" and s.type ='C' and not exists ( select 1 from app_user_sign s1 where s1.type ='O' and s.sign_date<s1.sign_date)");
		sql.sql(" ) b on a.user_id = b.user_id where b.user_id is not null " );
	
		return JdbcTemplateEx.getInstance().findInt(sql.end());
	}
	
	/**
	 * 通过当前主管岗位，和 日期   查询出历史轨迹
	 * 
	 * */
	public SQL getTrackHisList(String positionId,String DateStr){
		String date = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SqlBuilder sql = SQL.begin().sql("select a.user_id as track_id,a.user_name_cn as TRACK_NAME,case when b.user_id is null then 'off' else 'on' end as state from (");
		sql.sql(" select distinct u.user_id ,u.user_name_cn from sm_user u,sm_user_position p where ");
		sql.sql("  p.position_id in ( select p.position_id from sm_position p  start with ");
		if(getPositionAll().contains(positionId)){
			sql.sql(" p.position_id in (select position_id from sm_position where position_name like '%高级实地催收协调员' )");
		}else{
			sql.sql(" p.position_id  = ? ",positionId);
		}
		sql.sql(" connect by prior p.position_id = p.parent_position_id  ) and u.user_id =p.user_id )a left join ( ");
		sql.sql(" select s.user_id from app_user_sign s where to_char(s.sign_date,'YYYY-MM-DD') = ? ",date);
		sql.sql(" and s.type ='C' and not exists (select 1 from app_user_sign s1 where s1.type ='O' and s.sign_date<s1.sign_date)");
		sql.sql(" ) b on a.user_id = b.user_id" );
		return  sql.end();
	}
}
