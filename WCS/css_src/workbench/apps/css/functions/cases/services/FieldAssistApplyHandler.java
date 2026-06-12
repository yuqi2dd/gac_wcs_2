package workbench.apps.css.functions.cases.services;

import java.util.List;

import workbench.apps.css.functions.field.service.FieldCollectionConstant;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.ChannelConstants;


public class FieldAssistApplyHandler {
	private static Object obj = new Object();
	private static FieldAssistApplyHandler _instance=null;

	public static FieldAssistApplyHandler getInstance(){
		if(_instance == null){
			synchronized (obj) {
				if(_instance == null)
					_instance = new FieldAssistApplyHandler();
			}
		}
		return _instance;
	}
	
	public boolean checkBeforeApply(String caseId){
		if(caseId == null)
			return true;
		else{
			SQL sql = SQL.begin().sql("select 1 from cm_assist_task cat")
			        .sql(" where cat.case_id=?",caseId)
			        .sql(" and cat.status=?",FieldCollectionConstant.FIELD_ASSIST_TASK_STATUS_ACTIVE)
			        .sql(" union")
			        .sql(" select 1 from cm_action_approval cal,cm_action_apply cay where cal.ACTION_APPLY_ID=cay.ACTION_APPLY_ID and cal.approval_userid is not null")
			        .sql(" and cay.case_id=?",caseId)
			        .sql(" and cal.APPROVAL_STATE=?",ChannelConstants.VAR_CHANNELAPPROVAL_APPLY)
			        .end();
			
			 List result = JdbcTemplateEx.getInstance().find(sql);
			 if(result.size()>0)
				 return false;
			 else
				 return true;
		}
	}
}
