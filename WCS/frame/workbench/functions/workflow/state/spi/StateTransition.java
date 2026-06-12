package workbench.functions.workflow.state.spi;

import java.io.Serializable;
import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.IServiceCall;
import workbench.core.services.IServiceContext;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.workflow.state.IStateTransition;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StateTransition implements IStateTransition, Serializable{
	private static final long serialVersionUID = 4474371041333047915L;
	private Log logger = LogFactory.getLog(StateTransition.class);
	
	String from;
	String to;
	String action;
	
	Pattern fromPattern;
	Pattern actionPattern;
	IServiceCall call;
	
	public String getAction() {
		return action;
	}
	
	public void setAction(String action) {
		Debug.check(action);
		this.action = action;
		this.actionPattern = Pattern.compile(action);
	}
	
	public String getFrom() {
		return from;
	}
	
	public void setFrom(String from) {
		Debug.check(from);
		this.from = from;
		this.fromPattern = Pattern.compile(from);
	}
	
	public String getTo() {
		return to;
	}
	
	public void setTo(String to) {
		this.to = to;
	}
	
	public void setHandler(IServiceCall call){
		this.call = call;
	}
	
	public boolean match(String fromState, String action) {
		if(logger.isDebugEnabled()) 
			logger.debug("from state:"+fromState+";action:"+action);
		return this.fromPattern.matcher(fromState).matches() && actionPattern.matcher(action).matches();
	}
	
	public String trigger(String fromState, String action, IServiceContext context) {
		if(to != null)
			return to;
		if(call == null)
			throw Exceptions.code("stateMachine.err_no_transition_func").param(this);
		Object toState = StateImpls.invoke(call,fromState,null,action,context);
		if(toState == null)
			throw Exceptions.code("stateMachine.err_transition_to_null_state").param(fromState).param(action);
		return toState.toString();
	}	
}
