package workbench.functions.mainleader.web;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.CodeTableWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.entities.generated.UserPosition;
import workbench.entities.generated.UserPositionId;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.user.services.PositionHandler;

public class UserTaskTypeForTaskWebAction extends CodeTableWebAction{
	public Object actQuery() {
		
		boolean noRequery = request("noRequery").booleanValue(false);
		String orderbyField=request("orderbyField").stringValue();
	
		if (noRequery) {
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		}
	     
		String sql="select up,ptt from UserPosition up,PositionTaskType ptt where up.id.positionId=ptt.id.positionId";	
		
		//String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
		
		String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
		if(queryValue==null){
			queryValue=getPositionId();
		}
		List positionIdList=PositionHandler.getInstance().findChildPositionsByPositionId(queryValue);
		SQL cond=SQL.begin().sql(sql).sql(" and up.id.positionId ").in(positionIdList).end();
		
		/**
		 * 宋超群 2008 12 10
		 * 查询功能的代码
		 */
		HttpServletRequest request1 = getRequest();
		String keyWord=request1.getParameter("keyWord");
		
		if(keyWord!=null){
			String selectField;
			keyWord = request("keyWord").stripedStringValue();
			selectField=request("selectField").stripedStringValue();
			
			if(queryValue==null){
				queryValue=getPositionId();
			}
			cond=SQL.begin().sql(sql).sql(" and up.id.positionId ").in(positionIdList)
			.sql(" and up.id.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
			
			if(selectField.equals("userNameCn")){
				cond=SQL.begin().sql(sql)
				.sql(" and up.user.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
				System.out.println("cont="+cond.getText());
			}
			if(selectField.equals("positionName")){
				cond=SQL.begin().sql(sql).sql(" and up.id.positionId ").in(positionIdList)
				.sql(" and up.position.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
				
			}
			if(selectField.equals("taskTypeId")){
				cond=SQL.begin().sql(sql).sql(" and up.id.positionId ").in(positionIdList)
				.sql(" and ptt.id.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
				
			}
			if(selectField.equals("taskTypeName")){
				cond=SQL.begin().sql(sql).sql(" and up.id.positionId ").in(positionIdList)
				.sql(" and ptt.taskType.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
				
			}
		}
		
		/**
		 * 结束
		 */
		SQL orderby=null;
		
		if("userId".equals(orderbyField)){
			orderby=SQL.begin().sql(" order by up.id."+orderbyField).end();
		}else if("positionId".equals(orderbyField)){
			orderby=SQL.begin().sql(" order by up.id."+orderbyField).end();
		}else if("taskTypeId".equals(orderbyField)){
			orderby=SQL.begin().sql(" order by ptt.id."+orderbyField).end();
		}
		
			if(orderby!=null)	
				cond=cond.extend(orderby);
		
		makePager(cond);
		return success();
	}
	/*public Object actViewDetail() {
		String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
	    
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		UserPosition entity=(UserPosition)EntityManager.get(UserPosition.class,pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		setTransientVar(PK_VALUE_NAME,pkValue);
		setTransientVar(RECORD_NAME, entity);

		syncItemPos();
		return success();
	}*/
	public Object actViewDetailSpecial() {
		String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
	    
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		UserPosition entity=(UserPosition)EntityManager.get(UserPosition.class,pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		setTransientVar(PK_VALUE_NAME,pkValue);
		setTransientVar(RECORD_NAME, entity);

		syncItemPos();
		return success();
	}
	public Object actPreAdd(){
		String positionId=request("_positionId").stringValue();
		if(positionId==null){
			positionId=getPositionId();
		}
        List positionList=PositionHandler.getInstance().findChildPositionsByPositionId(positionId);
		setTransientVar("positionList",PositionHandler.getInstance().findPositionNamebyPositionId(positionList));
		setTransientVar("userList",PositionHandler.getInstance().findToBeSelectUsersByPositionId(getPositionId()));
		
		return success();
	}
    public Object actAdd(){
    	String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		String power=request("power").stringValue();
		UserPosition entity=new UserPosition();
		entity.setId(pkValue);
		entity.setPower(Integer.valueOf(power));
		entity.setUser((User)EntityManager.get(User.class,userId));
		entity.setPosition((Position)EntityManager.get(Position.class,positionId));
		EntityManager.getInstance().save(entity);
		setTransientVar("_positionId",positionId);
		setTransientVar("_userId",userId);
	
		setTransientVar(PK_VALUE_NAME,pkValue);
		setTransientVar(RECORD_NAME, entity);
	
		//this.setPropertyUsingRequestParams(loadDsMeta().getAddableFieldNames(),entity);
		return success();
//	
//		UserPositionId pkValue=new UserPositionId(userId,positionId);
//		UserPosition entity=(UserPosition)EntityManager.get(UserPosition.class,pkValue);
    }
    /*public Object actRemove(){
    	String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		UserPosition entity=(UserPosition)EntityManager.get(UserPosition.class,pkValue);
		EntityManager.getInstance().delete(entity);
		
		Pager pager = getPager();
		if (pager != null) {
			pager.refresh();
			return finish();
		}
		return success();
    }*/
    public Object actRemoveSpecial(){
    	String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		UserPosition entity=(UserPosition)EntityManager.get(UserPosition.class,pkValue);
		EntityManager.getInstance().delete(entity);
		
		Pager pager = getPager();
		if (pager != null) {
			pager.refresh();
			return finish();
		}
		return success();
    }
  /*  public Object actUpdate(){
    	String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		String power=request("power").stringValue();
		UserPosition entity=new UserPosition();
		entity.setId(pkValue);
		entity.setPower(Integer.valueOf(power));
		EntityManager.getInstance().saveOrUpdate(entity);
		return success();
    }*/
   public Object actPreUpdate(){
    	String positionId=request("_positionId").stringValue();
		String userId=request("_userId").stringValue();
		UserPositionId pkValue=new UserPositionId(userId,positionId);
		setTransientVar(RECORD_NAME, EntityManager.get(UserPosition.class,pkValue));
		setTransientVar(PK_VALUE_NAME, pkValue);
		syncItemPos();
		return success();
    }

}
