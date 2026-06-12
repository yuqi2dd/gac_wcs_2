package workbench.apps.cc.functions.cases.services;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;

/*
 * @author Xu Ning
 * @since 2006-2-24
 */

public class ObjAuthHandler extends EntityDao {


	private static final long serialVersionUID = 5124870392075349417L;

	public static ObjAuthHandler getInstance(){
    	if(BeanLoader.containsBean(ObjAuthHandler.class))
    		return (ObjAuthHandler)BeanLoader.getBean(ObjAuthHandler.class);
    	else
    		return new ObjAuthHandler();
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
