/**
 * 
 */
package workbench.functions.rule.helper;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import workbench.entities.constants.RuleConstants;
import workbench.functions.channel.services.IChannelBatchInfo;
import workbench.functions.rule.IRuleManager;
import workbench.functions.rule.RuleInput;
import workbench.functions.rule.RuleManager;
import workbench.functions.rule.utils.RuleHelperInterface;
import workbench.utils.BeanUtils;

/**
 * DOCUMENT ME!
 * @author Wang Tao <wangtao.pkuss@gmail.com>
 * 2005-6-23
 */
public class BasicRuleExecuteHelper implements RuleHelperInterface{

	static BasicRuleExecuteHelper instance = new BasicRuleExecuteHelper();
    public String getCalcActionTimesRuleSetName(){
    	return RuleConstants.calcActionTimesRuleSetName;
    }
	public static BasicRuleExecuteHelper getInstance() {
		return instance;
	}
	
	private IRuleManager getRuleManager() {
		return RuleManager.getInstance();
	}
	
	private boolean isNeedClone(Object obj) {
		if (obj ==null)
			return false;
		return obj.getClass().getName().indexOf("$$") >= 0;
	}

	

	
	
	public void execute(RuleInput ruleInput){
		Map needClonedObj = preExecute(ruleInput);
		this.getRuleManager().execute(ruleInput);
		postExecute(ruleInput,needClonedObj);
	}
	
	private Map preExecute(RuleInput input){
        Map overRide = new HashMap();
		//TODO
		Map result = new HashMap();
		for (Iterator iter = input.getParams().keySet().iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			Object origObj=input.getParams().get(key);
			if(isNeedClone(origObj)){
				Object newObj = BeanUtils.cleanObject(origObj);
				result.put(key, origObj);
//				input.removeParam(key);
//				input.addParam(key, newObj);
                overRide.put(key,newObj);
			}
		}
        input.getParams().putAll(overRide);
		return result;
	}
	
	private void postExecute(RuleInput input,Map needClonedObj){
		for (Iterator iter = needClonedObj.keySet().iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			Object newObj =input.getParams().get(key);
			Object origObj = needClonedObj.get(key);
			BeanUtils.copyProperties(newObj, origObj);
		}
	}
	
	public void calcActionTimes(IChannelBatchInfo batchInfo){
		RuleInput ruleInput= new RuleInput(this.getCalcActionTimesRuleSetName());
		ruleInput.addParam("batchInfo",batchInfo);
		this.execute(ruleInput);
	}
}
