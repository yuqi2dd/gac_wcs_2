package workbench.functions.quartznew;

import java.util.List;

import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.WebContext;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.SystemParamId;
import workbench.functions.sys.SysParamHandler;


/*
 * @author KevinWong
 */

public class LoginControlWebAction extends DaoWebAction {
	public synchronized Object actSetFlag() {
		SystemParamId id = new SystemParamId();
		id.setParamName("LOGIN_CTL");
		SystemParam loginCtl = (SystemParam) EntityManager.get(SystemParam.class, id);
		String flag = request("flag").stringValue();
		try {
			loginCtl.setParamValue(flag);
			EntityManager.getInstance().save(loginCtl);
		} catch (Exception e) {
			logger.error("no such sysParam: LOGIN_CTL",e);
		}
		WebContext.setLoginState(new Integer(flag.trim()));
		return actGetLoginState();
	}
	
	public Object actGetLoginState() {
		int flag = WebContext.getLoginState().intValue();
		if(flag == -1)
			setTransientVar("currentState", "forbidLogin");
		else if(flag == 0)
			setTransientVar("currentState", "sysControl");
		else
			setTransientVar("currentState", "allowLogin");
		return success();
	}
	
	public Object actSetLoginControlState() {
		String flag = request("flag").stringValue();
		SystemParamId id = new SystemParamId();
		id.setParamName(ParamConstants.SYS_LOGIN_CTL);
		SystemParam loginCtl = (SystemParam) EntityManager.get(SystemParam.class, id);
		if (flag != null && flag.trim() != "") {

			try {
				loginCtl.setParamValue(flag);
				EntityManager.getInstance().save(loginCtl);
			} catch (Exception e) {
				logger.error("no such sysParam: LOGIN_CTL", e);
			}
			setTransientVar("flag", flag);
		} else {
			setTransientVar("flag", loginCtl.getParamValue());
		}
		List loginControlStatusList = EnumLoader.getInstance()
				.loadByName("loginControlStatus").getData();
		setTransientVar("loginControlStatusList", loginControlStatusList);
		return success();
	}
}


