package workbench.apps.css.functions.field.service;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class FieldTaskHandler extends EntityDao {
	
	static FieldTaskHandler _instance = new FieldTaskHandler();
	
	public static FieldTaskHandler getInstance() {
		if (BeanLoader.containsBean(FieldTaskHandler.class))
			return (FieldTaskHandler) BeanLoader.getBean(FieldTaskHandler.class);
		else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	public SQL getFieldTaskListDataSql(String positionId, String userId, String taskTypeId, 
			String assignMethod, String orderfield, String ascDesc) {
		
		String orderSqlStr="";
		if("A".equals(ascDesc)) {
			orderSqlStr = " order by "+orderfield+" asc";
		}else{
			if("cs.actToWorkDate,cs.actAppointTime".equals(orderfield)) {
				orderSqlStr = " order by cs.actToWorkDate desc, cs.actAppointTime desc";
			}else {
				orderSqlStr = " order by "+orderfield+" desc";
			}
		}
		
		SQL dataSql = SQL.begin()
				.sql("select distinct cs ")
				.sql(this.getFieldTaskListBaseSql(positionId, userId, taskTypeId))
				.sql(orderSqlStr)
				.end();
		
		return dataSql;
	}
	
	public SQL getFieldTaskListCountSql(String positionId, String userId, String taskTypeId) {
		SQL countSql = 
			SQL.begin()
				.sql("select count(distinct cs) ")
				.sql(this.getFieldTaskListBaseSql(positionId, userId, taskTypeId))
				.end(); 
		return countSql;
	}
	
	public SQL getFieldMonitorTaskListDataSql(String regionCode, String userId) {
		SQL dataSql = SQL.begin()
			.sql("select distinct cs ")
			.sql(this.getFieldMonitorTaskListBaseSql(regionCode, userId))
			.end();
		return dataSql;
	}
		
	public SQL getFieldMonitorTaskListCountSql(String regionCode, String userId) {
		SQL countSql = SQL.begin()
			.sql("select count(distinct cs) ")
			.sql(this.getFieldMonitorTaskListBaseSql(regionCode, userId))
			.end();
		return countSql;
	}
	
	private SQL getFieldTaskListBaseSql(String positionId, String userId, String taskTypeId) {
		SQL baseSql = SQL.begin()
			.sql("from CaseSum cs where cs.currTask.user.userId=?", userId)
			.sql(" and cs.currTask.taskType.taskTypeId=?", taskTypeId)
			.sql(" and cs.currTask.position.positionId=?", positionId)
			.sql(" and cs.currTask.statusId in (?,?) ", "0300", "0410").end();
		return baseSql;
	}
	
	private SQL getFieldMonitorTaskListBaseSql(String regionCode, String userId) {
		SQL baseSql = SQL.begin()
			.sql("from CaseSum cs, Position p where cs.currPositionId=p.positionId")
			.sql(" and cs.currTask.user.userId=?", userId)
			.sql(" and cs.city.regionCode=?", regionCode)
			.sql(" and p.phase=?", FieldCollectionConstant.FIELD_GROUP_CODE)
			.sql(" and cs.currTask.statusId in (?,?) ", "0300", "0410").end();
		return baseSql;
	}
	
	public void resetFieldNewFlag() {
		SQL resetHql = 
			SQL.begin()
				.sql("update CaseSum set fieldNewFlag='N', fieldFirstFlag='N' " +
						"where fieldNewFlag='Y'")
				.end();
		HibernateTemplateEx.getInstance().executeUpdate(resetHql);
	}
}
