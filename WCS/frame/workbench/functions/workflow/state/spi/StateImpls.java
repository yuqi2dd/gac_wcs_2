package workbench.functions.workflow.state.spi;

import java.util.HashMap;
import java.util.Map;

import workbench.core.services.IServiceCall;
import workbench.core.services.IServiceContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StateImpls {
	public static Object invoke(IServiceCall call, String fromState, String toState,String action, IServiceContext context){
		if(call == null)
			return null;
		Map args = new HashMap();
		args.put(StateConstants.FROM_STATE_NAME,fromState);
		args.put(StateConstants.TO_STATE_NAME,toState);
		args.put(StateConstants.ACTION_NAME,action);
		return call.invoke(args,context);
	}
}
