package workbench.functions.workflow.state;

import java.util.Collection;
import java.util.List;

import workbench.core.services.IServiceContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IStateMachine {
	public IState getDefaultState();
	
	public Collection getStates();
	
	public IState getState(String stateId);
	
	public List getTransitions();
	
	/**
	 * @param fromState
	 * @param action
	 * @param context
	 * @return toState
	 */
	public String transition(String fromState, String targetState, String action, IServiceContext context);
}
