package net.atos.wcs.task.web;

import java.util.Iterator;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.task.TaskCaseType;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.entity.task.TaskCategoryPosition;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.entities.generated.UserPosition;

public class TaskCategoryWebAction extends DaoWebAction {

	public Object actQuery(){
		/*// TODO Auto-generated method stub\
		String sql="from TaskCategory";
		List<TaskCategory> taskcategorys=HibernateTemplateEx.getInstance().find(sql);
		this.setTransientVar("taskcategorys", taskcategorys);
		return finish();*/
		return super.actQuery();
	}
	public Object actPreAdd(){
		SQL hql = SQL.begin().sql("select o from TaskCaseType o").end();
		List caseTypeList = HibernateTemplateEx.getInstance().findByHQL(hql);
		this.setTransientVar("caseTypeList", caseTypeList);
		return success();
	}
	public Object actAdd(){
		String TaskType = this.request("TaskType").stringValue();
		String hangupFlag = this.request("hangupFlag").stringValue();
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String taskCategoryNameCn = this.request("taskCategoryNameCn").stringValue();
		String taskCategoryNameEn = this.request("taskCategoryNameEn").stringValue();
		String isSysCategory = this.request("isSysCategory").stringValue();
		String hand = this.request("hand").stringValue();
		String assignMethod = this.request("assignMethod").stringValue();
		String assignStrategy = this.request("assignStrategy").stringValue();
		TaskCategory taskCategory = new TaskCategory();
		taskCategory.setCaseTypeId(TaskType);
		taskCategory.setHangupFlag(hangupFlag);
		taskCategory.setTaskCategoryId(taskCategoryId);
		taskCategory.setTaskCategoryNameCn(taskCategoryNameCn);
		taskCategory.setTaskCategoryNameEn(taskCategoryNameEn);
		taskCategory.setIsSysCategory(isSysCategory);
		taskCategory.setHand(hand);
		taskCategory.setAssignMethod(assignMethod);
		taskCategory.setAssignStrategy(assignStrategy);
		HibernateTemplateEx.getInstance().save(taskCategory);
		HibernateTemplateEx.getInstance().flush();
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, TaskType);
		this.setTransientVar("taskCategory", taskCategory);
		this.setTransientVar("caseType", caseType);
		
		this.setTransientVar("redirect", "base/taskcategory/taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query");
		return success();
	}
	
	public Object actPreUpdate(){
		SQL hql = SQL.begin().sql("select o from TaskCaseType o").end();
		List caseTypeList = HibernateTemplateEx.getInstance().findByHQL(hql);
		this.setTransientVar("caseTypeList", caseTypeList);
		
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		
		this.setTransientVar("taskCategory", taskCategory);
		return actViewDetail();
	}
	
	public Object actUpdate(){
		String caseTypeId = this.request("caseTypeId").stringValue();
		String hangupFlag = this.request("hangupFlag").stringValue();
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String taskCategoryNameCn = this.request("taskCategoryNameCn").stringValue();
		String taskCategoryNameEn = this.request("taskCategoryNameEn").stringValue();
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		taskCategory.setHangupFlag(hangupFlag);
		taskCategory.setTaskCategoryId(taskCategoryId);
		taskCategory.setTaskCategoryNameCn(taskCategoryNameCn);
		taskCategory.setTaskCategoryNameEn(taskCategoryNameEn);
		taskCategory.setCaseTypeId(caseTypeId);
		//taskCategory.setAssignMethod(this.request("assignMethod").stringValue());
		taskCategory.setAssignStrategy(this.request("assignStrategy").stringValue());
		String hand = this.request("hand").stringValue();
		//if(!hand.equals(""))
		taskCategory.setHand(this.request("hand").stringValue());
		
		HibernateTemplateEx.getInstance().update(taskCategory);
		HibernateTemplateEx.getInstance().flush();
		
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, caseTypeId);
		this.setTransientVar("taskCategory", taskCategory);
		this.setTransientVar("caseType", caseType);
		
		return success();
	}
	
	public Object actViewDetail(){
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		
		TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		TaskCaseType caseType = (TaskCaseType)HibernateTemplateEx.getInstance().get(TaskCaseType.class, taskCategory.getCaseTypeId());
		this.setTransientVar("taskCategory", taskCategory);
		this.setTransientVar("caseType", caseType);
		
		return success();
	}
	
	public Object actViewPosition(){
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		SQL sql = SQL.begin().sql("select p from Position p,TaskCategoryPosition o where p.positionId=o.id.positionId and o.id.taskCategoryId=?",taskCategoryId).end();
		
		List positionList = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("positionList", positionList);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		return success();
	}
	
	public Object actPreSetMapping(){
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		
		SQL sql = SQL.begin().sql("select p from Position p,TaskCategoryPosition o where p.positionId=o.id.positionId and o.id.taskCategoryId=?",taskCategoryId).end();
		List exitsPositionList = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("exitsPositionList", exitsPositionList);
		this.setTransientVar("taskCategoryId", taskCategoryId);
		
		SQL sql2 = SQL.begin().sql("select p from Position p where not exists(select 1 from TaskCategoryPosition o where p.positionId = o.id.positionId and o.id.taskCategoryId=?)",taskCategoryId).end();
		List notExistsPosition = HibernateTemplateEx.getInstance().findByHQL(sql2);
		this.setTransientVar("notExistsPosition", notExistsPosition);
		return success();
	}
		
	public Object actUpdatePosition(){
		final String taskCategoryId = this.request("taskCategoryId").stringValue();
		this.setTransientVar("taskCategoryId", taskCategoryId);
		
		final String[] savelist=request("list1").stringArrayValue();
		String sql0 = "from TaskCategoryPosition where id.taskCategoryId = ? ";
		final List flist= HibernateTemplateEx.getInstance().find(sql0,taskCategoryId);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator it=flist.iterator();it.hasNext();){
					HibernateTemplateEx.getInstance().delete(it.next());
				}
				if (savelist != null) {
					for (int i = 0; i < savelist.length; i++) {
						TaskCategoryPosition catP = new TaskCategoryPosition(savelist[i],taskCategoryId);
						
						HibernateTemplateEx.getInstance().save(catP);
					}
				} 
				return null;
			}
		});
		
		return actViewPosition();
	}
	public Object actRemove(){
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		TaskCategory taskCategory=(TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
		HibernateTemplateEx.getInstance().delete(taskCategory);
		HibernateTemplateEx.getInstance().flush();
		return actQuery();
	}
}
