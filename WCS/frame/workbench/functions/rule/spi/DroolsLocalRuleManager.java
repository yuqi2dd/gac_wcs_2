package workbench.functions.rule.spi;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.rules.admin.RuleAdministrator;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.drools.CheckedDroolsException;
import org.drools.RuleBase;
import org.drools.WorkingMemory;
import org.drools.compiler.RuleBaseLoader;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.Assert;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.rule.IRuleManager;
import workbench.functions.rule.RuleInput;
import workbench.utils.IoUtils;

public class DroolsLocalRuleManager implements IRuleManager, ResourceLoaderAware{
	static Log logger = LogFactory.getLog(DroolsLocalRuleManager.class);
	Map ruleSets;
	Map ruleBases=new Hashtable();
	boolean readRuleSetLocal=false;
	ResourceLoader loader;
	public DroolsLocalRuleManager(){
		System.setProperty("drools.dateformat", "yyyy-MM-dd");
	}

	
	public void setResourceLoader(ResourceLoader loader){
		this.loader = loader;
	}
	
	public RuleAdministrator getRuleAdministrator() {
		throw Exceptions.notAllowed();
	}
	
	public  List execute(RuleInput input){
		List list = input.getInputs();
		WorkingMemory workingMemory;
		synchronized (this) {
			RuleBase ruleBase = this.getRuleBase(input);
			workingMemory = ruleBase.newWorkingMemory();
		}
		try{
			for (Iterator iter = list.iterator(); iter.hasNext();) {
				Object obj = (Object) iter.next();
				workingMemory.assertObject(obj);
			}
			workingMemory.fireAllRules();
		}catch(Exception e){
			throw Exceptions.source(e);
		}finally{
			workingMemory.dispose();
		}
		return null;
	}
	
	synchronized RuleBase getRuleBase(RuleInput input){
		if(ruleBases.get(input.getRuleName())==null){
			if(readRuleSetLocal) {
				ruleBases.put(input.getRuleName(),this.readRule(input));
			}else {
				throw Exceptions.code("no_ruleset_definition_found: error").param(input);
			}
		}
		return (RuleBase) ruleBases.get(input.getRuleName());
	}
	
	public void setRuleSets(Map ruleSets){
		this.ruleSets = ruleSets;
	}
	
	RuleBase readRule(RuleInput input){
		if(ruleSets == null)
			throw Exceptions.code("rule.err_no_rule_set_assigned");
		String ruleName = input.getRuleName();
		if(ruleName == null)
			throw Exceptions.code("rule.err_null_rule_name");
		Object o = ruleSets.get(ruleName);
		Resource res;
		if(o instanceof Resource){
			res = (Resource)o;
		}else{
			res = loader.getResource((String)ruleSets.get(ruleName));
		}
		InputStream is = null;
		try{
			is =  res.getInputStream();
			Reader reader = new InputStreamReader(is);
			RuleBase ruleBase =this.createRuleBase(reader);
			return ruleBase;
		}catch(Exception e){
			throw Exceptions.source(e);
		}finally{
			IoUtils.safeClose(is);
		}
	}
	
	public Map getRuleSetCache(){
		return this.ruleBases;
	}
	
	RuleBase createRuleBase(Reader reader) throws CheckedDroolsException, IOException {
		return RuleBaseLoader.getInstance().loadFromReader(reader);
	}

	public boolean deploy(String ruleSet, String ruleContent) {
		Assert.notNull(ruleSet);
		Assert.notNull(ruleContent);
		logger.info("deploy invoked");
		
		try {
			Reader reader = new StringReader(ruleContent);
			RuleBase ruleBase=this.createRuleBase(reader);
			synchronized(this) {
				this.ruleBases.put(ruleSet, ruleBase);
			}
			return true;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}


	/* (non-Javadoc)
	 * @see workbench.functions.rule.IRuleManager#parseCheck(java.lang.String)
	 */
	public void parseCheck(String drlContent) throws Exception {
		Reader reader = new StringReader(drlContent);
		createRuleBase(reader);
	}


	public boolean isReadRuleSetLocal() {
		return readRuleSetLocal;
	}


	public void setReadRuleSetLocal(boolean readRuleSetLocal) {
		this.readRuleSetLocal = readRuleSetLocal;
	}

	
}
