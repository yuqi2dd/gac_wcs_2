package workbench.apps.cc.functions.cases.services;

import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;

public class CollectionCaseFieldHandler extends EntityDao {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1262775340454911322L;

	public static CollectionCaseFieldHandler getInstance(){
		if(BeanLoader.containsBean(CollectionCaseFieldHandler.class))
			return (CollectionCaseFieldHandler)BeanLoader.getBean(CollectionCaseFieldHandler.class);
		else
			return new CollectionCaseFieldHandler();
	}

	public List findFieldByTemplate(String caseId,String schemaTypeId,String caseTypeId) {
		String sqlstr=null;
		SQL sql=null;
		if(caseTypeId!=null){
			sqlstr="select ITEM.FIELD_ITEM_ID as id,ITEM.FIELD_DESC as desc,ITEM.FIELD_TYPE as type,ITEM.FIELD_NAME AS name"
				+ " from CM_CASE_FIELD_ITEM AS ITEM, CM_CASE_FIELD_SCHEMA AS SCH,CM_SCHEMA AS SCHE"
				+ " where SCHE.SCHEMA_TYPE_ID=? AND ITEM.FIELD_ITEM_ID=SCH.FIELD_ITEM_ID "
				+ "AND SCHE.SCHEMA_ID=SCH.SCHEMA_ID AND SCHE.CASE_TYPE_ID=?";	
			sql=SQL.begin().sql(sqlstr,schemaTypeId,caseTypeId).end();
		}
		else{
			sqlstr="select ITEM.FIELD_ITEM_ID as id,ITEM.FIELD_DESC as desc,ITEM.FIELD_TYPE as type,TEM.FIELD_NAME AS name"
				+ " from CM_CASE_FIELD_ITEM AS ITEM, CM_CASE_FIELD_SCHEMA AS SCH,CM_SCHEMA AS SCHE"
				+ " where SCHE.SCHEMA_TYPE_ID=? AND ITEM.FIELD_ITEM_ID=SCH.FIELD_ITEM_ID "
				+ "AND SCHE.SCHEMA_ID=SCH.SCHEMA_ID AND SCHE.CASE_TYPE_ID=(SELECT CASE_TYPE_ID FROM CM_CASE WHERE CASE_ID=?)";
			sql=SQL.begin().sql(sqlstr,schemaTypeId,caseTypeId).end(); 
		}
		return this.getJdbcTemplateEx().find(sql);
//		SQL sql = SQL
//		.begin()
//		.sql(
//		"select fti.FIELD_ITEM_ID as id , fti.field_name as name, fti.field_type as type from cm_case  c,cm_case_type  ct,CM_CASE_FIELD_ITEM  ft, CM_CASE_FIELD_ITEM fti")
//		.sql(
//		" where c.case_type_id = ct.case_type_id and ct.field_template_id = ft.field_template_id and ft.field_template_id = fti.field_template_id ")
//		.sql("and case_id = ?", caseId).sql(
//		" and fti.field_name not in").subquery(
//		findExistField(caseId))
//		.sql(" order by fti.FIELD_ITEM_ID asc")
//		.end();
//		List list = getJdbcTemplate().queryForList(sql.getText(),
//		sql.getParamsArray());
//		return list;
	}

	public SQL findExistField(String caseId) {
		return SQL.begin().sql(
		"select FIELD_NAME as name from CM_CASE_FIELD ").sql(
				"where CASE_ID = ?", caseId).end();

	}

	public String findFieldType(String fieldName) {
		String value = new String();
		SQL sql = SQL.begin().sql(
		"select FIELD_TYPE from CM_CASE_FIELD_ITEM").sql(
				" where FIELD_NAME = ?", fieldName).end();
		Map map = getJdbcTemplate().findFirst(sql);
		value = (String) map.get("FIELD_TYPE");
		if(value==null)
			value="";
		return value;
	}

	public List getFieldByCase(String caseId) {
		SQL sql = SQL
				.begin()
				.sql(
						"select FIELD_ENTITY_ID as ID,FIELD_NAME as NAME,FIELD_VALUE AS VALUE,FIELD_DESC AS DESC from CM_CASE_FIELD  ")
				.sql(" where CASE_ID = ?", caseId).end();
		List list = getJdbcTemplate().queryForList(sql.getText(),
				sql.getParamsArray());
		return list;

	}

}