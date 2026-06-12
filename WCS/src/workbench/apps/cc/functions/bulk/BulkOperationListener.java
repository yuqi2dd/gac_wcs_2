package workbench.apps.cc.functions.bulk;

import java.util.Map;

import workbench.exceptions.global.exceptions.OperationExecutionException;

public interface BulkOperationListener {
    public void onSourceStart(Map context) throws OperationExecutionException;
    public void onSourceRecord(Map context, Object recordBean, Object raw, int recordNumber) throws OperationExecutionException;
    public void onSourceRecord(Map context, Object recordBean, Object raw, int recordNumber,Object acctEntityId,Object serialNumber) throws OperationExecutionException;
    public void onSourceEnd(Map context);
    public void onSourceError(Map context, Exception exception);
}
