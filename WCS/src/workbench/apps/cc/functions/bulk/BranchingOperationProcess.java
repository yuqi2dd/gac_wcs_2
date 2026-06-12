package workbench.apps.cc.functions.bulk;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.PropertyUtils;

import workbench.exceptions.global.exceptions.OperationExecutionException;

public class BranchingOperationProcess implements ServiceOperationProcess {

    private List conditions;
    
    public BranchingOperationProcess() {
        super();
    }

    public List getConditions() {
        return conditions;
    }

    public void setConditions(List conditions) {
        this.conditions = conditions;
    }

    public void execute(Map context) throws OperationExecutionException {
        try
        {
            String contextPropertyName = "";
            String entityPropertyName = "";
            String conditionKey = "";
            String conditionValue = "";
            Object conditionObject = "";
            ServiceOperationProcess process = null;
            
            Map condition = null;
            Iterator iterator = conditions.iterator();
            
            boolean loop = true;
            
            while (iterator.hasNext() && loop)
            {
                condition = (Map) iterator.next();
                conditionKey = (String) condition.get("key");
                conditionValue = (String) condition.get("value");
                process = (ServiceOperationProcess) condition.get("process");
                
                if (conditionKey.indexOf(".") > -1)
                {
                    contextPropertyName = conditionKey.substring(0,conditionKey.indexOf("."));
                    entityPropertyName = conditionKey.substring(conditionKey.indexOf(".")+1);
                }
                else
                {
                    contextPropertyName = conditionKey;
                    entityPropertyName = "";
                }
                
                if (context.containsKey(contextPropertyName))
                    conditionObject = context.get(contextPropertyName);
                else
                    continue;
                
                if (!entityPropertyName.equals(""))
                    conditionObject = PropertyUtils.getProperty(conditionObject, entityPropertyName);
                
                if (conditionObject.toString().equals(conditionValue))
                {
                    process.execute(context);
                    loop = false;
                }
            }
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }

    }

}
