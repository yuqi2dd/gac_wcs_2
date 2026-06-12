package workbench.apps.cc.functions.bulk;

import java.util.Map;

import ognl.Ognl;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.exceptions.global.exceptions.OperationExecutionException;

public class BulkOperationDebugListener implements BulkOperationListener {
    Log logger = LogFactory.getLog(getClass());
    private String expression;
    
    public BulkOperationDebugListener() {
        super();
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public void onSourceStart(Map context) throws OperationExecutionException {
    }

    public void onSourceRecord(Map context, Object recordBean, Object raw,
            int recordNumber) throws OperationExecutionException {
        
        try
        {
            Object result = Ognl.getValue(expression, context, recordBean);
            if (result instanceof String)
            {
                String message = (String) result;
                logger.debug(message);
            }
        }
        catch (Exception exception)
        {
            onSourceError(context, exception);
        }

    }
    public void onSourceRecord(Map context, Object recordBean, Object raw,
            int recordNumber,Object acctEntityId,Object serialNumber) throws OperationExecutionException {
        
        try
        {
            Object result = Ognl.getValue(expression, context, recordBean);
            if (result instanceof String)
            {
                String message = (String) result;
                logger.debug(message);
            }
        }
        catch (Exception exception)
        {
            onSourceError(context, exception);
        }

    }
    public void onSourceEnd(Map context) {
    }

    public void onSourceError(Map context, Exception exception) {
        logger.error(exception.getMessage(), exception);
    }

}
