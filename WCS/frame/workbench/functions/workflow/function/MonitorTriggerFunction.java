package workbench.functions.workflow.function;

import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.opensymphony.module.propertyset.PropertySet;
import com.opensymphony.workflow.FunctionProvider;
import com.opensymphony.workflow.WorkflowException;

public class MonitorTriggerFunction implements FunctionProvider {
	private final Log logger = LogFactory.getLog(getClass());
	
	public void execute(Map transientVars, Map arg1, PropertySet pSet)
			throws WorkflowException {
		
		logger.info("-== MonitorTriggerFunction begin ==-");

		// Set the necessary data for workflow
		pSet.setString("distributionMethod", transientVars.get("distributionMethod").toString());
		pSet.setString("taskType", transientVars.get("taskType").toString());
		
		logger.info("-== MonitorTriggerFunction ends ==-");
	}
	
}
