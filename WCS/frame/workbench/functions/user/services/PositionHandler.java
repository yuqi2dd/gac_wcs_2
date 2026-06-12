/**
 * 
 */
package workbench.functions.user.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.services.BeanLoader;
import workbench.entities.generated.UserPosition;

/**
 * @author alexng
 * 
 */
public class PositionHandler extends EntityDao {

	public static PositionHandler getInstance(){
		 if(BeanLoader.containsBean(PositionHandler.class)){
				return (PositionHandler)BeanLoader.getBean(PositionHandler.class);
		   }else{
				return new PositionHandler();
			}
	}
	public List findUsersByPosition(String positionId)
	{
		//String ql = "select position.userinfos from Position position where position.id=?";
		SQL sql=SQL.begin().sql("select position.users from Position position where position.id=?",positionId).end();
		return getHibernateTemplateEx().findByHQL(sql);
	}
	
	public List findPositionsByUser(String userId)
	{
		//update by liukaijun 2012-03-22 用户默认登陆选择权重为1的岗位，增加按照权重降序排序
		//String ql = "select user.positions from UserInfo user where user.id = ?";
		SQL sql=SQL.begin().sql("select u.position from UserPosition u where u.id.userId = ? order by u.id.positionId",userId).end();
		return getHibernateTemplateEx().findByHQL(sql);
		
	}
	
	public List findPositions(String taskTypeID){
		//String ql = "select type.positions from TaskType type where type.id = ? or type.parent.id=?";
		//return positionDAO.findByHQL(ql,new Object[]{taskTypeID,taskTypeID});
		SQL sql=SQL.begin().sql("select type.positions from TaskType type where type.id = ? ",taskTypeID)
		.sql(" or type.parent.id=?",taskTypeID)
		.end();
		return getHibernateTemplateEx().findByHQL(sql);
	}
	public List findChildPositionsByPositionId(String positionId){
		Map paras=new HashMap(1);
		paras.put("positionId",positionId);
		SQL sql=SQLMapService.getSQLClassByName("positionSetByPositionId",paras);
		
		return getJdbcTemplateEx().queryForList(sql.getText(),sql.getParamsArray(),String.class);
	}
	public static void main(String[] args){
		PositionHandler p = new PositionHandler();
		List list = new ArrayList();
		list.add("TFS01T0210");
		p.findChildUsersByConditions(list);
	}
	/**
	 * 协办任务分配 获取当前用户position下的子用户，过滤重复用户以及position类型
	 * @param positionIdList
	 * @return
	 */
	public List findChildUsersByConditions(List positionIdList){
		List userIds = new ArrayList();
		SQL hql=SQL.begin()
		.sql("select u.user.userId from UserPosition u where  u.position.phase='FI' and   u.position.positionId ")
		.in(positionIdList).end();
		List list = getHibernateTemplateEx().findByHQL(hql);
		int i,n=list.size();
		for(i=0;i<n;i++){
			String userId = (String)list.get(i);
			if(!userIds.contains(userId))
				userIds.add(userId);
		}
		return userIds;
	}
	public List findChildUsersByPositionId(List positionIdList){
		List userIds = new ArrayList();
		SQL hql=SQL.begin()
		.sql("select user from UserPosition where position ")
		.in(positionIdList).end();
		List list = getHibernateTemplateEx().findByHQL(hql);
		int i,n=list.size();
		for(i=0;i<n;i++){
			UserPosition up = (UserPosition)list.get(i);
			String userId = up.getUser().getUserId();
			userIds.add(userId);
		}
		return userIds;
	}
	public List findToBeSelectUsersByPositionId(String positionId){
		List paras=new ArrayList(1);
		paras.add(positionId);
		return this.getJdbcTemplateEx().find(SQLMapService.getSQLClassByName("getToBeSelectUserIdByPositionId",paras));
	}
	public List findPositionNamebyPositionId(List positionIdList){
		Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale)) {
			SQL sql=SQL.begin()
			.sql("select position_id as id,POSITION_NAME_EN as value from sm_position  where position_Id ")
			.in(positionIdList).end();
			return getJdbcTemplateEx().find(sql);
		}
		else {
			SQL sql=SQL.begin()
			.sql("select position_id as id,POSITION_NAME as value from sm_position  where position_Id ")
			.in(positionIdList).end();
			return getJdbcTemplateEx().find(sql);
		}
		
		
	}
	public List checkPositionUserPower(String sqlKey){
			if(sqlKey==null){
				sqlKey=WebContextLocaleUtils.postFixLocale("NoPositionWithTaskType");
			}
			String Key=WebContextLocaleUtils.postFixLocale(sqlKey);
			String sqlStr=SQLMapService.getSQLByName(Key);
			return getJdbcTemplateEx().queryForList(sqlStr);
	}
	//added by jayce 20120313
	public Map getUsersByPositions(List positionIds){
		SQL sql=SQL.begin().sql("select user_id as userId,position_id as positionId from sm_user_position  where position_Id ")
						   .in(positionIds).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		
		Map userPositionMap = new HashMap();
		for(int i=0;i<list.size();i++){
			Map map = (Map)list.get(i);			
			String userId=(String)map.get("userId");
			String posId = (String)map.get("positionId");
			if(userPositionMap.containsKey(userId)){
				((List)userPositionMap.get(userId)).add(posId);
			}else{
				List positionList = new ArrayList();
				positionList.add(posId);
				userPositionMap.put(userId, positionList);
			}
		}
		
		return userPositionMap;
	}
	
	public List findUsersByPositions(List positionIds)
	{
		//String ql = "select position.userinfos from Position position where position.id=?";
		SQL sql=SQL.begin().sql("SELECT SU.USER_ID,SU.USER_NAME_CN,SUP.POSITION_ID FROM SM_USER SU,SM_USER_POSITION SUP WHERE SU.USER_ID = SUP.USER_ID AND SUP.POSITION_ID")
		.in(positionIds).end();
		return getJdbcTemplateEx().find(sql);
	}
	//不包含当前用户
	public List findUsersByPosition(String positionId,String userId)
	{
		SQL sql=SQL.begin().sql("select distinct userposition.user,userposition.position.id from User user,UserPosition userposition where userposition.position.id=? and userposition.user.userId <>?",positionId,userId).end();
		return getHibernateTemplateEx().findByHQL(sql);
	}
	
	public List findUsersByPosition(List positionIds)
	{
		SQL sql=SQL.begin().sql("select distinct userposition.user,userposition.position.id from User user,UserPosition userposition where userposition.position.id").in(positionIds).end();
		return getHibernateTemplateEx().findByHQL(sql);
	}
}
