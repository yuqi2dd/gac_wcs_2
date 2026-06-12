package workbench.apps.css.user.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.functions.user.services.PositionHandler;

public class UserWorkStatusWebAction extends DaoWebAction {
	
	public Object actPreEditWorkStatus(){
		EnumMeta workStautsEnum = EnumLoader.getInstance().loadByName("workStatusList");
		String positionId = getPositionId();
		List<String> sonlist=PositionHandler.getInstance().findChildPositionsByPositionId(positionId);
		
		SQL sql = SQL.begin().sql("select distinct sp.user_id as userId, su.work_status as workStatus from SM_USER_POSITION sp, sm_user su ")
							 .sql(" where sp.position_id").in(sonlist)
							 .sql(" and sp.user_id=su.user_id order by sp.user_id").end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		
		for(int i=0;i<list.size();i++){
			Map map = (Map)list.get(i);
			String workStatus = (String)map.get("workStatus");	
			String workStatusDesc = workStautsEnum.getItemValue(workStatus);
			map.put("workStatus", workStatusDesc);	
		}
		
		setTransientVar("workStatusList", workStautsEnum.getData());	
		setTransientVar("userList", list);		
		
		return success();
	}

	public Object actEditWorkStatus(){
		String userId=request("user").stringValue();
		String workStatus = request("workStatus").stringValue();
		if(userId!=null && !"".equals(userId)){
			userId=userId.trim();
			User user = (User)EntityManager.get(User.class,userId);
			user.setWorkStauts(workStatus);

			EntityManager.getInstance().saveOrUpdate(user);
			HibernateTemplateEx.getInstance().flushSession();
		}

		this.actPreEditWorkStatus();
		return success();
	}
}
