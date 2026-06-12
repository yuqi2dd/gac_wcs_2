package workbench.functions.common.web;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.fieldcity.FieldCity;
import net.atos.wcs.logger.MaintainLogger;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EntityRelation;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.CodeTableWebAction;
import workbench.entities.constants.WfConstantsImpl;
import workbench.entities.generated.Org;
import workbench.entities.generated.Position;
import workbench.entities.generated.PositionTaskType;
import workbench.entities.generated.RolePosition;
import workbench.entities.generated.RolePositionId;
import workbench.entities.generated.TaskType;
import workbench.entities.generated.User;
import workbench.entities.generated.Role;
import workbench.entities.generated.UserPosition;
import workbench.entities.generated.UserPositionId;
import workbench.exceptions.global.exceptions.Exceptions;

public class PositionWebAction extends CodeTableWebAction{
		EntityDao entityDao;
		
		public Object actQueryParentPositon(){
			entityDao=getEntityDao();
			String pkValue = request(getPkField()).stripedStringValue();
			if (pkValue == null)
				throw Exceptions.code("web.err_no_pk_value_specified");
			Object entity = entityDao.getEntity(pkValue);
			if (entity == null)
				throw Exceptions.code("ds.err_missing_entity").param(
						getEntityName()).param(pkValue);
			setTransientVar(RECORD_NAME, entity);

			String relationName = request(RELATION_NAME).stripedStringValue();
			if (relationName == null)
				throw Exceptions.code("web.err_no_relation_arg");
			/*EntityRelation relation = loadDsMeta().getEntityRelation(relationName);
			if (relation == null)
				throw Exceptions.code("web.err_unknown_relation").param(
						relationName).param(getEntityName());

			String localField = relation.getLocalField();
			// GenericBean bean = wrapBean(entity);
			if (relation.isToOne()) {
				Object localFieldValue = entityDao.getPropertyValue(entity,
						localField);
				Object relatedIdValue = entityDao.getHibernateTemplateEx()
						.toEntityId(localFieldValue);
				setTransientVar("relatedIdValue", relatedIdValue);
			} else if (relation.isToMany()) {
				setTransientVar("relatedIdValue", pkValue);
			} else if (relation.isToMapping()) {
				// setTransientVar("relatedEnum",loadRelatedEnum(relation));
				setTransientVar("relatedValues", entityDao.getPropertyValue(entity,
						localField));
				setTransientVar("relatedIdValue", pkValue);
			}*/

			setTransientVar(PK_VALUE_NAME, pkValue);
			//setTransientVar(RELATION_NAME, relation);
			return success();
		}
		
		public Object actUpdate() {
			
			String positionId=request("positionId").stringValue();
			Position positionupdate=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
		    String positionName=request("positionName").stringValue();
		    try {
				new String(positionName.getBytes("ISO-8859-1"), "utf-8");
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		    String positionDesc=request("positionDesc").stringValue();
		    String assignPattern=request("assignPattern").stringValue();
		    String phase=request("phase").stringValue();
		    String region=request("region").stringValue();
		    String isOutsource=request("isOutsource").stringValue();
		    String parentPositionId = request("parentPosition").stringValue();
		    String positionNameEn = request("positionNameEn").stringValue();
		    Position rPosition = (Position) EntityManager.get(Position.class, parentPositionId);
		    positionupdate.setPositionName(positionName);
		    positionupdate.setPositionNameEn(positionNameEn);
		    positionupdate.setPositionDesc(positionDesc);
		    positionupdate.setAssignPattern(assignPattern);
		    positionupdate.setParentPosition(rPosition);
		    positionupdate.setPhase(phase);
		    positionupdate.setRegion(region);
		    positionupdate.setIsOutsource(isOutsource);
		    HibernateTemplateEx.getInstance().update(positionupdate);
		    setTransientVar("positionId", positionId);
		    return this.actViewDetail();
		}
		public Object actOrgListDetail(){
			String orgId=request("orgId").stringValue();
			Org org=(Org)HibernateTemplateEx.getInstance().get(Org.class, orgId);
			SQL sql = SQL.begin().sql("select o from Position o where o.org = ? and o.parentPosition.positionId=o.positionId",org).end();
			this.makePager(sql);
			this.setTransientVar("org", org);
			return success();
		}
		public Object actListDetail(){
			String positionId = request("positionId").stringValue();
			//String sql0 = "select o from User o where o.org = ?";
			//List<User> Olist=HibernateTemplateEx.getInstance().find(sql0, orgId);
			//String positionId="test11101 ";
			String sql0 = "from Position where positionId = ?";
			List<Position> plist=HibernateTemplateEx.getInstance().find(sql0, positionId);
			Position position=plist.get(0);
			System.out.println(plist.get(0).getPositionId());
			//Position position=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			SQL sql = SQL.begin().sql("select o from Position o where o.parentPosition.positionId = ? and o.parentPosition.positionId<>o.positionId",positionId).end();
			this.makePager(sql);
			this.setTransientVar("position", position);
			return success();
		}
		//ViewDetail
		public Object actViewDetail(){
			String positionId=request("positionId").stringValue();
			Position position=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			
			setTransientVar(PK_VALUE_NAME, positionId);
			setTransientVar(RECORD_NAME, position);
			
			SQL sql = SQL.begin().sql("select o from Position o where o.parentPosition=? and o.parentPosition<>o.positionId",positionId).end();
			List subPositionList = HibernateTemplateEx.getInstance().findByHQL(sql);
			this.setTransientVar("subPositionList", subPositionList);
			return success();
		}
		
		//PreUpdate
		public Object actPreUpdate(){
			String positionId=request("positionId").stringValue();
			Position position=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			List parentPostion = EnumLoader.getInstance().loadByName("parentPosition").getData();
			setTransientVar("position", position);
			setTransientVar("parentPostion",parentPostion);
			return this.actViewDetail();
		}
		//PreAdd
		public Object actPreAdd(){
			String orgId=request("orgId").stringValue();
			String positionId = request("positionId").stringValue();
			this.setTransientVar("orgId", orgId);
			this.setTransientVar("positionId", positionId);
			return success();
		}
		//Add
		public Object actAdd(){
			//String orgId=request("orgId").stringValue();
			final String positionId=request("positionId").stringValue();
			final String positionName=request("positionName").stringValue();
			String positionNameEn=request("positionNameEn").stringValue();
			String positionDesc=request("positionDesc").stringValue();
			String positionDescEn=request("positionDescEn").stringValue();
			String parentPositionId=request("parentPosition").stringValue();
			String assignPattern=request("assignPattern").stringValue();
			String phase=request("phase").stringValue();
			String region=request("region").stringValue();
			String isOutsource=request("isOutsource").stringValue();
			String lmDelegOrgName=request("lmDelegOrgName").stringValue();
			String lmDelegOrgPhone=request("lmDelegOrgPhone").stringValue();
			String lmDelegOrgContact=request("lmDelegOrgContact").stringValue();
			//Org org=(Org)HibernateTemplateEx.getInstance().get(Org.class, orgId);
			final Position position=new Position();
	        position.setPositionId(positionId);
	        position.setPositionName(positionName);
			position.setPositionNameEn(positionNameEn);
			position.setPositionDesc(positionDesc);
			position.setPositionDescEn(positionDescEn);
			position.setAssignPattern(assignPattern);
			position.setPhase(phase);
			position.setRegion(region);
			position.setIsOutsource(isOutsource);
			position.setLmDelegOrgName(lmDelegOrgName);
			position.setLmDelegOrgPhone(lmDelegOrgPhone);
			position.setLmDelegOrgContact(lmDelegOrgContact);
			//position.setOrg(org);
			
			Position parentposition=(Position)HibernateTemplateEx.getInstance().get(Position.class, parentPositionId);
			position.setParentPosition(parentposition);
			
			final String operator=(String)getHttpSession().getAttribute("username");

			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					HibernateTemplateEx.getInstance().save(position);
					MaintainLogger ml=new MaintainLogger(operator, MaintainLogger.POSITION);
					ml.recordNew(positionId+"("+positionName+")");
					return null;
				}
			});
			
			HibernateTemplateEx.getInstance().flush();
			HibernateTemplateEx.getInstance().clear();
			
			return this.actViewDetail();
			/*if(positionId.equals(parentPositionId))	{
				return this.actOrgListDetail();
				
			}else{
				return this.actListDetail();
				
			}*/
		}

		//Remove
		public Object actRemove(){
			String positionId=request("positionId").stringValue();
			Position position=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
			HibernateTemplateEx.getInstance().delete(position);
			return success();
		}
		
		//RemovePosition 
		public Object actRemovePosition(){
			final String operator=(String)getHttpSession().getAttribute("username");
			final String positionId=request("positionId").stringValue();
			String sql = "from Position where parentPosition = ? ";
			List<Position> positionlist= HibernateTemplateEx.getInstance().find(sql,positionId);
			//System.out.println(positionlist.size());
			if(positionlist.size()==0){//判断是否存在子岗位，如果不存在子岗位
				final Position position=(Position)HibernateTemplateEx.getInstance().get(Position.class, positionId);
				
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						String positionName=position.getPositionName();
						MaintainLogger ml=new MaintainLogger(operator, MaintainLogger.POSITION);
						ml.recordDel(positionId+"("+positionName+")");
						HibernateTemplateEx.getInstance().delete(position);
						return null;
					}
				});
				HibernateTemplateEx.getInstance().flush();
				this.setTransientVar("ajaxString", "N");
				return success();
			}
			else{//如果存在子岗位，将返回一个标识
				this.setTransientVar("ajaxString", "Y");
				return success();
			}
			
		}
		//RemoveRole
		public Object actRemoveRole(){
			String positionId=request("positionId").stringValue();
			String roleId = request("roleId").stringValue();
			RolePositionId id = new RolePositionId();
			id.setPositionId(positionId);
			id.setRoleId(roleId);
			
			RolePosition up = (RolePosition)HibernateTemplateEx.getInstance().get(RolePosition.class, id);
			
			if(up!=null){
				HibernateTemplateEx.getInstance().delete(up);
				HibernateTemplateEx.getInstance().flush();
			}
			return actViewRole();
		}

		//ViewUser 查询岗位用户权重列表
		public Object actViewUser(){
			String positionId=request("positionId").stringValue();
			Position position = (Position)this.getEntityDao().getEntity(positionId);
			this.setTransientVar("position", position);
			SQL sql=SQL.begin().sql("select sp.position_name POSNAM,su.USER_NAME_CN USERNAM,sup.power POWER,sup.USER_ID USERID " +
					"from sm_position sp,sm_user_position sup,sm_user su " +
					"where su.USER_ID=sup.user_id and sp.position_id=sup.position_id and sp.position_id=?",positionId).end();
			List<?> ups = JdbcTemplateEx.getInstance().find(sql);
			this.setTransientVar("ups", ups);
			return success();
		}
		public Object actRemoveUser(){
			String positionId=request("positionId").stringValue();
			String userId = request("userId").stringValue();
			UserPositionId id = new UserPositionId();
			id.setPositionId(positionId);
			id.setUserId(userId);
			UserPosition up = (UserPosition)HibernateTemplateEx.getInstance().get(UserPosition.class, id);
			if(up!=null){
				HibernateTemplateEx.getInstance().delete(up);
				HibernateTemplateEx.getInstance().flush();
			}
			return actViewUser();
		}

		//ViewRole
		public Object actViewRole(){
			String positionId=request("positionId").stringValue();
			Position position = (Position)this.getEntityDao().getEntity(positionId);
			this.setTransientVar("position", position);
			SQL sql = SQL.begin().sql("select o from Role o,RolePosition u where o.roleId=u.id.roleId and u.id.positionId=?",positionId).end();
			this.makePager(sql);
			return this.actViewDetail();
		}
		//ViewTaskType
		public Object actViewTaskType(){
			String positionId=request("positionId").stringValue();
			return this.actViewDetail();
		}
		//PreSetMapping
		public Object actPreSetMapping(){
			String positionId = request("positionId").stringValue();
			List<User> ret =new ArrayList();
			List<Role> retrole = new ArrayList();
//			List<TaskType> rettasktype = new ArrayList();
			Position position = (Position)this.getEntityDao().getEntity(positionId);
			SQL sql = SQL.begin().sql("select up.user_id userId,up.position_id positionId, su.user_name_cn userNameCn from sm_user_position up,sm_user su where up.user_id=su.user_id and  position_id=? order by su.user_name_cn", positionId).end();
			List models = JdbcTemplateEx.getInstance().find(sql);
			this.setTransientVar("models", models);
			this.setTransientVar("position", position);
			//User begin
			Set<User> users=position.getUsers();
			List params = new ArrayList();
			for(Iterator iter = users.iterator(); iter.hasNext();){
				User user=(User)iter.next();
				params.add(user.getUserId());
			}
			ret=HibernateTemplateEx.getInstance().find("from User order by userNameCn");
			if(params.size()==0){
			}else{
				 for(int i=0;i<params.size();i++){
					   for(int j=0;j<ret.size();j++)
					   {
						   if(ret.get(j).getUserId()==params.get(i))
							   ret.remove(ret.get(j));
					   }
				    }
			}
			//User end
			
			//Role begin
			Set<Role> roles=position.getRoles();
			List param = new ArrayList();
			for(Iterator iter = roles.iterator(); iter.hasNext();){
				Role role=(Role)iter.next();
				param.add(role.getRoleId());
			}
			retrole=HibernateTemplateEx.getInstance().find("from Role");
			if(param.size()==0){
			}else{
				 for(int i=0;i<param.size();i++){
					
					   for(int j=0;j<retrole.size();j++)
					   {
						   if(retrole.get(j).getRoleId()==param.get(i))
							   retrole.remove(retrole.get(j));
					   }
				    }
			}
			//Role end
			
			//TaskType begin
		/*	Set<TaskType> tasktypes=position.getTaskTypes();
			List paramt = new ArrayList();
			for(Iterator iter = tasktypes.iterator(); iter.hasNext();){
				TaskType tasktype=(TaskType)iter.next();
				paramt.add(tasktype.getTaskTypeId());
			}
			rettasktype=HibernateTemplateEx.getInstance().find("from TaskType");
			if(paramt.size()==0){
			}else{
				 for(int i=0;i<paramt.size();i++){
					
					   for(int j=0;j<rettasktype.size();j++)
					   {
						   if(rettasktype.get(j).getTaskTypeId()==paramt.get(i))
							   rettasktype.remove(rettasktype.get(j));
					   }
				    }
			}*/
			//TaskType end
			
			setTransientVar("userlist", ret);
			
			setTransientVar("rolelist", retrole);
//			setTransientVar("tasktypelist", rettasktype);
			return success();	
		}
		//UpdateUser
		public Object actUpdateUser(){
			String positionId=request("positionId").stringValue();
			String[] savelist=request("list1").stringArrayValue();
			//save the userPositions into map before delete them
			Map<String,UserPosition> oldUserPositionMap = new HashMap<String,UserPosition>(); 
			   Position position = (Position)this.getEntityDao().getEntity(positionId);
			   String sql0 = "from UserPosition where position = ? ";
			   List<UserPosition> flist= HibernateTemplateEx.getInstance().find(sql0,position);
			   Iterator flistit = flist.iterator();
			   while (flistit.hasNext()) 
			   {   UserPosition up1=(UserPosition) flistit.next();
			   oldUserPositionMap.put(up1.getUser().getUserId(), up1);
				   HibernateTemplateEx.getInstance().delete(up1);
			   }
		      if(savelist!= null){
		  		for(int i=0;i<savelist.length;i++){
		  			UserPosition userposition=new UserPosition();
		  			String sql = "from User where userId = ? ";
		  			List<User> userlist= HibernateTemplateEx.getInstance().find(sql,savelist[i]);
		  			UserPosition oldUserPostion = oldUserPositionMap.get(savelist[i]);
		  			if(oldUserPostion!=null)
		  			userposition.setPower(oldUserPostion.getPower());
		  			userposition.setUser(userlist.get(0));
		  			userposition.setPosition(position);
		  			HibernateTemplateEx.getInstance().save(userposition);} 
		      }
		      else{
		      }
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				setTransientVar("position", position);
			return this.actViewUser();
		}
		//预编辑岗位用户权重
		public Object actPreUpdateUserPos(){
			String positionId=request("positionId").stringValue();
			String userId=request("userId").stringValue();
			SQL sql = SQL.begin().sql("select power POWER from sm_user_position o where position_id='"+positionId+"' and user_id='"+userId+"'").end();
			Map userposMap=JdbcTemplateEx.getInstance().findFirst(sql);
			if(userposMap!=null)
				setTransientVar("power", userposMap.get("POWER"));
			setTransientVar("positionId", positionId);
			setTransientVar("userId", userId);
			return success();
		}
		//更新岗位用户权重
		public Object actUpdateUserPos(){
			String positionId=request("positionId").stringValue();
			String userId=request("userId").stringValue();
			String power=request("power").stringValue();
			UserPosition up=new UserPosition();
			String sql="update sm_user_position set power="+power+" where position_id='"+positionId+"' and user_id='"+userId+"'";
			if(power.equals(""))
					sql="update sm_user_position set power=0 where position_id='"+positionId+"' and user_id='"+userId+"'";
			JdbcTemplateEx.getInstance().update(sql);
			return actViewUser();
		}
		public Object actUpdateRole(){
			String positionId=request("positionId").stringValue();
			String[] savelist=request("list1").stringArrayValue();
			   Position position = (Position)this.getEntityDao().getEntity(positionId);
			   String sql0 = "from RolePosition where position = ? ";
			   List<RolePosition> flist= HibernateTemplateEx.getInstance().find(sql0,position);
			   Iterator flistit = flist.iterator();
			   while (flistit.hasNext()) 
			   {   
				   RolePosition up1=(RolePosition) flistit.next();
				   HibernateTemplateEx.getInstance().delete(up1);
			   }
		      if(savelist!= null){
		  		for(int i=0;i<savelist.length;i++){
		  			RolePosition roleposition=new RolePosition();
		  			RolePositionId id=new RolePositionId();
		  			String sql = "from Role where roleId = ? ";
		  			List<Role> rolelist= HibernateTemplateEx.getInstance().find(sql,savelist[i]);
		  			id.setPositionId(positionId);
		  			id.setRoleId(rolelist.get(0).getRoleId());
		  			roleposition.setId(id);
		  			roleposition.setRole(rolelist.get(0));
		  			roleposition.setPosition(position);
		  			HibernateTemplateEx.getInstance().save(roleposition);
		  			} 
		      }
		      else{
		      }
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				setTransientVar("position", position); 
			return this.actViewRole();
		}

		public Object actUpdateTaskType(){
			String positionId=request("positionId").stringValue();
			String[] savelist=request("list1").stringArrayValue();
			   Position position = (Position)this.getEntityDao().getEntity(positionId);
			   String sql0 = "from PositionTaskType where position = ? ";
			   List<PositionTaskType> flist= HibernateTemplateEx.getInstance().find(sql0,position);
			   Iterator flistit = flist.iterator();
			   while (flistit.hasNext()) 
			   {   PositionTaskType up1=(PositionTaskType) flistit.next();
				   
				   HibernateTemplateEx.getInstance().delete(up1);
			   }
		      if(savelist!= null){
		  		for(int i=0;i<savelist.length;i++){
		  			PositionTaskType positiontasktype=new PositionTaskType();
		  			String sql = "from TaskType where taskTypeId = ? ";
		  			List<TaskType> tasktypelist= HibernateTemplateEx.getInstance().find(sql,savelist[i]);
		  			positiontasktype.setTaskType(tasktypelist.get(0));
		  			positiontasktype.setPosition(position);
		  			HibernateTemplateEx.getInstance().save(positiontasktype);} 
		      }
		      else{
		      }
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
			return this.actViewDetail();
		}
		

		
		
}










