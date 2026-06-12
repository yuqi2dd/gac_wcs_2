package workbench.functions.workflow.state;

import workbench.core.services.IServiceContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IStateTransitionListener {
	/**
	 * pattern for transition from state
	 * @return
	 */
	public String getFrom();
	
	/**
	 * pattern for transition to state
	 * @return
	 */
	public String getTo();
	
	/**
	 * pattern for transition action
	 * @return
	 */
	public String getAction();
	
	boolean isCalledOnChange();
	
	public boolean match(String fromState, String toState, String action);

	public void fireEvent(String fromState, String toState, String action, IServiceContext context);
}