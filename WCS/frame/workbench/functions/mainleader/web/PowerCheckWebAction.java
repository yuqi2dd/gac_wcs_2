package workbench.functions.mainleader.web;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.layout.CardLayout;
import workbench.core.model.view.Pager;
import workbench.core.web.CodeTableWebAction;
import workbench.functions.user.services.PositionHandler;

public class PowerCheckWebAction extends CodeTableWebAction{
	public Object actCheckPositionUserPower(){
		String checkName=request("checkName").stringValue("NoPositionWithTaskType");
		setTransientVar("resultList",PositionHandler.getInstance().checkPositionUserPower(checkName));
		setTransientVar("checkName",checkName);
		return success();
	}
}
