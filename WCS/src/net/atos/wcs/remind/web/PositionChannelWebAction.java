package net.atos.wcs.remind.web;

import workbench.core.db.SQL;
import workbench.core.web.DaoWebAction;

public class PositionChannelWebAction extends DaoWebAction {
	
	public Object actQuery() {
		String sql = "SELECT PC.QUE_SEQ AS queSeq,PO.POSITION_NAME AS positionId,decode(PC.CHANNEL,0,'提醒队列',1,'短信','') as channel,PC.ISVALID AS isvalid from CT_POSITION_CHANNEL pc LEFT JOIN SM_POSITION po ON pc.POSITION_ID = PO.POSITION_ID";
		
		SQL sqlStr = SQL.begin().sql(sql).end();

		this.makePager_SQL(sqlStr);

		this.loadDsMeta();
		return finish();
	}
}
