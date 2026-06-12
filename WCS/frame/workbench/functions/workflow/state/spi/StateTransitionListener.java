package workbench.functions.workflow.state.spi;

import java.util.regex.Pattern;

import workbench.core.services.IServiceCall;
import workbench.core.services.IServiceContext;
import workbench.functions.workflow.state.IStateTransitionListener;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StateTransitionListener implements IStateTransitionListener{
	String from;
	String to;
	String action;
	
	boolean calledOnChange = true;
	
	Pattern fromPattern;
	Pattern toPattern;
	Pattern actionPattern;
	
	IServiceCall call;
	
	public boolean isCalledOnChange(){
		return calledOnChange;
	}
	
	public void setCalledOnChange(boolean calledOnChange){
		this.calledOnChange = calledOnChange;
	}

	public void fireEvent(String fromState, String toState, String action, IServiceContext context) {
		if(calledOnChange && fromState.equals(toState))
			return;
		StateImpls.invoke(call,fromState,toState,action,context);
	}

	public String getAction() {
		return action;
	}
	
	public void setAction(String action){
		this.action = action;
		this.actionPattern = action == null ? null : Pattern.compile(action);
	}

	public String getFrom() {
		return from;
	}
	
	public void setFrom(String from){
		this.from = from;
		this.fromPattern = from == null ?  null : Pattern.compile(from);
	}

	public String getTo() {
		return to;
	}
	
	public void setTo(String to){
		this.to = to;
		this.toPattern = to == null ? null : Pattern.compile(to);
	}
	
	public void setHandler(IServiceCall call){
		this.call = call;
	}

	public boolean match(String fromState, String toState, String action) {
		if(fromPattern != null && !fromPattern.matcher(fromState).matches())
			return false;
		if(toPattern != null && !toPattern.matcher(toState).matches())
			return false;
		if(actionPattern != null && !actionPattern.matcher(action).matches())
			return false;
		return true;
	}
}
