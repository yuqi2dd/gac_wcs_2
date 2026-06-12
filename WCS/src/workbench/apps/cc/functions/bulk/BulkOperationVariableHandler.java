package workbench.apps.cc.functions.bulk;

import java.util.Map;

import ognl.Ognl;
import workbench.exceptions.global.exceptions.OperationExecutionException;

public class BulkOperationVariableHandler implements BulkOperationListener {

    private String name;
    private String initValue;
    private String valueExpression; 
    
    public BulkOperationVariableHandler() {
        super();
    }

    public void setValueExpression(String valueExpression) {
        this.valueExpression = valueExpression;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setInitValue(String initValue) {
        this.initValue = initValue;
    }

    public void onSourceStart(Map context) throws OperationExecutionException {
        try
        {
            if (!context.containsKey(name))
            {
                context.put(name, Ognl.getValue(initValue, context));
            }
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }

    public void onSourceRecord(Map context, Object recordBean, Object raw,
            int recordNumber) throws OperationExecutionException {
        try
        {
            Ognl.getValue(valueExpression, context, recordBean);
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    public void onSourceRecord(Map context, Object recordBean, Object raw,
            int recordNumber,Object acctEntityId,Object serialNumber) throws OperationExecutionException {
        try
        {
            Ognl.getValue(valueExpression, context, recordBean);
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    public void onSourceEnd(Map context) {

    }

    public void onSourceError(Map context, Exception exception) {

    }

}
