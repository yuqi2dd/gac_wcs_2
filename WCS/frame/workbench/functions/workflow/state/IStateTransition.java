package workbench.functions.workflow.state;

import workbench.core.services.IServiceContext;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IStateTransition {
	public String getFrom();
	public String getAction();
	public String getTo();
	
	public boolean match(String fromState, String action);
	
	/**
	 * @param from
	 * @param action
	 * @return toState
	 */
	public String trigger(String fromState, String action, IServiceContext context);
}
