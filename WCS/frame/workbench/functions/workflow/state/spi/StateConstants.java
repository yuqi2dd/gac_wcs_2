package workbench.functions.workflow.state.spi;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface StateConstants {
	String STATE_MACHINE_NAME = "state-machine";
	String STATES_NAME = "states";
	String STATE_NAME = "state";
	
	String ID_NAME = "id";
	String NAME_NAME = "name";
	String DESCRIPTION_NAME = "description";
	
	String DEFAULT_NAME = "default";
	
	String TRANSITIONS_NAME = "transitions";
	String TRANSITION_NAME = "transition";
	
	String FROM_NAME = "from";
	String TO_NAME = "to";
	String ACTION_NAME = "action";
	String CLASS_NAME = "class";
	
	String LISTENERS_NAME = "listeners";
	String ON_TRANSIT_NAME = "on-transit";
	String ON_CHANGE_NAME = "on-change";
	
	String HANDLER_NAME = "handler";
	
	String FROM_STATE_NAME = "fromState";
	String TO_STATE_NAME = "toState";
	
	String IGNORE_UNKNOWN_STATE_NAME = "ignoreUnknownState";
	String IGNORE_TARGET_STATE_NAME = "ignoreTargetState";
	String SWITCH_STATUS = "switch";
	
	boolean DEFAULT_SWITCH_STATUS = false;
}

