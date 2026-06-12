package workbench.apps.cc.functions.bulk;

import java.util.Map;

import workbench.exceptions.global.exceptions.OperationExecutionException;

public interface ServiceOperationProcess {
    public void execute(Map context) throws OperationExecutionException;
}
