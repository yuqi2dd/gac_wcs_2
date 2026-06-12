package workbench.functions.workflow.state.spi;

import java.io.InputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;
import org.springframework.core.io.Resource;
import org.xml.sax.InputSource;

import workbench.core.services.IServiceContext;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.workflow.state.IState;
import workbench.functions.workflow.state.IStateMachine;
import workbench.functions.workflow.state.IStateTransition;
import workbench.functions.workflow.state.IStateTransitionListener;
import workbench.utils.IoUtils;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StateMachine implements IStateMachine, Serializable{
	private static final long serialVersionUID = -728632616117964001L;
	
	Map statesMap = new HashMap();
	List transitions;
	IState defaultState;
	List transitionListeners;
	boolean ignoreTargetState;
	boolean ignoreUnknownState;
	
	public StateMachine(){}
	
	public StateMachine(Resource res){
		InputStream is = null;
		try{
			is = res.getInputStream();
			Element elm = Dom4jUtils.load(new InputSource(is));
			StateMachineCompiler.getInstance().compile(this,elm);
		}catch(Exception e){
			throw Exceptions.source(e);
		}finally{
			IoUtils.safeClose(is);
		}
	}
	
	public boolean isIgnoreTargetState(){
		return ignoreTargetState;
	}
	
	public void setIgnoreTargetState(boolean ignoreTargetState){
		this.ignoreTargetState = ignoreTargetState;
	}
	
	public boolean isIgnoreUnknownState(){
		return ignoreUnknownState;
	}
	
	public void setIgnoreUnknownState(boolean ignoreUnknownState){
		this.ignoreUnknownState = ignoreUnknownState;
	}
	
	public IState getDefaultState(){
		return defaultState;
	}
	
	public Collection getStates(){
		return statesMap.values();
	}
	
	public void setStateList(List states){
		Debug.check(states);
		int i,n=states.size();
		for(i=0;i<n;i++){
			IState state = (IState)states.get(i);
			addState(state);
		}
	}
	
	public void setTransitionListeners(List transitionListeners){
		this.transitionListeners = transitionListeners;
	}
	
	public List getTransitions(){
		return transitions;
	}
	
	public void setTransitions(List transitions){
		//Debug.check(transitions);
		this.transitions = transitions;
	}
	
	public IState getState(String stateId){
		IState state = (IState)statesMap.get(stateId);
		if(state == null)
			throw Exceptions.code("stateMachine.err_unknown_state").param(stateId);
		return state;
	}
	
	public void addState(IState state){
		Debug.check(state);
		if(containsState(state.getId()))
			throw Exceptions.code("stateMachine.err_duplicate_state").param(state).param(statesMap.keySet());
		if(state.isDefault()){
			if(defaultState != null)
				throw Exceptions.code("stateMachine.err_duplicate_default_state").param(state);
			this.defaultState = state;
		}		
		statesMap.put(state.getId(),state);
	}
	
	public boolean containsState(String stateId){
		return statesMap.containsKey(stateId);
	}

	public String transition(String fromState, String targetState, String action, IServiceContext context) {
		if(!ignoreUnknownState && !containsState(fromState)){
			throw Exceptions.code("stateMachine.err_unknown_state").param(fromState);
		}
		
		if(!ignoreTargetState && targetState !=  null){
			if(!ignoreUnknownState && !containsState(targetState))
				throw Exceptions.code("stateMachine.err_unknown_state").param(targetState);
			fireEvent(fromState,targetState,action,context);
			return targetState;
		}
		if(transitions == null)
			throw Exceptions.code("stateMachine.err_null_transitions");
		int i,n=transitions.size();
		for(i=0;i<n;i++){
			IStateTransition transition = (IStateTransition)transitions.get(i);
			if(transition.match(fromState,action)){
				String toState = transition.trigger(fromState,action,context);
				fireEvent(fromState,toState,action,context);
				return toState;
			}
		}
		if(defaultState == null)
			throw Exceptions.code("stateMachine.err_no_match_transition_rule").param(fromState).param(action);
		String toState = defaultState.getId();
		fireEvent(fromState,toState,action,context);
		return toState;
	}
	
	void fireEvent(String fromState, String toState, String action, IServiceContext context){
		if(transitionListeners != null){
			int i,n=transitionListeners.size();
			for(i=0;i<n;i++){
				IStateTransitionListener l = (IStateTransitionListener)transitionListeners.get(i);
				if(l.match(fromState,toState,action))
					l.fireEvent(fromState,toState,action,context);
			}
		}
	}
}