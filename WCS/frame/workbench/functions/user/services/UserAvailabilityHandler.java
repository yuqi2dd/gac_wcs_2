package workbench.functions.user.services;

import java.util.Date;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.functions.workingday.services.WorkingDayUserInfoHandler;
import workbench.utils.DateUtils;

public class UserAvailabilityHandler extends EntityDao{

	public static UserAvailabilityHandler getInstance(){
		 if(BeanLoader.containsBean(UserAvailabilityHandler.class)){
				return (UserAvailabilityHandler)BeanLoader.getBean(UserAvailabilityHandler.class);
		   }else{
				return new UserAvailabilityHandler();
			}
	}
	
	public void changeUserAvailability(String userId, boolean available){
		changeUserAvailability(Collections.singletonList(userId),available);
	}
	
	public boolean isUserAvailable(String userId){
		SQL sql = SQL.begin().sql(" select USER_ID from SM_USERINFO ")
		                     .sql(" where USER_ID = ? ",userId)
		                     .sql(" and ISAVAILABLE = 'Y' ")
		             .end();
		return getJdbcTemplate().exists(sql);
	}
	
	public int changeUserAvailability(Collection userList, boolean available){
		SQL sql = SQL.begin().sql(" update SM_USERINFO set ISAVAILABLE = ? ", available ? "Y":"N")
		                     .sql(" where USER_ID ").in(userList.toArray())
		                     .sql(" and (ISAVAILABLE is null or ISAVAILABLE = ?) ", available ? "N" : "Y")
		             .end();
		return getJdbcTemplate().update(sql);
	}
	
	public int syncUserUnAvailabilityWithWorkingDay(){
		
		WorkingDayUserInfoHandler dao = (WorkingDayUserInfoHandler)BeanLoader.getBean("workingDayUserInfoDAO");
		List userIds = dao.getUnAvailableUsers(DateUtils.getSysDate());
		if(userIds == null || userIds.isEmpty())
			userIds = null;
		
		int ret = 0;
		SQL sql = SQL.begin().sql(" update SM_USERINFO set ISAVAILABLE = ? ","Y").end();
        //  .sql(" where ISAVAILABLE = ? ", "N")
		ret += getJdbcTemplate().update(sql);	
		if(userIds != null){
			SQL s = SQL.begin().sql(" update SM_USERINFO set ISAVAILABLE = ? ","N")
					            .sql(" where USER_ID ").in(userIds.toArray())
					          //  .sql(" and ISAVAILABLE = ? ", "N")
					    .end();
		    ret += getJdbcTemplate().update(s);			
		}
		return -1;
	}
	
	public int syncUserAvailabilityWithWorkingDay(){
		WorkingDayUserInfoHandler dao = (WorkingDayUserInfoHandler)BeanLoader.getBean("workingDayUserInfoDAO");
		List userIds = dao.getAvailableUsers(DateUtils.getSysDate());
		if(userIds == null || userIds.isEmpty())
			userIds = null;
		
		int ret = 0;
		if(userIds != null){
			SQL s = SQL.begin().sql(" update SM_USERINFO set ISAVAILABLE = ? ","Y")
					           .sql(" where USER_ID ").in(userIds.toArray())
					           .end();
		    ret += getJdbcTemplate().update(s);			
		}
		return -1;
	}
}
