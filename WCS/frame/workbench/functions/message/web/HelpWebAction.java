package workbench.functions.message.web;

import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.SystemParam;
import workbench.functions.sys.SysParamHandler;

public class HelpWebAction extends DaoWebAction {
	
	public Object actGetManualUrl() {
		SystemParam para = SysParamHandler.getInstance().getParam(ParamConstants.USER_MANUAL_URL);
		String paraValue = "";
		if (para != null) {
			paraValue = para.getParamValue();
		}
		setTransientVar("para", paraValue);
		return success();
	}
	
}
