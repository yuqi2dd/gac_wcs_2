package net.atos.wcs.app.operation.web;

import workbench.core.db.SQL;
import workbench.core.web.DaoWebAction;
import net.atos.wcs.app.operation.service.SensitiveHisHandler;

public class SensitiveHisWebAction extends DaoWebAction{

	public Object actViewList() {
		String modleType = request("modleType").stringValue();
		String operateType = request("operateType").stringValue();
		String operator = request("operator").stringValue();
		String operateTime1 = request("operateTime1").stringValue();
		String operateTime2 = request("operateTime2").stringValue();
		
		SQL sql = SensitiveHisHandler.getInstance().getViewList(modleType,operateType,operator,operateTime1,operateTime2);
		this.makePager(sql);
		this.setTransientVar("modleType", modleType);
		this.setTransientVar("operateType", operateType);
		this.setTransientVar("operator", operator);
		this.setTransientVar("operateTime1", operateTime1);
		this.setTransientVar("operateTime2", operateTime2);
		return success();
	}
}
