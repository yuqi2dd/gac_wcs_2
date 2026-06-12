package net.atos.wcs.task.runtime.newcase;

import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.runtime.ITaskRule;
import net.atos.wcs.task.runtime.TaskCommand;

public class StepUniqueTaskRule implements ITaskRule{

	public void execute(TaskCommand command) {
		
		SQL sql = SQL.begin().sql("select task.task_id TASKID,ccs.sme_flag SMEFLAG ,cate.case_type_id CASETYPEID,task.task_category_Id TASKCATEGORYID from th_ru_task task,cm_case_sum ccs, th_task_category cate where task.task_category_id=cate.task_category_id and task.case_id=?",command.getCaseId())
			.sql(" and ccs.case_id = task.case_id and task.closed_time is null")
			.sql(" and cate.case_type_id in(select case_type_id from th_task_category where task_category_id=?)",command.getTargetTaskCategory().getTaskCategoryId()).end();
		
		List taskList = JdbcTemplateEx.getInstance().find(sql);
		
		if(taskList != null && taskList.size() >0){
			Map m = (Map)taskList.get(0);
			String smeFlag = m.get("SMEFLAG").toString();
			String caseTypeId = m.get("CASETYPEID").toString();
			String TASKCATEGORYID =  m.get("TASKCATEGORYID").toString();
			if("Y".equals(smeFlag)&&TaskConstant.CASE_TYPE_OUTSRC.equals(caseTypeId)&&taskList.size()==1&&!TASKCATEGORYID.equals(command.getTargetTaskCategory().getTaskCategoryId())){
				return ;
			}
			throw Exceptions.code("UNIQUE_TASK_CHECK_FAILED").param(m.get("TASKID").toString());
		}
	}
	
}
