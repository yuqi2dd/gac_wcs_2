package net.atos.wcs.categoryposition.web;

import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.fieldcity.FieldCity;
import net.atos.wcs.entity.fieldcity.FieldCityId;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entity.task.TaskCategoryPosition;
import net.atos.wcs.entity.task.TaskCategoryPositionId;

import workbench.apps.css.entities.generated.CityInfo;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class CategoryPositionWebAction extends DaoWebAction{
	public Object actQueryCategory(){
		SQL sql=new SQL("select task_category_id TID,task_category_name_cn TNAME from th_task_category");
		List<?> categorylist = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("categorylist", categorylist);
		return success();
	}
	public Object actQuery(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		SQL sql = SQL.begin().sql("select o,t.taskCategoryNameCn, p.positionName from TaskCategoryPosition o, TaskCategory t, Position p where o.id.taskCategoryId=t.taskCategoryId")
			.sql(" and o.id.positionId=p.positionId and o.id.taskCategoryId=?",taskCategoryId)
			.end();
		List<TaskCategoryPosition> tcps = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("tcps", tcps);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return success();
	}
	public Object actPreAdd(){
		String taskCategoryId=request("taskCategoryId").stringValue();
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		this.setTransientVar("taskCategory", taskCategory);
		String sqlStr ="select p from Position p where p.positionId not in ( select o.id.positionId from TaskCategoryPosition o where o.id.taskCategoryId=?)";
		SQL sql = SQL.begin().sql(sqlStr, taskCategoryId).end();
		List<?> plist=HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("plist", plist);
		return actQuery();
	}
	public Object actAdd(){
		String taskCategoryId=request("taskCategoryId").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		String sql2="from TaskCategory where taskCategoryId=?";
		List<TaskCategory> taskCategorys=HibernateTemplateEx.getInstance().find(sql2, taskCategoryId);
		TaskCategory taskCategory=new TaskCategory();
		if(taskCategorys.size()==1){
			taskCategory=taskCategorys.get(0);
		}
		TaskCategoryPosition tcp=new TaskCategoryPosition();
		TaskCategoryPositionId tcpi=new TaskCategoryPositionId();
		tcpi.setTaskCategoryId(taskCategoryId);
		tcpi.setPositionId(positionId);
		tcp.setId(tcpi);
		tcp.setPower(power);
		HibernateTemplateEx.getInstance().save(tcp);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	public Object actRemove(){
		String positionId=request("positionId").stringValue();
		String taskCategoryId=request("taskCategoryId").stringValue();
		String sql="delete th_task_category_position where position_id='"+positionId+"' and task_category_id='"+taskCategoryId+"'";
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return actQuery();
	}
	public Object actView(){
		String positionId=request("positionId").stringValue();
		String taskCategoryId=request("taskCategoryId").stringValue();
		
		SQL sql = SQL.begin().sql("select o,t.taskCategoryNameCn, p.positionName from TaskCategoryPosition o, TaskCategory t, Position p where o.id.taskCategoryId=t.taskCategoryId")
			.sql(" and o.id.positionId=p.positionId and o.id.taskCategoryId=?",taskCategoryId)
			.sql(" and o.id.positionId=?", positionId)
			.end();
		List<?> tcps = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(tcps.size()==1){
			this.setTransientVar("tcp", tcps.get(0));
		}
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return success();
	}
	public Object actUpdate(){
		String taskCategoryId=request("taskCategoryId").stringValue();
		int power=request("power").intValue();
		String positionId=request("positionId").stringValue();
		final String sql="update th_task_category_position o set o.power='"+power+"' where o.position_id='"+positionId+"' and o.task_Category_Id='"+taskCategoryId+"'";
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				JdbcTemplateEx.getInstance().update(sql);
				return null;
			}
		});
		
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return actQuery();
	}
	//新增队列岗位时，需要验证队列ID与岗位ID是否已经被存在
	public Object actCheckPositionId(){
		//判断数据是否存在，如果不存在为N,存在为Y。
		String checkResult="N";
		String positionId=request("positionId").stringValue();
		String taskCategoryId=request("taskCategoryId").stringValue();
		SQL sql2 = SQL.begin().sql("select * from th_task_category_position where position_id='"+positionId+"' and task_category_id='"+taskCategoryId+"'").end();
		List<TaskCategoryPosition> tcps = JdbcTemplateEx.getInstance().find(sql2);
		if(tcps.size()>=1){
			checkResult="Y";
		}
		this.setTransientVar("ajaxString",checkResult);
		return finish();
	}
	
}
