package workbench.functions.workflow.state.spi;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.IServiceContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-9
 */
public class DebugTransitionListener extends StateTransitionListener{
	static Log logger = LogFactory.getLog(DebugTransitionListener.class);
	
	public void fireEvent(String fromState, String toState, String action, IServiceContext context) {
		logger.debug("fromState="+fromState);
	}
}

