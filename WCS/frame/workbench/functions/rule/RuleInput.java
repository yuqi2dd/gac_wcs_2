package workbench.functions.rule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.rules.ObjectFilter;

import workbench.exceptions.Debug;

public class RuleInput {
	String ruleName;
	Map properties;
	List inputs;
	ObjectFilter filter;
	Map params;
	
	public RuleInput(String ruleName){
		Debug.check(ruleName);
		this.ruleName = ruleName;
	}
	
	public String toString(){
		StringBuffer buf = new StringBuffer()
		   .append("RuleInput[ruleName=")
		   .append(ruleName)
		   .append(",inputs=")
		   .append(inputs);
		return buf.toString();
	}

	public List getInputs() {
		if(this.inputs == null)
			this.inputs = new ArrayList();
		return inputs;
	}

	public void setInputs(List inputs) {
		this.inputs = inputs;
	}
	
	public RuleInput addInput(Object input){
		Debug.check(input);
		if(this.inputs == null)
			this.inputs = new ArrayList();
		this.inputs.add(input);
		return this;
	}
	
	public RuleInput addInputs(Collection inputs){
		if(inputs == null || inputs.isEmpty())
			return this;
		Iterator it = inputs.iterator();
		while(it.hasNext())
			addInput(it.next());
		return this;
	}

	public Map getProperties() {
		return properties;
	}

	public void setProperties(Map properties) {
		this.properties = properties;
	}

	public String getRuleName() {
		return ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public ObjectFilter getObjectFilter() {
		return filter;
	}

	public void setObjectFilter(ObjectFilter filter) {
		this.filter = filter;
	}	
	
	public Map getParams(){
		if (params ==null)
			return new HashMap();
		return params;
	}
	
	public RuleInput addParam(String name, Object value){
		if(params == null)
			params = new HashMap();
		params.put(name,value);
		this.addInput(value);
		return this;
	}
	
	/**
	 * 
	 * @param map
	 * @return
	 * @deprecated
	 */
	public RuleInput addParams(Map map){
		if(params == null)
			params = new HashMap();
		params.putAll(map);
		inputs.addAll(params.values());
		return this;
	}
	
	public RuleInput removeParam(String key){
		if(params == null)
			params = new HashMap();
		Object obj = params.get(key);
		params.remove(key);
		this.getInputs().remove(obj);
		return this;
	}
	
}
