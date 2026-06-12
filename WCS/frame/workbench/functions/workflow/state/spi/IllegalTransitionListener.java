package workbench.functions.workflow.state.spi;

import workbench.core.services.IServiceContext;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-9
 */
public class IllegalTransitionListener extends StateTransitionListener{
	public void fireEvent(String fromState, String toState, String action, IServiceContext context) {
		if(calledOnChange && fromState.equals(toState))
			return;
		throw Exceptions.code("stateMachine.err_illegal_transition").param(fromState).param(toState).param(action);
	}
}
