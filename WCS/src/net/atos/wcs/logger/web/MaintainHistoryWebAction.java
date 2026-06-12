package net.atos.wcs.logger.web;

import workbench.core.db.SQL;
import workbench.core.web.DaoWebAction;

public class MaintainHistoryWebAction extends DaoWebAction{
	
	public Object actViewList() {
		SQL sql = SQL.begin().sql("select o from MaintainHistory o order by o.operateTime desc").end();
		this.makePager(sql);
		
		return success();
	}
}
