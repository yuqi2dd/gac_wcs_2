package workbench.functions.workflow.state.spi;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.dom4j.Element;
import org.xml.sax.InputSource;

import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;


/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class StatusFinishComplier implements StateConstants{
	
	private final static StatusFinishComplier _instance = new StatusFinishComplier();
	
	public static StatusFinishComplier getInstance(){
		return _instance;
	}
	
	public List compile(File file){
		return compile(Dom4jUtils.load(file));
	}
	
	public List compile(InputStream is){
		return compile(Dom4jUtils.load(new InputSource(is)));
	}

	public List compile(Element stateMachineNode){
		if(stateMachineNode == null)
			throw Exceptions.code("stateMachineNode.err_null_state_machine_node");
		
		//Element  statusElement=stateMachineNode.element("status");
		//Debug.check(statusElement);
		String els=els=stateMachineNode.getTextTrim();
		
		if(els!=null){
		   return Arrays.asList(els.split(";"));
		}
		else
		   return new ArrayList(0);
		/*StateMachine sm = (StateMachine)newBean(stateMachineNode,StateMachine.class);
		
		return compile(sm,stateMachineNode);*/
	}
}
