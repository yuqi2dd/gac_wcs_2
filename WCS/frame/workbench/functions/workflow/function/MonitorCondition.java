package workbench.functions.workflow.function;

import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.opensymphony.module.propertyset.PropertySet;
import com.opensymphony.workflow.Condition;
import com.opensymphony.workflow.WorkflowException;

public class MonitorCondition implements Condition {
	private final Log logger = LogFactory.getLog(getClass());
	
	public boolean passesCondition(Map transientVars, Map arg1, PropertySet pSet)
			throws WorkflowException {
		
		logger.info("---== MonitorCondition begin ==-");

		logger.info("distributionMethod: " + transientVars.get("distributionMethod"));
		if(transientVars.get("distributionMethod")!=null){
			logger.info("---== MonitorCondition end ==-");
			//Compare the necessary monitor conditions
			return transientVars.get("distributionMethod").equals(arg1.get("testCondition"));
		}else{
			logger.info("---== MonitorCondition end ==-");
			return false;
		}

	}

}
