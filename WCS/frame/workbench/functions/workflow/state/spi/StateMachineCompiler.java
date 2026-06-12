package workbench.functions.workflow.state.spi;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;
import org.xml.sax.InputSource;

import workbench.core.java.util.GenericBean;
import workbench.core.services.IServiceCall;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.workflow.state.IState;
import workbench.functions.workflow.state.IStateMachine;
import workbench.functions.workflow.state.IStateTransition;
import workbench.functions.workflow.state.IStateTransitionListener;
import workbench.utils.WfCompileUtils;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StateMachineCompiler implements StateConstants{
	
	private final static StateMachineCompiler _instance = new StateMachineCompiler();
	
	public static StateMachineCompiler getInstance(){
		return _instance;
	}
	
	public IStateMachine compile(File file){
		return compile(Dom4jUtils.load(file));
	}
	
	public IStateMachine compile(InputStream is){
		return compile(Dom4jUtils.load(new InputSource(is)));
	}

	public IStateMachine compile(Element stateMachineNode){
		if(stateMachineNode == null)
			throw Exceptions.code("stateMachine.err_null_state_machine_node");
		
		StateMachine sm = (StateMachine)newBean(stateMachineNode,StateMachine.class);
		
		return compile(sm,stateMachineNode);
	}
	
	public IStateMachine compile(StateMachine sm, Element stateMachineNode){
		boolean ignoreUnknownState = !"false".equals(stateMachineNode.attributeValue(IGNORE_UNKNOWN_STATE_NAME));
		boolean ignoreTargetState = !"false".equals(stateMachineNode.attributeValue(IGNORE_TARGET_STATE_NAME));
		String switchStatus = stateMachineNode.attributeValue(SWITCH_STATUS);
		boolean switchFlag = DEFAULT_SWITCH_STATUS;
		if(switchStatus != null) 
			switchFlag = "true".equalsIgnoreCase(switchStatus);
		sm.setIgnoreUnknownState(ignoreUnknownState);
		sm.setIgnoreTargetState(ignoreTargetState);
		
		List states = compileStates(stateMachineNode);
		if(states == null && !ignoreUnknownState)
			throw Exceptions.code("stateMachine.err_state_machine_no_states_defined").param(stateMachineNode);
		if(states != null)
			sm.setStateList(states);
		
		List transitions = compileTransitions(sm,stateMachineNode);
		sm.setTransitions(transitions);
		
		List listeners = compileListeners(sm,stateMachineNode, switchFlag);
		sm.setTransitionListeners(listeners);
		
		return sm;
	}
	
	Object newBean(Element node,Class clazz){
		String className = node.attributeValue(CLASS_NAME);
		if(className != null){
			clazz = GenericBean.loadClass(className);
		}
		return GenericBean.instantiate(clazz);
	}
	
	List compileStates(Element stateMachineNode){
		Element statesNode = stateMachineNode.element(STATES_NAME);
		if(statesNode == null)
			return null; //throw Exceptions.code("stateMachine.err_state_machine_no_states_defined").param(stateMachineNode);
		
		List children = statesNode.elements();
		int i,n=children.size();
		List states = new ArrayList(n);
		for(i=0;i<n;i++){
			IState state = compileState((Element)children.get(i));
			states.add(state);
		}
		
		return states;
	}
	
	IState compileState(Element stateNode){
		if(!stateNode.getName().equals(STATE_NAME))
			throw Exceptions.code("stateMachine.err_not_state_node").param(stateNode);
		
		State state = (State)newBean(stateNode,State.class);
		String id = stateNode.attributeValue(ID_NAME);
		String name = stateNode.attributeValue(NAME_NAME,id);
		String description = stateNode.attributeValue(DESCRIPTION_NAME);
		boolean isDefault = "true".equals(stateNode.attributeValue(DEFAULT_NAME));
		state.setId(id);
		state.setName(name);
		state.setDescription(description);
		state.setDefault(isDefault);
		return state;
	}
	
	List compileTransitions(StateMachine sm, Element stateMachineNode){
		Element transitionsNode = stateMachineNode.element(TRANSITIONS_NAME);
		if(transitionsNode == null)
			return null;
		List children = transitionsNode.elements();
		int i,n=children.size();
		List ret = new ArrayList(n);
		for(i=0;i<n;i++){
			IStateTransition trans = compileTransition(sm,(Element)children.get(i));
			ret.add(trans);
		}
		return ret;
	}
	
	IStateTransition compileTransition(StateMachine sm, Element transitionNode){
		if(!transitionNode.getName().equals(TRANSITION_NAME))
			throw Exceptions.code("stateMachine.err_not_transition_node").param(transitionNode);
		
		StateTransition trans = (StateTransition)newBean(transitionNode,StateTransition.class);
		String from = transitionNode.attributeValue(FROM_NAME);
		if(from == null)
			throw Exceptions.code("stateMachine.err_transition_not_from").param(transitionNode);
		if(!sm.isIgnoreUnknownState() && !sm.containsState(from))
			throw Exceptions.code("stateMachine.err_unknown_state").param(from);
		String action = transitionNode.attributeValue(ACTION_NAME);
		if(action == null)
			throw Exceptions.code("stateMachine.err_transition_no_action").param(transitionNode);
		String to = transitionNode.attributeValue(TO_NAME);
		if(to != null && (!sm.isIgnoreUnknownState() && !sm.containsState(to)))
			throw Exceptions.code("stateMachine.err_unknown_state").param(to);
		trans.setFrom(from);
		trans.setTo(to);
		trans.setAction(action);
		IServiceCall call = compileHandler(transitionNode);
		trans.setHandler(call);
		return trans;
	}
	
	IServiceCall compileHandler(Element transitionNode){
		Element handlerNode = transitionNode.element(HANDLER_NAME);
		if(handlerNode == null)
			return null;
		return (IServiceCall)WfCompileUtils.compileHandler(handlerNode);
	}
	
	List compileListeners(StateMachine sm, Element stateMachineNode, boolean switchFlag){
		Element listenersNode = stateMachineNode.element(LISTENERS_NAME);
		if(listenersNode == null)
			return null;
		List children = listenersNode.elements();
		int i,n=children.size();
		List ret = new ArrayList(n);
		for(i=0;i<n;i++){
			IStateTransitionListener listener = compileListener(sm,(Element)children.get(i), switchFlag);
			ret.add(listener);
		}
		return ret;
	}
	
	IStateTransitionListener compileListener(StateMachine sm, Element listenerNode, boolean switchFlag){
		if(!listenerNode.getName().equals(ON_TRANSIT_NAME)
				&& !listenerNode.getName().equals(ON_CHANGE_NAME))
			throw Exceptions.code("stateMachine.err_not_on_transit_or_on_change_node").param(listenerNode);
		
		StateTransitionListener listener = (StateTransitionListener)newBean(listenerNode,StateTransitionListener.class);
		String from = listenerNode.attributeValue(FROM_NAME);
		String action = listenerNode.attributeValue(ACTION_NAME);
		String to = listenerNode.attributeValue(TO_NAME);
		listener.setFrom(from);
		listener.setTo(to);
		listener.setAction(action);
		listener.setCalledOnChange(listenerNode.getName().equals(ON_CHANGE_NAME));
		IServiceCall call = compileHandler(listenerNode);
		if(call == null && listener.getClass() == StateTransitionListener.class)
			throw Exceptions.code("stateMachine.err_listener_no_handler").param(listenerNode);
		if(call != null) call.setSwitch(switchFlag);
		listener.setHandler(call);
		return listener;
	}
}
