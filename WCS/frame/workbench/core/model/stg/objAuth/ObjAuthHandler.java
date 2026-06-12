package workbench.core.model.stg.objAuth;

import java.util.List;

import org.hibernate.criterion.DetachedCriteria;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;

/*
 * @author Xu Ning
 * @since 2006-2-24
 */

public class ObjAuthHandler extends EntityDao {

	public List find(String entityClassName, DetachedCriteria criteria) {

		return getHibernateTemplate().findByCriteria(criteria);

	}
	
	public List getRecordByUser(String userId,String operation){
		SQL sql = SQL.begin()
					.sql("select * from cm_obj_auth o")
					.sql(" where o.user_Id = ?",userId)
					.sql(" and o.operation = ?",operation)
					.end();
		List result = getJdbcTemplate().queryForList(sql.getText(),sql.getParamsArray());
		return result;
	}

}
