package net.atos.wcs.template;

import java.util.List;

import net.atos.wcs.entity.task.TaskCategory;
import workbench.app.cc.entities.generated.TmpTaskTypeAuth;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.CodeTableWebAction;
import workbench.entities.generated.ContentTemplate;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * 
 * 渠道模板权限管理
 */
public class TmpTaskTypeAuthWebAction extends CodeTableWebAction {
	public Object actAddTMP() {
		String taskCategoryId = request("taskCategoryId").stringValue();
		String contentTemplateId = request("contentTemplateId").stringValue();
		
		SQL sql= SQL.begin().sql("from TmpTaskTypeAuth ttta where ttta.taskCategoryId=? and ttta.contentTemplateId =?",taskCategoryId,contentTemplateId).end();
		
		TmpTaskTypeAuth tmpTaskTypeAuthCheck =  (TmpTaskTypeAuth) HibernateTemplateEx.getInstance().findOneByHql(sql);
		if(tmpTaskTypeAuthCheck != null){
			throw Exceptions.code("任务队列名称与模板类型对应组已存在！");
		}
		
		Object obj = super.addAndReturn();
		if (obj instanceof TmpTaskTypeAuth) {
			TmpTaskTypeAuth newlyAdding = (TmpTaskTypeAuth) obj;
			setTransientVar(PK_VALUE_NAME, newlyAdding.getId());
			
			TmpTaskTypeAuth tmpTaskTypeAuth = (TmpTaskTypeAuth) HibernateTemplateEx.getInstance()
					.get(TmpTaskTypeAuth.class, newlyAdding.getId());
			
			ContentTemplate contentTemplate= (ContentTemplate) HibernateTemplateEx.getInstance()
					.get(ContentTemplate.class, tmpTaskTypeAuth.getContentTemplateId());
			
			TaskCategory taskCategory= (TaskCategory) HibernateTemplateEx.getInstance()
					.get(TaskCategory.class, tmpTaskTypeAuth.getTaskCategoryId());
			
			tmpTaskTypeAuth.setContentTemplate(contentTemplate);
			tmpTaskTypeAuth.setTaskCategory(taskCategory);
			
			setTransientVar(RECORD_NAME, tmpTaskTypeAuth);
			
		}
		return super.success();
	}
	
	public Object actCheck(){
		String taskCategoryId = request("taskCategoryId").stringValue();
		String contentTypeId = request("contentTypeId").stringValue();
		
		SQL sql= SQL.begin().sql("from TmpTaskTypeAuth ttta where ttta.taskCategoryId=? and ttta.contentTemplateId =?",taskCategoryId,contentTypeId).end();
		
		TmpTaskTypeAuth tmpTaskTypeAuth =  (TmpTaskTypeAuth) HibernateTemplateEx.getInstance().findOneBySql(sql);
		if(tmpTaskTypeAuth != null){
			String json = "[{result:'failure'}]";
			this.setTransientVar("ajaxString", json);
		}else{
			String json = "[{result:'success'}]";
			this.setTransientVar("ajaxString", json);
		}
		
		return finish();
	}
}
