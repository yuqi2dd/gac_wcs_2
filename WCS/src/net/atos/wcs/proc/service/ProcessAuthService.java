package net.atos.wcs.proc.service;

import java.util.List;

import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.proc.service.auth.IProcessAuth;
import workbench.core.services.BeanLoader;


public class ProcessAuthService {
	private static ProcessAuthService _inst;
	private static Object _obj = new Object();
	
	public static ProcessAuthService getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new ProcessAuthService();
			}
		}
		return _inst;
	}
	
	public List getAuth(String authType, String procInstId,NodeDef node, String currentUser){
		IProcessAuth authService = (IProcessAuth)BeanLoader.getBean(authType);
		return authService.getAuthList(node, procInstId, currentUser);
	}
}
