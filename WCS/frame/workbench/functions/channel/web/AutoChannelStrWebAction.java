package workbench.functions.channel.web;

import workbench.core.model.view.Pager;
import workbench.core.web.CodeTableWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

public class AutoChannelStrWebAction extends CodeTableWebAction{
 public Object actAdd(){
	 super.actAdd();
	// super.actViewDetail();
	 
	    String pkValue = requestPkValue();
		Object entity = request(RECORD_NAME);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}


		syncItemPos();
	 return success();
 }
 public Object actRemove(){
	 super.actRemove();
	
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		
	 return success();
 }
 public Object actUpdate(){
	 super.actUpdate();
	  String pkValue = requestPkValue();
		Object entity = request(RECORD_NAME);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}

		

		syncItemPos();
		return success();
 }
}
