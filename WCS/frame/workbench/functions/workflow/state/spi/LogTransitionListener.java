package workbench.functions.workflow.state.spi;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.IServiceContext;


/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class LogTransitionListener extends StateTransitionListener{
	static Log logger = LogFactory.getLog(LogTransitionListener.class);
	public void fireEvent(String fromState, String toState, String action, IServiceContext context) {
		if(calledOnChange && fromState.equals(toState))
			return;
		if(logger.isInfoEnabled())
			logger.info("state transition : fromState="+fromState+",toState="+toState+",action="+action+",context="+context);	
	}
}
