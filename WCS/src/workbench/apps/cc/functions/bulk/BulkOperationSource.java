package workbench.apps.cc.functions.bulk;

import java.util.Map;

public interface BulkOperationSource {
    public void setBulkOperationProcess(BulkOperationProcess bulkOperationProcess);
    public void startIteration(Map context);
    public String getSourceFileName();
}
